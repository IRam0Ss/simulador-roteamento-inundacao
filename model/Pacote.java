package model;

import utils.TabelaHash;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import view.AppDesign;

/**
 * Entidade central do Roteamento por Inundacao.
 * Representa a unidade encapsulada de dados (Datagrama/Frame) que trafega
 * fisicamente pela rede.
 * 
 * <p>
 * <strong>Restricao Arquitetural:</strong> Cada instancia desta classe DEVE
 * operar como um processo
 * isolado do SO (Thread). O roteamento ramifica as Threads nativamente para
 * simular a explosao fisica
 * de caminhos paralelos na Inundacao de Grafo.
 * </p>
 */
public class Pacote extends Thread {

    /** Metadado: Identidade de origem da transmissao inicial. */
    private int idOrigem;

    /** Metadado: Alvo final do roteamento na topologia. */
    private int idDestino;

    /**
     * Estado de Rota: Roteador fisico na qual este pacote esta alocado atualmente
     * num dado momento(t).
     */
    private int idNoAtual;

    /**
     * Estado de Rota: Hub anterior imediato. Crucial para prevenir ping-pong na
     * Inundacao 2 e 3.
     */
    private int idNoVindoDe;

    /**
     * Time-To-Live (Sobrevivencia): Contador de expiracao decrementado a cada
     * salto.
     */
    private int ttl;

    /**
     * Metadado Escopo de Algoritmo: Modificador que define a regra operacional (1,
     * 2, 3 ou 4).
     */
    private int versaoAlgoritmo;

    /**
     * Ponteiro Global: Acesso somente-leitura a topologia da rede (Sem locks
     * fisicos).
     */
    private Rede rede;

    /**
     * Telemetria Thread-Safe: Contagem absoluta de pacotes despachados (Locks O(1)
     * granulares via CAS).
     */
    public static AtomicInteger totalPacotesGerados = new AtomicInteger(0);

    /**
     * Telemetria Thread-Safe: Contagem absoluta de clones enraizados no destino
     * alvo.
     */
    public static AtomicInteger totalPacotesChegaram = new AtomicInteger(0);

    /**
     * Engenharia Avancada (Opcao 4): Hash set estatico projetado manualmente.
     * Blindado com Synchronized para prevenir corrida de dados (Data Race) em O(1),
     * permitindo o descarte imediato.
     */
    public static TabelaHash tabelaVisitadosHash = new TabelaHash(97);

    /**
     * Modificador de Simulacao Dinamico: Escala termica (em MS) ligada aos Sliders
     * da GUI para ditar folego.
     */
    public static int tempoSaltoMs = 500;

    /**
     * Hook Assincrono GUI: Inversao de controle para despachar repinturas JavaFX
     * sem bloquear o Model.
     */
    private AppDesign view;

    /**
     * Construcao de um Frame/Datagrama de Inundacao.
     * Incrementa automaticamente o censo demografico (Telemetria) ao Instanciar.
     * 
     * @param rede            Topologia residente atual (Read-only ptr).
     * @param origem          Sede Inicial absoluta.
     * @param destino         Terminal absoluto da transmissao.
     * @param atual           Gateway de Hop atual do pacote.
     * @param vindoDe         Retrocesso Gateway anterior (Pode ser -1 caso pacote
     *                        Primordial).
     * @param ttl             Metrica Custo vital restante (Hop Limit).
     * @param versaoAlgoritmo Perfil tatico (1=Pura, 2=S/Retorno, 3=TTL,
     *                        4=Customizada Hash).
     * @param view            Ponteiro de Callback para animacoes Desktop.
     */
    public Pacote(Rede rede, int origem, int destino, int atual, int vindoDe, int ttl, int versaoAlgoritmo,
            AppDesign view) {
        this.rede = rede;
        this.idOrigem = origem;
        this.idDestino = destino;
        this.idNoAtual = atual;
        this.idNoVindoDe = vindoDe;
        this.ttl = ttl;
        this.versaoAlgoritmo = versaoAlgoritmo;
        this.view = view;

        // Custo amortizado em O(1). IncrementAndGet eh um Lock-free CAS
        // (Compare-And-Swap) no Hardware
        int totalAtualizado = totalPacotesGerados.incrementAndGet();

        // Deferir o IO da placa de video pro Contexto Principal (Evita "Not on FX
        // Application Thread")
        if (this.view != null) {
            Platform.runLater(() -> {
                this.view.atualizarContadorPacotes(totalAtualizado);
            });
        }
    }

