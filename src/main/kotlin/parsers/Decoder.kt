package parsers

const val INT_PREFIX = 'i'.code.toByte()
const val LIST_PREFIX = 'l'.code.toByte()
const val DICT_PREFIX = 'd'.code.toByte()
const val END_DELIMITER = 'e'.code.toByte()

sealed class ParseResult {
    data class Token(val value: Value) : ParseResult()
    data class Offset(val value: Int) : ParseResult()
}

fun decode(input: ByteArray, startOffset: Int = 0): Sequence<ParseResult> {
    var offset = startOffset
    val flow = sequence {
        while (offset < input.size) {
            val parsedResult = if (input[offset] == INT_PREFIX) {
                parseNumber(input, offset)
            } else if (input[offset] == LIST_PREFIX) {
                parseList(input, offset)
            } else if (input[offset] == DICT_PREFIX) {
                parseDictionary(input, offset)
            } else {
                yield(ParseResult.Offset(offset))
                return@sequence
            }

            offset = parsedResult.offset
            yield(ParseResult.Token(parsedResult.value))
        }
    }
    return flow
}

data class ParsedResult(val value: Value, val offset: Int)

fun parseNumber(input: ByteArray, offset: Int = 0): ParsedResult {
    var currIdx = offset

    assert(currIdx < input.size && input[currIdx] == INT_PREFIX)
    currIdx++

    val isNegative = currIdx < input.size && input[currIdx] == '-'.code.toByte()
    if (isNegative) currIdx++

    var parsed = 0
    while(currIdx < input.size && input[currIdx] != END_DELIMITER) {
        val nextDigit = input[currIdx] - '0'.code.toByte()
        parsed = parsed * 10 + nextDigit
        currIdx++
    }

    if (isNegative) parsed *= -1

    assert(currIdx < input.size && input[currIdx] == END_DELIMITER)
    currIdx++

    return ParsedResult(BInt(parsed), currIdx)
}

fun parseList(input: ByteArray, offset: Int = 0): ParsedResult {
    var currIdx = offset

    assert(currIdx < input.size && input[currIdx] == LIST_PREFIX)
    currIdx++

    var seenOffset = false
    val result = ArrayList<Value>()
    decode(input, currIdx).forEach {
        when(it) {
            is ParseResult.Offset -> {
                if (seenOffset) assert(false)
                currIdx = it.value
                seenOffset = true
            }
            is ParseResult.Token -> {
                result.add(it.value)
            }
        }
    }

    assert(currIdx < input.size && input[currIdx] == END_DELIMITER)
    currIdx++

    return ParsedResult(BList(result), currIdx)
}

fun parseDictionary(input: ByteArray, offset: Int = 0): ParsedResult {
    var currIdx = offset

    assert(currIdx < input.size && input[currIdx] == DICT_PREFIX)
    currIdx++


    val (tokens, offsets) = decode(input, currIdx).withIndex().partition { it.value is ParseResult.Token }

    assert(tokens.size % 2 == 0)
    assert(offsets.size == 1)
    assert(tokens.isEmpty() || offsets.minOfOrNull { it.index }!! < tokens.maxOfOrNull { it.index }!!)

    val result = tokens.map { it.value as ParseResult.Token }.zipWithNext { key, value ->
        val key = key.value
        require(key is BString)
        (key.value to value.value)
    }.toMap()

    assert(currIdx < input.size && input[currIdx] == END_DELIMITER)
    currIdx++

    return ParsedResult(BDictionary(result), currIdx)
}