package edu.ufp.inf.gui;

import edu.ufp.inf.graph.LabyrinthEdge;
import edu.ufp.inf.graph.LabyrinthGraph;
import edu.ufp.inf.graph.PathResult;
import edu.ufp.inf.graph.RelationType;
import edu.ufp.inf.graph.WeightType;
import edu.ufp.inf.labirinto.Artefact;
import edu.ufp.inf.labirinto.Entity;
import edu.ufp.inf.labirinto.MaintenanceStation;
import edu.ufp.inf.labirinto.Robot;
import edu.ufp.inf.labirinto.Room;

import javax.swing.*;
import java.awt.*;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GraphPanel extends JPanel {

    private LabyrinthGraph graph;
    private PathResult activePath;
    private WeightType activeWeight = WeightType.DISTANCE;
    private String selectedEntityId;

    public GraphPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(700, 500));
    }

    public void setGraph(LabyrinthGraph graph) {
        this.graph = graph;
        repaint();
    }

    public void setActivePath(PathResult activePath) {
        this.activePath = activePath;
        repaint();
    }

    public void setActiveWeight(WeightType activeWeight) {
        this.activeWeight = (activeWeight != null) ? activeWeight : WeightType.DISTANCE;
        repaint();
    }

    public void setSelectedEntityId(String selectedEntityId) {
        this.selectedEntityId = selectedEntityId;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (graph == null || graph.vertexCount() == 0) {
            g2.drawString("Sem grafo carregado", 20, 30);
            g2.dispose();
            return;
        }

        int n = graph.vertexCount();
        Point[] pos = computeCirclePositions(n);
        Set<Integer> pathIndices = extractPathIndices();

        drawEdges(g2, pos, pathIndices);
        drawVertices(g2, pos, pathIndices);

        g2.dispose();
    }

    private Point[] computeCirclePositions(int n) {
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int radius = Math.max(70, Math.min(getWidth(), getHeight()) / 2 - 90);
        Point[] pos = new Point[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n - Math.PI / 2;
            pos[i] = new Point(
                    cx + (int) (radius * Math.cos(angle)),
                    cy + (int) (radius * Math.sin(angle))
            );
        }
        return pos;
    }

    private Set<Integer> extractPathIndices() {
        Set<Integer> indices = new HashSet<>();
        if (activePath == null || activePath.getPath() == null || graph == null) {
            return indices;
        }
        for (Entity e : activePath.getPath()) {
            try {
                indices.add(graph.getIndexById(e.getId()));
            } catch (IllegalArgumentException ignored) {
            }
        }
        return indices;
    }

    private void drawEdges(Graphics2D g2, Point[] pos, Set<Integer> pathIndices) {
        List<LabyrinthEdge> edges = graph.getEdges();
        for (LabyrinthEdge e : edges) {
            Point p1 = pos[e.from()];
            Point p2 = pos[e.to()];

            boolean onPath = pathIndices.contains(e.from()) && pathIndices.contains(e.to());
            boolean isMap = e.getRelation().isMap();

            g2.setColor(onPath ? new Color(210, 55, 55) : (isMap ? Color.GRAY : new Color(160, 160, 220)));
            g2.setStroke(new BasicStroke(onPath ? 3.0f : 1.2f));
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);

            if (isMap && activeWeight != null) {
                String label = e.getRelation().name() + " (" + e.getWeight(activeWeight) + ")";
                int mx = (p1.x + p2.x) / 2;
                int my = (p1.y + p2.y) / 2;
                g2.setFont(g2.getFont().deriveFont(10f));
                g2.setColor(Color.DARK_GRAY);
                g2.drawString(label, mx + 4, my - 4);
            } else if (e.getRelation() == RelationType.LOCATED_IN
                    || e.getRelation() == RelationType.TRAVERSES
                    || e.getRelation() == RelationType.COLLECTS) {
                int mx = (p1.x + p2.x) / 2;
                int my = (p1.y + p2.y) / 2;
                g2.setFont(g2.getFont().deriveFont(10f));
                g2.setColor(new Color(90, 90, 170));
                g2.drawString(e.getRelation().name(), mx + 4, my - 4);
            }
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private void drawVertices(Graphics2D g2, Point[] pos, Set<Integer> pathIndices) {
        int r = 24;
        for (int i = 0; i < graph.vertexCount(); i++) {
            Entity entity = graph.getEntityAt(i);
            Point p = pos[i];

            Color fill = colorForEntity(entity);
            if (pathIndices.contains(i)) {
                fill = new Color(255, 225, 160);
            }

            g2.setColor(fill);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);

            boolean selected = entity.getId().equals(selectedEntityId);
            g2.setColor(selected ? Color.RED : Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(selected ? 3f : 1.5f));
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            String id = entity.getId();
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.BLACK);
            g2.drawString(id, p.x - fm.stringWidth(id) / 2, p.y + fm.getAscent() / 2 - 2);
        }
        g2.setStroke(new BasicStroke(1f));
    }

    private Color colorForEntity(Entity e) {
        if (e instanceof Room) return new Color(210, 232, 255);
        if (e instanceof Robot) return new Color(205, 245, 215);
        if (e instanceof Artefact) return new Color(255, 242, 185);
        if (e instanceof MaintenanceStation) return new Color(235, 215, 255);
        return Color.LIGHT_GRAY;
    }
}
