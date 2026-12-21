package edu.ufp.inf.graph;

import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.ufp.inf.labirinto.Entity;
import java.util.ArrayList;
import edu.ufp.inf.labirinto.*;

public class LabyrinthGraph {
    private final SeparateChainingHashST<String, Integer> IndexById;
    private final ArrayList<Entity> entities;
    private final ArrayList<LabyrinthEdge> edges;
    private long nextSequence;

    public LabyrinthGraph() {
        this.IndexById = new SeparateChainingHashST<>();
        this.entities = new ArrayList<>();
        this.edges = new ArrayList<>();
        this.nextSequence = 0;
    }

    public int addVertex(Entity e) {
        if (e == null) { throw new IllegalArgumentException("A entidade não pode ser null");}
        if (IndexById.contains(e.getId())) { throw new IllegalArgumentException("A entidade com id " + e.getId() + " já existe no grafo");}
        int index = entities.size();
        entities.add(e);
        IndexById.put(e.getId(), index);
        return index;
    }
    public int addMapEdge(String fromId, String toId, RelationType relation,
                          double distance, double energy, double radiation, double time) {
        if (fromId == null || toId == null) { throw new IllegalArgumentException("Os ids não podem ser null"); }
        Integer fromIndex = IndexById.get(fromId);
        Integer toIndex = IndexById.get(toId);
        if (fromIndex == null || toIndex == null) { throw new IllegalArgumentException("Um dos ids não existe no grafo"); }
        LabyrinthEdge edge = new LabyrinthEdge(fromIndex, toIndex, relation, distance, energy, radiation, time);
        edges.add(edge);
        return edges.size() - 1;
    }

    public int addEventEdge(String fromId, String toId, RelationType relation, Date timestamp) {
        if (fromId == null || toId == null) { throw new IllegalArgumentException("Os ids não podem ser null"); }
        Integer fromIndex = IndexById.get(fromId);
        Integer toIndex = IndexById.get(toId);
        if (fromIndex == null || toIndex == null) { throw new IllegalArgumentException("Um dos ids não existe no grafo"); }
        long seq = nextSequence;
        LabyrinthEdge edge = new LabyrinthEdge(fromIndex, toIndex, relation, timestamp, seq);
        nextSequence++;
        edges.add(edge);
        return edges.size() - 1;
    }
}