package parsers

sealed interface Value

data class BInt(val value: Int) : Value
data class BString(val value: String) : Value
data class BList(val value: List<Value>) : Value
data class BDictionary(val value:  Map<String, Value>) : Value