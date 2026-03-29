package model;

/**
 * Representa um enlace entre dois nos da rede.
 * Guarda o destino e o custo do salto. Simples e direto.
 */
public class Conexao {

    /** ID do no de destino neste enlace. */
    public int idDestino;

    /** Custo de travessia do enlace. Nao usado no flooding basico, mas util para extensoes. */
    public int peso;

    /**
     * Cria um enlace com destino e custo definidos.
     *
     * @param idDestino ID do no vizinho alcancado por este enlace.
     * @param peso      Custo/peso do enlace.
     */
    public Conexao(int idDestino, int peso) {
        this.idDestino = idDestino;
        this.peso = peso;
    }
}
