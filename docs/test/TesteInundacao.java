package docs.test;

import model.Pacote;
import model.Rede;

/**
 * SandBox Primaria de Testes do Dominio Inundacao.
 * Classe auxiliar e temporaria mantida de Legado, focada unicamente
 * em testar manualmente a sanidade da leitura dos Backbones iniciais e o disparo unitario.
 */
public class TesteInundacao {

    /**
     * Ponto de Inicializacao Simples para Validacao de Conceitos (PoC).
     * @param args Nulo
     */
    public static void main(String[] args) {
        System.out.println("--- Teste Analitico de Inundacao Pura (Opcao 1) ---");

        Rede redeTest = new Rede();
        
        // O usuario salvou o backbone em utils na arvore principal do projeto.
        redeTest.carregarMapa("utils/backbone.txt");

        System.out.println("Total de Nos mapeados: " + redeTest.getTotalNos());

        // Higieniza estatisticas do motor Global
        Pacote.totalPacotesGerados.set(0);

        // Cenario Classico: Transmissor Nodo(Topologia[0]) -> Receptor Nodo(Topologia[4])
        // Modificador 1 (Inundacao Pura sem Bloqueios)
        int origem = 0;
        int destino = 4;

        System.out.println("Disparando envio simulado do No " + origem + " para o No " + destino + " ...");

        // Instancia Processo Autonomo
        Pacote pacoteOrigem = new Pacote(redeTest, origem, destino, origem, -1, 10, 1, null);
        pacoteOrigem.start();

        // A thread principal (Main) esgota seu fluxo e segue livre para o Terminal (exit code).
        // Porem, por se tratar da Opcao Classica Ciclica, processos filhos de background dominarao o Shell.
        // Efeito "Broadcast Storm" (Tempestade de Broadcast) facilmente atestavel no Gerenciador de Tarefas do Windows.
    }
}
