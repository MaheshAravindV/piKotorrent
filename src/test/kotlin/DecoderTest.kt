import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import parsers.BDictionary
import parsers.BInt
import parsers.BList
import parsers.ParseResult
import parsers.decode
import parsers.parseDictionary
import parsers.parseList
import parsers.parseNumber

class ParserTest {

    @Test
    fun parsePositiveInt() {
        val result = parseNumber("i42e".encodeToByteArray())

        assertEquals(BInt(42), result.value)
        assertEquals(4, result.offset)
    }

    @Test
    fun parseNegativeInt() {
        val result = parseNumber("i-17e".encodeToByteArray())

        assertEquals(BInt(-17), result.value)
        assertEquals(5, result.offset)
    }

    @Test
    fun parseZero() {
        val result = parseNumber("i0e".encodeToByteArray())

        assertEquals(BInt(0), result.value)
        assertEquals(3, result.offset)
    }

    @Test
    fun parseListOfInts() {
        val result = parseList("li1ei2ei3ee".encodeToByteArray())

        assertEquals(
            BList(
                listOf(
                    BInt(1),
                    BInt(2),
                    BInt(3)
                )
            ),
            result.value
        )

        assertEquals(11, result.offset)
    }

    @Test
    fun parseNestedLists() {
        val result = parseList("lli1ei2eei3ee".encodeToByteArray())

        assertEquals(
            BList(
                listOf(
                    BList(
                        listOf(
                            BInt(1),
                            BInt(2)
                        )
                    ),
                    BInt(3)
                )
            ),
            result.value
        )
    }

    @Test
    fun parseEmptyList() {
        val result = parseList("le".encodeToByteArray())

        assertEquals(BList(emptyList()), result.value)
    }

    @Test
    fun parseEmptyDictionary() {
        val result = parseDictionary("de".encodeToByteArray())

        assertEquals(
            BDictionary(emptyMap()),
            result.value
        )
    }

    @Test
    fun decodeStopsAtEndDelimiter() {
        val decoded = decode("i1ee".encodeToByteArray()).toList()

        assertEquals(
            listOf(
                ParseResult.Token(BInt(1)),
                ParseResult.Offset(3),
            ),
            decoded
        )
    }

    @Test
    fun decodeMultipleValues() {
        val decoded = decode("i1ei2e".encodeToByteArray()).toList()

        assertEquals(
            listOf(
                ParseResult.Token(BInt(1)),
                ParseResult.Token(BInt(2)),
            ),
            decoded
        )
    }

    @Test
    fun parseMalformedIntegerFails() {
        assertThrows(AssertionError::class.java) {
            parseNumber("i12".encodeToByteArray())
        }
    }

    @Test
    fun parseMalformedListFails() {
        assertThrows(AssertionError::class.java) {
            parseList("li1ei2e".encodeToByteArray())
        }
    }
}