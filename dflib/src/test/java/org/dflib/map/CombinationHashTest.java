package org.dflib.map;

import org.dflib.map.CombinationHash;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CombinationHashTest {

    @Test
    public void equals_Simple() {
        CombinationHash k1 = new CombinationHash("a", "b");
        CombinationHash k2 = new CombinationHash("a", "b");
        CombinationHash k3 = new CombinationHash("a", "c");
        CombinationHash k4 = new CombinationHash("c", "b");
        CombinationHash k5 = new CombinationHash("d", "e");
        CombinationHash k6 = new CombinationHash("b", "a");

        assertEquals(k1, k1);
        assertEquals(k1, k2);
        assertEquals(k2, k1);

        assertNotEquals(k1, k3);
        assertNotEquals(k1, k4);
        assertNotEquals(k1, k5);
        assertNotEquals(k1, k6);
    }

    @Test
    public void equals_Nested() {
        CombinationHash k1 = new CombinationHash(new CombinationHash("a", "b"), "c");
        CombinationHash k2 = new CombinationHash(new CombinationHash("a", "b"), "c");
        CombinationHash k3 = new CombinationHash("a", new CombinationHash("b", "c"));
        CombinationHash k4 = new CombinationHash("a", "b");
        CombinationHash k5 = new CombinationHash(new CombinationHash("a", "b"), new CombinationHash("c", "d"));

        assertEquals(k1, k1);
        assertEquals(k1, k2);
        assertEquals(k2, k1);

        assertNotEquals(k1, k3);
        assertNotEquals(k1, k4);
        assertNotEquals(k1, k5);
    }

    @Test
    public void components() {
        assertArrayEquals(new Object[]{"a", null}, new CombinationHash("a", null).components());
        assertArrayEquals(new Object[]{"a", "b", "c"}, new CombinationHash(new CombinationHash("a", "b"), "c").components());
        assertArrayEquals(new Object[]{"a", "b", "c"}, new CombinationHash("a", new CombinationHash("b", "c")).components());
        assertArrayEquals(
                new Object[]{"a", "b", "c", "d"},
                new CombinationHash(new CombinationHash("a", "b"), new CombinationHash("c", "d")).components());
    }
}
