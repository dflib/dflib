package org.dflib.print;

import org.dflib.DataFrame;
import org.dflib.IntSeries;

record DataFrameTruncator(DataFrame head, DataFrame tail, boolean truncated) {

    public static DataFrameTruncator create(DataFrame dataFrame, int maxHeight) {

        if (maxHeight <= 0) {
            maxHeight = 1;
        }

        int h = dataFrame.height();
        if (h <= maxHeight) {
            return new DataFrameTruncator(dataFrame, DataFrame.empty(dataFrame.getColumnsIndex()), false);
        }

        int head = maxHeight / 2 + maxHeight % 2;
        int tail = maxHeight - head;
        return new DataFrameTruncator(dataFrame.head(head), dataFrame.tail(tail), true);
    }

    /**
     * Truncates a subset of the source rows defined by the index, only copying the rows that will be shown.
     */
    public static DataFrameTruncator create(DataFrame source, IntSeries rows, int maxHeight) {

        if (maxHeight <= 0) {
            maxHeight = 1;
        }

        int h = rows.size();
        if (h <= maxHeight) {
            return new DataFrameTruncator(source.rows(rows).select(), DataFrame.empty(source.getColumnsIndex()), false);
        }

        int head = maxHeight / 2 + maxHeight % 2;
        int tail = maxHeight - head;
        return new DataFrameTruncator(
                source.rows(rows.head(head)).select(),
                source.rows(rows.tail(tail)).select(),
                true);
    }
}
