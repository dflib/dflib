package org.dflib.slice;

import org.dflib.DataFrame;
import org.dflib.Exp;
import org.dflib.Index;
import org.dflib.Series;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.IntFunction;

class ColumnSets {

    /**
     * Appends columns to the source, naming them with the namer. Throws if a name is null, repeated, or matches
     * an existing column.
     */
    static DataFrame appendNamed(DataFrame source, Series<?>[] columns, IntFunction<String> namer) {
        Objects.requireNonNull(namer, "Null 'namer'");

        int w = columns.length;
        if (w == 0) {
            return source;
        }

        Index index = source.getColumnsIndex();
        Set<String> seen = new HashSet<>((int) Math.ceil(w / 0.75));
        String[] labels = new String[w];

        for (int i = 0; i < w; i++) {
            String name = namer.apply(i);

            if (name == null) {
                throw new IllegalArgumentException("Null name for expansion column at position " + i);
            }

            if (index.contains(name)) {
                throw new IllegalArgumentException("Expansion column name '" + name + "' matches an existing column");
            }

            if (!seen.add(name)) {
                throw new IllegalArgumentException("Duplicate expansion column name '" + name + "'");
            }

            labels[i] = name;
        }

        return ColumnSetMerger.merge(source, labels, columns);
    }

    static Series<?>[] mapIterables(DataFrame source, Exp<? extends Iterable<?>> mapper) {
        Series<? extends Iterable<?>> ranges = mapper.eval(source);

        int h = source.height();
        List<Object[]> data = new ArrayList<>();

        for (int i = 0; i < h; i++) {

            Iterable<?> r = ranges.get(i);
            if (r == null) {
                continue;
            }

            Iterator<?> rit = r.iterator();
            for (int j = 0; rit.hasNext(); j++) {

                if (j >= data.size()) {
                    data.add(new Object[h]);
                }

                data.get(j)[i] = rit.next();
            }
        }

        int w = data.size();
        Series<?>[] columns = new Series[w];

        for (int i = 0; i < w; i++) {
            columns[i] = Series.of(data.get(i));
        }

        return columns;
    }

    static Series<?>[] mapArrays(DataFrame source, Exp<? extends Object[]> mapper) {
        Series<? extends Object[]> ranges = mapper.eval(source);

        int h = source.height();
        List<Object[]> data = new ArrayList<>();

        for (int i = 0; i < h; i++) {

            Object[] r = ranges.get(i);
            if (r == null) {
                continue;
            }

            int rw = r.length;
            int dw = data.size();
            if (dw < rw) {
                for (int j = dw; j < rw; j++) {
                    data.add(new Object[h]);
                }
            }

            for (int j = 0; j < rw; j++) {
                data.get(j)[i] = r[j];
            }
        }

        int w = data.size();
        Series<?>[] columns = new Series[w];
        for (int i = 0; i < w; i++) {
            columns[i] = Series.of(data.get(i));
        }

        return columns;
    }
}
