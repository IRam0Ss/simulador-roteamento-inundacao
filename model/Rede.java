package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Responsavel por carregar e representar a topologia da rede em memoria.
 * Le o arquivo de backbone (.txt) e monta o grafo de nos e conexoes.
 */
public class Rede {

    /** Vetor de roteadores. O indice corresponde diretamente ao ID do no. */
    private No[] nos;

    /** Total de roteadores na rede carregada. */
    private int totalNos;

    /**
     * Le o arquivo de topologia e constroi a estrutura de grafo em memoria.
     * O arquivo usa IDs comecando em 1; internamente convertemos para 0-indexed.
     *
     * @param caminhoArquivo Caminho para o arquivo .txt com a matriz de adjacencias.
     */
    public void carregarMapa(String caminhoArquivo) {
        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha = leitor.readLine();

            // Primeira linha: numero total de nos da rede
            if (linha != null) {
                String[] cabecalho = linha.split(";");
                this.totalNos = Integer.parseInt(cabecalho[0].trim());
                this.nos = new No[this.totalNos];

                // Pre-aloca todos os nos antes de ler os enlaces
                for (int i = 0; i < this.totalNos; i++) {
                    this.nos[i] = new No(i, this.totalNos);
                }
            }

            // Linhas seguintes: cada linha define um enlace (origem; destino; peso)
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue; // Ignora linhas em branco
                }

                String[] partes = linha.split(";");
                if (partes.length >= 3) {
                    // Converte de 1-indexed (arquivo) para 0-indexed (array)
                    int origem = Integer.parseInt(partes[0].trim()) - 1;
                    int destino = Integer.parseInt(partes[1].trim()) - 1;
                    int peso = Integer.parseInt(partes[2].trim());

                    // Valida os indices antes de inserir
                    if (origem >= 0 && origem < totalNos && destino >= 0 && destino < totalNos) {
                        this.nos[origem].adicionarVizinho(destino, peso);
                        this.nos[destino].adicionarVizinho(origem, peso); // Grafo nao-direcionado
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.err.println("Rede.java: Erro ao ler o arquivo de backbone -> " + ex.getMessage());
        }
    }

    /**
     * Retorna o vetor de nos carregados em memoria.
     *
     * @return Array de nos indexado por ID.
     */
    public No[] getNos() {
        return this.nos;
    }

    /**
     * Retorna o total de roteadores na rede atual.
     *
     * @return Numero de nos.
     */
    public int getTotalNos() {
        return this.totalNos;
    }
}
