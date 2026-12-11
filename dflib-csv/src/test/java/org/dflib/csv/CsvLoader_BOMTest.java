package org.dflib.csv;

import org.dflib.ByteSource;
import org.dflib.DataFrame;
import org.dflib.csv.exceptions.CsvReadException;
import org.dflib.junit.DataFrameAsserts;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CsvLoader_BOMTest extends BaseCsvTest {

    @Test
    void closesSourceWhenBomReadFails() {
        IOException readFailure = new IOException("read failed");
        IOException closeFailure = new IOException("close failed");
        ByteSource source = () -> new InputStream() {
            @Override
            public int read() throws IOException {
                throw readFailure;
            }

            @Override
            public void close() throws IOException {
                throw closeFailure;
            }
        };

        CsvReadException e = assertThrows(CsvReadException.class,
                () -> new CsvLoader().checkByteOrderMark().load(source));
        assertSame(readFailure, e.getCause());
        assertEquals(1, readFailure.getSuppressed().length);
        assertSame(closeFailure, readFailure.getSuppressed()[0]);
    }

    @Test
    void bom_unchecked() {
        DataFrame df = new CsvLoader()
                .load(inPath("bom-utf8.csv"));

        // BOM bytes are prepended to the "ID" column name
        assertEquals(3, df.getColumnsIndex().get(0).length());
    }

    @Test
    void checkBOM_OnNonBom() {
        DataFrame df = new CsvLoader()
                .checkByteOrderMark()
                .load(inPath("f1.csv"));

        new DataFrameAsserts(df, "A", "b", "C")
                .expectHeight(2)
                .expectRow(0, "1", "2", "3")
                .expectRow(1, "4", "5", "6");
    }

    @Test
    void bomUtf8() {
        DataFrame df = new CsvLoader()
                .checkByteOrderMark()
                .load(inPath("bom-utf8.csv"));

        // BOM bytes should've been removed from the "ID" column name
        assertEquals(2, df.getColumnsIndex().get(0).length());

        new DataFrameAsserts(df, "ID", "START_DATE", "END_DATE")
                .expectHeight(2)
                .expectRow(0, "1", "2008-05-28", "2009-12-14")
                .expectRow(1, "2", "2008-07-01", "2010-01-01");
    }
}
