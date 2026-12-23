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
        if (e == null) {
            throw new IllegalArgumentException("A entidade não pode ser null");
        }
        if (IndexById.contains(e.getId())) {
            throw new IllegalArgumentException("A entidade com id " + e.getId() + " já existe no grafo");
        }
        int index = entities.size();
        entities.add(e);
        IndexById.put(e.getId(), index);
        return index;
    }

    public int addMapEdge(String fromId, String toId, RelationType relation,
                          double distance, double energy, double radiation, double time) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Os ids não podem ser null");
        }
        Integer fromIndex = IndexById.get(fromId);
        Integer toIndex = IndexById.get(toId);
        if (fromIndex == null || toIndex == null) {
            throw new IllegalArgumentException("Um dos ids não existe no grafo");
        }
        checkEndpoints(relation, entities.get(fromIndex), entities.get(toIndex));
        LabyrinthEdge edge = new LabyrinthEdge(fromIndex, toIndex, relation, distance, energy, radiation, time);
        edges.add(edge);
        return edges.size() - 1;
    }

    public int addEventEdge(String fromId, String toId, RelationType relation, Date timestamp) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Os ids não podem ser null");
        }
        Integer fromIndex = IndexById.get(fromId);
        Integer toIndex = IndexById.get(toId);
        if (fromIndex == null || toIndex == null) {
            throw new IllegalArgumentException("Um dos ids não existe no grafo");
        }
        long seq = nextSequence;
        LabyrinthEdge edge = new LabyrinthEdge(fromIndex, toIndex, relation, timestamp, seq);
        nextSequence++;
        edges.add(edge);
        return edges.size() - 1;
    }

    private void checkEndpoints(RelationType relation, Entity from, Entity to) {
        if (relation == null) {
            throw new IllegalArgumentException("A relação não pode ser null");
        }
        switch (relation) {
            case CORRIDOR:
                if (!(from instanceof Room) || !(to instanceof Room)) {
                    throw new IllegalArgumentException("A relação CORRIDOR só pode ligar salas");
                }
                break;
            case LOCATED_IN:
                if (!(from instanceof Artefact) || !(to instanceof Room)) {
                    throw new IllegalArgumentException("A relação LOCATED_IN só pode ligar artefactos a salas");
                }
                break;
            case TRAVERSES:
                if (!(from instanceof Robot) || !(to instanceof Room)) {
                    throw new IllegalArgumentException("A relação TRAVERSES só pode ligar robots a salas");
                }
                break;
            case COLLECTS:
                if (!(from instanceof Robot) || !(to instanceof Artefact)) {
                    throw new IllegalArgumentException("A relação COLLECTS só pode ligar robots a artefactos");
                }
                break;
            case USES_STATION:
                if (!(from instanceof Robot) || !(to instanceof MaintenanceStation)) {
                    throw new IllegalArgumentException("A relação USES_STATION só pode ligar robots a estações");
                }
                break;
            case COMMUNICATES_WITH:
                if (!(from instanceof Robot) || !(to instanceof Robot)) {
                    throw new IllegalArgumentException("A relação COMMUNICATES_WITH só pode ligar robots a robots");
                }
                break;

        }
    }

}