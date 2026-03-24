package docs.test;

import model.Pacote;
import model.Rede;
import java.io.PrintStream;
import java.io.OutputStream;

/**
 * Suite de Benchmark Automática (Motor Headless).
 * Projetada para aferir limites térmicos e de memória (Stress Testing)
 * sobre a orquestração do Grafo em topologias altamente complexas.
 */
public class TesteComparativo {

    /**
     * Ponto de Injeção Principal da Integração Contínua.
     * 
     * @param args Array de chamadas CLI injetada pelo run_tests.ps1
     *             [0] = path da matriz gerada
     *             [1] = opção do core lógico a invocar
     * @throws InterruptedException Exceção de interrupção da Thread.sleep de Cut-Off
     */
    public static void main(String[] args) throws InterruptedException {
        // Validador Estrutural CLI
        if (args.length < 2) {
            System.out.println("Uso: java TesteComparativo <arquivo_backbone.txt> <versao_algoritmo>");
            return;
        }

        String arquivo = args[0];
        int versao = Integer.parseInt(args[1]);

        System.out.println("## TESTE: " + arquivo + " | OPCAO: " + versao);

        // Pre-carregamento Silencioso da Topologia
        Rede redeTest = new Rede();
        redeTest.carregarMapa(arquivo);

        // Aceleracao para os testes invisíveis Headless: Zero Delay I/O
        Pacote.tempoSaltoMs = 0;
        Pacote.totalPacotesGerados.set(0);
        Pacote.totalPacotesChegaram.set(0);
        Pacote.tabelaVisitadosHash.limpar();

        int origem = 0; // Host 1 (Gênese)
        int destino = redeTest.getTotalNos() - 1; // Sink/Drop Final

        // 🛡️ Prevenção Crítica de I/O Lock:
        // Desliga o buffer do System.out temporalmente para que 500.000 prints 
        // de Thread originários das Opções Básicas (Loops) não travem o Windows Shell.
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                // Buraco Negro: Drops all output
            }
        }));

        // Disparo Simultâneo do Pacote Alfa
        Pacote pacoteOrigem = new Pacote(redeTest, origem, destino, origem, -1, 10, versao, null);
        pacoteOrigem.start();

        // 🔥 Cut-Off Termal de Proteção da Máquina Virtual
        // Aguarda ceder processador por 250 milisegundos para os testes correrem em burst.
        Thread.sleep(250);

        // Restaura a voz do Motor para o Terminal para Loggar Estatísticas
        System.setOut(originalOut);

        System.out.println("-> Pacotes Gerados: " + Pacote.totalPacotesGerados.get());
        System.out.println("-> Pacotes no Destino: " + Pacote.totalPacotesChegaram.get());

        // Força Nuclear de Encerramento (Runtime Halt) - Mata brutalmente Threads
        // zumbis ciclicas atreladas ao Garbage Collector que tenham travado no Estouro de Loop
        Runtime.getRuntime().halt(0);
    }
}
