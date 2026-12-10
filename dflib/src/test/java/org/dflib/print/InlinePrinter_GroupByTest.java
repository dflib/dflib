package org.dflib.print;

import org.dflib.DataFrame;
import org.dflib.GroupBy;
import org.dflib.IntSeries;
import org.dflib.Series;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InlinePrinter_GroupByTest {

    private static final DataFrame df = DataFrame.foldByRow("name", "dept", "salary").of(
            "John", "D", 123,
            "Jane", "D", 4,
            "Bill", "D", 50,
            "Joe", "C", 8,
            "Ann", "C", 9,
            "Bob", "A", 1);

    @Test
    public void print() {
        InlinePrinter p = new InlinePrinter(10, 100, 10);

        assertEquals("D:[{name:John,dept:D,salary:123},{name:Jane,dept:D,salary:4},{name:Bill,dept:D,salary:50}]," +
                "C:[{name:Joe,dept:C,salary:8},{name:Ann,dept:C,salary:9}]," +
                "A:[{name:Bob,dept:A,salary:1}]", p.print(df.group("dept")));
    }

    @Test
    public void print_CompositeKey() {
        InlinePrinter p = new InlinePrinter(10, 100, 10);

        DataFrame df2 = DataFrame.foldByRow("a", "b").of(
                1, "x",
                1, "x",
                2, "x");

        assertEquals("(1,x):[{a:1,b:x},{a:1,b:x}],(2,x):[{a:2,b:x}]", p.print(df2.group("a", "b")));
    }

    @Test
    public void print_Truncate() {
        InlinePrinter p = new InlinePrinter(2, 100, 10);

        assertEquals("D:[{name:John,dept:D,salary:123},...],...,A:[{name:Bob,dept:A,salary:1}]",
                p.print(df.group("dept")));
    }

    @Test
    public void print_EmptyGroup() {
        InlinePrinter p = new InlinePrinter(10, 100, 10);

        Map<Object, IntSeries> groups = new LinkedHashMap<>();
        groups.put("A", Series.ofInt(5));
        groups.put("X", Series.ofInt());

        assertEquals("A:[{name:Bob,dept:A,salary:1}],X:[name:,dept:,salary:]",
                p.print(new GroupBy(df, groups, null)));
    }

    @Test
    public void print_NoGroups() {
        InlinePrinter p = new InlinePrinter(10, 100, 10);
        assertEquals("", p.print(DataFrame.empty("name", "dept").group("dept")));
    }

    @Test
    public void toString_GroupBy() {
        DataFrame df2 = DataFrame.foldByRow("a", "b").of(
                1, "x",
                2, "y");

        assertEquals("GroupBy [1:[{a:1,b:x}],2:[{a:2,b:y}]]", df2.group("a").toString());
    }
}
