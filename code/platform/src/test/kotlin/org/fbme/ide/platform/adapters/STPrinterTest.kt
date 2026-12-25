package org.fbme.ide.platform.adapters

import org.fbme.ide.platform.testing.PlatformTestBase
import org.fbme.lib.iec61499.parser.STConverter
import org.fbme.lib.iec61499.stringify.STPrinter
import org.junit.Assert.assertEquals
import org.junit.Test

class STPrinterTest : PlatformTestBase() {
    @Test
    fun printsUntilAfterRepeatBody() {
        val loop = stFactory.createRepeatStatement()
        loop.body.add(stFactory.createExitStatement())
        loop.condition = STConverter.parseExpression(stFactory, "TRUE")

        val printed = STPrinter.printStatementList(listOf(loop))
        assertEquals("REPEAT\n  EXIT;\nUNTIL TRUE END_REPEAT;\n", printed)
        assertEquals(printed, STPrinter.printStatementList(STConverter.parseStatementList(stFactory, printed)))
    }

    @Test
    fun preservesElsifOnRoundTrip() {
        val source = """
            IF FALSE THEN
              RETURN;
            ELSIF TRUE THEN
              RETURN;
            END_IF;
        """.trimIndent() + "\n"

        val statements = STConverter.parseStatementList(stFactory, source)
        assertEquals(source, STPrinter.printStatementList(statements))
    }
}
