package org.dflib;

import org.dflib.unit.DataFrameAsserts;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.IntFunction;

import static org.dflib.Exp.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ColumnSet_Merge_ExpandTest {

    @Test
    public void all_DynamicSize() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y", 3, "z")
                .cols().expand($int("a").mapVal(i -> switch (i) {
                    case 1 -> List.of("one");
                    case 2 -> List.of("one", "two");
                    case 3 -> List.of("one", "two", "three");
                    default -> null;
                })).merge();

        new DataFrameAsserts(df, "a", "b", "2", "3", "4")
                .expectHeight(3)
                .expectRow(0, 1, "x", "one", null, null)
                .expectRow(1, 2, "y", "one", "two", null)
                .expectRow(2, 3, "z", "one", "two", "three");
    }

    @Test
    public void cols() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")

                // columns spec is ignored since merge() is empty
                .cols("a", "3", "2")
                .expand($val(List.of("one", "two")))
                .merge();

        new DataFrameAsserts(df, "a", "b", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, "x", "one", "two")
                .expectRow(1, 2, "y", "one", "two");
    }

    @Test
    public void cols_ql_listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols("2", "3")
                .expand("b")
                .merge();

        new DataFrameAsserts(df, "a", "b", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, List.of("x", "y"), "x", "y")
                .expectRow(1, 2, List.of("a", "b"), "a", "b");
    }

    @Test
    public void cols_Transform() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols("a", "3")
                .expand($val(List.of("one", "two")))
                .merge(
                        $int("a").mul(2),
                        concat($str("3"), "->")
                );

        new DataFrameAsserts(df, "a", "b", "2", "3")
                .expectHeight(2)
                .expectRow(0, 2, "x", "one", "two->")
                .expectRow(1, 4, "y", "one", "two->");
    }

    @Test
    public void list_VaryingSize() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y", 3, "z")
                .cols("a", "2", "3")
                .expand($int("a").mapVal(i -> switch (i) {
                    case 1 -> List.of("one");
                    case 2 -> List.of("one", "two");
                    case 3 -> List.of("one", "two", "three");
                    default -> null;
                }))
                .merge();

        new DataFrameAsserts(df, "a", "b", "2", "3", "4")
                .expectHeight(3)
                .expectRow(0, 1, "x", "one", null, null)
                .expectRow(1, 2, "y", "one", "two", null)
                .expectRow(2, 3, "z", "one", "two", "three");
    }

    @Test
    public void list_WithNulls() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y", 3, "z")
                .cols("a", "2", "3")
                .expand($int("a").mapVal(i -> switch (i) {
                    case 1 -> List.of("one");
                    case 3 -> List.of("one", "two", "three");
                    default -> null;
                }))
                .merge();

        new DataFrameAsserts(df, "a", "b", "2", "3", "4")
                .expectHeight(3)
                .expectRow(0, 1, "x", "one", null, null)
                .expectRow(1, 2, "y", null, null, null)
                .expectRow(2, 3, "z", "one", "two", "three");
    }

    @Test
    public void nameUniqueness() {
        DataFrame df = DataFrame.foldByRow("a", "b", "4", "5")
                .of(
                        1, "x", "TWO", "THREE",
                        2, "y", "TWO", "THREE"
                )
                .cols("5", "5_")
                .expand($val(List.of("one", "two")))
                .merge(
                        concat($str("5"), ">"),
                        concat($str("5_"), "<")
                );

        new DataFrameAsserts(df, "a", "b", "4", "5", "4_", "5_")
                .expectHeight(2)
                .expectRow(0, 1, "x", "TWO", "THREE>", "one", "two<")
                .expectRow(1, 2, "y", "TWO", "THREE>", "one", "two<");
    }

    @Test
    public void multiExpand() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, "x",
                        2, "y"
                )
                .cols("3", "5")
                .expand($val(List.of("one", "two")))
                .expand($val(List.of("three", "four")))
                .merge(
                        concat($str("3"), ">"),
                        concat($str("5"), "<")
                );

        new DataFrameAsserts(df, "a", "b", "2", "3", "4", "5")
                .expectHeight(2)
                .expectRow(0, 1, "x", "one", "two>", "three", "four<")
                .expectRow(1, 2, "y", "one", "two>", "three", "four<");
    }

    @Test
    public void namer_VaryingSize() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y", 3, "z")
                .cols().expand(i -> "p_" + i, $int("a").mapVal(i -> switch (i) {
                    case 1 -> List.of("one");
                    case 3 -> List.of("one", "two", "three");
                    default -> null;
                })).merge();

        new DataFrameAsserts(df, "a", "b", "p_0", "p_1", "p_2")
                .expectHeight(3)
                .expectRow(0, 1, "x", "one", null, null)
                .expectRow(1, 2, "y", null, null, null)
                .expectRow(2, 3, "z", "one", "two", "three");
    }

    @Test
    public void namer_cols_Transform() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols("a", "p_1")
                .expand(i -> "p_" + i, $val(List.of("one", "two")))
                .merge(
                        $int("a").mul(2),
                        concat($str("p_1"), "->")
                );

        new DataFrameAsserts(df, "a", "b", "p_0", "p_1")
                .expectHeight(2)
                .expectRow(0, 2, "x", "one", "two->")
                .expectRow(1, 4, "y", "one", "two->");
    }

    @Test
    public void namer_MultiExpand() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols()
                .expand(i -> "p_" + i, $val(List.of("one", "two")))
                .expand(i -> "q_" + i, $val(List.of("three")))
                .merge();

        new DataFrameAsserts(df, "a", "b", "p_0", "p_1", "q_0")
                .expectHeight(2)
                .expectRow(0, 1, "x", "one", "two", "three")
                .expectRow(1, 2, "y", "one", "two", "three");
    }

    @Test
    public void namer_MultiExpand_SameNames() {
        ColumnSet cs = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols()
                .expand(i -> "p_" + i, $val(List.of("one", "two")));

        assertThrows(IllegalArgumentException.class, () -> cs.expand(i -> "p_" + i, $val(List.of("three"))));
    }

    @Test
    public void namer_ExistingColumn() {
        DataFrame df = DataFrame.foldByRow("a", "p_1").of(1, "x", 2, "y");

        assertThrows(IllegalArgumentException.class, () -> df.cols().expand(i -> "p_" + i, $val(List.of("one", "two"))));
        assertThrows(IllegalArgumentException.class, () -> df.cols("a", "p_1").expand(i -> "p_" + i, $val(List.of("one", "two"))));
    }

    @Test
    public void namer() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols()
                .expand(i -> "c" + (i + 1), $val(List.of("one", "two")))
                .merge();

        new DataFrameAsserts(df, "a", "b", "c1", "c2")
                .expectHeight(2)
                .expectRow(0, 1, "x", "one", "two")
                .expectRow(1, 2, "y", "one", "two");
    }

    @Test
    public void namer_ql() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x/y", 2, "m/n")
                .cols()
                .expand(i -> "s" + i, "split(str(b), ?)", "/")
                .merge();

        new DataFrameAsserts(df, "a", "b", "s0", "s1")
                .expectHeight(2)
                .expectRow(0, 1, "x/y", "x", "y")
                .expectRow(1, 2, "m/n", "m", "n");
    }

    @Test
    public void namer_SingleColumn() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols()
                .expand(i -> "x", $val(List.of("one")))
                .merge();

        new DataFrameAsserts(df, "a", "b", "x")
                .expectHeight(2)
                .expectRow(0, 1, "x", "one")
                .expectRow(1, 2, "y", "one");
    }

    @Test
    public void namer_DuplicateName() {
        DataFrame df = DataFrame.foldByRow("a", "b").of(1, "x", 2, "y");

        assertThrows(IllegalArgumentException.class, () -> df.cols().expand(i -> "x", $val(List.of("one", "two"))));
        assertThrows(IllegalArgumentException.class, () -> df.cols("a").expand(i -> "x", $val(List.of("one", "two"))));
    }

    @Test
    public void namer_NullName() {
        DataFrame df = DataFrame.foldByRow("a", "b").of(1, "x", 2, "y");

        assertThrows(IllegalArgumentException.class,
                () -> df.cols().expand(i -> i == 1 ? null : "x", $val(List.of("one", "two"))));
    }

    @Test
    public void namer_Null() {
        DataFrame df = DataFrame.foldByRow("a", "b").of(1, "x", 2, "y");

        assertThrows(NullPointerException.class, () -> df.cols().expand((IntFunction<String>) null, $val(List.of("one"))));
        assertThrows(NullPointerException.class, () -> df.cols("a").expand((IntFunction<String>) null, $val(List.of("one"))));
    }

    @Test
    public void namer_NoValues() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols("a", "p_0")
                .expand(i -> {
                    throw new IllegalStateException("Unexpected call for an empty expansion");
                }, $int("a").mapVal(i -> (List<String>) null))
                .merge();

        new DataFrameAsserts(df, "a", "b", "p_0")
                .expectHeight(2)
                .expectRow(0, 1, "x", null)
                .expectRow(1, 2, "y", null);
    }
}
