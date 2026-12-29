package edu.ufp.inf.graph;

import edu.ufp.inf.labirinto.Date;
import edu.ufp.inf.labirinto.*;
import edu.princeton.cs.algs4.EdgeWeightedDigraph;
import edu.princeton.cs.algs4.DijkstraSP;
import edu.princeton.cs.algs4.DirectedEdge;
import edu.ufp.inf.management.Database;
import java.io.IOException;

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
        try {             // sala para sala
            g.addEventEdge("S1", "S2", RelationType.COLLECTS, new Date());
            System.out.println("Erro: falhado (COLLECTS S1 -> S2)");
        } catch (IllegalArgumentException e) { System.out.println("Ok, Rejeitada: " + e.getMessage()); }
        try {             // id que não existe
            g.addMapEdge("S1", "X9", RelationType.CORRIDOR, 1, 1, 1, 1);
            System.out.println("Erro: falhado (CORRIDOR S1 -> X9");
        } catch (IllegalArgumentException e) { System.out.println("Ok, Rejeitada: " + e.getMessage()); }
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

    public static void testSerialization() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);

        java.io.FileOutputStream fos = null;
        java.io.ObjectOutputStream oos = null;
        try {
            fos = new java.io.FileOutputStream("data/test_graph.bin");
            oos = new java.io.ObjectOutputStream(fos);
            oos.writeObject(g);
            System.out.println("OK: serializou sem erro");
        } catch (Exception e) {
            System.out.println("FALHOU (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                } else if (fos != null) {
                    fos.close();
                }
            } catch (java.io.IOException ignored) {
            }
        }
    }

    public static void testSerializationRoundTrip() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, new Date(), 0.5));
        g.addVertex(new Room("S2", ZoneType.SAFE, "S-02", 1, new Date(), 0.5));
        g.addVertex(new ExplorerRobot("R1", "Scout", 80, RobotStatus.ACTIVE, new Date(), 10.0));
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 10, 4, 2, 6);
        g.addEventEdge("R1", "S2", RelationType.TRAVERSES, new Date());

        java.io.FileOutputStream fos = null;
        java.io.ObjectOutputStream oos = null;
        try {
            java.io.File dir = new java.io.File("data");
            if (!dir.exists()) {
                dir.mkdirs();
            }
            fos = new java.io.FileOutputStream("data/test_graph.bin");
            oos = new java.io.ObjectOutputStream(fos);
            oos.writeObject(g);
            System.out.println("OK: escreveu data/test_graph.bin");
        } catch (Exception e) {
            System.out.println("FALHOU escrita (" + e.getClass().getSimpleName() + "): " + e.getMessage());
            return;
        } finally {
            try {
                if (oos != null) {
                    oos.close();
                } else if (fos != null) {
                    fos.close();
                }
            } catch (java.io.IOException ignored) {
            }
        }

        java.io.FileInputStream fis = null;
        java.io.ObjectInputStream ois = null;
        try {
            fis = new java.io.FileInputStream("data/test_graph.bin");
            ois = new java.io.ObjectInputStream(fis);
            LabyrinthGraph lido = (LabyrinthGraph) ois.readObject();

            System.out.println("Vertices (esperado 3): " + lido.vertexCount());
            System.out.println("Arestas  (esperado 2): " + lido.edgeCount());
            System.out.println("Indice S2 (esperado 1): " + lido.getIndexById("S2"));
            System.out.println("Caminho S1->S2: " + lido.shortestPath("S1", "S2", WeightType.DISTANCE));
        } catch (Exception e) {
            System.out.println("FALHOU leitura (" + e.getClass().getSimpleName() + "): " + e.getMessage());
        } finally {
            try {
                if (ois != null) {
                    ois.close();
                } else if (fis != null) {
                    fis.close();
                }
            } catch (java.io.IOException ignored) {
            }
        }
    }

    // ---- Colar dentro da classe TestGraph (precisa de: import edu.ufp.inf.labirinto.*;) ----

    /** Auxiliar: cria uma data de 2026 com dia e mês. */
    private static Date d(int dia, int mes) {
        return new Date((short) dia, (short) mes, 2026);
    }

    /** Testa as alíneas R8b, R8d, R8e, R8f e R8g num grafo pequeno. */
    public static void testR8() {
        LabyrinthGraph g = new LabyrinthGraph();
        g.addVertex(new Room("S1", ZoneType.SAFE, "S-01", 1, d(1, 1), 0.5));
        g.addVertex(new Room("S2", ZoneType.HAZARDOUS, "S-02", 1, d(1, 1), 8.0));
        g.addVertex(new Room("S3", ZoneType.HAZARDOUS, "S-03", 1, d(1, 1), 9.0));
        g.addVertex(new ExplorerRobot("R1", "Scout", 80, RobotStatus.ACTIVE, d(1, 1), 5));
        g.addVertex(new ExplorerRobot("R2", "Scout2", 5, RobotStatus.ACTIVE, d(1, 1), 5));
        g.addVertex(new TechRelic("A1", 1, 90, 1, "relíquia"));
        g.addVertex(new EnergyCrystal("A2", 1, 40, 1, "cristal"));

        // mapa: corredores e localização dos artefactos
        g.addMapEdge("S1", "S2", RelationType.CORRIDOR, 5, 4, 1, 2);
        g.addMapEdge("S2", "S3", RelationType.CORRIDOR, 5, 2, 1, 2);
        g.addMapEdge("S1", "S3", RelationType.CORRIDOR, 5, 8, 1, 2);
        g.addMapEdge("A1", "S3", RelationType.LOCATED_IN, 0, 0, 0, 0);
        g.addMapEdge("A2", "S2", RelationType.LOCATED_IN, 0, 0, 0, 0);

        // eventos (março de 2026)
        g.addEventEdge("R1", "S2", RelationType.TRAVERSES, d(10, 3));
        g.addEventEdge("R2", "S2", RelationType.TRAVERSES, d(11, 3));
        g.addEventEdge("R1", "A1", RelationType.COLLECTS, d(12, 3));
        g.addEventEdge("R1", "R2", RelationType.COMMUNICATES_WITH, d(13, 3));

        // R8b: subgrafos
        LabyrinthGraph perigosas = g.extractHazardousRoomSubgraph(7.0);
        System.out.println("R8b salas perigosas: " + perigosas.vertexCount() + " vértices (esperado 2), "
                + perigosas.edgeCount() + " arestas (esperado 1)");
        LabyrinthGraph comunicacao = g.extractRobotCommunicationSubgraph();
        System.out.println("R8b comunicação: " + comunicacao.vertexCount() + " vértices (esperado 2), "
                + comunicacao.edgeCount() + " arestas (esperado 1)");

        // R8d: recomendação (a bateria limita o que o robot alcança)
        System.out.println("R8d R1 (bateria 80): " + g.recommendBestArtefactRoute("R1", "S1", WeightType.ENERGY)
                + "   (esperado: Custo 6.0: S1 -> S2 -> S3)");
        System.out.println("R8d R2 (bateria 5):  " + g.recommendBestArtefactRoute("R2", "S1", WeightType.ENERGY)
                + "   (esperado: Custo 4.0: S1 -> S2)");

        // R8e: recolhas por zona, categoria e intervalo
        System.out.println("R8e TechRelic em HAZARDOUS (março): "
                + g.countArtefactsCollectedInZone(ZoneType.HAZARDOUS, TechRelic.class, d(1, 3), d(31, 3)) + " (esperado 1)");
        System.out.println("R8e EnergyCrystal (março): "
                + g.countArtefactsCollectedInZone(null, EnergyCrystal.class, d(1, 3), d(31, 3)) + " (esperado 0)");

        // R8f: robots em setores perigosos num período
        System.out.println("R8f março: " + g.findRobotsInHazardousSectors(7.0, d(1, 3), d(31, 3)).size() + " (esperado 2)");
        System.out.println("R8f abril: " + g.findRobotsInHazardousSectors(7.0, d(1, 4), d(30, 4)).size() + " (esperado 0)");

        // R8g: robots associados (comunicaram ou passaram na mesma sala)
        System.out.println("R8g: " + g.findAssociatedRobotsInTimeRange(d(1, 3), d(31, 3))
                + "   (esperado: [R1 <-> R2 (comunicacao), R1 & R2 (sala S2)])");
    }
    // ---- Colar dentro da classe TestDatabase (precisa de: import edu.ufp.inf.labirinto.*; e import java.io.IOException;) ----

    /** Auxiliar: cria uma data de 2026 com dia e mês. */
    private static Date dt(int dia, int mes) {
        return new Date((short) dia, (short) mes, 2026);
    }

    /** Testa a serialização binária da Database (R11): grava, lê e compara. */
    public static void testR11() {
        System.out.println("SERIALIZAÇÃO BINÁRIA (R11)");
        Database db = new Database();

        CargoRobot carga = new CargoRobot("R1", "Carga", 60, RobotStatus.IDLE, dt(1, 1), 50.0);
        Robot explorador = new ExplorerRobot("R2", "Scout", 90, RobotStatus.ACTIVE, dt(2, 2), 5.0);
        Artefact reliquia = new TechRelic("A1", 5.0, 80.0, 2, "reliquia");
        db.insertRobot(carga);
        db.insertRobot(explorador);
        db.insertArtefact(reliquia);
        db.insertArtefact(new EnergyCrystal("A2", 2.0, 40.0, 1, "cristal"));
        db.insertRoom(new Room("S1", ZoneType.SAFE, "S-01", 1, dt(1, 1), 0.5));
        db.insertStation(new MaintenanceStation("M1", 3));
        carga.addArtefact(reliquia);                                            // o robot transporta a reliquia
        db.registerMissionLog(new MissionLog(dt(5, 3), "recolha", carga, reliquia));

        db.insertRobot(new ExplorerRobot("R3", "Apagado", 10, RobotStatus.OFFLINE, dt(1, 1), 5.0));
        db.removeRobot("R3");                                                   // fica nas entidades arquivadas

        try {
            db.saveToFile("data/state.bin");
            Database lida = Database.loadFromFile("data/state.bin");

            System.out.println("Robots (bateria 0..100):  " + db.searchRobotsByBatteryAndVersion(null, 0, 100, null, null).size()
                    + " -> " + lida.searchRobotsByBatteryAndVersion(null, 0, 100, null, null).size() + "   (esperado 2 -> 2)");
            System.out.println("Robots (bateria 80..100): " + db.searchRobotsByBatteryAndVersion(null, 80, 100, null, null).size()
                    + " -> " + lida.searchRobotsByBatteryAndVersion(null, 80, 100, null, null).size() + "   (esperado 1 -> 1)");
            System.out.println("Artefactos:               " + db.searchArtefactsByCriteria(null, -1, 0, 100, 0, 100).size()
                    + " -> " + lida.searchArtefactsByCriteria(null, -1, 0, 100, 0, 100).size() + "   (esperado 2 -> 2)");
            System.out.println("Salas (datas):            " + db.searchRoomsByZoneSecurityAndDate(null, -1, dt(1, 1), dt(31, 12)).size()
                    + " -> " + lida.searchRoomsByZoneSecurityAndDate(null, -1, dt(1, 1), dt(31, 12)).size() + "   (esperado 1 -> 1)");
            System.out.println("Logs (datas):             " + db.searchMissionLogsByArtefactAndDate(null, dt(1, 1), dt(31, 12)).size()
                    + " -> " + lida.searchMissionLogsByArtefactAndDate(null, dt(1, 1), dt(31, 12)).size() + "   (esperado 1 -> 1)");
            System.out.println("Arquivadas:               " + db.getArchivedEntities().size()
                    + " -> " + lida.getArchivedEntities().size() + "   (esperado 1 -> 1)");

            // o artefacto transportado tem de ser o mesmo objeto que está na tabela dos artefactos
            CargoRobot cargaLida = (CargoRobot) lida.searchRobotsByNameAndStatus("carga", null, null).get(0);
            Artefact reliquiaLida = lida.searchArtefactsByDescAndValue("reliquia", null, 0).get(0);
            System.out.println("Carga e tabela partilham o mesmo objeto: "
                    + (cargaLida.getArtifacts().get(0) == reliquiaLida) + "   (esperado true)");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("ERRO: " + e);
        }
    }

    public static void main(String[] args) {
        //testEdges();
        //testVertices();
        testEdgesInGraph();
        //testDijkstra();
        //testShortestPath();
        //testConnectivity();
        //testSerialization();
        //testSerializationRoundTrip();
        //testR8();
        //testR11();
    }
}