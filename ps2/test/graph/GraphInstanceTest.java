/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

import org.junit.Test;

/**
 * Tests for instance methods of Graph.
 *
 * <p>PS2 instructions: you MUST NOT add constructors, fields, or non-@Test
 * methods to this class, or change the spec of {@link #emptyInstance()}.
 * Your tests MUST only obtain Graph instances by calling emptyInstance().
 * Your tests MUST NOT refer to specific concrete implementations.
 */
public abstract class GraphInstanceTest {

    /*
     * Testing strategy for Graph<String> instance methods
     *
     * add(vertex):
     *   vertex is new / vertex already present
     *
     * set(source, target, weight):
     *   weight = 0 / weight > 0
     *   edge does not exist (new) / edge exists (update)
     *   source and target already in graph / not yet in graph
     *   weight = 0 on an edge that does not exist
     *   edges are directed (A->B does not imply B->A)
     *
     * remove(vertex):
     *   vertex absent / present with no edges /
     *   present with incoming edges / outgoing edges / both
     *
     * vertices():
     *   empty graph / non-empty graph
     *   returned set cannot be modified
     *
     * sources(target):
     *   target absent / target has 0, 1, or many incoming edges
     *
     * targets(source):
     *   source absent / source has 0, 1, or many outgoing edges
     */

    /**
     * Overridden by implementation-specific test classes.
     *
     * @return a new empty graph of the particular implementation being tested
     */
    public abstract Graph<String> emptyInstance();

    @Test(expected = AssertionError.class)
    public void testAssertionsEnabled() {
        assert false; // make sure assertions are enabled with VM argument: -ea
    }

    // ---------------------------------------------------------------
    // 1. Creating a new graph
    // ---------------------------------------------------------------

    @Test
    public void testInitialVerticesEmpty() {
        assertEquals("expected new graph to have no vertices",
                Collections.emptySet(), emptyInstance().vertices());
    }

    // ---------------------------------------------------------------
    // 2. Adding vertices
    // ---------------------------------------------------------------

    @Test
    public void testAddNewVertex() {
        Graph<String> g = emptyInstance();
        assertTrue("expected add to return true for new vertex", g.add("A"));
        assertTrue("expected vertex to be in graph", g.vertices().contains("A"));
    }

    // ---------------------------------------------------------------
    // 3. Preventing duplicates
    // ---------------------------------------------------------------

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertFalse("expected add to return false for duplicate", g.add("A"));
        assertEquals("expected only one copy of vertex", 1, g.vertices().size());
    }

    // ---------------------------------------------------------------
    // 4. Removing vertices
    // ---------------------------------------------------------------

    @Test
    public void testRemoveExistingVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue("expected remove to return true", g.remove("A"));
        assertTrue("expected graph to be empty", g.vertices().isEmpty());
    }

    @Test
    public void testRemoveMissingVertex() {
        assertFalse("expected remove to return false for absent vertex",
                emptyInstance().remove("A"));
    }

    @Test
    public void testRemoveVertexTwice() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.remove("A"));
        assertFalse(g.remove("A"));
    }

    @Test
    public void testRemoveVertexAlsoRemovesItsEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 3);
        g.set("B", "C", 4);
        g.remove("B");
        assertTrue("expected incoming edge to B removed", g.targets("A").isEmpty());
        assertTrue("expected outgoing edge from B removed", g.sources("C").isEmpty());
        assertEquals(new HashSet<>(Arrays.asList("A", "C")), g.vertices());
    }

    // ---------------------------------------------------------------
    // 5. Adding, updating, and deleting edges
    // ---------------------------------------------------------------

    @Test
    public void testSetNewEdge() {
        Graph<String> g = emptyInstance();
        assertEquals("expected previous weight 0 for new edge", 0, g.set("A", "B", 5));
        assertTrue("expected both endpoints to be added",
                g.vertices().containsAll(Arrays.asList("A", "B")));
        assertEquals(5, (int) g.targets("A").get("B"));
        assertEquals(5, (int) g.sources("B").get("A"));
    }

    @Test
    public void testSetBetweenExistingVertices() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertEquals(0, g.set("A", "B", 7));
        assertEquals(2, g.vertices().size());
        assertEquals(7, (int) g.targets("A").get("B"));
    }

    @Test
    public void testSetUpdatesEdgeAndReturnsPreviousWeight() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals("expected previous weight", 5, g.set("A", "B", 9));
        assertEquals("expected updated weight", 9, (int) g.targets("A").get("B"));
        assertEquals(1, g.targets("A").size());
    }

    @Test
    public void testSetZeroDeletesEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        assertEquals("expected previous weight", 5, g.set("A", "B", 0));
        assertTrue("expected edge removed", g.targets("A").isEmpty());
        assertTrue("expected edge removed", g.sources("B").isEmpty());
        assertTrue("expected vertices to remain",
                g.vertices().containsAll(Arrays.asList("A", "B")));
    }

    @Test
    public void testSetZeroOnMissingEdge() {
        Graph<String> g = emptyInstance();
        assertEquals(0, g.set("A", "B", 0));
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testEdgesAreDirected() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 2);
        assertTrue("B should have no outgoing edges", g.targets("B").isEmpty());
        assertTrue("A should have no incoming edges", g.sources("A").isEmpty());
    }

    // ---------------------------------------------------------------
    // 6. Checking the vertices list
    // ---------------------------------------------------------------

    @Test
    public void testVerticesAfterMultipleAdds() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        assertEquals(new HashSet<>(Arrays.asList("A", "B", "C")), g.vertices());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testVerticesIsUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.vertices().add("X");
    }

    // ---------------------------------------------------------------
    // 7. Checking edge sources and targets
    // ---------------------------------------------------------------

    @Test
    public void testSourcesMultipleIncoming() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 1);
        g.set("B", "C", 2);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("A", 1);
        expected.put("B", 2);
        assertEquals(expected, g.sources("C"));
    }

    @Test
    public void testTargetsMultipleOutgoing() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 1);
        g.set("A", "C", 2);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("B", 1);
        expected.put("C", 2);
        assertEquals(expected, g.targets("A"));
    }

    @Test
    public void testSourcesTargetsSingleEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 4);
        assertEquals(Collections.singletonMap("A", 4), g.sources("B"));
        assertEquals(Collections.singletonMap("B", 4), g.targets("A"));
    }

    @Test
    public void testSourcesTargetsOfIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testSourcesTargetsOfUnknownVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("Z").isEmpty());
        assertTrue(g.targets("Z").isEmpty());
    }
}