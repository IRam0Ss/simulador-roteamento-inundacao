package model;

import utils.TabelaHash;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import view.AppDesign;

/**
 * Entidade central do Roteamento por Inundacao.
 * Representa a unidade encapsulada de dados (Pacote) que trafega
 * pela rede.
 * 
 */
public class Pacote extends Thread {

    private int idOrigem;
    private int idDestino;
    private int idNoAtual;
    private int idNoVindoDe;
    private int ttl;

    private int versaoAlgoritmo;

    private Rede rede;

    // Controle do total de pacotes gerados
    public static AtomicInteger totalPacotesGerados = new AtomicInteger(0);

    // Controle do total de pacotes que chegaram no destino
    public static AtomicInteger totalPacotesChegaram = new AtomicInteger(0);

    /**
     * Hash set estatico projetado manualmente. Usado na Opcao 4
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
     * Construtor de Pacote (Thread-Safe).
     * Cria o pacote que sera transmitido entre nos e animado na UI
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

        int totalAtualizado = totalPacotesGerados.incrementAndGet();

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
        if (this.view != null && this.idNoVindoDe != -1) {
            final int de = this.idNoVindoDe;
            final int para = this.idNoAtual;
            final int ver = this.versaoAlgoritmo;
            Platform.runLater(() -> this.view.animarPacote(de, para, ver));
        }

        try {
            // Controle da velocidade da animacao dos pacotes baseado em slider
            Thread.sleep(tempoSaltoMs);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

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
     * Inundacao Pura Classica.
     * O Roteador copia o Frame e o deflete irracionalmente para TODAS interfaces
     * interligadas dele.
     * Resulta em Tormentas de Broadcast em Loop Exponencial.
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

            novoPacote.start();
        }
    }

    /**
     * Inundacao Seletiva Sem Regresso.
     * Razoavel melhora. Filtra a placa de interface De Entrada, garantindo que o
     * pacote nao rebata
     * como um espelho direto para quem acabou de expedir a mensagem. Ainda falha
     * muito em Topologias com Ciclos.
     * 
     * @param noAtual No base operante do Despacho.
     */
    private void inundacaoSemRetrocesso(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Bloqueie a emissao se o Destino eh o No que enviou o pacote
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
     * Inundacao Com TTL (Sem retrocesso +
     * Time-To-Live).
     * Herda os escudos da Etapa 2 e injeta a mecanica "Morte Certeira" se os saltos
     * baterem no Zero (0).
     * Sobrevive na Pratica gracas a prevencao Global de Memory Leaks a longo prazo,
     * mas gera sobrecarga aguda local.
     */
    private void inundacaoComTTL(No noAtual) {
        // Se o ttl for menor ou igual a 0, o pacote morre
        if (this.ttl <= 0) {
            return;
        }

        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl - 1, // reducao do ttl
                        this.versaoAlgoritmo,
                        this.view);
                novoPacote.start();
            }
        }
    }

    /**
     * Busca Otimizada Customizada (Grafo Guiado Pela Memoria O(1) + TTL).
     * Ao invez de somente lancar os pacotes para os vizinhos, ele verifica se o no
     * ja foi visitado, caso sim ele nao envia o pacote para aquele no.
     * Alem disso ele verifica se o ttl acabou, caso sim ele nao envia o pacote para
     * aquele no.
     */
    private void inundacaoOtimizadaHash(No noAtual) {
        // Se a bateria (TTL) acabou, o pacote morre.
        if (this.ttl <= 0) {
            return;
        }

        // Se o Hash ja viu esse No, corta o caminho.
        if (!tabelaVisitadosHash.adicionar(this.idNoAtual)) {
            return;
        }

        // Se chegou ate aqui eh o primeiro pacote a chegar naquele no, pode ser
        // transmitido
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl - 1, // reducao do ttl
                        this.versaoAlgoritmo,
                        this.view);

                novoPacote.start();
            }
        }
    }
}
