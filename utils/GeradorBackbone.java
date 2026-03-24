package utils;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Random;

/**
 * Utilitario de infraestrutura (Mocker) designado para forjar ambientes de teste dinamicos.
 * Responsavel por fabricar topologias textuais padronizadas (`backbone_X.txt`) simulando malhas
 * de conexao complexas e irregulares para estressar os algoritmos de roteamento.
 */
public class GeradorBackbone {
    
    /**
     * Ponto de entrada do gerador de topologias locais. Constroi 4 cenarios pre-definidos: 20, 30, 50, 60 nos.
     * @param args Argumentos de terminal (nao utilizados).
     */
    public static void main(String[] args) {
        int[] tamanhos = {20, 30, 50, 60};
        Random rand = new Random();

        for (int nos : tamanhos) {
            String fileName = "utils/backbone_" + nos + ".txt";
            
            // AutoClosure para prevenir travamentos de arquivo (Resource Leaks)
            try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
                
                // Header Protocolo: A primeira linha eh mandatoriamente o total de hosts
                out.println(nos + ";"); 

                // Camada Base 1 (Anel Logico): Costura o no (1 ao N-1) garantindo que nao existam Ilhas no core.
                for (int i = 1; i < nos; i++) {
                    out.println(i + ";" + (i + 1) + ";" + (rand.nextInt(100) + 1));
                }
                
                // Tranca o fecho do Anel (N liga com 1) garantindo conectividade circular de resiliencia.
                out.println(nos + ";1;" + (rand.nextInt(100) + 1));

                // Super-densidade Mesh: Dispara links caoticos e aleatorios proporcional a escala.
                // Fundamental para testar o caos Exponencial da Opcao 1 e 2 perante Loops Complexos.
                int ligacoesExtras = nos * 2; 
                for (int j = 0; j < ligacoesExtras; j++) {
                    int origem = rand.nextInt(nos) + 1;
                    int destino = rand.nextInt(nos) + 1;
                    
                    // Bloqueia Reflexao de porta Local (Roteador chamando a si mesmo)
                    if (origem != destino) {
                        out.println(origem + ";" + destino + ";" + (rand.nextInt(100) + 1));
                    }
                }
                
                System.out.println("Gerado: " + fileName);
            } catch (IOException e) {
                System.err.println("Falha critica ao despejar log no disco -> " + e.getMessage());
            }
        }
    }
}
