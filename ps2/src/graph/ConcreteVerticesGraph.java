package graph;

import java.util.*;

/**
 * ConcreteVerticesGraph: representation using a list of Vertex objects.
 *
 * Rep: private final List<Vertex> vertices
 *
 * Abstraction function:
 *   AF(vertices) = directed weighted graph with vertex names {v.getName()}
 *   and for each Vertex v, v.targets maps outgoing edges from v to their weights.
 *
 * Representation invariant:
 *   - vertices != null
 *   - No two Vertex objects have the same name
 *   - Each Vertex.name != null and not empty
 *   - All edge weights in Vertex.targets are > 0
 *
 * Safety from rep exposure:
 *   - Methods return defensive copies / unmodifiable views.
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    public ConcreteVerticesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        Set<String> seen = new HashSet<>();
        for (Vertex v : vertices) {
            assert v.getName() != null && !v.getName().isEmpty();
            assert seen.add(v.getName()) : "duplicate vertex name";
            for (Integer w : v.getTargets().values()) {
                assert w != null && w > 0;
            }
        }
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        if (find(vertex) != null) return false;
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException("weight must be non-negative");

        // ensure both vertices exist
        if (find(source) == null) add(source);
        if (find(target) == null) add(target);

        Vertex s = find(source);
        int old = s.setTarget(target, weight);
        checkRep();
        return old;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        Vertex v = find(vertex);
        if (v == null) return false;

        vertices.remove(v);
        // remove edges pointing to this vertex from others
        for (Vertex u : vertices) {
            u.setTarget(vertex, 0);
        }
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        Set<String> s = new HashSet<>();
        for (Vertex v : vertices) s.add(v.getName());
        return Collections.unmodifiableSet(s);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Objects.requireNonNull(target);
        Map<String, Integer> res = new HashMap<>();
        for (Vertex v : vertices) {
            Integer w = v.getTargets().get(target);
            if (w != null) res.put(v.getName(), w);
        }
        return Collections.unmodifiableMap(res);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Objects.requireNonNull(source);
        Vertex v = find(source);
        if (v == null) return Collections.emptyMap();
        return Collections.unmodifiableMap(new HashMap<>(v.getTargets()));
    }

    private Vertex find(String name) {
        for (Vertex v : vertices) if (v.getName().equals(name)) return v;
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices()).append("\n");
        sb.append("Adjacency:\n");
        for (Vertex v : vertices) {
            sb.append("  ").append(v.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Vertex class used by ConcreteVerticesGraph.
 * Mutable.
 */
class Vertex {

    private final String name;
    private final Map<String, Integer> targets = new HashMap<>();

    // AF: name is the vertex label; targets maps target->weight for outgoing edges.
    // RI:
    //  - name != null and not empty
    //  - all weights in targets > 0
    // Safety:
    //  - name is final
    //  - getTargets returns defensive copies in graph (we return unmodifiable maps)

    Vertex(String name) {
        this.name = Objects.requireNonNull(name);
        checkRep();
    }

    private void checkRep() {
        assert name != null && !name.isEmpty();
        for (Integer w : targets.values()) {
            assert w != null && w > 0;
        }
    }

    String getName() {
        return name;
    }

    Map<String, Integer> getTargets() {
        return Collections.unmodifiableMap(new HashMap<>(targets));
    }

    /**
     * Set an outgoing edge to target with weight.
     * If weight == 0, remove the edge.
     * Returns previous weight (0 if none).
     */
    int setTarget(String target, int weight) {
        Objects.requireNonNull(target);
        Integer old = targets.get(target);
        int prev = old == null ? 0 : old;
        if (weight == 0) {
            targets.remove(target);
        } else {
            targets.put(target, weight);
        }
        checkRep();
        return prev;
    }

    @Override
    public String toString() {
        return name + " -> " + targets.toString();
    }
}
