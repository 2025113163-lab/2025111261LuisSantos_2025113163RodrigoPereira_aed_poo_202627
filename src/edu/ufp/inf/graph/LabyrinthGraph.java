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
import java.io.Serializable;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;


public class LabyrinthGraph implements Serializable {
    private transient SeparateChainingHashST<String, Integer> indexById;
    private final ArrayList<Entity> entities;
    private transient ArrayList<LabyrinthEdge> edges;
    private long nextSequence;
    private static final long serialVersionUID = 1L;


    public LabyrinthGraph() {
        this.indexById = new SeparateChainingHashST<>();
        this.entities = new ArrayList<>();
        this.edges = new ArrayList<>();
        this.nextSequence = 0;
    }

    public int addVertex(Entity e) {
        if (e == null) {
            throw new IllegalArgumentException("A entidade não pode ser null");
        }
        if (indexById.contains(e.getId())) {
            throw new IllegalArgumentException("A entidade com id " + e.getId() + " já existe no grafo");
        }
        int index = entities.size();
        entities.add(e);
        indexById.put(e.getId(), index);
        return index;
    }

    public int getIndexById(String id) {
        // se id for null, ou a tabela indexById não o contiver -> IllegalArgumentException
        // senão -> devolve o índice guardado na tabela
        if (id == null || !indexById.contains(id)) {
            throw new IllegalArgumentException("O id não pode ser null e deve existir no grafo");
        } else {
            return indexById.get(id);
        }
    }

    public Entity getEntityAt(int index) {
        if (index < 0 || index >= entities.size()) { throw new IndexOutOfBoundsException("Indice de vertice inválido: " + index); }
        return entities.get(index);
    }

