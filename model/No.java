package model;

/**
 * Representa um roteador na topologia da rede.
 * Armazena os vizinhos diretos em um vetor pre-alocado, garantindo acesso O(1)
 * sem realocacoes dinamicas durante a simulacao.
 */
public class No {

    /** ID numerico unico deste roteador na rede. */
    public int id;

    /** Label para exibicao na interface (ex: "A", "1"). */
    public String label;

    /** Lista de enlaces de saida disponiveis (vizinhos diretos). */
    public Conexao[] vizinhos;

    /** Quantos vizinhos foram adicionados ate agora. Funciona como ponteiro de insercao. */
    public int quantidadeVizinhos;

    /**
     * Cria um roteador com capacidade de vizinhos pre-alocada.
     * Usar o total de nos da rede como limite eh seguro e evita ArrayIndexOutOfBounds.
     *
     * @param id          ID unico do roteador.
     * @param maxVizinhos Capacidade maxima de conexoes (normalmente igual ao total de nos).
     */
    public No(int id, int maxVizinhos) {
        this.id = id;
        this.vizinhos = new Conexao[maxVizinhos];
        this.quantidadeVizinhos = 0;
    }

    /**
     * Adiciona um novo enlace de saida a lista de vizinhos deste roteador.
     *
     * @param idDestino ID do roteador vizinho.
     * @param peso      Custo do enlace.
     */
    public void adicionarVizinho(int idDestino, int peso) {
        this.vizinhos[quantidadeVizinhos++] = new Conexao(idDestino, peso);
    }
}
