package parsers

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList

const val INT_PREFIX = 'i'.code.toByte()
const val LIST_PREFIX = 'l'.code.toByte()
const val END_DELIMITER = 'e'.code.toByte()

data class DecodeResult(val decoded: Flow<Value> , val offset: Int)

fun decode(input: ByteArray, startOffset: Int = 0): DecodeResult {
    var offset = startOffset
    val flow = flow {
        while (true) {
            val parsedResult = if (input[offset] == INT_PREFIX) {
                parseNumber(input, offset)
            } else if (input[offset] == LIST_PREFIX) {
                parseList(input, offset)
            } else {
                return@flow
            }

            offset = parsedResult.offset
            emit(parsedResult.value)
        }
    }
    return DecodeResult(flow, offset)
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

    assert(currIdx < input.size && input[currIdx] == INT_PREFIX)
    currIdx++

    return ParsedResult(BInt(parsed), currIdx)
}

suspend fun parseList(input: ByteArray, offset: Int = 0): ParsedResult {
    var currIdx = offset

    assert(currIdx < input.size && input[currIdx] == LIST_PREFIX)
    currIdx++

    val decoded = decode(input, currIdx)
    currIdx = decoded.offset

    assert(currIdx < input.size && input[currIdx] == END_DELIMITER)
    currIdx++

    return ParsedResult(BList(decoded.decoded.toList()), currIdx)
}