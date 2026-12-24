package edu.ufp.inf.graph;

import edu.ufp.inf.labirinto.Entity;
import java.util.List;

public class PathResult {

    private final double cost;
    private final List<Entity> path;

    public PathResult(double cost, List<Entity> path) {
        this.cost = cost;
        this.path = path;
    }

    public double getCost() { return cost; }
    public List<Entity> getPath() { return path; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Custo " + cost + ": ");
        for (int i = 0; i < path.size(); i++) {
            sb.append(path.get(i).getId());
            if (i < path.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }
}