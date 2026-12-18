package org.dflib.csv.parser;

import org.dflib.csv.format.CsvFormat;
import org.dflib.csv.format.Escape;
import org.dflib.csv.format.LineBreak;
import org.dflib.csv.parser.test.DfParserAsserts;
import org.junit.jupiter.api.Test;

import java.io.StringReader;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MalformedDataTest {

    @Test
    void unclosedQuoteAtEof() {
        String csv = """
                id,name
                1,"alpha
                """;

        assertThrows(IllegalStateException.class, () -> new CsvParser().parse(new StringReader(csv)));
    }

    @Test
    void unclosedQuoteBeforeRow() {
        String csv = """
                id,name
                1,"alpha
                2,beta
                """;

        assertThrows(IllegalStateException.class, () -> new CsvParser().parse(new StringReader(csv)));
    }

    @Test
    void invalidCharsBeforeEol() {
        String csv = """
                id,name
                1,"alpha"x
                """;

        assertThrows(IllegalStateException.class, () -> new CsvParser().parse(new StringReader(csv)));
    }

    @Test
    void invalidCharsBeforeDelimiter() {
        String csv = """
                id,name,age
                1,"alpha"x,2
                """;

        assertMalformed(csv);
    }

    @Test
    void multiCharDelimiterError() {
        CsvFormat format = CsvFormat.defaultFormat()
                .delimiter("||")
                .build();
        String csv = """
                id||name||age
                1||"alpha"x||2
                """;

        assertMalformed(format, csv);
    }

    @Test
    void invalidCharsBeforeCr() {
        CsvFormat format = CsvFormat.defaultFormat()
                .lineBreak(LineBreak.CR)
                .build();
        String csv = "id,name\r1,\"alpha\"x\r";

        assertMalformed(format, csv);
    }

    @Test
    void invalidCharsBeforeCrlf() {
        CsvFormat format = CsvFormat.defaultFormat()
                .lineBreak(LineBreak.CRLF)
                .build();
        String csv = "id,name\r\n1,\"alpha\"x\r\n";

        assertMalformed(format, csv);
    }

    @Test
    void invalidCharsAcrossBuffer() {
        CsvParserConfig format = CsvParserConfig.builder()
                .column(CsvColumnMapping.column(0).name("value"))
                .excludeHeaderValues(false)
                .build();
        String payload = "a".repeat(8190);
        String csv = "\"" + payload + "\"x\n";

        assertMalformed(format, csv);
    }

    @Test
    void danglingBackslashEscapeEof() {
        CsvFormat format = CsvFormat.defaultFormat()
                .escape(Escape.BACKSLASH)
                .build();
        String csv = "id,name\n1,\"alpha\\\"";

        assertMalformed(format, csv);
    }

    @Test
    void danglingCustomEscapeEof() {
        CsvFormat format = CsvFormat.defaultFormat()
                .escape('x')
                .build();
        String csv = "id,name\n1,\"alphax\"";

        assertMalformed(format, csv);
    }

    @Test
    void danglingDoubleEscapeEof() {
        String csv = "id,name\n1,\"alpha\"\"";

        assertMalformed(csv);
    }

    @Test
    void invalidCharsAtEof() {
        String csv = "id,name\n1,\"alpha\"x";

        assertMalformed(csv);
    }

    @Test
    void singleCharDelimiterError() {
        CsvFormat format = CsvFormat.defaultFormat()
                .delimiter(";")
                .build();
        String csv = """
                id;name;age
                1;"alpha"x;2
                """;

        assertMalformed(format, csv);
    }

    @Test
    void invalidFirstFieldChars() {
        String csv = """
                id,name
                "alpha"x,1
                """;

        assertMalformed(csv);
    }

    @Test
    void whitespaceBeforeDelimiter() {
        String csv = """
                id,name,age
                1,"alpha" \t,2
                """;

        new DfParserAsserts(csv, "id", "name", "age")
                .expectHeight(1)
                .expectRow(0, "1", "alpha", "2");
    }

    @Test
    void dataAfterWhitespaceAfterQuoteError() {
        String csv = """
                id,name,age
                1,"alpha" x,2
                """;

        assertMalformed(csv);
    }

    @Test
    void extraCharsDelimiterError() {
        String csv = """
                id,name,age
                1,"alpha"xyz,2
                """;

        assertMalformed(csv);
    }

    @Test
    void invalidAfterEmptyQuote() {
        String csv = """
                id,name,age
                1,""x,2
                """;

        assertMalformed(csv);
    }

    @Test
    void invalidCharsInHeader() {
        String csv = """
                "id"x,name
                1,alpha
                """;

        assertMalformed(csv);
    }

    @Test
    void validDelimiterAfterQuote() {
        String csv = """
                id,name,age
                1,"alpha",2
                """;

        assertDoesNotThrow(() -> new CsvParser().parse(new StringReader(csv)));
    }

    @Test
    void validBreakAfterQuote() {
        String csv = """
                id,name
                1,"alpha"
                """;

        assertDoesNotThrow(() -> new CsvParser().parse(new StringReader(csv)));
    }

    private static void assertMalformed(String csv) {
        assertThrows(IllegalStateException.class, () -> new CsvParser().parse(new StringReader(csv)));
    }

    private static void assertMalformed(CsvFormat format, String csv) {
        CsvParserConfig config = CsvParserConfig.builder().csvFormat(format).build();
        assertMalformed(config, csv);
    }

    private static void assertMalformed(CsvParserConfig format, String csv) {
        assertThrows(IllegalStateException.class, () -> new CsvParser(format).parse(new StringReader(csv)));
    }
}
