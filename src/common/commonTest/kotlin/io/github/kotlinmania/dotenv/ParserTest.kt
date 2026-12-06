// upstream-python: python-dotenv v1.2.4 tests/test_parser.py
package io.github.kotlinmania.dotenv

import io.github.kotlinmania.kmpy.lang.PyStringIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ParserTest {
    @Test
    fun parseStreamMatchesUpstreamCases() {
        val cases: List<Pair<String, List<Binding>>> =
            listOf(
                "" to emptyList(),
                "a=b" to listOf(Binding(key = "a", value = "b", original = Original(string = "a=b", line = 1), error = false)),
                "'a'=b" to listOf(Binding(key = "a", value = "b", original = Original(string = "'a'=b", line = 1), error = false)),
                "[=b" to listOf(Binding(key = "[", value = "b", original = Original(string = "[=b", line = 1), error = false)),
                " a = b " to listOf(Binding(key = "a", value = "b", original = Original(string = " a = b ", line = 1), error = false)),
                "export a=b" to listOf(Binding(key = "a", value = "b", original = Original(string = "export a=b", line = 1), error = false)),
                " export 'a'=b" to listOf(Binding(key = "a", value = "b", original = Original(string = " export 'a'=b", line = 1), error = false)),
                "# a=b" to listOf(Binding(key = null, value = null, original = Original(string = "# a=b", line = 1), error = false)),
                "a=b#c" to listOf(Binding(key = "a", value = "b#c", original = Original(string = "a=b#c", line = 1), error = false)),
                "a=b #c" to listOf(Binding(key = "a", value = "b", original = Original(string = "a=b #c", line = 1), error = false)),
                "a=b\t#c" to listOf(Binding(key = "a", value = "b", original = Original(string = "a=b\t#c", line = 1), error = false)),
                "a= #b" to listOf(Binding(key = "a", value = "", original = Original(string = "a= #b", line = 1), error = false)),
                "a=  # b" to listOf(Binding(key = "a", value = "", original = Original(string = "a=  # b", line = 1), error = false)),
                "a=#b" to listOf(Binding(key = "a", value = "#b", original = Original(string = "a=#b", line = 1), error = false)),
                "a=# # comment" to listOf(Binding(key = "a", value = "#", original = Original(string = "a=# # comment", line = 1), error = false)),
                "a=\t#c" to listOf(Binding(key = "a", value = "", original = Original(string = "a=\t#c", line = 1), error = false)),
                "a= #c\nd=e" to
                    listOf(
                        Binding(key = "a", value = "", original = Original(string = "a= #c\n", line = 1), error = false),
                        Binding(key = "d", value = "e", original = Original(string = "d=e", line = 2), error = false),
                    ),
                "a=b c" to listOf(Binding(key = "a", value = "b c", original = Original(string = "a=b c", line = 1), error = false)),
                "a=b\tc" to listOf(Binding(key = "a", value = "b\tc", original = Original(string = "a=b\tc", line = 1), error = false)),
                "a=b  c" to listOf(Binding(key = "a", value = "b  c", original = Original(string = "a=b  c", line = 1), error = false)),
                "a=b\u00a0 c" to listOf(Binding(key = "a", value = "b\u00a0 c", original = Original(string = "a=b\u00a0 c", line = 1), error = false)),
                "a=b c " to listOf(Binding(key = "a", value = "b c", original = Original(string = "a=b c ", line = 1), error = false)),
                "a='b c '" to listOf(Binding(key = "a", value = "b c ", original = Original(string = "a='b c '", line = 1), error = false)),
                "a=\"b c \"" to listOf(Binding(key = "a", value = "b c ", original = Original(string = "a=\"b c \"", line = 1), error = false)),
                "export export_a=1" to listOf(Binding(key = "export_a", value = "1", original = Original(string = "export export_a=1", line = 1), error = false)),
                "export port=8000" to listOf(Binding(key = "port", value = "8000", original = Original(string = "export port=8000", line = 1), error = false)),
                "a=\"b\nc\"" to listOf(Binding(key = "a", value = "b\nc", original = Original(string = "a=\"b\nc\"", line = 1), error = false)),
                "a='b\nc'" to listOf(Binding(key = "a", value = "b\nc", original = Original(string = "a='b\nc'", line = 1), error = false)),
                "a=\"b\\nc\"" to listOf(Binding(key = "a", value = "b\nc", original = Original(string = "a=\"b\\nc\"", line = 1), error = false)),
                "a='b\\nc'" to listOf(Binding(key = "a", value = "b\\nc", original = Original(string = "a='b\\nc'", line = 1), error = false)),
                "a=\"b\\\"c\"" to listOf(Binding(key = "a", value = "b\"c", original = Original(string = "a=\"b\\\"c\"", line = 1), error = false)),
                "a='b\\'c'" to listOf(Binding(key = "a", value = "b'c", original = Original(string = "a='b\\'c'", line = 1), error = false)),
                "a='b\\\\c'" to listOf(Binding(key = "a", value = "b\\c", original = Original(string = "a='b\\\\c'", line = 1), error = false)),
                "a=\"b\\\\c\"" to listOf(Binding(key = "a", value = "b\\c", original = Original(string = "a=\"b\\\\c\"", line = 1), error = false)),
                "a='b\\\\'\nc='d'" to
                    listOf(
                        Binding(key = "a", value = "b\\", original = Original(string = "a='b\\\\'\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c='d'", line = 2), error = false),
                    ),
                "a=\"b\\\\\"\nc=\"d\"" to
                    listOf(
                        Binding(key = "a", value = "b\\", original = Original(string = "a=\"b\\\\\"\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c=\"d\"", line = 2), error = false),
                    ),
                "a='b\\\\\\'c'" to listOf(Binding(key = "a", value = "b\\'c", original = Original(string = "a='b\\\\\\'c'", line = 1), error = false)),
                "a=à" to listOf(Binding(key = "a", value = "à", original = Original(string = "a=à", line = 1), error = false)),
                "a=\"à\"" to listOf(Binding(key = "a", value = "à", original = Original(string = "a=\"à\"", line = 1), error = false)),
                "no_value_var" to listOf(Binding(key = "no_value_var", value = null, original = Original(string = "no_value_var", line = 1), error = false)),
                "a: b" to listOf(Binding(key = null, value = null, original = Original(string = "a: b", line = 1), error = true)),
                "a=b\nc=d" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c=d", line = 2), error = false),
                    ),
                "a=b\rc=d" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\r", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c=d", line = 2), error = false),
                    ),
                "a=b\r\nc=d" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\r\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c=d", line = 2), error = false),
                    ),
                "a=\nb=c" to
                    listOf(
                        Binding(key = "a", value = "", original = Original(string = "a=\n", line = 1), error = false),
                        Binding(key = "b", value = "c", original = Original(string = "b=c", line = 2), error = false),
                    ),
                "\n\n" to listOf(Binding(key = null, value = null, original = Original(string = "\n\n", line = 1), error = false)),
                "a=b\n\n" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\n", line = 1), error = false),
                        Binding(key = null, value = null, original = Original(string = "\n", line = 2), error = false),
                    ),
                "a=b\n\nc=d" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "\nc=d", line = 2), error = false),
                    ),
                "a=\"\nb=c" to
                    listOf(
                        Binding(key = null, value = null, original = Original(string = "a=\"\n", line = 1), error = true),
                        Binding(key = "b", value = "c", original = Original(string = "b=c", line = 2), error = false),
                    ),
                "# comment\na=\"b\nc\"\nd=e\n" to
                    listOf(
                        Binding(key = null, value = null, original = Original(string = "# comment\n", line = 1), error = false),
                        Binding(key = "a", value = "b\nc", original = Original(string = "a=\"b\nc\"\n", line = 2), error = false),
                        Binding(key = "d", value = "e", original = Original(string = "d=e\n", line = 4), error = false),
                    ),
                "a=b\n# comment 1" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\n", line = 1), error = false),
                        Binding(key = null, value = null, original = Original(string = "# comment 1", line = 2), error = false),
                    ),
                "# comment 1\n# comment 2" to
                    listOf(
                        Binding(key = null, value = null, original = Original(string = "# comment 1\n", line = 1), error = false),
                        Binding(key = null, value = null, original = Original(string = "# comment 2", line = 2), error = false),
                    ),
                "uglyKey[%${'$'}=\"S3cr3t_P4ssw#rD\" #\na=b" to
                    listOf(
                        Binding(
                            key = "uglyKey[%${'$'}",
                            value = "S3cr3t_P4ssw#rD",
                            original = Original(string = "uglyKey[%${'$'}=\"S3cr3t_P4ssw#rD\" #\n", line = 1),
                            error = false,
                        ),
                        Binding(key = "a", value = "b", original = Original(string = "a=b", line = 2), error = false),
                    ),
                "\uFEFFa=b" to listOf(Binding(key = "a", value = "b", original = Original(string = "a=b", line = 1), error = false)),
                "\uFEFFa=b\nc=d" to
                    listOf(
                        Binding(key = "a", value = "b", original = Original(string = "a=b\n", line = 1), error = false),
                        Binding(key = "c", value = "d", original = Original(string = "c=d", line = 2), error = false),
                    ),
            )

        for ((input, expected) in cases) {
            val result = parseStream(PyStringIO(input)).asSequence().toList()
            assertEquals(expected, result, "parseStream failed for input=$input")
        }

        val reader = Reader(PyStringIO("abc"))
        assertEquals("a", reader.read(1))
        assertEquals("bc", reader.peek(10))
        assertFalse(version.isEmpty())
    }
}
