package model;

/**
 * Entidade que representa o enlace fisico ou logico entre dois nos (roteadores) da rede.
 * Armazena a referencia para o no de destino e o custo (peso) associado a travessia nesse enlace.
 */
public class Conexao {
    
    /** Identificador unico do roteador de destino nesta conexao. */
    public int idDestino;
    
    /** Custo (peso) associado para trafegar o pacote atraves deste enlace. Opcional para Inundacao Basica. */
    public int peso;

    /**
     * Instancia uma nova conexao na topologia da rede.
     * 
     * @param idDestino Identificador numerico do salto vizinho.
     * @param peso      Valor de custo do enlace.
     */
    public Conexao(int idDestino, int peso) {
        this.idDestino = idDestino;
        this.peso = peso;
    }
}
