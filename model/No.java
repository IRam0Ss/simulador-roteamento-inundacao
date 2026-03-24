package model;

/**
 * Entidade que representa um roteador (No) individual integrado na malha da rede. 
 * Armazena nativamente a sua tabela de adjacencias (enlaces) em um vetor de tamanho imutavel 
 * para garantir o acesso previsivel O(1) aos vizinhos diretos (Zero Alocacoes Dinamicas por no).
 */
public class No {
    
    /** Identificador global numerico do Roteador na topologia. */
    public int id;
    
    /** Rotulo legivel para interface grafica e debug (Ex: "1", "A"). */
    public String label;
    
    /** Vetores pre-alocado contendo as rotas de saida disponiveis. */
    public Conexao[] vizinhos;
    
    /** Ponteiro de preenchimento que registra a contagem ativa de vizinhos inseridos no vetor. */
    public int quantidadeVizinhos;

    /**
     * Instancia um roteador com capacidade reservada para mapeamento estatico.
     * 
     * @param id          Identificador unico do roteador.
     * @param maxVizinhos Capacidade maxima possivel de conexoes baseada no tamanho total da rede.
     */
    public No(int id, int maxVizinhos) {
        this.id = id;
        this.vizinhos = new Conexao[maxVizinhos];
        this.quantidadeVizinhos = 0;
    }

    /**
     * Acopla uma nova rota de saida (interface) ao roteador.
     * 
     * @param idDestino Identificador do roteador vizinho alcancavel por este enlace.
     * @param peso      Custo de metrica associado a travessia do enlace (Opcional/Default 1).
     */
    public void adicionarVizinho(int idDestino, int peso) {
        this.vizinhos[quantidadeVizinhos++] = new Conexao(idDestino, peso);
    }
}
