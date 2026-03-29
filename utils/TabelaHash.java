package utils;

/**
 * Tabela Hash manual com tratamento de colisoes por Encadeamento (Chaining).
 * Usada para rastrear quais nos ja foram visitados durante a simulacao da Opcao 4.
 * Toda a estrutura e thread-safe: o metodo principal e sincronizado para evitar
 * condicoes de corrida entre as threads dos pacotes.
 */
public class TabelaHash {

    private NoHash[] tabela;
    private int capacidade;

    /** No interno da lista encadeada de cada bucket. */
    private class NoHash {
        int chave;
        NoHash proximo;

        NoHash(int chave, NoHash proximo) {
            this.chave = chave;
            this.proximo = proximo;
        }
    }

    /**
     * Inicializa a tabela com a quantidade de buckets definida.
     * Recomenda-se usar um numero primo para reduzir colisoes pela funcao de divisao.
     * Para redes com menos de 150 nos, 97 buckets ja e mais do que suficiente.
     *
     * @param capacidade Numero de buckets da tabela.
     */
    public TabelaHash(int capacidade) {
        this.capacidade = capacidade;
        this.tabela = new NoHash[capacidade];
    }

    /**
     * Funcao hash por divisao: h(k) = k mod capacidade.
     * O ajuste para positivo cobre o caso (raro) de chaves negativas.
     */
    private int hash(int chave) {
        int valorHash = chave % capacidade;
        return valorHash < 0 ? valorHash + capacidade : valorHash;
    }

    /**
     * Tenta registrar um no (roteador) como visitado.
     * Se for a primeira visita, insere e retorna TRUE — o pacote pode continuar.
     * Se o no ja foi visitado antes, retorna FALSE — o pacote deve ser descartado.
     * O metodo e atomico: apenas uma thread por vez executa a verificacao e insercao.
     *
     * @param chave ID do roteador a ser registrado.
     * @return TRUE se foi inserido com sucesso (primeira visita), FALSE se ja existia.
     */
    public synchronized boolean adicionar(int chave) {
        int indice = hash(chave);

        // Percorre o bucket para verificar se a chave ja existe
        NoHash atual = tabela[indice];
        while (atual != null) {
            if (atual.chave == chave) {
                return false; // No ja visitado
            }
            atual = atual.proximo;
        }

        // Primeira vez que esse no aparece: insere na cabeca do bucket
        tabela[indice] = new NoHash(chave, tabela[indice]);
        return true;
    }

    /**
     * Limpa toda a tabela para permitir uma nova simulacao do zero.
     * Substituir o array forca o GC a liberar os nos antigos.
     */
    public synchronized void limpar() {
        this.tabela = new NoHash[this.capacidade];
    }
}
