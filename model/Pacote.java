package model;

import utils.TabelaHash;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import view.AppDesign;

/**
 * Representa um pacote de dados trafegando pela rede — e tambem a thread que o move.
 * Cada instancia e uma thread independente que decide, sozinha, para onde propagar
 * o pacote com base no algoritmo selecionado.
 */
public class Pacote extends Thread {

    private int idOrigem;
    private int idDestino;
    private int idNoAtual;
    private int idNoVindoDe;
    private int ttl;

    private int versaoAlgoritmo;

    private Rede rede;

    /** Total de pacotes criados na simulacao atual. AtomicInteger para evitar race conditions. */
    public static AtomicInteger totalPacotesGerados = new AtomicInteger(0);

    /** Total de pacotes que chegaram ao destino com sucesso. */
    public static AtomicInteger totalPacotesChegaram = new AtomicInteger(0);

    /**
     * Tabela Hash compartilhada entre todos os pacotes da Opcao 4.
     * Registra quais nos ja foram visitados em O(1), eliminando propagacoes redundantes.
     * Inicializada com 97 buckets (numero primo) — adequado para redes de ate ~150 nos.
     */
    public static TabelaHash tabelaVisitadosHash = new TabelaHash(97);

    /** Tempo de espera entre saltos (ms). Controlado pelo slider da interface. */
    public static int tempoSaltoMs = 500;

    /** Referencia para a view. Usada para disparar animacoes na thread do JavaFX via Platform.runLater. */
    private AppDesign view;

    /**
     * Cria um novo pacote (e sua thread associada).
     * O contador de pacotes gerados e incrementado atomicamente aqui.
     *
     * @param rede            Topologia atual da rede (somente leitura).
     * @param origem          No de origem do pacote.
     * @param destino         No de destino final.
     * @param atual           No onde o pacote esta agora.
     * @param vindoDe         No anterior (usado para evitar retrocesso). -1 se for o pacote inicial.
     * @param ttl             Saltos restantes antes do pacote morrer.
     * @param versaoAlgoritmo Algoritmo a usar: 1=Pura, 2=Sem Retrocesso, 3=TTL, 4=Hash+TTL.
     * @param view            Referencia para a interface grafica.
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
     * Ciclo de vida da thread do pacote.
     * Anima o salto na UI, aguarda o tempo configurado, verifica chegada ao destino
     * e delega para o algoritmo correto.
     */
    @Override
    public void run() {
        // Anima o salto visualmente, exceto para o pacote inicial (vindoDe == -1)
        if (this.view != null && this.idNoVindoDe != -1) {
            final int de = this.idNoVindoDe;
            final int para = this.idNoAtual;
            final int ver = this.versaoAlgoritmo;
            Platform.runLater(() -> this.view.animarPacote(de, para, ver));
        }

        try {
            Thread.sleep(tempoSaltoMs); // Respeita a velocidade configurada no slider
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Chegou ao destino?
        if (this.idNoAtual == this.idDestino) {

            // Opcao 4: se outro pacote ja chegou antes, descarta esta copia
            if (this.versaoAlgoritmo == 4 && !tabelaVisitadosHash.adicionar(this.idNoAtual)) {
                return;
            }

            int qtdChegados = totalPacotesChegaram.incrementAndGet();
            System.out.println(">>> SUCESSO! Pacote " + this.getName()
                    + " alcancou o destino (No " + this.idDestino + "). Total gerados: "
                    + totalPacotesGerados.get() + " | Chegaram: " + qtdChegados);

            if (this.view != null) {
                Platform.runLater(() -> this.view.registrarChegada(this.getName(), qtdChegados));
            }

            return;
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
                System.err.println("Pacote.java: Algoritmo invalido -> " + this.versaoAlgoritmo);
        }
    }

    /**
     * Inundacao Pura (Opcao 1).
     * Copia o pacote para TODOS os vizinhos sem nenhum filtro.
     * Gera crescimento exponencial de threads — demonstra o pior caso do flooding.
     *
     * @param noAtual No onde o pacote esta no momento.
     */
    private void inundacaoPura(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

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
     * Inundacao Sem Retrocesso (Opcao 2).
     * Filtra o vizinho de onde o pacote veio, evitando reflexos imediatos.
     * Ainda sofre com loops em topologias com ciclos.
     *
     * @param noAtual No onde o pacote esta no momento.
     */
    private void inundacaoSemRetrocesso(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            // Nao envia de volta para quem acabou de encaminhar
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
     * Inundacao com TTL (Opcao 3).
     * Herda o filtro de retrocesso da Opcao 2 e adiciona um limite de saltos (TTL).
     * Quando o TTL chega a zero, o pacote morre — evita loops infinitos, mas ainda
     * gera muitas copias redundantes enquanto o TTL permite.
     *
     * @param noAtual No onde o pacote esta no momento.
     */
    private void inundacaoComTTL(No noAtual) {
        if (this.ttl <= 0) {
            return; // Pacote expirou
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
                        this.ttl - 1, // Decrementa o TTL a cada salto
                        this.versaoAlgoritmo,
                        this.view);
                novoPacote.start();
            }
        }
    }

    /**
     * Inundacao Otimizada com Tabela Hash + TTL (Opcao 4).
     * Antes de propagar, verifica se este no ja foi visitado por outro pacote.
     * Se sim, descarta imediatamente em O(1). Se nao, registra e propaga normalmente.
     * O TTL funciona como barreira adicional de profundidade, garantindo terminacao.
     * Resultado: drastica reducao de pacotes redundantes comparado as opcoes anteriores.
     *
     * @param noAtual No onde o pacote esta no momento.
     */
    private void inundacaoOtimizadaHash(No noAtual) {
        if (this.ttl <= 0) {
            return; // Barreira de profundidade
        }

        // Tenta registrar este no como visitado; se outro pacote ja chegou aqui, descarta
        if (!tabelaVisitadosHash.adicionar(this.idNoAtual)) {
            return;
        }

        // Primeiro pacote neste no: propaga para os vizinhos
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];

            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                        this.rede,
                        this.idOrigem,
                        this.idDestino,
                        ligacao.idDestino,
                        this.idNoAtual,
                        this.ttl - 1,
                        this.versaoAlgoritmo,
                        this.view);

                novoPacote.start();
            }
        }
    }
}
