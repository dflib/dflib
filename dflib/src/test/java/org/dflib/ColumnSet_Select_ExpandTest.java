package org.dflib;

import org.dflib.unit.DataFrameAsserts;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.dflib.Exp.*;

public class ColumnSet_Select_ExpandTest {

    @Test
    public void splitQL_Array() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, "x/y",
                        2, "a/b")
                .cols("a", "3", "2")
                .expand("split(str(b), '/')")
                .select();

        new DataFrameAsserts(df, "a", "3", "2")
                .expectHeight(2)
                .expectRow(0, 1, "y", "x")
                .expectRow(1, 2, "b", "a");
    }

    @Test
    public void allCols_multiExpand() {
        DataFrame df = DataFrame.foldByRow("a", "b", "c").of(
                        1, "x/y", "m/n",
                        2, "a/b", "k/l")
                .cols()
                .expand("split(str(b), '/')")
                .expand("split(str(c), '/')")
                .select();

        new DataFrameAsserts(df, "a", "b", "c", "3", "4", "5", "6")
                .expectHeight(2)
                .expectRow(0, 1, "x/y", "m/n", "x", "y", "m", "n")
                .expectRow(1, 2, "a/b", "k/l", "a", "b", "k", "l");
    }

    @Test
    public void ql_listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols("a", "2", "3")
                .expand("b")
                .select();

        new DataFrameAsserts(df, "a", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, "x", "y")
                .expectRow(1, 2, "a", "b");
    }

    @Test
    public void allCols_ql_listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols()
                .expand("b")
                .select();

        new DataFrameAsserts(df, "a", "b", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, List.of("x", "y"), "x", "y")
                .expectRow(1, 2, List.of("a", "b"), "a", "b");
    }

    @Test
    public void listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols("a", "2", "3")
                .expand($col("b"))
                .select();

        new DataFrameAsserts(df, "a", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, "x", "y")
                .expectRow(1, 2, "a", "b");
    }

    @Test
    public void allCols_listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols()
                .expand($col("b"))
                .select();

        new DataFrameAsserts(df, "a", "b", "2", "3")
                .expectHeight(2)
                .expectRow(0, 1, List.of("x", "y"), "x", "y")
                .expectRow(1, 2, List.of("a", "b"), "a", "b");
    }

    @Test
    public void fixedSize() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols("a", "3", "2").expand($val(List.of("one", "two"))).select();

        new DataFrameAsserts(df, "a", "3", "2")
                .expectHeight(2)
                .expectRow(0, 1, "two", "one")
                .expectRow(1, 2, "two", "one");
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
                })).select();

        new DataFrameAsserts(df, "a", "2", "3")
                .expectHeight(3)
                .expectRow(0, 1, "one", null)
                .expectRow(1, 2, "one", "two")
                .expectRow(2, 3, "one", "two");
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
                })).select();

        new DataFrameAsserts(df, "a", "2", "3")
                .expectHeight(3)
                .expectRow(0, 1, "one", null)
                .expectRow(1, 2, null, null)
                .expectRow(2, 3, "one", "two");
    }

    @Test
    public void list_DynamicSize() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y", 3, "z")
                .cols()
                .expand($int("a").mapVal(i -> switch (i) {
                    case 1 -> List.of("one");
                    case 2 -> List.of("one", "two");
                    case 3 -> List.of("one", "two", "three");
                    default -> null;
                }))
                .select();

        new DataFrameAsserts(df, "a", "b", "2", "3", "4")
                .expectHeight(3)
                .expectRow(0, 1, "x", "one", null, null)
                .expectRow(1, 2, "y", "one", "two", null)
                .expectRow(2, 3, "z", "one", "two", "three");
    }

    @Test
    public void namer_cols() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols("a", "p_1", "p_0")
                .expand(i -> "p_" + i, $val(List.of("one", "two")))
                .select();

        new DataFrameAsserts(df, "a", "p_1", "p_0")
                .expectHeight(2)
                .expectRow(0, 1, "two", "one")
                .expectRow(1, 2, "two", "one");
    }

    @Test
    public void namer_allCols_Exps() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x/y", 2, "m/n")
                .cols()
                .expand(i -> "p_" + i, $str("b").split('/').mapVal(Arrays::asList))
                .select("a, p_0 as x, p_1 as y");

        new DataFrameAsserts(df, "a", "x", "y")
                .expectHeight(2)
                .expectRow(0, 1, "x", "y")
                .expectRow(1, 2, "m", "n");
    }

    @Test
    public void namer_ql_listCol() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(
                        1, List.of("x", "y"),
                        2, List.of("a", "b"))
                .cols("a", "s1", "s0")
                .expand(i -> "s" + i, "b")
                .select();

        new DataFrameAsserts(df, "a", "s1", "s0")
                .expectHeight(2)
                .expectRow(0, 1, "y", "x")
                .expectRow(1, 2, "b", "a");
    }

    @Test
    public void namer_QuotedName() {
        DataFrame df = DataFrame.foldByRow("a", "b")
                .of(1, "x", 2, "y")
                .cols()
                .expand(i -> "p " + i, $val(List.of("one", "two")))
                .select("a, `p 1` as x");

        new DataFrameAsserts(df, "a", "x")
                .expectHeight(2)
                .expectRow(0, 1, "two")
                .expectRow(1, 2, "two");
    }

    @Test
    public void namer_Compact() {
        DataFrame df = DataFrame.foldByRow("a")
                .of(1, 2)
                .cols()
                .compactInt(-1)
                .expand(i -> "p_" + i, $int("a").mapVal(i -> List.of(i * 10, i * 100)))
                .select();

        new DataFrameAsserts(df, "a", "p_0", "p_1")
                .expectHeight(2)
                .expectIntColumns("a", "p_0", "p_1")
                .expectRow(0, 1, 10, 100)
                .expectRow(1, 2, 20, 200);
    }
}
