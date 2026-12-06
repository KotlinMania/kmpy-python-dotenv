// upstream-python: python-dotenv v1.2.4 tests/test_variables.py
package io.github.kotlinmania.dotenv

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class VariablesTest {
    @Test
    fun parseVariablesMatchesUpstreamCases() {
        val cases: List<Pair<String, List<Atom>>> =
            listOf(
                "" to emptyList(),
                "a" to listOf(Literal(value = "a")),
                "${'$'}{a}" to listOf(Variable(name = "a", default = null)),
                "${'$'}{a:-b}" to listOf(Variable(name = "a", default = "b")),
                "${'$'}{a}${'$'}{b}" to
                    listOf(
                        Variable(name = "a", default = null),
                        Variable(name = "b", default = null),
                    ),
                "a${'$'}{b}c${'$'}{d}e" to
                    listOf(
                        Literal(value = "a"),
                        Variable(name = "b", default = null),
                        Literal(value = "c"),
                        Variable(name = "d", default = null),
                        Literal(value = "e"),
                    ),
            )

        for ((value, expected) in cases) {
            val result = parseVariables(value).asSequence().toList()
            assertEquals(expected, result, "parseVariables failed for input=$value")
        }
    }

    @Test
    fun atomEqualityHashingReprAndResolveMatchPython() {
        val litA = Literal("x")
        val litB = Literal("x")
        val litC = Literal("y")
        val varA = Variable("k", "d")
        val varB = Variable("k", "d")
        val varC = Variable("k", null)

        assertEquals(litA, litB)
        assertEquals(litA.hashCode(), litB.hashCode())
        assertFalse(litA.ne(litB))
        assertNotEquals<Atom>(litA, litC)
        assertTrue(litA.ne(litC))
        assertNotEquals<Atom>(litA, varA)
        assertEquals("Literal(value=x)", litA.repr())

        assertEquals(varA, varB)
        assertEquals(varA.hashCode(), varB.hashCode())
        assertFalse(varA.ne(varB))
        assertNotEquals(varA, varC)
        assertTrue(varA.ne(varC))
        assertEquals("Variable(name=k, default=d)", varA.repr())

        assertEquals("x", litA.resolve(emptyMap()))
        assertEquals("present", varA.resolve(mapOf("k" to "present")))
        assertEquals("d", varA.resolve(emptyMap()))
        // Present key mapped to None/null overrides default in Python Mapping.get(key, default)
        assertEquals("", varA.resolve(mapOf("k" to null)))
        assertEquals("", varC.resolve(emptyMap()))
    }
}
