package graph;

import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;
import org.junit.Test;

/**
 * Abstract tests for any Graph<String> implementation.
 * Subclasses must implement emptyInstance().
 */
public abstract class GraphInstanceTest {

    /** Return a new empty Graph<String> of the implementation under test. */
    public abstract Graph<String> emptyInstance();

    @Test
    public void testInitialVerticesEmpty() {
        Graph<String> g = emptyInstance();
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    public void testAddVertexAndPreventDuplicates() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("X"));
        assertFalse(g.add("X")); // duplicate
        Set<String> verts = g.vertices();
        assertTrue(verts.contains("X"));
    }

    @Test
    public void testAddEdgeAndUpdateAndRemove() {
        Graph<String> g = emptyInstance();
        // add edge (A->B,5)
        int old = g.set("A", "B", 5);
        assertEquals(0, old);
        Map<String, Integer> t = g.targets("A");
        assertEquals(1, t.size());
        assertEquals((Integer)5, t.get("B"));

        // update to 7
        old = g.set("A", "B", 7);
        assertEquals(5, old);
        assertEquals((Integer)7, g.targets("A").get("B"));

        // remove edge
        old = g.set("A", "B", 0);
        assertEquals(7, old);
        assertFalse(g.targets("A").containsKey("B"));
    }

    @Test
    public void testRemoveVertexRemovesEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        g.set("C", "A", 3);
        assertTrue(g.remove("A"));
        assertFalse(g.vertices().contains("A"));
        // edges to/from A removed
        assertFalse(g.sources("B").containsKey("A"));
        assertFalse(g.targets("C").containsKey("A"));
    }

    @Test
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("V");
        Set<String> verts = g.vertices();
        try {
            verts.add("Y");
            fail("vertices() should return an unmodifiable set");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test
    public void testSourcesAndTargetsCorrectness() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 2);
        g.set("B", "C", 4);
        Map<String, Integer> sources = g.sources("C");
        assertEquals(2, sources.size());
        assertEquals((Integer)2, sources.get("A"));
        assertEquals((Integer)4, sources.get("B"));

        Map<String, Integer> targets = g.targets("A");
        assertEquals(1, targets.size());
        assertEquals((Integer)2, targets.get("C"));
    }

    @Test
    public void testSetCreatesVerticesAutomatically() {
        Graph<String> g = emptyInstance();
        // set should add vertices if needed
        g.set("U", "V", 1);
        assertTrue(g.vertices().contains("U"));
        assertTrue(g.vertices().contains("V"));
    }
}
