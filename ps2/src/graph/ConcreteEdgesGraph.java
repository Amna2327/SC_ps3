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
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    // Abstraction function:
    //   the graph with vertex labels in vertices, and an edge from e.getSource()
    //   to e.getTarget() with weight e.getWeight() for each e in edges
    // Representation invariant:
    //   vertices and edges are non-null, with no null elements;
    //   every edge's source and target are in vertices; every edge weight is > 0;
    //   no two edges have the same source and target
    // Safety from rep exposure:
    //   fields are private final; vertices() returns an unmodifiable copy;
    //   sources() and targets() build new maps; Edge is immutable

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        for (Edge e : edges) {
            assert e != null;
            assert vertices.contains(e.getSource());
            assert vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
        }
        for (int i = 0; i < edges.size(); i++) {
            for (int j = i + 1; j < edges.size(); j++) {
                Edge a = edges.get(i);
                Edge b = edges.get(j);
                assert !(a.getSource().equals(b.getSource())
                        && a.getTarget().equals(b.getTarget()));
            }
        }
    }

    private Edge findEdge(String source, String target) {
        for (Edge e : edges) {
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                return e;
            }
        }
        return null;
    }

    @Override public boolean add(String vertex) {
        if (!vertices.add(vertex)) {
            return false;
        }
        checkRep();
        return true;
    }

    @Override public int set(String source, String target, int weight) {
        Edge old = findEdge(source, target);
        int previous = (old == null) ? 0 : old.getWeight();
        if (old != null) {
            edges.remove(old);
        }
        if (weight != 0) {
            vertices.add(source);
            vertices.add(target);
            edges.add(new Edge(source, target, weight));
        }
        checkRep();
        return previous;
    }

    @Override public boolean remove(String vertex) {
        if (!vertices.remove(vertex)) {
            return false;
        }
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override public Map<String, Integer> sources(String target) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return result;
    }

    @Override public Map<String, Integer> targets(String source) {
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return result;
    }

    @Override public String toString() {
        StringBuilder sb = new StringBuilder("Vertices: " + vertices + "\nEdges:");
        if (edges.isEmpty()) {
            sb.append(" none");
        }
        for (Edge e : edges) {
            sb.append("\n  ").append(e);
        }
        return sb.toString();
    }
}

/**
 * An immutable directed, weighted edge. Internal to ConcreteEdgesGraph.
 *
 * <p>PS2 instructions: the specification and implementation of this class is
 * up to you.
 */
class Edge {

    private final String source;
    private final String target;
    private final int weight;

    // Abstraction function:
    //   an edge from source to target with the given weight
    // Representation invariant:
    //   source and target are non-null; weight >= 0
    // Safety from rep exposure:
    //   all fields are private final; String is immutable; no mutators

    /**
     * @throws IllegalArgumentException if source or target is null, or weight < 0
     */
    public Edge(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target must be non-null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight must be non-negative");
        }
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight >= 0;
    }

    public String getSource() { return source; }

    public String getTarget() { return target; }

    public int getWeight() { return weight; }

    @Override public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}