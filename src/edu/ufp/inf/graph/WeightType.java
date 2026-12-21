package edu.ufp.inf.graph;

/**
 * Tipos de peso de uma aresta do grafo, usados para escolher o critério de cada pesquisa.
 *
 * @author Luis Santos &amp; Rodrigo Pereira
 * @version 1.0
 */
public enum WeightType {
    /** Distância percorrida na ligação. */
    DISTANCE,
    /** Energia consumida a percorrer a ligação. */
    ENERGY,
    /** Nível de perigo de radiação da ligação. */
    RADIATION,
    /** Tempo de trânsito da ligação. */
    TIME;
}