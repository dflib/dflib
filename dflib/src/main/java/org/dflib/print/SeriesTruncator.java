package org.dflib.print;

import org.dflib.Index;
import org.dflib.Series;
import org.dflib.series.EmptySeries;

record SeriesTruncator<T>(Series<T> head, Series<T> tail, boolean truncated) {

    public static SeriesTruncator<String> create(Index index, int maxSize) {
        return create(index.toSeries(), maxSize);
    }

    public static <T> SeriesTruncator<T> create(Series<T> series, int maxSize) {

        if (maxSize <= 0) {
            maxSize = 1;
        }

        int h = series.size();
        if (h <= maxSize) {
            return new SeriesTruncator<>(series, new EmptySeries<>(), false);
        }

        int head = maxSize / 2 + maxSize % 2;
        int tail = maxSize - head;
        return new SeriesTruncator<>(series.head(head), series.tail(tail), true);
    }
}
