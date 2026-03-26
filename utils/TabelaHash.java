package utils;

/**
 * Implementacao customizada de uma Tabela Hash utilizando Tratamento de
 * Colisoes por Encadeamento.
 * Focada em rastrear Roteadores/Nos visitados com complexidade O(1) de tempo
 * medio.
 * A estrutura eh 100% Thread-Safe utilizando o padrao de exclusao mutua
 * (synchronized)
 * para suportar cenarios de operacoes concorrentes e condicoes de corrida das
 * Threads dos Pacotes.
 */
public class TabelaHash {

    private NoHash[] tabela;
    private int capacidade;

    /**
     * No interno para armazenar o valor e o ponteiro da Lista Encadeada no bucket
     */
    private class NoHash {
        int chave;
        NoHash proximo;

        NoHash(int chave, NoHash proximo) {
            this.chave = chave;
            this.proximo = proximo;
        }
    }

    /**
     * @param capacidade Inicializa a quantidade de Buckets (ideal ser numero
     *                   primo).
     *                   Para o simulador que atende < 150 nos, 97 eh um excelente
     *                   baseline O(1).
     */
    public TabelaHash(int capacidade) {
        this.capacidade = capacidade;
        this.tabela = new NoHash[capacidade];
    }

    /**
     * Funcao Hash basica (Metodo da Divisao).
     */
    private int hash(int chave) {
        int valorHash = chave % capacidade;
        return valorHash < 0 ? valorHash + capacidade : valorHash;
    }

    /**
     * Metodo CRITICO ATOMICO. Tenta adicionar a Chave (ID do Roteador).
     * 
     * @param chave ID do roteador no backbone
     * @return retorna TRUE caso tenha sido a primeira vez que esse roteador eh
     *         visto (Adicionado com sucesso),
     *         retorna FALSE caso esse roteador ja exista na Tabela Hash.
     */
    public synchronized boolean adicionar(int chave) {
        int indice = hash(chave);

        // Vasculha a lista encadeada do bucket para verificar se ja existe (Colisao de
        // Historico)
        NoHash atual = tabela[indice];
        while (atual != null) {
            if (atual.chave == chave) {
                return false; // A chave ja existe, bloqueado atomicamente.
            }
            atual = atual.proximo;
        }

        // Se chegou aqui, ele e 100% inedito e eh a primeira vez.
        // Adiciona na Cabeca da Lista Encadeada daquele bucket
        NoHash novoNo = new NoHash(chave, tabela[indice]);
        tabela[indice] = novoNo;

        return true;
    }

    /**
     * Dropa a memoria completa da Tabela, zerando o hash para permitir novas
     * simulacoes puras.
     */
    public synchronized void limpar() {
        // Redefine a matriz forcando o Garbage Collector a devorar a historicos
        // passados
        this.tabela = new NoHash[this.capacidade];
    }
}
