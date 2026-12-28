package dev.visudo

enum class Kind { KEYWORD, STRING, COMMENT, NUMBER }
data class Token(val start: Int, val end: Int, val kind: Kind)

object Luau {
    private val keywords = "and break continue do else elseif end export false for function if in local nil not or repeat return then true type until while".split(" ").toSet()
    // Possessive quantifiers keep long strings from overflowing the stack.
    private val pattern = Regex(
        """(--\[(=*)\[[\s\S]*?(?:\]\2\]|$)|--[^\n]*)|(\[(=*)\[[\s\S]*?(?:\]\4\]|$)|"[^"\\\n]*+(?:\\.[^"\\\n]*+)*+"?|'[^'\\\n]*+(?:\\.[^'\\\n]*+)*+'?|`[^`\\\n]*+(?:\\.[^`\\\n]*+)*+`?)|([A-Za-z_]\w*)|(\d[\w.]*)"""
    )

    fun tokens(code: String): List<Token> = pattern.findAll(code).mapNotNull { m ->
        val kind = when {
            m.groups[1] != null -> Kind.COMMENT
            m.groups[3] != null -> Kind.STRING
            m.groups[5] != null -> if (m.value in keywords) Kind.KEYWORD else null
            else -> Kind.NUMBER
        }
        kind?.let { Token(m.range.first, m.range.last + 1, it) }
    }.toList()
}

class History(private val limit: Int = 200) {
    private val past = ArrayDeque<String>()
    private val future = ArrayDeque<String>()
    fun record(previous: String) {
        past.addLast(previous)
        if (past.size > limit) past.removeFirst()
        future.clear()
    }
    fun undo(current: String): String? = past.removeLastOrNull()?.also { future.addLast(current) }
    fun redo(current: String): String? = future.removeLastOrNull()?.also { past.addLast(current) }
}
