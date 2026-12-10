package org.dflib.print;

import org.dflib.GroupBy;

import java.io.IOException;

/**
 * Prints GroupBy on a single line as "key:[rows]" for each group. Composite keys are printed as "(k1,k2)".
 */
class GroupByInlineAppendable extends InlineAppendable {

    private final int maxCols;

    public GroupByInlineAppendable(Appendable out, int maxRows, int maxCols, int maxValueChars) {
        super(out, maxRows, maxValueChars);
        this.maxCols = maxCols;
    }

    public void print(GroupBy gb) throws IOException {

        if (gb == null) {
            out.append("null");
            return;
        }

        GroupByTruncator groups = GroupByTruncator.create(gb, maxRows);
        SeriesTruncator<String> colTruncator = SeriesTruncator.create(gb.getSource().getColumnsIndex(), maxCols);
        DataFrameInlineAppendable rowsAppendable = new DataFrameInlineAppendable(out, maxRows, maxCols, maxColumnChars);

        printGroups(groups.head(), false, rowsAppendable, colTruncator);
        if (groups.truncated()) {
            out.append(",...");
        }
        printGroups(groups.tail(), true, rowsAppendable, colTruncator);
    }

    private void printGroups(
            GroupByTruncator.Group[] groups,
            boolean startWithComma,
            DataFrameInlineAppendable rowsAppendable,
            SeriesTruncator<String> colTruncator) throws IOException {

        boolean comma = startWithComma;
        for (GroupByTruncator.Group g : groups) {

            if (comma) {
                out.append(",");
            } else {
                comma = true;
            }

            printKey(g.key());
            out.append(":[");
            rowsAppendable.print(g.rows(), colTruncator);
            out.append("]");
        }
    }

    private void printKey(Object[] key) throws IOException {

        if (key.length == 1) {
            printTruncate(ValuePrinter.print(key[0]));
            return;
        }

        out.append("(");
        for (int i = 0; i < key.length; i++) {
            if (i > 0) {
                out.append(",");
            }
            printTruncate(ValuePrinter.print(key[i]));
        }
        out.append(")");
    }
}
