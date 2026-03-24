package model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Orquestrador da topologia em Grafo do NeonFlood Simulator.
 * Responsavel por realizar o Parsing (Leitura e Estruturacao) da matriz de adjacencias 
 * residente no arquivo focado (ex: backbone.txt) de topologias providenciado em disco.
 */
public class Rede {
    
    /** Tabela de referencias absolutas. O indice do array corresponde ao ID real do no. */
    private No[] nos;
    
    /** Somatorio da magnitude do grafo (Total de roteadores). */
    private int totalNos;

    /**
     * Importa a configuracao de infraestrutura (Edge & Vertices) lendo as delimitacoes fisicas do arquivo.
     * Trata o offset implicito dos identificadores (1-indexed em Arquivo para 0-indexed no Motor).
     * 
     * @param caminhoArquivo Endereco absoluto ou relativo apontando para o arquivo .txt a ser mapeado.
     */
    public void carregarMapa(String caminhoArquivo) {
        try (BufferedReader leitor = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha = leitor.readLine();
            
            // Passo 1: Reconhecimento de Volume da Malha (Primeira Linha do Documento)
            if (linha != null) {
                String[] cabecalho = linha.split(";");
                this.totalNos = Integer.parseInt(cabecalho[0].trim());
                this.nos = new No[this.totalNos];

                // Pre-alocacao preditiva para evitar Re-Hashing e Arrays Copies em runtime (Zero-Cost Insertions)
                for (int i = 0; i < this.totalNos; i++) {
                    this.nos[i] = new No(i, this.totalNos);
                }
            }

            // Passo 2: Roteamento de Ligacoes Fisicas (Matriz Subsequente)
            while ((linha = leitor.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue; // Blindagem contra quebras de linha fantasmas no Parsing
                }

                String[] partes = linha.split(";");
                if (partes.length >= 3) {
                    // Normalizacao do Offset: Arquivo inicia contagem no no 1, Arrays iniciam em 0.
                    int origem = Integer.parseInt(partes[0].trim()) - 1;
                    int destino = Integer.parseInt(partes[1].trim()) - 1;
                    int peso = Integer.parseInt(partes[2].trim());

                    // Barreira de seguranca para Bounds Checking. Protege contra grafos mal formados.
                    if (origem >= 0 && origem < totalNos && destino >= 0 && destino < totalNos) {
                        this.nos[origem].adicionarVizinho(destino, peso);
                        this.nos[destino].adicionarVizinho(origem, peso); // Bi-direcional
                    }
                }
            }
        } catch (IOException | NumberFormatException ex) {
            System.err.println("Rede.java: Falha critica de I/O em leitura de Backbone -> " + ex.getMessage());
        }
    }

    /**
     * @return O vetor pre-alocado de referencia topologica, servindo de matriz global.
     */
    public No[] getNos() {
        return this.nos;
    }

    /**
     * @return A contagem demografica atual registrada em memoria.
     */
    public int getTotalNos() {
        return this.totalNos;
    }
}