    public int addMapEdge(String fromId, String toId, RelationType relation,
                          double distance, double energy, double radiation, double time) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Os ids não podem ser null");
        }
        Integer fromIndex = indexById.get(fromId);
        Integer toIndex = indexById.get(toId);
        if (fromIndex == null || toIndex == null) {
            throw new IllegalArgumentException("Um dos ids não existe no grafo");
        }
        checkEndpoints(relation, entities.get(fromIndex), entities.get(toIndex));
        for (LabyrinthEdge e : edges) {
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
        Integer fromIndex = indexById.get(fromId);
        Integer toIndex = indexById.get(toId);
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

    /**
     * Calcula o caminho mais curto entre duas entidades segundo o peso indicado.
     *
     * @param fromId - identificador do vértice de origem
     * @param toId - identificador do vértice de destino
     * @param type - critério de peso (DISTANCE, ENERGY, RADIATION, TIME)
     * @return resultado com custo e lista de entidades, ou {@code null} se não existir caminho
     */
    public PathResult shortestPath(String fromId, String toId, WeightType type) {
        if (type == null) {
            throw new IllegalArgumentException(" O tipo de peso não pode ser null");
        }
        int from = getIndexById(fromId);
        int to = getIndexById(toId);
        EdgeWeightedDigraph dg = buildDigraph(type, true);
        DijkstraSP sp = new DijkstraSP(dg, from);
        if (!sp.hasPathTo(to)) {
            return null;
        }
        List<Entity> path = new ArrayList<>();
        path.add(entities.get(from));
        for (DirectedEdge e : sp.pathTo(to)) {
            path.add(entities.get(e.to()));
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

    /**
     * R8b: Extrai um subgrafo contendo apenas salas com hazardIndex >= minHazard
     * e os corredores (CORRIDOR) que as ligam.
     *
     * @param minHazard - limiar mínimo de perigo ambiental
     * @return subgrafo de salas perigosas
     */
    public LabyrinthGraph extractHazardousRoomSubgraph(double minHazard) {
        LabyrinthGraph sub = new LabyrinthGraph();
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            if (e instanceof Room) {
                Room r = (Room) e;
                if (r.getHazardIndex() >= minHazard) {
                    sub.addVertex(r);
                }
            }
        }
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() != RelationType.CORRIDOR) { continue; }
            Entity from = entities.get(edge.from());
            Entity to = entities.get(edge.to());
            if (from instanceof Room && to instanceof Room) {
                Room rf = (Room) from;
                Room rt = (Room) to;
                if (rf.getHazardIndex() >= minHazard && rt.getHazardIndex() >= minHazard) {
                    sub.addMapEdge(rf.getId(), rt.getId(), RelationType.CORRIDOR,
                            edge.getDistance(), edge.getEnergy(), edge.getRadiation(), edge.getTime());
                }
            }
        }
        return sub;
    }

    /**
     * R8b: Extrai um subgrafo com robôs e respetivas ligações COMMUNICATES_WITH.
     *
     * @return subgrafo de comunicação entre robôs
     */
    public LabyrinthGraph extractRobotCommunicationSubgraph() {
        LabyrinthGraph sub = new LabyrinthGraph();
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            if (e instanceof Robot) { sub.addVertex(e); }
        }
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() == RelationType.COMMUNICATES_WITH) {
                Entity from = entities.get(edge.from());
                Entity to = entities.get(edge.to());
                sub.addEventEdge(from.getId(), to.getId(), RelationType.COMMUNICATES_WITH, edge.getTimestamp());
            }
        }
        return sub;
    }

    /**
     * R8d: Recomenda o melhor artefacto acessível a partir de startRoomId para um robô,
     * respeitando a bateria disponível (custo ENERGY <= bateria).
     *
     * @param robotId - ID do robô
     * @param startRoomId - ID da sala inicial
     * @param priorityWeight - peso usado para devolver o caminho escolhido
     * @return melhor rota encontrada ou {@code null}
     */
    public PathResult recommendBestArtefactRoute(String robotId, String startRoomId, WeightType priorityWeight) {
        Entity robotEntity = getEntity(robotId);
        if (!(robotEntity instanceof Robot)) { throw new IllegalArgumentException("O id nao pertence a um Robot: " + robotId); }
        Robot robot = (Robot) robotEntity;
        PathResult bestRoute = null;
        double bestScore = -1.0;
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge loc = edges.get(i);
            if (loc.getRelation() != RelationType.LOCATED_IN) { continue; }

            Entity artEntity = entities.get(loc.from());
            Entity roomEntity = entities.get(loc.to());
            if (!(artEntity instanceof Artefact) || !(roomEntity instanceof Room)) { continue; }

            Artefact art = (Artefact) artEntity;
            Room room = (Room) roomEntity;
            PathResult energyPath = shortestPath(startRoomId, room.getId(), WeightType.ENERGY);
            if (energyPath == null || energyPath.getCost() > robot.getBateria()) { continue; }

            PathResult chosenPath = (priorityWeight == WeightType.ENERGY)
                    ? energyPath
                    : shortestPath(startRoomId, room.getId(), priorityWeight);
            if (chosenPath == null) { continue; }
            double score = art.getScientificValue() / (energyPath.getCost() + 1.0);
            if (score > bestScore) {
                bestScore = score;
                bestRoute = chosenPath;
            }
        }
        return bestRoute;
    }

    /**
     * R8e: Conta recolhas (COLLECTS) de uma categoria de artefacto numa zona,
     * dentro do intervalo [start, end].
     */
    public int countArtefactsCollectedInZone(ZoneType zone, Class artefactType, Date start, Date end) {
        int count = 0;
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() != RelationType.COLLECTS) { continue; }
            Date ts = edge.getTimestamp();
            if (start != null && ts.beforeDate(start)) { continue; }
            if (end != null && ts.afterDate(end)) { continue; }
            Entity art = entities.get(edge.to());
            if (artefactType != null && !artefactType.isInstance(art)) { continue; }
            if (zone == null) {
                count++;
            } else {
                for (int j = 0; j < edges.size(); j++) {
                    LabyrinthEdge loc = edges.get(j);
                    if (loc.getRelation() == RelationType.LOCATED_IN && loc.from() == edge.to()) {
                        Entity roomEntity = entities.get(loc.to());
                        if (roomEntity instanceof Room) {
                            Room r = (Room) roomEntity;
                            if (r.getZone() == zone) {
                                count++;
                                break;
                            }
                        }
                    }
                }
            }
        }
        return count;
    }

    /**
     * R8f: Devolve os robôs que atravessaram salas com hazardIndex >= minHazard
     * no intervalo [start, end].
     */
    public List<Robot> findRobotsInHazardousSectors(double minHazard, Date start, Date end) {
        List<Robot> result = new ArrayList<>();
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() != RelationType.TRAVERSES) { continue; }
            Date ts = edge.getTimestamp();
            if (start != null && ts.beforeDate(start)) { continue; }
            if (end != null && ts.afterDate(end)) { continue; }
            Entity from = entities.get(edge.from());
            Entity to = entities.get(edge.to());
            if (from instanceof Robot && to instanceof Room) {
                Robot r = (Robot) from;
                Room room = (Room) to;
                if (room.getHazardIndex() >= minHazard && !result.contains(r)) {
                    result.add(r);
                }
            }
        }
        return result;
    }

    /**
     * R8g: Devolve pares de robôs associados por comunicação direta ou por
     * passagem na mesma sala dentro de [start, end].
     */
    public List<String> findAssociatedRobotsInTimeRange(Date start, Date end) {
        List<String> associations = new ArrayList<>();

        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() != RelationType.COMMUNICATES_WITH) { continue; }
            Date ts = edge.getTimestamp();
            if (start != null && ts.beforeDate(start)) { continue; }
            if (end != null && ts.afterDate(end)) { continue; }
            String pair = entities.get(edge.from()).getId() + " <-> " + entities.get(edge.to()).getId()
                    + " (comunicacao)";
            if (!associations.contains(pair)) {
                associations.add(pair);
            }
        }
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge e1 = edges.get(i);
            if (e1.getRelation() != RelationType.TRAVERSES) { continue; }
            Date ts1 = e1.getTimestamp();
            if (start != null && ts1.beforeDate(start)) { continue; }
            if (end != null && ts1.afterDate(end)) { continue; }
            for (int j = i + 1; j < edges.size(); j++) {
                LabyrinthEdge e2 = edges.get(j);
                if (e2.getRelation() != RelationType.TRAVERSES) { continue; }
                Date ts2 = e2.getTimestamp();
                if (start != null && ts2.beforeDate(start)) { continue; }
                if (end != null && ts2.afterDate(end)) { continue; }
                if (e1.to() == e2.to() && e1.from() != e2.from()) {
                    String r1 = entities.get(e1.from()).getId();
                    String r2 = entities.get(e2.from()).getId();
                    String roomId = entities.get(e1.to()).getId();
                    String pair = r1 + " & " + r2 + " (sala " + roomId + ")";
                    if (!associations.contains(pair)) {
                        associations.add(pair);
                    }
                }
            }
        }
        return associations;
    }

    private void writeObject(ObjectOutputStream out) throws IOException {
        out.defaultWriteObject();
        out.writeLong(nextSequence);
        out.writeInt(edges.size());
        for (LabyrinthEdge edge : edges) {
            out.writeObject(edge.getRelation());
            out.writeInt(edge.from());
            out.writeInt(edge.to());
            if (edge.getRelation().isMap()) {
                out.writeDouble(edge.getDistance());
                out.writeDouble(edge.getEnergy());
                out.writeDouble(edge.getRadiation());
                out.writeDouble(edge.getTime());
            } else {
            out.writeObject(edge.getTimestamp());
            out.writeLong(edge.getSequence());
            }
        }
    }

    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        in.defaultReadObject();
        this.nextSequence = in.readLong();
        this.indexById = new SeparateChainingHashST<>();
        this.edges = new ArrayList<>();
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            this.indexById.put(e.getId(), i);
        }
        int edgeCount = in.readInt();
        for (int i = 0; i < edgeCount; i++) {
            RelationType rel = (RelationType) in.readObject();
            int from = in.readInt();
            int to = in.readInt();
            LabyrinthEdge edge;
            if (rel.isMap()) {
                double distance = in.readDouble();
                double energy = in.readDouble();
                double radiation = in.readDouble();
                double time = in.readDouble();
                edge = new LabyrinthEdge(from, to, rel, distance, energy, radiation, time);
            } else {
                Date timestamp = (Date) in.readObject();
                long sequence = in.readLong();
                edge = new LabyrinthEdge(from, to, rel, timestamp, sequence);
            }
            this.edges.add(edge);
        }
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

