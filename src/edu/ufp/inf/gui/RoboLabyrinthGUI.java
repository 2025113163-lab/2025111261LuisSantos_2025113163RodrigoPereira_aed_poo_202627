package edu.ufp.inf.gui;

import javax.swing.*;
import java.awt.*;
import edu.ufp.inf.graph.LabyrinthGraph;


public class RoboLabyrinthGUI extends JFrame {

    private final GraphPanel graphPanel = new GraphPanel();
    private LabyrinthGraph graph;

    public RoboLabyrinthGUI() {
        super("RoboLabyrinth");
        this.graph = (graph != null) ? graph : new LabyrinthGraph();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 620);
        setLocationRelativeTo(null);
        setContentPane(buildTabs());
        graphPanel.setGraph(graph);
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        JPanel entitiesTab = new JPanel(new BorderLayout());
        entitiesTab.add(new JLabel("Entidades (ST/BD) e pesquisas", SwingConstants.CENTER), BorderLayout.CENTER);
        JPanel graphTab = new JPanel(new BorderLayout());
        graphTab.add(graphPanel, BorderLayout.CENTER);
        JPanel resultsTab = new JPanel(new BorderLayout());
        resultsTab.add(new JLabel("Resultados e planeamento de caminhos", SwingConstants.CENTER), BorderLayout.CENTER);
        tabs.addTab("Entidades & Pesquisas", entitiesTab);
        tabs.addTab("Grafo & Labirinto", graphTab);
        tabs.addTab("Resultados & Caminhos", resultsTab);
        tabs.setSelectedIndex(1); // abre direto no grafo para testar já
        return tabs;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RoboLabyrinthGUI frame = new RoboLabyrinthGUI();
            frame.setVisible(true);
        });
    }
}