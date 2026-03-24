package model;

/**
 * Entidade que representa um roteador (Nó) individual integrado na malha da rede. 
 * Armazena nativamente a sua tabela de adjacências (enlaces) em um vetor de tamanho imutável 
 * para garantir o acesso previsível O(1) aos vizinhos diretos (Zero Alocações Dinâmicas por nó).
 */
public class No {
    
    /** Identificador global numérico do Roteador na topologia. */
    public int id;
    
    /** Rótulo legível para interface gráfica e debug (Ex: "1", "A"). */
    public String label;
    
    /** Vetor pré-alocado contendo as rotas de saída disponíveis. */
    public Conexao[] vizinhos;
    
    /** Ponteiro de preenchimento que registra a contagem ativa de vizinhos inseridos no vetor. */
    public int quantidadeVizinhos;

    /**
     * Instancia um roteador com capacidade reservada para mapeamento estático.
     * 
     * @param id          Identificador único do roteador.
     * @param maxVizinhos Capacidade máxima possível de conexões baseada no tamanho total da rede.
     */
    public No(int id, int maxVizinhos) {
        this.id = id;
        this.vizinhos = new Conexao[maxVizinhos];
        this.quantidadeVizinhos = 0;
    }

    /**
     * Acopla uma nova rota de saída (interface) ao roteador.
     * 
     * @param idDestino Identificador do roteador vizinho alcançável por este enlace.
     * @param peso      Custo de métrica associado à travessia do enlace (Opcional/Default 1).
     */
    public void adicionarVizinho(int idDestino, int peso) {
        this.vizinhos[quantidadeVizinhos++] = new Conexao(idDestino, peso);
    }
}
