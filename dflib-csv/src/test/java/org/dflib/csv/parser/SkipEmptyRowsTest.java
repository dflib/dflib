package org.dflib.csv.parser;

import org.dflib.csv.format.CsvFormat;
import org.dflib.csv.format.LineBreak;
import org.dflib.csv.parser.test.DfParserAsserts;
import org.junit.jupiter.api.Test;

class SkipEmptyRowsTest {

    @Test
    void skipEmptyWithComments() {
        String csv = """

                # comment before data
                1,A

                # comment between rows
                2,B
                """;

        CsvParserConfig format = CsvParserConfig.builder()
                .column(CsvColumnMapping.column(0).name("id"))
                .column(CsvColumnMapping.column(1).name("name"))
                .autoColumns(false)
                .excludeHeaderValues(false)
                .csvFormat(CsvFormat.defaultFormat().enableComments("#").skipEmptyRows())
                .build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyAtStart() {
        String csv = """

                1,A
                2,B
                """;

        CsvParserConfig format = CsvParserConfig.builder()
                .column(CsvColumnMapping.column(0).name("id"))
                .column(CsvColumnMapping.column(1).name("name"))
                .autoColumns(false)
                .excludeHeaderValues(false)
                .csvFormat(CsvFormat.defaultFormat().skipEmptyRows())
                .build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyAutoHeader() {
        String csv = """

                id,name
                1,A

                2,B
                """;

        CsvFormat format = CsvFormat.defaultFormat().skipEmptyRows().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyHeaderComments() {
        String csv = """

                # comment before header
                id,name
                1,A

                # comment between rows
                2,B
                """;

        CsvFormat format = CsvFormat.defaultFormat().enableComments("#").skipEmptyRows().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyCrBreak() {
        String csv = "id,name\r\r1,A\r\r2,B\r";

        CsvFormat format = CsvFormat.defaultFormat().lineBreak(LineBreak.CR).skipEmptyRows().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyCrlfBreak() {
        String csv = "id,name\r\n\r\n1,A\r\n\r\n2,B\r\n";

        CsvFormat format = CsvFormat.defaultFormat().lineBreak(LineBreak.CRLF).skipEmptyRows().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipEmptyLimitOffset() {
        String csv = """
                id,name

                1,A

                2,B
                3,C
                """;

        CsvParserConfig format = CsvParserConfig.builder()
                .csvFormat(CsvFormat.defaultFormat().skipEmptyRows())
                .offset(1)
                .limit(1)
                .build();

        new DfParserAsserts(csv, format, "1", "A")
                .expectHeight(1)
                .expectRow(0, "2", "B");
    }

    @Test
    void skipManyEmptyBeforeHeader() {
        String csv = "\n\nid,name\n1,A\n\n\n2,B\n";

        new DfParserAsserts(csv, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void skipManyEmptyBeforeHeader_Crlf() {
        String csv = "\r\n\r\n\r\nid,name\r\n1,A\r\n";

        new DfParserAsserts(csv, "id", "name")
                .expectHeight(1)
                .expectRow(0, "1", "A");
    }

    @Test
    void skipManyEmptyBeforeHeader_Offset() {
        String csv = "title\n\n\nid,name\n1,A\n";

        CsvParserConfig format = CsvParserConfig.builder()
                .offset(1)
                .build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(1)
                .expectRow(0, "1", "A");
    }
}
