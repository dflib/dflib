package org.dflib.print;

import org.dflib.DataFrame;
import org.dflib.GroupBy;
import org.dflib.Series;
import org.dflib.map.CombinationHash;

/**
 * Selects GroupBy groups and rows for printing. "maxRows" caps the number of groups shown, and each shown group gets an
 * equal share of "maxRows" (at least one row).
 */
record GroupByTruncator(Group[] head, Group[] tail, boolean truncated) {

    public static GroupByTruncator create(GroupBy gb, int maxRows) {

        if (maxRows <= 0) {
            maxRows = 1;
        }

        SeriesTruncator<Object> keys = SeriesTruncator.create(Series.of(gb.getGroupKeys().toArray()), maxRows);
        int shown = keys.head().size() + keys.tail().size();
        int maxGroupRows = maxRows / Math.max(1, shown);

        return new GroupByTruncator(
                groups(gb, keys.head(), maxGroupRows),
                groups(gb, keys.tail(), maxGroupRows),
                keys.truncated());
    }

    private static Group[] groups(GroupBy gb, Series<Object> keys, int maxGroupRows) {
        DataFrame source = gb.getSource();

        int len = keys.size();
        Group[] groups = new Group[len];
        for (int i = 0; i < len; i++) {
            Object key = keys.get(i);
            groups[i] = new Group(
                    keyComponents(key),
                    DataFrameTruncator.create(source, gb.getGroupIndex(key), maxGroupRows));
        }

        return groups;
    }

    private static Object[] keyComponents(Object key) {
        return key instanceof CombinationHash ch ? ch.components() : new Object[]{key};
    }

    record Group(Object[] key, DataFrameTruncator rows) {
    }
}
