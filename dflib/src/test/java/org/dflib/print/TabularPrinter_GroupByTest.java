package org.dflib.print;

import org.dflib.DataFrame;
import org.dflib.GroupBy;
import org.dflib.IntSeries;
import org.dflib.Series;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TabularPrinter_GroupByTest {

    private static final String LS = System.lineSeparator();

    private static final DataFrame df = DataFrame.foldByRow("name", "dept", "salary").of(
            "John", "D", 123,
            "Jane", "D", 4,
            "Bill", "D", 50,
            "Joe", "C", 8,
            "Ann", "C", 9,
            "Bob", "A", 1);

    @Test
    public void print() {
        TabularPrinter p = new TabularPrinter(10, 100, 10);

        assertEquals(LS +
                "[0] name dept salary" + LS +
                "--- ---- ---- ------" + LS +
                "D   John D       123" + LS +
                "    Jane D         4" + LS +
                "    Bill D        50" + LS +
                LS +
                "C   Joe  C         8" + LS +
                "    Ann  C         9" + LS +
                LS +
                "A   Bob  A         1" + LS +
                "3 groups, 6 rows x 3 columns", p.print(df.group("dept")));
    }

    @Test
    public void print_CompositeKey() {
        TabularPrinter p = new TabularPrinter(10, 100, 10);

        DataFrame df2 = DataFrame.foldByRow("a", "b", "c").of(
                1, "x", 10,
                1, "x", 20,
                1, "y", 30,
                2, "x", 40);

        assertEquals(LS +
                "[0] [1] a b  c" + LS +
                "--- --- - - --" + LS +
                "  1 x   1 x 10" + LS +
                "        1 x 20" + LS +
                LS +
                "  1 y   1 y 30" + LS +
                LS +
                "  2 x   2 x 40" + LS +
                "3 groups, 4 rows x 3 columns", p.print(df2.group("a", "b")));
    }

    @Test
    public void print_TruncateGroups() {
        TabularPrinter p = new TabularPrinter(2, 100, 10);

        assertEquals(LS +
                "[0] name dept salary" + LS +
                "--- ---- ---- ------" + LS +
                "D   John D       123" + LS +
                "    ..." + LS +
                "..." + LS +
                "A   Bob  A         1" + LS +
                "3 groups, 6 rows x 3 columns", p.print(df.group("dept")));
    }

    @Test
    public void print_TruncateGroupRows() {
        TabularPrinter p = new TabularPrinter(6, 100, 10);

        assertEquals(LS +
                "[0] name dept salary" + LS +
                "--- ---- ---- ------" + LS +
                "D   John D       123" + LS +
                "    ..." + LS +
                "    Bill D        50" + LS +
                LS +
                "C   Joe  C         8" + LS +
                "    Ann  C         9" + LS +
                LS +
                "A   Bob  A         1" + LS +
                "3 groups, 6 rows x 3 columns", p.print(df.group("dept")));
    }

    @Test
    public void print_TruncateColumns() {
        TabularPrinter p = new TabularPrinter(10, 2, 10);

        assertEquals(LS +
                "[0] name ... salary" + LS +
                "--- ----     ------" + LS +
                "D   John ...    123" + LS +
                "    Jane ...      4" + LS +
                "    Bill ...     50" + LS +
                LS +
                "C   Joe  ...      8" + LS +
                "    Ann  ...      9" + LS +
                LS +
                "A   Bob  ...      1" + LS +
                "3 groups, 6 rows x 3 columns", p.print(df.group("dept")));
    }

    @Test
    public void print_TruncateValues() {
        TabularPrinter p = new TabularPrinter(10, 100, 5);

        DataFrame df2 = DataFrame.foldByRow("k", "v").of(
                "abcdefgh", 1,
                "abcdefgh", 2,
                "xy", 3);

        assertEquals(LS +
                "[0]   k     v" + LS +
                "----- ----- -" + LS +
                "ab..h ab..h 1" + LS +
                "      ab..h 2" + LS +
                LS +
                "xy    xy    3" + LS +
                "2 groups, 3 rows x 2 columns", p.print(df2.group("k")));
    }

    @Test
    public void print_EmptyGroup() {
        TabularPrinter p = new TabularPrinter(10, 100, 10);

        Map<Object, IntSeries> groups = new LinkedHashMap<>();
        groups.put("A", Series.ofInt(5));
        groups.put("X", Series.ofInt());

        assertEquals(LS +
                "[0] name dept salary" + LS +
                "--- ---- ---- ------" + LS +
                "A   Bob  A         1" + LS +
                LS +
                "X                   " + LS +
                "2 groups, 1 row x 3 columns", p.print(new GroupBy(df, groups, null)));
    }

    @Test
    public void print_NoGroups() {
        TabularPrinter p = new TabularPrinter(10, 100, 10);

        assertEquals(LS +
                "name dept salary" + LS +
                "---- ---- ------" + LS +
                "0 groups, 0 rows x 3 columns", p.print(DataFrame.empty("name", "dept", "salary").group("dept")));
    }

    @Test
    public void print_OneGroup() {
        TabularPrinter p = new TabularPrinter(10, 100, 10);

        assertEquals(LS +
                "[0] a" + LS +
                "--- -" + LS +
                "  1 1" + LS +
                "1 group, 1 row x 1 column", p.print(DataFrame.foldByRow("a").of(1).group("a")));
    }
}
