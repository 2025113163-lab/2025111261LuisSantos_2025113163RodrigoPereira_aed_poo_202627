package edu.ufp.inf.graph;

import edu.princeton.cs.algs4.DirectedEdge;
import edu.ufp.inf.labirinto.Date;

import java.io.Serializable;

public class LabyrinthEdge extends DirectedEdge implements Serializable {

    /** Tipo de relação que a aresta representa. */
    private final RelationType relation;
    /** Distância da ligação. */
    private final double distance;
    /** Energia consumida a percorrer a ligação. */
    private final double energy;
    /** Nível de perigo de radiação da ligação. */
    private final double radiation;
    /** Tempo de trânsito da ligação. */
    private final double time;
    /** Momento em que o evento aconteceu (null nas arestas de mapa). */
    private final Date timestamp;
    /** Número de ordem do evento, para desempatar eventos do mesmo dia. */
    private final long sequence;

    private static final long serialVersionUID = 1L;

    /**
     * Cria uma aresta de MAPA (com pesos e sem timestamp).
     *
     * @param from - índice do vértice de origem
     * @param to - índice do vértice de destino
     * @param relation - tipo de relação
     * @param distance - distância (não negativa)
     * @param energy - energia consumida (não negativa)
     * @param radiation - perigo de radiação (não negativo)
     * @param time - tempo de trânsito (não negativo)
     * @throws IllegalArgumentException - se a relação for null ou algum peso for negativo
     */
    public LabyrinthEdge(int from, int to, RelationType relation,
                         double distance, double energy, double radiation, double time) {
        super(from, to, distance);
        if (relation == null) {
            throw new IllegalArgumentException("A relação não pode ser null");
        }
        if (!relation.isMap()) {
            throw new IllegalArgumentException("Deve ser uma relação do MAPA");
        }
        if (distance < 0 || energy < 0 || radiation < 0 || time < 0) {
            throw new IllegalArgumentException("Os pesos não podem ser negativos");
        }
        this.relation = relation;
        this.distance = distance;
        this.energy = energy;
        this.radiation = radiation;
        this.time = time;
        this.timestamp = null;
        this.sequence = 0;
    }

    /**
     * Cria uma aresta de EVENTO (com timestamp e sem pesos).
     *
     * @param from - índice do vértice de origem
     * @param to - índice do vértice de destino
     * @param relation - tipo de relação
     * @param timestamp - momento do evento (guarda-se uma cópia)
     * @param sequence - número de ordem do evento (não negativo)
     * @throws IllegalArgumentException - se a relação ou o timestamp forem null, ou a sequência for negativa
     */
    public LabyrinthEdge(int from, int to, RelationType relation, Date timestamp, long sequence) {
        super(from, to, 0.0);
        if (relation == null) {
            throw new IllegalArgumentException("A relação não pode ser null");
        }
        if (relation.isMap()) {
            throw new IllegalArgumentException("Deve ser uma relação de EVENTO");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("O timestamp não pode ser null num evento");
        }
        if (sequence < 0) {
            throw new IllegalArgumentException("A sequência não pode ser negativa");
        }
        this.relation = relation;
        this.distance = 0.0;
        this.energy = 0.0;
        this.radiation = 0.0;
        this.time = 0.0;
        this.timestamp = new Date(timestamp);
        this.sequence = sequence;
    }

    public RelationType getRelation() { return relation; }
    public double getDistance() { return distance; }
    public double getEnergy() { return energy; }
    public double getRadiation() { return radiation; }
    public double getTime() { return time; }
    public long getSequence() { return sequence; }
    public Date getTimestamp() { return (timestamp != null) ? new Date(timestamp) : null; }

    public double getWeight(WeightType t) {
        switch (t) {
            case DISTANCE:
                return distance;
            case ENERGY:
                return energy;
            case RADIATION:
                return radiation;
            case TIME:
                return time;
            default:
                throw new IllegalArgumentException("Tipo de peso inválido");
        }
    }
    @Override
    public String toString() {
        // texto base: relação, from -> to
        // se isMap(): acrescenta os 4 pesos
        // senão: acrescenta timestamp e sequence
        StringBuilder sb = new StringBuilder();
        sb.append(relation).append(", ").append(from()).append(" -> ").append(to());
        if (relation.isMap()) {
            sb.append(", distance=").append(distance)
              .append(", energy=").append(energy)
              .append(", radiation=").append(radiation)
              .append(", time=").append(time);
        } else {
            sb.append(", timestamp=").append(timestamp)
              .append(", sequence=").append(sequence);
        }
        return sb.toString();
    }
}