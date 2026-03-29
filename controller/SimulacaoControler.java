package controller;

import model.Pacote;
import model.Rede;
import model.No;
import view.AppDesign;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

/**
 * Controlador principal no padrao MVC.
 * Faz a ponte entre os eventos da interface grafica e a logica da simulacao.
 * Nenhuma logica de negocio fica na View — tudo passa por aqui.
 */
public class SimulacaoControler {

    private Rede rede;

    private AppDesign view;

    private Stage stage;

    /** Caminho do arquivo de backbone ativo. Pode ser trocado pelo usuario em tempo de execucao. */
    private String caminhoAtivo = "utils/backbone.txt";

    /**
     * Inicializa o controller com uma rede vazia para evitar NullPointerException
     * antes de qualquer arquivo ser carregado.
     */
    public SimulacaoControler() {
        this.rede = new Rede();
    }

    /**
     * Define qual view vai receber os callbacks da simulacao.
     *
     * @param view Instancia do AppDesign ativo.
     */
    public void setViewContext(AppDesign view) {
        this.view = view;
    }

    /**
     * Injeta o Stage principal para que o controller possa abrir dialogs nativos.
     *
     * @param stage Stage primario da aplicacao JavaFX.
     */
    public void setStageContext(Stage stage) {
        this.stage = stage;
    }

    /**
     * Navega da tela inicial para a tela de simulacao.
     * Preserva o estado de maximizacao da janela na transicao.
     */
    public void irParaSimulacao() {
        AppDesign design = new AppDesign(this);
        this.setViewContext(design);

        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(design.getRoot());
        this.stage.setMaximized(wasMaximized);

        // Carrega o backbone padrao automaticamente ao entrar na tela
        this.abrirArquivoPadrao();
    }

    /**
     * Volta para a tela inicial a partir da simulacao.
     */
    public void voltarTelaInicial() {
        view.TelaInicial initScreen = new view.TelaInicial(this);

        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(initScreen.getRoot());
        this.stage.setMaximized(wasMaximized);
    }

    /**
     * Recarrega a rede a partir de um arquivo especifico.
     * Cria uma nova instancia de Rede para garantir estado limpo (sem referencias velhas).
     *
     * @param pathArquivo Caminho do arquivo .txt de topologia.
     */
    public void carregarRede(String pathArquivo) {
        this.rede = new Rede();
        this.rede.carregarMapa(pathArquivo);
    }

    /**
     * Abre o seletor de arquivo do sistema operacional para o usuario escolher um backbone.
     * Bloqueia a thread do JavaFX ate a selecao ser feita.
     */
    public void abrirArquivoDialog() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Abrir arquivo de Backbone");
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            caminhoAtivo = file.getAbsolutePath();
            carregarRede(caminhoAtivo);

            // Notifica a view para redesenhar os nos com a nova topologia
            if (view != null) {
                view.onTopologiaCarregada(getTotalNos());
            }
        }
    }

    /**
     * Recarrega o arquivo de backbone que ja esta ativo (hot-reload).
     * Util para resetar o grafo sem trocar de arquivo.
     */
    public void abrirArquivoPadrao() {
        carregarRede(caminhoAtivo);
        if (view != null) {
            view.onTopologiaCarregada(getTotalNos());
        }
    }

    /**
     * Retorna os nos da rede carregada sem expor a classe Rede diretamente.
     *
     * @return Array de nos indexado por ID.
     */
    public No[] getNos() {
        return this.rede.getNos();
    }

    /**
     * Retorna o total de nos da rede carregada.
     *
     * @return Numero de roteadores na topologia atual.
     */
    public int getTotalNos() {
        return this.rede.getTotalNos();
    }

    /**
     * Inicia uma simulacao do zero.
     * Reseta contadores, limpa a tabela hash e dispara o pacote inicial.
     *
     * @param origem  No de origem da transmissao.
     * @param destino No de destino final.
     * @param versao  Algoritmo: 1=Pura | 2=Sem Retrocesso | 3=TTL | 4=Hash+TTL.
     * @param ttl     Limite de saltos. Relevante nas opcoes 3 e 4.
     */
    public void iniciarSimulacao(int origem, int destino, int versao, int ttl) {
        // Garante que a rede esta limpa antes de comecar
        carregarRede(caminhoAtivo);

        // Reseta os contadores atomicos
        Pacote.totalPacotesGerados.set(0);
        Pacote.totalPacotesChegaram.set(0);

        // Limpa a tabela hash para que a Opcao 4 comece sem historico anterior
        Pacote.tabelaVisitadosHash.limpar();

        // Pacote inicial: vindoDe = -1 indica que nao veio de nenhum no anterior
        Pacote pacoteGenese = new Pacote(
                this.rede, origem, destino, origem, -1, ttl, versao, view);

        pacoteGenese.start();
    }
}
