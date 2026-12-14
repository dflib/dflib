package org.dflib.print;

import org.dflib.DataFrame;
import org.dflib.GroupBy;
import org.dflib.Series;
import org.dflib.row.RowProxy;

import java.io.IOException;
import java.util.Arrays;

/**
 * Prints GroupBy as a table with group key columns labeled positionally ("[0]", "[1]", ...), followed by the source
 * columns. Keys are shown on the first line of each group.
 */
class GroupByTabularAppendable extends TabularAppendable {

    private final int maxCols;

    public GroupByTabularAppendable(Appendable out, int maxRows, int maxCols, int maxColumnChars) {
        super(out, maxRows, maxColumnChars);
        this.maxCols = maxCols;
    }

    public void print(GroupBy gb) throws IOException {

        if (gb == null) {
            out.append("null");
            return;
        }

        DataFrame source = gb.getSource();
        GroupByTruncator groups = GroupByTruncator.create(gb, maxRows);

        int kw = Math.max(keyWidth(groups.head()), keyWidth(groups.tail()));
        int w = source.width();
        if (kw + w > 0) {

            SeriesTruncator<String> colTruncator = SeriesTruncator.create(source.getColumnsIndex(), maxCols);
            Series<String> cols = colTruncator.head().concat(colTruncator.tail());
            int[] positions = source.getColumnsIndex().positions(cols.toArray(new String[0]));

            int h = 1 + height(groups.head()) + height(groups.tail());
            TabularColumnData.Builder[] builders = new TabularColumnData.Builder[kw + positions.length];
            for (int i = 0; i < kw; i++) {
                builders[i] = TabularColumnData
                        .builder(keyType(groups, i), h, maxColumnChars)
                        .append("[" + i + "]");
            }

            for (int i = 0; i < positions.length; i++) {
                builders[kw + i] = TabularColumnData
                        .builder(source.getColumn(positions[i]).getInferredType(), h, maxColumnChars)
                        .append(cols.get(i));
            }

            appendLines(groups.head(), builders, positions);
            appendLines(groups.tail(), builders, positions);

            TabularColumnData[] columns = new TabularColumnData[builders.length];
            for (int i = 0; i < builders.length; i++) {
                columns[i] = builders[i].build();
            }

            int lw = kw + colTruncator.head().size();
            TabularSeriesSplit colsSplit = new TabularSeriesSplit(
                    Arrays.copyOfRange(columns, 0, lw),
                    Arrays.copyOfRange(columns, lw, columns.length),
                    colTruncator.truncated());

            printHeader(colsSplit);
            int pos = printGroups(groups.head(), colsSplit, kw, 1);
            if (groups.truncated()) {
                printRowsSeparator();
            }
            printGroups(groups.tail(), colsSplit, kw, pos);
        }

        int g = gb.size();
        int rows = 0;
        for (Object key : gb.getGroupKeys()) {
            rows += gb.getGroupIndex(key).size();
        }

        printNewLine();
        out.append(Integer.toString(g)).append(g == 1 ? " group, " : " groups, ")
                .append(Integer.toString(rows)).append(rows == 1 ? " row x " : " rows x ")
                .append(Integer.toString(w)).append(w == 1 ? " column" : " columns");
    }

    private int printGroups(GroupByTruncator.Group[] groups, TabularSeriesSplit colsSplit, int kw, int pos) throws IOException {

        for (int i = 0; i < groups.length; i++) {

            if (i > 0) {
                printNewLine();
            }

            DataFrameTruncator rows = groups[i].rows();

            // an empty group is still printed as a single line with the key
            int headH = Math.max(1, rows.head().height());
            for (int j = 0; j < headH; j++) {
                printNewLine();
                printRow(colsSplit, pos++);
            }

            if (rows.truncated()) {
                printNewLine();
                for (int j = 0; j < kw; j++) {
                    colsSplit.left()[j].printTo(out, pos);
                    out.append(" ");
                }
                out.append("...");
                pos++;
            }

            int tailH = rows.tail().height();
            for (int j = 0; j < tailH; j++) {
                printNewLine();
                printRow(colsSplit, pos++);
            }
        }

        return pos;
    }

    private static int keyWidth(GroupByTruncator.Group[] groups) {
        int w = 0;
        for (GroupByTruncator.Group g : groups) {
            w = Math.max(w, g.key().length);
        }
        return w;
    }

    private static int height(GroupByTruncator.Group[] groups) {
        int h = 0;
        for (GroupByTruncator.Group g : groups) {
            DataFrameTruncator rows = g.rows();
            h += Math.max(1, rows.head().height()) + rows.tail().height() + (rows.truncated() ? 1 : 0);
        }
        return h;
    }

    private static Class<?> keyType(GroupByTruncator truncator, int i) {
        Class<?> type = keyType(truncator.head(), i);
        if (type == null) {
            type = keyType(truncator.tail(), i);
        }

        return type != null ? type : Object.class;
    }

    private static Class<?> keyType(GroupByTruncator.Group[] groups, int i) {
        for (GroupByTruncator.Group g : groups) {
            if (g.key().length > i && g.key()[i] != null) {
                return g.key()[i].getClass();
            }
        }

        return null;
    }

    private static void appendLines(GroupByTruncator.Group[] groups, TabularColumnData.Builder[] builders, int[] positions) {

        for (GroupByTruncator.Group g : groups) {

            DataFrameTruncator rows = g.rows();
            if (rows.head().height() == 0) {
                appendLine(builders, g.key(), null, positions);
                continue;
            }

            Object[] key = g.key();
            for (RowProxy p : rows.head()) {
                appendLine(builders, key, p, positions);
                key = null;
            }

            if (rows.truncated()) {
                appendLine(builders, null, null, positions);
            }

            for (RowProxy p : rows.tail()) {
                appendLine(builders, null, p, positions);
            }
        }
    }

    /**
     * A null key or row produces blank cells.
     */
    private static void appendLine(TabularColumnData.Builder[] builders, Object[] key, RowProxy row, int[] positions) {

        int kw = builders.length - positions.length;
        for (int i = 0; i < kw; i++) {
            builders[i].append(key != null && i < key.length ? key[i] : "");
        }

        for (int i = 0; i < positions.length; i++) {
            builders[kw + i].append(row != null ? row.get(positions[i]) : "");
        }
    }
}
