package edu.ufp.inf.graph;

import edu.ufp.inf.labirinto.Date;
import edu.ufp.inf.labirinto.*;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.DirectedEdge;



public class TestGraph {
    /** Testa a criação de arestas de mapa e de evento (R7). */
    public static void testEdges() {
        try {
            new LabyrinthEdge(0, 1, RelationType.COLLECTS, 1, 1, 1, 1);   // evento com o construtor do mapa
            System.out.println("ERRO: devia ter falhado");
        } catch (IllegalArgumentException e) {
            System.out.println("OK, rejeitada: " + e.getMessage());
        }
        // 1. CORRIDOR (mapa) com o construtor do evento: deve ser rejeitada
        try {
            new LabyrinthEdge(0, 1, RelationType.CORRIDOR, new Date(), 1);
            System.out.println("ERRO: devia ter falhado");
        } catch (IllegalArgumentException e) {
            System.out.println("OK, rejeitada: " + e.getMessage());
        }

        // 2. COLLECTS (evento) com o construtor do evento: deve passar
        LabyrinthEdge ev = new LabyrinthEdge(2, 3, RelationType.COLLECTS, new Date(), 1);
        System.out.println("OK, criada: " + ev);

        // 3. toString do evento: tem de mostrar timestamp e sequência, e não os pesos
        System.out.println(ev.getTimestamp() + " / seq=" + ev.getSequence());
        LabyrinthEdge e = new LabyrinthEdge(0, 1, RelationType.CORRIDOR, 10, 4, 2, 6);
        System.out.println(e);
        System.out.println(e.getWeight(WeightType.ENERGY));   // esperado: 4.0
    }

    public static void testVertices(){
        LabyrinthGraph g = new LabyrinthGraph();
        Robot r = new ExplorerRobot("R1", "Scout", 80, RobotStatus.ACTIVE, new Date(), 10.0);
        Room s = new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5);
        System.out.println(g.addVertex(r));   // esperado: 0
        System.out.println(g.addVertex(s));   // esperado: 1
// adicionar o mesmo robot outra vez: esperado exceção (se escolheres lançar)
    }

    public static void testEdgesInGraph(){
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addVertex(new ExplorerRobot("R1", "Scout", 80, RobotStatus.ACTIVE, new Date(), 10.0));
        g.addVertex(new TechRelic("A1", 5.0, 50.0, 1, "Relíquia"));
        // devem passar
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);
        g.addEventEdge("R1", "A1", RelationType.COLLECTS, new Date());
        // devem falhar (cada um dentro de um try/catch)
        g.addEventEdge("S1", "S2", RelationType.COLLECTS, new Date());   // sala para sala
        g.addMapEdge("S1", "X9", RelationType.CORRIDOR, 1, 1, 1, 1);     // id que não existe
    }

    public static void testDijkstra() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addVertex(new Room("S3", ZoneType.SAFE, "S-03", 1, new Date(), 0.5));
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);
        g.addMapEdge("S2", "S3", RelationType.CORRIDOR, 5, 2, 1, 3);


        System.out.println(g.vertexCount() + " vértices, " + g.edgeCount() + " arestas");
        System.out.println("Saem de S1: " + g.edgesFrom("S1").size());
        System.out.println("Entidade S2: " + g.getEntity("S2"));

        for (WeightType type : new WeightType[]{WeightType.DISTANCE, WeightType.ENERGY}) {
            EdgeWeightedDigraph dg = g.buildDigraph(type, true);
            DijkstraSP sp = new DijkstraSP(dg, g.getIndexById("S1"));
            int destino = g.getIndexById("S3");
            System.out.println("Custo (" + type + ") de S1 para S3: " + sp.distTo(destino));
            if (sp.hasPathTo(destino)) {
                for (DirectedEdge e : sp.pathTo(destino)) {
                    System.out.println("   " + e.from() + " -> " + e.to());
                }
            }
        }
    }

    public static void testShortestPath() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addVertex(new Room("S3", ZoneType.SAFE, "S-03", 1, new Date(), 0.5));
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);
        g.addMapEdge("S2", "S3", RelationType.CORRIDOR, 5, 2, 1, 3);
        g.addMapEdge("S1", "S3", RelationType.CORRIDOR, 8, 8, 4, 12);

        // por distância e por energia: o caminho muda
        System.out.println("DISTANCE: " + g.shortestPath("S1", "S3", WeightType.DISTANCE));
        System.out.println("ENERGY:   " + g.shortestPath("S1", "S3", WeightType.ENERGY));

        // sem caminho (os corredores são dirigidos): deve dar null
        System.out.println("S3 -> S1: " + g.shortestPath("S3", "S1", WeightType.DISTANCE));

        // id que não existe: deve ser rejeitado
        try {
            g.shortestPath("S1", "X9", WeightType.DISTANCE);
            System.out.println("ERRO: devia ter falhado");
        } catch (IllegalArgumentException e) {
            System.out.println("OK, rejeitada: " + e.getMessage());
        }
    }

    public static void testConnectivity() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addVertex(new Room("S3", ZoneType.SAFE, "S-03", 1, new Date(), 0.5));
        g.addVertex(new ExplorerRobot("R1", "Scout", 80, RobotStatus.ACTIVE, new Date(), 10.0));
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);
        g.addMapEdge("S2", "S3", RelationType.CORRIDOR, 5, 2, 1, 3);
        g.addMapEdge("S1", "S3", RelationType.CORRIDOR, 8, 8, 4, 12);

        System.out.println("Fraca (esperado true):   " + g.isConnected(false));
        System.out.println("Forte (esperado false):  " + g.isConnected(true));

        g.addMapEdge("S3", "S1", RelationType.CORRIDOR, 8, 8, 4, 12);
        System.out.println("Forte com S3->S1 (esperado true): " + g.isConnected(true));

        g.addVertex(new Room("S4", ZoneType.SAFE, "S-04", 1, new Date(), 0.5));
        System.out.println("Com S4 isolada, fraca (esperado false): " + g.isConnected(false));
        System.out.println("Com S4 isolada, forte (esperado false): " + g.isConnected(true));
    }


    public static void main(String[] args) {
        //testEdges();
        //testVertices();
        //testEdgesInGraph();
        //testDijkstra();
        //testShortestPath();
        testConnectivity();
    }
}