package model;

/**
 * Entidade que representa o enlace físico ou lógico entre dois nós (roteadores) da rede.
 * Armazena a referência para o nó de destino e o custo (peso) associado à travessia nesse enlace.
 */
public class Conexao {
    
    /** Identificador único do roteador de destino nesta conexão. */
    public int idDestino;
    
    /** Custo (peso) associado para trafegar o pacote através deste enlace. Opcional para Inundação Básica. */
    public int peso;

    /**
     * Instancia uma nova conexão na topologia da rede.
     * 
     * @param idDestino Identificador numérico do salto vizinho.
     * @param peso      Valor de custo do enlace.
     */
    public Conexao(int idDestino, int peso) {
        this.idDestino = idDestino;
        this.peso = peso;
    }
}
