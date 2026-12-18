package org.dflib.csv.parser;

import org.dflib.csv.format.CsvFormat;
import org.dflib.csv.parser.test.DfParserAsserts;
import org.junit.jupiter.api.Test;

class CommentTest {

    @Test
    void defaultCommentPrefix() {
        String csv = """
                # comment line
                id,name
                1,A
                # ignored
                2,B
                """;

        CsvFormat format = CsvFormat.defaultFormat().enableComments().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void multiCharCommentPrefix() {
        String csv = """
                // comment line
                id,name
                1,A
                // ignored
                2,B
                /3,C
                """;

        CsvFormat format = CsvFormat.defaultFormat().enableComments("//").build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(3)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B")
                .expectRow(2, "/3", "C");
    }

    @Test
    void commentDisabled() {
        String csv = """
                #id,name
                1,A
                """;

        CsvParserConfig format = CsvParserConfig.builder()
                .build();

        new DfParserAsserts(csv, format, "#id", "name")
                .expectHeight(1)
                .expectRow(0, "1", "A");
    }

    @Test
    void commentsInFile() {
        String csv = """
                # This is a comment line before header
                id,name,value
                # This is a comment line that should be ignored
                1,Name 1,Value 1
                # Another comment between data
                2,Name 2,Value 2
                3,Name 3,Value 3
                """;

        new DfParserAsserts(csv,
                CsvFormat.defaultFormat().enableComments().build(),
                "id", "name", "value")
                .expectHeight(3)
                .expectColumn("id", "1", "2", "3");
    }

    @Test
    void commentsWithExplicitColumns() {
        String csv = """
                # header comment
                id,name
                1,A
                # ignored
                2,B
                """;

        CsvParserConfig format = CsvParserConfig.builder()
                .column(CsvColumnMapping.column("id"))
                .column(CsvColumnMapping.column("name"))
                .csvFormat(CsvFormat.defaultFormat().enableComments("#").build())
                .build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(2)
                .expectRow(0, "1", "A")
                .expectRow(1, "2", "B");
    }

    @Test
    void manyCommentsBeforeHeader() {
        String csv = """
                # comment 1
                # comment 2

                # comment 3
                id,name
                1,A
                """;

        CsvFormat format = CsvFormat.defaultFormat().enableComments().build();

        new DfParserAsserts(csv, format, "id", "name")
                .expectHeight(1)
                .expectRow(0, "1", "A");
    }

    @Test
    void commentPrefixSplitAcrossReads() {
        // the comment prefix starts at the last char of the first buffer read
        String first = "a".repeat(8 * 1024 - 5);
        String csv = "id\n" + first + "\n//c\nb\n";

        CsvFormat format = CsvFormat.defaultFormat().enableComments("//").build();

        new DfParserAsserts(csv, format, "id")
                .expectHeight(2)
                .expectRow(0, first)
                .expectRow(1, "b");
    }
}
