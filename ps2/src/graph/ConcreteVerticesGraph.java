/* Copyright (c) 2015-2016 MIT 6.005 course staff, all rights reserved.
 * Redistribution of original or derived work requires permission of course staff.
 */
package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * An implementation of Graph.
 *
 * <p>PS2 instructions: you MUST use the provided rep.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    // Abstraction function:
    //   the graph whose vertices are the labels of the Vertex objects in vertices;
    //   for each vertex v and each (t, w) in v.getTargets(), an edge v -> t with weight w
    // Representation invariant:
    //   vertices is non-null with no null elements and no two vertices share a label;
    //   for each vertex v and each (t, w) in v.getTargets(): a vertex labeled t exists,
    //   w > 0, and that vertex's sources map v's label to w;
    //   and symmetrically for each (s, w) in v.getSources()
    // Safety from rep exposure:
    //   vertices is private final; vertices() returns a new unmodifiable set;
    //   sources() and targets() return new maps; Vertex's maps are private and
    //   exposed only through unmodifiable views

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> seen = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null;
            boolean fresh = seen.add(v.getLabel());
            assert fresh;
            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                Vertex t = find(e.getKey());
                assert t != null;
                assert e.getValue() > 0;
                assert e.getValue().equals(t.getSources().get(v.getLabel()));
            }
            for (Map.Entry<String, Integer> e : v.getSources().entrySet()) {
                Vertex s = find(e.getKey());
                assert s != null;
                assert e.getValue() > 0;
                assert e.getValue().equals(s.getTargets().get(v.getLabel()));
            }
        }
    }

    private Vertex find(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    @Override public boolean add(String vertex) {
        if (find(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        Vertex src = find(source);
        Vertex tgt = find(target);

        if (weight == 0) {
            if (src == null || tgt == null) {
                return 0;
            }
            int previous = src.removeTarget(target);
            tgt.removeSource(source);
            checkRep();
            return previous;
        }

        if (src == null) {
            src = new Vertex(source);
            vertices.add(src);
        }
        tgt = find(target); // re-check: source and target may be the same new label
        if (tgt == null) {
            tgt = new Vertex(target);
            vertices.add(tgt);
        }
        int previous = src.putTarget(target, weight);
        tgt.putSource(source, weight);
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        Vertex v = find(vertex);
        if (v == null) {
            return false;
        }
        for (String t : v.getTargets().keySet()) {
            find(t).removeSource(vertex);
        }
        for (String s : v.getSources().keySet()) {
            find(s).removeTarget(vertex);
        }
        vertices.remove(v);
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        Set<String> labels = new HashSet<>();
        for (Vertex v : vertices) {
            labels.add(v.getLabel());
        }
        return Collections.unmodifiableSet(labels);
    }

    @Override public Map<String, Integer> sources(String target) {
        Vertex v = find(target);
        return (v == null) ? new HashMap<>() : new HashMap<>(v.getSources());
    }

    @Override public Map<String, Integer> targets(String source) {
        Vertex v = find(source);
        return (v == null) ? new HashMap<>() : new HashMap<>(v.getTargets());
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("Vertices: " + vertices() + "\nEdges:");
        boolean any = false;
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> e : v.getTargets().entrySet()) {
                sb.append("\n  ").append(v.getLabel()).append(" -> ")
                  .append(e.getKey()).append(" (").append(e.getValue()).append(")");
                any = true;
            }
        }
        if (!any) {
            sb.append(" none");
        }
        return sb.toString();
    }
}

/**
 * A mutable vertex with its labeled, weighted incoming and outgoing edges.
 * Internal to ConcreteVerticesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Vertex {

    private final String label;
    private final Map<String, Integer> targets = new HashMap<>();
    private final Map<String, Integer> sources = new HashMap<>();

    // Abstraction function:
    //   the vertex labeled label, with an outgoing edge to each key of targets
    //   (weight = value) and an incoming edge from each key of sources (weight = value)
    // Representation invariant:
    //   label is non-null; every weight in targets and sources is > 0
    // Safety from rep exposure:
    //   label is an immutable String; the maps are private and returned only
    //   as unmodifiable views

    Vertex(String label) {
        if (label == null) {
            throw new IllegalArgumentException("label must be non-null");
        }
        this.label = label;
        checkRep();
    }

    private void checkRep() {
        assert label != null;
        for (int w : targets.values()) {
            assert w > 0;
        }
        for (int w : sources.values()) {
            assert w > 0;
        }
    }

    String getLabel() { return label; }

    Map<String, Integer> getTargets() { return Collections.unmodifiableMap(targets); }

    Map<String, Integer> getSources() { return Collections.unmodifiableMap(sources); }

    /** Sets the weight of the outgoing edge to target. Returns the previous weight, or 0. */
    int putTarget(String target, int weight) {
        return previous(targets.put(target, weight));
    }

    /** Removes the outgoing edge to target. Returns the previous weight, or 0. */
    int removeTarget(String target) {
        return previous(targets.remove(target));
    }

    /** Sets the weight of the incoming edge from source. Returns the previous weight, or 0. */
    int putSource(String source, int weight) {
        return previous(sources.put(source, weight));
    }

    /** Removes the incoming edge from source. Returns the previous weight, or 0. */
    int removeSource(String source) {
        return previous(sources.remove(source));
    }

    private static int previous(Integer old) {
        return (old == null) ? 0 : old;
    }

    @Override public String toString() {
        return label;
    }
}