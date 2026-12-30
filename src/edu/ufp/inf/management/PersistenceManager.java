package edu.ufp.inf.management;

import edu.ufp.inf.graph.LabyrinthEdge;
import edu.ufp.inf.graph.LabyrinthGraph;
import edu.ufp.inf.graph.RelationType;
import edu.ufp.inf.labirinto.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;


public class PersistenceManager {

    private static final String SEP = ";";
    private void ensureParentDir (File file){
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()){ parent.mkdirs(); }
    }

    private String formatEdgeLine(LabyrinthEdge edge, String fromId, String toId) {
        if (edge.getRelation().isMap()) {
            return "MAP_EDGE" + SEP + fromId + SEP + toId + SEP + edge.getRelation()
                    + SEP + edge.getDistance() + SEP + edge.getEnergy()
                    + SEP + edge.getRadiation() + SEP + edge.getTime();
        }
        Date ts = edge.getTimestamp();
        return "EVENT_EDGE" + SEP + fromId + SEP + toId + SEP + edge.getRelation()
                + SEP + ts.getDay() + SEP + ts.getMonth() + SEP + ts.getYear()
                + SEP + edge.getSequence();
    }

    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        return text.replace(SEP, " ").replace("\r", " ").replace("\n", " ");
    }

    public void exportSearchReportToTxt(File file, String title, List<?> results) throws IOException {
        if (file == null || results == null) {
            throw new IllegalArgumentException("Ficheiro e lista de resultados nao podem ser null.");
        }
        ensureParentDir(file);

        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(file));
            pw.println("=== " + (title != null ? title : "Pesquisa") + " ===");
            pw.println("Total: " + results.size());
            for (int i = 0; i < results.size(); i++) {
                pw.println((i + 1) + ". " + results.get(i));
            }
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    private String formatEntityLine(Entity e) {
        if (e instanceof Room) {
            Room r = (Room) e;
            Date d = r.getDetectionDate();
            return "ROOM" + SEP + r.getId() + SEP + r.getZone() + SEP + r.getCode()
                    + SEP + r.getSecurityLevel() + SEP + d.getDay() + SEP + d.getMonth()
                    + SEP + d.getYear() + SEP + r.getHazardIndex();
        }
        if (e instanceof MaintenanceStation) {
            MaintenanceStation s = (MaintenanceStation) e;
            return "STATION" + SEP + s.getId() + SEP + s.getCapacity() + SEP + s.getAvailableBays();
        }
        if (e instanceof ExplorerRobot) {
            ExplorerRobot r = (ExplorerRobot) e;
            Date d = r.getDataVersaoSistema();
            return "ROBOT_EXPLORER" + SEP + r.getId() + SEP + sanitize(r.getNome())
                    + SEP + r.getBateria() + SEP + r.getEstado()
                    + SEP + d.getDay() + SEP + d.getMonth() + SEP + d.getYear()
                    + SEP + r.getSensorRange();
        }
        if (e instanceof CargoRobot) {
            CargoRobot r = (CargoRobot) e;
            Date d = r.getDataVersaoSistema();
            return "ROBOT_CARGO" + SEP + r.getId() + SEP + sanitize(r.getNome())
                    + SEP + r.getBateria() + SEP + r.getEstado()
                    + SEP + d.getDay() + SEP + d.getMonth() + SEP + d.getYear()
                    + SEP + r.getCapacidadeMaxima();
        }
        if (e instanceof Artefact) {
            Artefact a = (Artefact) e;
            String kind = "ARTEFACT_RELIC";
            if (a instanceof EnergyCrystal) {
                kind = "ARTEFACT_CRYSTAL";
            } else if (a instanceof HazardousMaterial) {
                kind = "ARTEFACT_HAZARD";
            } else if (!(a instanceof TechRelic)) {
                kind = "ARTEFACT_OTHER";
            }
            return kind + SEP + a.getId() + SEP + a.getWeight() + SEP + a.getScientificValue()
                    + SEP + a.getDangerLevel() + SEP + sanitize(a.getDescription());
        }
        throw new IllegalArgumentException("Tipo de entidade nao suportado para exportacao: " + e.getClass().getName());
    }

    public void exportGraphToTxt(File file, LabyrinthGraph graph) throws IOException {
        if (file == null || graph == null) {
            throw new IllegalArgumentException("Ficheiro ou Grafo n podem ser Null.");
        }
        ensureParentDir(file);
        PrintWriter pw = null;
        try {
            pw = new PrintWriter(new FileWriter(file));
            pw.println("# RoboLabyrinth state v1");
            int n = graph.vertexCount();
            for (int i = 0; i < n; i++) {
                Entity e = graph.getEntityAt(i);
                pw.println(formatEntityLine(e));
            }
            List<LabyrinthEdge> edges = graph.getEdges();
            for (int i = 0; i < edges.size(); i++) {
                LabyrinthEdge edge = edges.get(i);
                String fromId = graph.getEntityAt(edge.from()).getId();
                String toId = graph.getEntityAt(edge.to()).getId();
                pw.println(formatEdgeLine(edge, fromId, toId));
            }
        } finally {
            if (pw != null) {
                pw.close();
            }
        }
    }

    public void importGraphFromTxt(File file, LabyrinthGraph graph) throws IOException {
        if (file == null || graph == null) {
            throw new IllegalArgumentException("Ficheiro ou grafo n podem ser null.");
        }
        if (!file.exists()) {
            throw new IOException("Ficheiro n encontrado: " + file.getPath());
        }

        List<String> edgeLines = new java.util.ArrayList<String>();
        java.io.BufferedReader br = null;
        try {
            br = new java.io.BufferedReader(new java.io.FileReader(file));
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                if (trimmed.startsWith("MAP_EDGE" + SEP) || trimmed.startsWith("EVENT_EDGE" + SEP)) {
                    edgeLines.add(trimmed);
                } else {
                    importEntityLine(trimmed, graph, lineNumber);
                }
            }
            for (int i = 0; i < edgeLines.size(); i++) {
                importEdgeLine(edgeLines.get(i), graph);
            }
        } finally {
            if (br != null) {
                br.close();
            }
        }
    }

    private void importEdgeLine(String line, LabyrinthGraph graph) {
        String[] parts = line.split(SEP, -1);
        String kind = parts[0];

        if ("MAP_EDGE".equals(kind)) {
            if (parts.length < 8) {
                throw new IllegalArgumentException("Linha MAP_EDGE invalida: " + line);
            }
            String fromId = parts[1];
            String toId = parts[2];
            edu.ufp.inf.graph.RelationType rel = edu.ufp.inf.graph.RelationType.valueOf(parts[3]);
            double distance = Double.parseDouble(parts[4]);
            double energy = Double.parseDouble(parts[5]);
            double radiation = Double.parseDouble(parts[6]);
            double time = Double.parseDouble(parts[7]);
            graph.addMapEdge(fromId, toId, rel, distance, energy, radiation, time);
            return;
        }

        if ("EVENT_EDGE".equals(kind)) {
            if (parts.length < 8) {
                throw new IllegalArgumentException("Linha EVENT_EDGE invalida: " + line);
            }
            String fromId = parts[1];
            String toId = parts[2];
            edu.ufp.inf.graph.RelationType rel = edu.ufp.inf.graph.RelationType.valueOf(parts[3]);
            Date ts = new Date((short) Integer.parseInt(parts[4]), (short) Integer.parseInt(parts[5]), Integer.parseInt(parts[6]));
            int seq = Integer.parseInt(parts[7]);
            graph.addEventEdge(fromId, toId, rel, ts);
            return;
        }

        throw new IllegalArgumentException("Tipo de aresta desconhecido: " + kind);
    }

    private void importEntityLine(String line, LabyrinthGraph graph, int lineNumber) {
        String[] parts = line.split(SEP, -1);
        String kind = parts[0];

        if ("ROOM".equals(kind)) {
            if (parts.length < 9) {
                throw new IllegalArgumentException("Linha ROOM invalida na linha " + lineNumber);
            }
            String id = parts[1];
            edu.ufp.inf.labirinto.ZoneType zone = edu.ufp.inf.labirinto.ZoneType.valueOf(parts[2]);
            String code = parts[3];
            int securityLevel = Integer.parseInt(parts[4]);
            Date date = new Date((short) Integer.parseInt(parts[5]),
                    (short) Integer.parseInt(parts[6]),
                    Integer.parseInt(parts[7]));
            double hazardIndex = Double.parseDouble(parts[8]);
            graph.addVertex(new Room(id, zone, code, securityLevel, date, hazardIndex));
            return;
        }

        if ("STATION".equals(kind)) {
            if (parts.length < 4) {
                throw new IllegalArgumentException("Linha STATION invalida na linha " + lineNumber);
            }
            String id = parts[1];
            int capacity = Integer.parseInt(parts[2]);
            int availableBays = Integer.parseInt(parts[3]);
            graph.addVertex(new MaintenanceStation(id, capacity, availableBays));
            return;
        }

        if ("ROBOT_EXPLORER".equals(kind)) {
            if (parts.length < 9) {
                throw new IllegalArgumentException("Linha ROBOT_EXPLORER invalida na linha " + lineNumber);
            }
            String id = parts[1];
            String nome = parts[2];
            double bateria = Double.parseDouble(parts[3]);
            edu.ufp.inf.labirinto.RobotStatus estado = edu.ufp.inf.labirinto.RobotStatus.valueOf(parts[4]);
            Date dataVersao = new Date((short) Integer.parseInt(parts[5]),
                    (short) Integer.parseInt(parts[6]),
                    Integer.parseInt(parts[7]));
            double sensorRange = Double.parseDouble(parts[8]);
            graph.addVertex(new ExplorerRobot(id, nome, (int)bateria, estado, dataVersao, sensorRange));
            return;
        }

        if ("ROBOT_CARGO".equals(kind)) {
            if (parts.length < 9) {
                throw new IllegalArgumentException("Linha ROBOT_CARGO invalida na linha " + lineNumber);
            }
            String id = parts[1];
            String nome = parts[2];
            double bateria = Double.parseDouble(parts[3]);
            edu.ufp.inf.labirinto.RobotStatus estado = edu.ufp.inf.labirinto.RobotStatus.valueOf(parts[4]);
            Date dataVersao = new Date((short) Integer.parseInt(parts[5]),
                    (short) Integer.parseInt(parts[6]),
                    Integer.parseInt(parts[7]));
            double capacidadeMaxima = Double.parseDouble(parts[8]);
            graph.addVertex(new CargoRobot(id, nome, (int)bateria, estado, dataVersao, capacidadeMaxima));
            return;
        }

        if ("ARTEFACT_RELIC".equals(kind) || "ARTEFACT_CRYSTAL".equals(kind)
                || "ARTEFACT_HAZARD".equals(kind) || "ARTEFACT_OTHER".equals(kind)) {
            if (parts.length < 6) {
                throw new IllegalArgumentException("Linha ARTEFACT invalida na linha " + lineNumber);
            }
            String id = parts[1];
            double weight = Double.parseDouble(parts[2]);
            double scientificValue = Double.parseDouble(parts[3]);
            int dangerLevel = Integer.parseInt(parts[4]);
            String description = parts[5];

            Artefact artefact;
            if ("ARTEFACT_CRYSTAL".equals(kind)) {
                artefact = new EnergyCrystal(id, weight, scientificValue, dangerLevel, description);
            } else if ("ARTEFACT_HAZARD".equals(kind)) {
                artefact = new HazardousMaterial(id, weight, scientificValue, dangerLevel, description);
            } else {
                artefact = new TechRelic(id, weight, scientificValue, dangerLevel, description);
            }
            graph.addVertex(artefact);
            return;
        }

        throw new IllegalArgumentException("Tipo de entidade desconhecido na linha " + lineNumber + ": " + kind);
    }

    public List<String> runBatchMission(File scriptFile, LabyrinthGraph graph) throws IOException {
        if (scriptFile == null || graph == null) {
            throw new IllegalArgumentException("Ficheiro de script e grafo nao podem ser null.");
        }
        if (!scriptFile.exists()) {
            throw new IOException("Script de missao nao encontrado: " + scriptFile.getPath());
        }

        List<String> log = new java.util.ArrayList<String>();
        java.io.BufferedReader br = null;
        try {
            br = new java.io.BufferedReader(new java.io.FileReader(scriptFile));
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String result = executeMissionCommand(trimmed, graph, lineNumber);
                log.add(result);
            }
        } finally {
            if (br != null) {
                br.close();
            }
        }
        return log;
    }

    private String findCurrentRoomId(String robotId, LabyrinthGraph graph) {
        String roomId = null;   // null = robot ainda sem posição
        List<LabyrinthEdge> edges = graph.edgesFrom(robotId);
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() == RelationType.TRAVERSES) {
                String toId = graph.getEntityAt(edge.to()).getId();
                roomId = toId;
            }
        }
        return roomId;
    }

    private LabyrinthEdge findCorridor(String fromId, String toId, LabyrinthGraph graph) {
        List<LabyrinthEdge> edges = graph.edgesFrom(fromId);
        for (int i = 0; i < edges.size(); i++) {
            LabyrinthEdge edge = edges.get(i);
            if (edge.getRelation() == RelationType.CORRIDOR && graph.getEntityAt(edge.to()).getId().equals(toId)) {
                return edge;
            }
        }
        return null;
    }

    private String executeMissionCommand(String line, LabyrinthGraph graph, int lineNumber) {
        String[] parts = line.split(SEP, -1);
        String cmd = parts[0];

        if ("MOVE".equals(cmd)) {
            if (parts.length < 6) {
                throw new IllegalArgumentException("Comando MOVE invalido na linha " + lineNumber);
            }
            String robotId = parts[1];
            String targetId = parts[2];
            Date ts = new Date((short) Integer.parseInt(parts[3]),
                    (short) Integer.parseInt(parts[4]),
                    Integer.parseInt(parts[5]));

            Entity entity = graph.getEntity(robotId);
            if (!(entity instanceof edu.ufp.inf.labirinto.Robot)) {
                throw new IllegalArgumentException("Entidade não é um Robot: " + robotId);
            }
            edu.ufp.inf.labirinto.Robot robot = (edu.ufp.inf.labirinto.Robot) entity;

            if (robot.getEstado() == RobotStatus.OFFLINE) {
                throw new IllegalArgumentException("Robot Offline " + lineNumber);
            }
            String currentRoomId = findCurrentRoomId(robotId, graph);
            if (currentRoomId == null) {
                throw new IllegalArgumentException("Room não encontrado " + lineNumber);
            }
            LabyrinthEdge corridor = findCorridor(currentRoomId, targetId, graph);
            if (corridor == null) {
                throw new IllegalArgumentException("Corridor não encontrado " + lineNumber);
            }
            int cost = (int) Math.ceil(corridor.getEnergy());
            if ((robot.getBateria() - cost) < 0) {
                throw new IllegalArgumentException("Bateria insuficiente no Robot " + lineNumber);
            }

            graph.addEventEdge(robotId, targetId, RelationType.TRAVERSES, ts);

            int bateria = (robot.getBateria()-cost);
            robot.setBateria(bateria);
            if (robot.getBateria() == 0) {
                robot.setEstado(RobotStatus.OFFLINE);
            } else {robot.setEstado(RobotStatus.ACTIVE);}

            return "MOVE " + robotId + " -> " + targetId + " (bateria=" + bateria + ")";
        }

        if ("COLLECT".equals(cmd)) {
            if (parts.length < 6) {
                throw new IllegalArgumentException("Comando COLLECT invalido na linha " + lineNumber);
            }
            String robotId = parts[1];
            String artefactId = parts[2];
            Date ts = new Date((short) Integer.parseInt(parts[3]),
                    (short) Integer.parseInt(parts[4]),
                    Integer.parseInt(parts[5]));

            Entity entity = graph.getEntity(robotId);
            if (!(entity instanceof edu.ufp.inf.labirinto.Robot)) {
                throw new IllegalArgumentException("Entidade nao e um Robot: " + robotId);
            }
            graph.addEventEdge(robotId, artefactId, edu.ufp.inf.graph.RelationType.COLLECTS, ts);
            return "COLLECT " + robotId + " -> " + artefactId;
        }

        throw new IllegalArgumentException("Comando de missao desconhecido na linha " + lineNumber + ": " + cmd);
    }

//  -- Para testes apagar depois --
    public static void main(String[] args) throws IOException {
        PersistenceManager pm = new PersistenceManager();
        LabyrinthGraph graph = new LabyrinthGraph();

        pm.importGraphFromTxt(new File("data/test_r10_state.txt"), graph);
        List<String> log = pm.runBatchMission(new File("data/test_r10_mission.txt"), graph);

        System.out.println(log);
    }

}