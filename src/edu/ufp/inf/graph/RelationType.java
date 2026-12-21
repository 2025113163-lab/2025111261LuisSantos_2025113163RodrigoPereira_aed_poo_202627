package edu.ufp.inf.graph;

/**
 * Tipos de relação entre vértices do grafo.
 * As relações de MAPA são ligações fixas (com pesos); as de EVENTO são
 * acontecimentos com marca temporal.
 *
 * @author Luis Santos &amp; Rodrigo Pereira
 * @version 1.0
 */
public enum RelationType {
    /**
     * MAPA: sala para sala (ligação fixa, com pesos).
     */
    CORRIDOR,
    /**
     * EVENTO: robot para sala (o robot atravessou a sala; tem timestamp).
     */
    TRAVERSES,
    /**
     * EVENTO: robot para artefacto (o robot recolheu o artefacto; tem timestamp).
     */
    COLLECTS,
    /**
     * MAPA: artefacto para sala (localização do artefacto).
     */
    LOCATED_IN,
    /**
     * EVENTO: robot para estação de manutenção (o robot usou a estação; tem timestamp).
     */
    USES_STATION,
    /**
     * EVENTO: robot para robot (comunicação ponto a ponto; tem timestamp).
     */
    COMMUNICATES_WITH;

    public boolean isMap() {
        switch (this) {
            case CORRIDOR:
            case LOCATED_IN:
                return true;
            default:
                return false;
        }
    }
}