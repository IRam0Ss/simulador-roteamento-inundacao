package controller;

import model.Pacote;
import model.Rede;
import model.No;
import view.AppDesign;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

/**
 * Orquestrador MVC Principal da Aplicacao.
 * Age como Ponte Abstrata blindada conectando os disparos visuais (Cliques na
 * GUI JavaFX)
 * aos processamentos Multithread do dominio da Aplicacao (model).
 */
public class SimulacaoControler {

    /** Estado Local: Copia ativa instanciada em RAM do arquivo Topologico atual. */
    private Rede rede;

    /**
     * Injecao View: Passarela bi-direcional para que o JavaFX ouca os pacotes em
     * segundo plano.
     */
    private AppDesign view;

    /** Controle de Janela Nativa OS (Fullscreen, Minimizados e Transicoes) */
    private Stage stage;

    /** Ponteiro Fisico do ultimo Backbone manuseado na sessao. */
    private String caminhoAtivo = "utils/backbone.txt";

    /**
     * Boot inicial do Controlador do Estado.
     * Previne NullPointerExceptions engatilhando uma Estrutura 'Rede' virtualmente
     * vazia por padrao.
     */
    public SimulacaoControler() {
        this.rede = new Rede();
    }

    /**
     * Atualiza dinamicamente a interface-alvo que ira escutar os callbacks da
     * simulacao.
     * 
     * @param view A cena visual grafica injetada.
     */
    public void setViewContext(AppDesign view) {
        this.view = view;
    }

    /**
     * Instala o Stage primario nativo do S.O. na alcada do controller.
     * 
     * @param stage O palco nativo da Janela Windows.
     */
    public void setStageContext(Stage stage) {
        this.stage = stage;
    }

    /**
     * Transicao de Cena Logica [Tela Inicial -> Simulador Vivo].
     * Engaveta a tela estatica e constroi o AppDesign (Grafo Interativo),
     * repassando o controle para a fisica grafica do Grafo.
     */
    public void irParaSimulacao() {
        AppDesign design = new AppDesign(this);
        this.setViewContext(design);

        // Memoria de UX: Resgata se o usuario estava no F11 (Maximized) e mantem
        // transiente
        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(design.getRoot());
        this.stage.setMaximized(wasMaximized);

        // Autoload do arquivo Default
        this.abrirArquivoPadrao();
    }

    /**
     * Transicao de Cena Inversa (Soft-Reset).
     * Purga a memoria de renderizacao da simulacao e recua para a Splash Menu
     * Inicial.
     */
    public void voltarTelaInicial() {
        view.TelaInicial initScreen = new view.TelaInicial(this);

        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(initScreen.getRoot());
        this.stage.setMaximized(wasMaximized);
    }

    /**
     * Forca a releitura Sincrona (Blocking-IO) de um arquivo `.txt` contendo malha.
     * Reinicializa todos os Arrays de adjacencias limpando o estado global do
     * Model.
     * 
     * @param pathArquivo Diretorio URI (Relativo ou Absoluto) do txt fonte.
     */
    public void carregarRede(String pathArquivo) {
        this.rede = new Rede();
        this.rede.carregarMapa(pathArquivo);
    }

    /**
     * Subrotina visual ativada pelo botao de Upload do usuario.
     * Aciona as DLLs do Explorer (Windows UI) suspendendo o thread ate o arquivo
     * ser validado.
     */
    public void abrirArquivoDialog() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Abrir arquivo de Backbone");
        File file = fileChooser.showOpenDialog(stage); // Pausa-Aguarde IO Bloqueante

        if (file != null) {
            caminhoAtivo = file.getAbsolutePath();
            carregarRede(caminhoAtivo);

            // Dispara evento Post-Load (Callback) para a View repintar as bolinhas
            if (view != null) {
                view.onTopologiaCarregada(getTotalNos());
            }
        }
    }

    /**
     * Hot-Reload: Recarrega rapidamente o buffer do TXT que ja esta no
     * CaminhoAtivo.
     * Util quando o usuario modifica parametros na UI e o backend precisa
     * purpurinar
     * as referencias velhas que estavam voando na tela.
     */
    public void abrirArquivoPadrao() {
        carregarRede(caminhoAtivo);
        if (view != null) {
            view.onTopologiaCarregada(getTotalNos());
        }
    }

    /**
     * Getter Abstrato (Isolamento Arquitetural)
     * 
     * @return Vetor bruto de todos os nos em RAM sem precisar expor a classe Rede.
     */
    public No[] getNos() {
        return this.rede.getNos();
    }

    /**
     * @return A contagem escalonada provinda pos-leitura do Header do bloco de
     *         Backbone.
     */
    public int getTotalNos() {
        return this.rede.getTotalNos();
    }

    /**
     * Cerebro Operacional de Disparo (Big-Bang da Simulacao).
     * Estoura o balao limpando vestigios anteriores e enraiza o pacote no 0 no
     * motor multithread.
     * 
     * @param origem  Ondulacao epicentro iniciante da Transmissao Dinamica.
     * @param destino Terminacao a ser cacada durante Inundacao Logica.
     * @param versao  (1=Pura|2=S-Retrocesso|3=TTL|4=Hash Exclusivo) Selecao
     *                Algoritmica da Interface.
     * @param ttl     Capacidade de pulos maximos do Hub permitidos. (Efetivo
     *                somente Opcao 3)
     */
    public void iniciarSimulacao(int origem, int destino, int versao, int ttl) {
        // [1]: Hot-Reload do Grafo Matriz Puro. Zero referencias viciadas.
        carregarRede(caminhoAtivo);

        // [2]: Reset de Atomics Contadores ConcurrentLockFree
        Pacote.totalPacotesGerados.set(0);
        Pacote.totalPacotesChegaram.set(0);

        // [3]: Expurgar sujeiras da Hash Customizada nativa providenciando GC.
        Pacote.tabelaVisitadosHash.limpar();

        // O Motor de Ignicao: Pacote Primordial
        // VindoDe = -1 simboliza 'Deus ex machina' da origem zero.
        Pacote pacoteGenese = new Pacote(
                this.rede, origem, destino, origem, -1, ttl, versao, view);

        // Cede a autonomia ao Sistema Operacional. Ele virou uma sub-Thread autonoma.
        pacoteGenese.start();
    }
}