    /**
     * Ciclo de Vida Independente (Runnable).
     * Determina a inercia animada de I/O em tela e coordena a Logica Funcional
     * baseada no tipo Algoritmico do Hop.
     */
    @Override
    public void run() {
        // [Fase de Propagacao Visual] Efeito Cinematografico no JavaFX delegando
        // pintura em 60fps
        if (this.view != null && this.idNoVindoDe != -1) {
            final int de = this.idNoVindoDe;
            final int para = this.idNoAtual;
            final int ver = this.versaoAlgoritmo;
            Platform.runLater(() -> this.view.animarPacote(de, para, ver));
        }

        try {
            // [Simulacao de Banda/Fisico] Restricao da velocidade da luz baseada em Sliders
            Thread.sleep(tempoSaltoMs);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // [Fase Finalizadora: Analise de Alvo] Avaliacao se nos somos a copia que
        // chegou no Destino.
        if (this.idNoAtual == this.idDestino) {

            // Avaliacao Categorica da Opcao 4: Se o destino ja recebeu meu clone, DESTRUA a
            // thread, evitando Lixo Final.
            if (this.versaoAlgoritmo == 4 && !tabelaVisitadosHash.adicionar(this.idNoAtual)) {
                return; // Corta redundancia na Raiz do Destino
            }

            int qtdChegados = totalPacotesChegaram.incrementAndGet();
            System.out.println(">>> SUCESSO! Pacote " + this.getName()
                    + " alcancou o destino (No " + this.idDestino + "). Total gerados: "
                    + totalPacotesGerados.get() + " | Chegaram: " + qtdChegados);

            // Transcreve Conquista para a Interface Grafica na Pipeline Nativa do Node
            if (this.view != null) {
                Platform.runLater(() -> this.view.registrarChegada(this.getName(), qtdChegados));
            }

            return; // Encerro o Lifecycle pacatamente. Zero Overhead postumo.
        }

        // [Fase Forwarding: Roteio Intermedio] Se sou so um no no caminho, despacho
        // avante!
        No noAtual = this.rede.getNos()[this.idNoAtual];

        switch (this.versaoAlgoritmo) {
            case 1:
                inundacaoPura(noAtual);
                break;
            case 2:
                inundacaoSemRetrocesso(noAtual);
                break;
            case 3:
                inundacaoComTTL(noAtual);
                break;
            case 4:
                inundacaoOtimizadaHash(noAtual);
                break;
            default:
                System.err
                        .println("Pacote.java: Dialeto de Operacao Invalido ou Corrompido -> " + this.versaoAlgoritmo);
        }
    }

    /**
     * [ALGORITMO 1]: Inundacao Pura Classica (Didatica Universitaria).
     * O Roteador copia o Frame e o deflete irracionalmente para TODAS interfaces
     * interligadas dele.
     * Resulta em Tormentas de Broadcast em Aneis feios (Loop Exponencial).
     * 
     * @param noAtual No base que esta invocando as saidas fisicas.
     */
    private void inundacaoPura(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Duplicacao fisica O(n) do pacote para todas as vertentes
            Pacote novoPacote = new Pacote(
                    this.rede,
                    this.idOrigem,
                    this.idDestino,
                    ligacao.idDestino,
                    this.idNoAtual,
                    this.ttl,
                    this.versaoAlgoritmo,
                    this.view);

            novoPacote.start(); // Concede ProcessTime Ocupante do SO (Thread Forks)
        }
    }

    /**
     * [ALGORITMO 2]: Inundacao Seletiva Sem Regresso (No Ping-Pong Backtracking).
     * Razoavel melhora. Filtra a placa de interface De Entrada, garantindo que o
     * pacote nao rebata
     * como um espelho direto para quem acabou de expedir a mensagem. Ainda falha
     * muito em Topologias Malha.
     * 
     * @param noAtual No base operante do Despacho.
     */
    private void inundacaoSemRetrocesso(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Regra Primaria 2: Bloqueie a emissao se DestinoFisico == QuemMeMandou(Porta
            // Origem)
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl,
                        this.versaoAlgoritmo,
                        this.view);
                novoPacote.start();
            }
        }
    }

    /**
     * [ALGORITMO 3]: Inundacao Blindada Temporalmente (Ping-Pong Bloqueado +
     * Time-To-Live).
     * Herda os escudos da Etapa 2 e injeta a mecanica "Morte Certeira" se os saltos
     * baterem no Zero (0).
     * Sobrevive na Pratica gracas a prevencao Global de Memory Leaks a longo prazo,
     * mas gera sobrecarga aguda local.
     */
    private void inundacaoComTTL(No noAtual) {
        // [Filtro 3 Classico]: Cortador de Corda
        if (this.ttl <= 0) {
            return;
        }

        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Bloqueio do Split-Horizon Reverso
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl - 1, // Decay Linear: Morte lenta e irreversivel
                        this.versaoAlgoritmo,
                        this.view);
                novoPacote.start();
            }
        }
    }

    /**
     * [ALGORITMO 4 VIP]: Busca Otimizada Customizada (Grafo Guiado Pela Memoria
     * O(1)).
     * Exclusividade Projetizada em Arquitetura. Ao invez de deixar instancias
     * correrem cegas como Caes Guia,
     * foi provisionado um Bloco Assincrono com Hash. Threads trocam mensagens "Eu
     * ja bati nessa porta".
     * Desintegra as Tormentas, operando como o Perfeito de um Djikstra Linear
     * Limitado O(E).
     */
    private void inundacaoOtimizadaHash(No noAtual) {
        // Filtro Atomico 4: Verifico se Alguem neste 1ns milissegundo acessou esse no
        // simultaneamente
        // TabelaHash.adicionar() tem a trava lock na matriz, se falso, significa "Tarde
        // Demais, Irmao". Morra.
        if (!tabelaVisitadosHash.adicionar(this.idNoAtual)) {
            return;
        }

        // Se sobreviver a Checagem Central de Ineditismo, entao sou o Primeiro Mestre
        // neste No.
        // Distribuo normalmente prosseguindo a busca linear.
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Double Check do Ping-Pong pra poupar processamento
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl,
                        this.versaoAlgoritmo,
                        this.view);

                novoPacote.start();
            }
        }
    }
}
