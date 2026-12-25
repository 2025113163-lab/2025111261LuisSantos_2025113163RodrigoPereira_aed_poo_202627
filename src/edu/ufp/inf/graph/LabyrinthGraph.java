package edu.ufp.inf.graph;

import edu.princeton.cs.algs4.SeparateChainingHashST;
import edu.ufp.inf.labirinto.Entity;
import java.util.ArrayList;
import edu.ufp.inf.labirinto.*;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import edu.princeton.cs.algs4.DirectedEdge;
import java.util.Collections;
import java.util.List;
import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedDFS;
import edu.princeton.cs.algs4.KosarajuSharirSCC;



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

    public int getIndexById(String id) {
        // se id for null, ou a tabela indexById não o contiver -> IllegalArgumentException
        // senão -> devolve o índice guardado na tabela
        if (id == null || !IndexById.contains(id)) {
            throw new IllegalArgumentException ("O id não pode ser null e deve existir no grafo");
        } else {
            return IndexById.get(id);
        }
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
        for (LabyrinthEdge e : edges){
            if (e.from() == fromIndex && e.to() == toIndex && e.getRelation() == relation) {
                throw new IllegalArgumentException("A aresta já existe no grafo");
            }
        }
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
        checkEndpoints(relation, entities.get(fromIndex), entities.get(toIndex));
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

    public int vertexCount() {
        return entities.size();
    }

    public int edgeCount() {
        return edges.size();
    }
    public Entity getEntity(String id) {
        return entities.get(getIndexById(id));
    }

    public List<LabyrinthEdge> getEdges() {
        return Collections.unmodifiableList(edges);
    }

    public List<LabyrinthEdge> edgesFrom(String id) {
        int index = getIndexById(id);
        List<LabyrinthEdge> result = new ArrayList<>();
        for (LabyrinthEdge e : edges) {
            if (e.from() == index) {
                result.add(e);
            }
        }
        return result;
    }

    public PathResult shortestPath(String fromId, String toId, WeightType type) {
        int from = getIndexById(fromId);
        int to = getIndexById(toId);
        EdgeWeightedDigraph dg = buildDigraph(type, true);
        DijkstraSP sp = new DijkstraSP(dg, from);
        if (!sp.hasPathTo(to)) {
            return null;
        }
        List<Entity> path = new ArrayList<>();
        path.add(entities.get(from));
        for (DirectedEdge e : sp.pathTo(to)){
        }
        return new PathResult(sp.distTo(to), path);
    }

    public boolean isConnected(boolean strong) {
        // constrói um Digraph (sem pesos) com entities.size() vértices
        Digraph dg = new Digraph(entities.size());

        // para cada aresta CORRIDOR em edges: addEdge(from, to)
        // se !strong, acrescenta também addEdge(to, from)
        for (LabyrinthEdge e : edges) {
            if (e.getRelation() != RelationType.CORRIDOR) {
                continue;
            }

            dg.addEdge(e.from(), e.to());

            if (!strong) {
                dg.addEdge(e.to(), e.from());
            }
        }

        // recolhe os índices das salas (entities.get(i) instanceof Room)
        List<Integer> rooms = new ArrayList<>();

        for (int i = 0; i < entities.size(); i++) {
            if (entities.get(i) instanceof Room) {
                rooms.add(i);
            }
        }

        // se houver 0 ou 1 salas -> devolve true
        if (rooms.size() <= 1) {
            return true;
        }

        // strong: KosarajuSharirSCC, e todas as salas têm de estar
        // no mesmo componente da primeira (stronglyConnected)
        int first = rooms.get(0);

        if (strong) {
            KosarajuSharirSCC scc = new KosarajuSharirSCC(dg);

            for (int room : rooms) {
                if (!scc.stronglyConnected(first, room)) {
                    return false;
                }
            }
        } else {
            // fraca: DirectedDFS a partir da primeira sala,
            // todas as salas marked
            DirectedDFS dfs = new DirectedDFS(dg, first);

            for (int room : rooms) {
                if (!dfs.marked(room)) {
                    return false;
                }
            }
        }

        return true;
    }

    public EdgeWeightedDigraph buildDigraph(WeightType type, boolean mapOnly) {
        // cria new EdgeWeightedDigraph(entities.size())
        // para cada aresta e da lista edges:
        //      se mapOnly for true e a aresta não for de mapa -> salta (continue)
        //      adiciona ao grafo: new DirectedEdge(e.from(), e.to(), e.getWeight(type))
        // devolve o grafo
        EdgeWeightedDigraph digraph = new EdgeWeightedDigraph(entities.size());
        for (LabyrinthEdge e : edges) {
            if (mapOnly && !e.getRelation().isMap()) {
                continue;
            }
            digraph.addEdge(new DirectedEdge(e.from(), e.to(), e.getWeight(type)));
        }
        return digraph;
    }

}

