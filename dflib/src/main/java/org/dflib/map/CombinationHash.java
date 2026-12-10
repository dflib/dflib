package org.dflib.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An opaque object used as a comparison key for multi-column row comparisons. The key is made out of two components
 * that are compared positionally with another {@link CombinationHash}.
 */
public class CombinationHash {

    private final Object hash1;
    private final Object hash2;

    public CombinationHash(Object hash1, Object hash2) {
        this.hash1 = hash1;
        this.hash2 = hash2;
    }

    /**
     * Returns key components left to right, with nested {@link CombinationHash} keys expanded.
     *
     * @since 2.0.0
     */
    public Object[] components() {
        List<Object> components = new ArrayList<>();
        appendComponents(components, this);
        return components.toArray();
    }

    private static void appendComponents(List<Object> to, Object hash) {
        if (hash instanceof CombinationHash ch) {
            appendComponents(to, ch.hash1);
            appendComponents(to, ch.hash2);
        } else {
            to.add(hash);
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CombinationHash ck && Objects.equals(hash1, ck.hash1) && Objects.equals(hash2, ck.hash2);
    }

    @Override
    public int hashCode() {
        return Objects.hash(hash1, hash2);
    }
}
