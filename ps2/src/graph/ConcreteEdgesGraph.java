package graph;

import java.util.*;

/**
 * ConcreteEdgesGraph: representation with a set of vertex names and a list of Edge objects.
 *
 * Rep:
 *   private final Set<String> vertices
 *   private final List<Edge> edges
 *
 * AF:
 *   AF(vertices, edges) = directed weighted graph with vertex set = vertices
 *   and edges described by elements of edges list.
 *
 * RI:
 *   - vertices != null, edges != null
 *   - every Edge e has non-null source and target which are in vertices
 *   - every Edge weight > 0
 *   - no two edges share same (source,target) pair
 *
 * Safety:
 *   - defensive copies returned; Edge is immutable
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    public ConcreteEdgesGraph() {
        checkRep();
    }

    private void checkRep() {
        assert vertices != null;
        assert edges != null;
        Set<String> seenPairs = new HashSet<>();
        for (Edge e : edges) {
            assert e.getSource() != null && e.getTarget() != null;
            assert vertices.contains(e.getSource()) && vertices.contains(e.getTarget());
            assert e.getWeight() > 0;
            String key = e.getSource() + "->" + e.getTarget();
            assert !seenPairs.contains(key) : "duplicate edge pair";
            seenPairs.add(key);
        }
    }

    @Override
    public boolean add(String vertex) {
        Objects.requireNonNull(vertex);
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight < 0) throw new IllegalArgumentException("weight must be non-negative");

        // ensure vertices exist
        vertices.add(source);
        vertices.add(target);

        // find existing edge
        Iterator<Edge> it = edges.iterator();
        while (it.hasNext()) {
            Edge e = it.next();
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                int old = e.getWeight();
                it.remove();
                if (weight > 0) edges.add(new Edge(source, target, weight));
                checkRep();
                return old;
            }
        }
        // no existing edge
        if (weight > 0) edges.add(new Edge(source, target, weight));
        checkRep();
        return 0;
    }

    @Override
    public boolean remove(String vertex) {
        Objects.requireNonNull(vertex);
        boolean removed = vertices.remove(vertex);
        if (!removed) return false;
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));
        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        Objects.requireNonNull(target);
        Map<String, Integer> map = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) map.put(e.getSource(), e.getWeight());
        }
        return Collections.unmodifiableMap(map);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        Objects.requireNonNull(source);
        Map<String, Integer> map = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) map.put(e.getTarget(), e.getWeight());
        }
        return Collections.unmodifiableMap(map);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vertices: ").append(vertices).append("\n");
        sb.append("Edges:\n");
        for (Edge e : edges) {
            sb.append("  ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }
}

/**
 * Immutable Edge class for ConcreteEdgesGraph.
 */
class Edge {
    private final String source;
    private final String target;
    private final int weight;

    // AF: edge from source -> target with positive weight
    // RI:
    //   - source != null, target != null
    //   - weight > 0

    public Edge(String source, String target, int weight) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(target);
        if (weight <= 0) throw new IllegalArgumentException("weight must be > 0");
        this.source = source;
        this.target = target;
        this.weight = weight;
        checkRep();
    }

    private void checkRep() {
        assert source != null;
        assert target != null;
        assert weight > 0;
    }

    public String getSource() { return source; }
    public String getTarget() { return target; }
    public int getWeight() { return weight; }

    @Override
    public String toString() {
        return source + " -> " + target + " (" + weight + ")";
    }
}
