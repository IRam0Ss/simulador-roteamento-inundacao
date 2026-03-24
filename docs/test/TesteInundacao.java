package docs.test;

import model.Pacote;
import model.Rede;

/**
 * SandBox Primária de Testes do Domínio Inundação.
 * Classe auxiliar e temporária mantida de Legado, focada unicamente
 * em testar manualmente a sanidade da leitura dos Backbones iniciais e o disparo unitário.
 */
public class TesteInundacao {

    /**
     * Ponto de Inicialização Simples para Validação de Conceitos (PoC).
     * @param args Nulo
     */
    public static void main(String[] args) {
        System.out.println("--- Teste Analítico de Inundacao Pura (Opcao 1) ---");

        Rede redeTest = new Rede();
        
        // O usuario salvou o backbone em utils na arvore principal do projeto.
        redeTest.carregarMapa("utils/backbone.txt");

        System.out.println("Total de Nos mapeados: " + redeTest.getTotalNos());

        // Higieniza estatísticas do motor Global
        Pacote.totalPacotesGerados.set(0);

        // Cenário Clássico: Transmissor Nodo(Topologia[0]) -> Receptor Nodo(Topologia[4])
        // Modificador 1 (Inundação Pura sem Bloqueios)
        int origem = 0;
        int destino = 4;

        System.out.println("Disparando envio simulado do No " + origem + " para o No " + destino + " ...");

        // Instancia Processo Autônomo
        Pacote pacoteOrigem = new Pacote(redeTest, origem, destino, origem, -1, 10, 1, null);
        pacoteOrigem.start();

        // ⚠️ A thread principal (Main) esgota seu fluxo e segue livre para o Terminal (exit code).
        // Porém, por se tratar da Opção Clássica Cíclica, processos filhos de background dominarão o Shell.
        // Efeito "Broadcast Storm" (Tempestade de Broadcast) facilmente atestável no Gerenciador de Tarefas do Windows.
    }
}
