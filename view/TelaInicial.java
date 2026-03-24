package view;

import controller.SimulacaoControler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;

/**
 * Interface Administrativa de Boas-Vindas.
 * Opera em regime estatico, oferencendo as opcoes para o usuario ver sobre o
 * projeto ou iniciar a simulacao.
 */
public class TelaInicial {

    private VBox root;
    private SimulacaoControler controller;

    // Paleta de Cores
    private static final String COR_FUNDO_PRINCIPAL = "#0f0e17";
    private static final String COR_BOTAO_GRADIENT = "linear-gradient(to right, #7c3aed, #a855f7)";
    private static final String COR_BOTAO_HOVER = "linear-gradient(to right, #8b5cf6, #c084fc)";
    private static final String COR_TEXTO_SECUNDARIO = "#908caa";

    /**
     * Motor Grafico Inicial. Levanta o VBox primario e acopla seus callbacks ao
     * Backend.
     * 
     * @param controller Link Abstrato para regras de transicao.
     */
    public TelaInicial(SimulacaoControler controller) {
        this.controller = controller;
        construirInterface();
    }

    /**
     * @return O Container Primario preenchido com a Arvore de UI.
     */
    public VBox getRoot() {
        return root;
    }

    /**
     * Renderiza a interface inicial
     */
    private void construirInterface() {
        root = new VBox(25);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: " + COR_FUNDO_PRINCIPAL + ";");

        // LOGOTIPO EM GLOW EFFECT
        ImageView logoView = new ImageView();
        File iconFile = new File("view/icon.png");
        if (iconFile.exists()) {
            Image image = new Image(iconFile.toURI().toString());
            logoView.setImage(image);
            logoView.setFitWidth(150);
            logoView.setPreserveRatio(true);
            DropShadow glowLogo = new DropShadow();
            glowLogo.setColor(Color.web("#c084fc", 0.6));
            glowLogo.setRadius(25);
            glowLogo.setSpread(0.2);
            logoView.setEffect(glowLogo);
        }

        // HEADERS H1 E H2
        Label titulo = new Label("NeonFlood Simulator");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 38));
        titulo.setTextFill(Color.WHITE);
        titulo.setEffect(new Glow(0.6));

        Label subtitulo = new Label("Simulador de Roteamento de Rede por Inundacao");
        subtitulo.setFont(Font.font("System", FontWeight.NORMAL, 14));
        subtitulo.setTextFill(Color.web(COR_TEXTO_SECUNDARIO));

        // ACTION CALLS (BOTOES)
        Button btnIniciar = criarBotaoPrimario("INICIAR SIMULACAO");
        Button btnSobre = criarBotaoPrimario("SOBRE O PROJETO");

        btnIniciar.setOnAction(e -> controller.irParaSimulacao());
        btnSobre.setOnAction(e -> exibirModalSobre());

        VBox boxBotoes = new VBox(15, btnIniciar, btnSobre);
        boxBotoes.setAlignment(Pos.CENTER);
        boxBotoes.setPadding(new Insets(30, 0, 0, 0));

        root.getChildren().addAll(logoView, titulo, subtitulo, boxBotoes);
    }

    /**
     * Cria os Botoes Primarios do Design System.
     * 
     * @param titulo O Label interno gravado na placa grafica.
     * @return O Botao JavaFX 100% configurado.
     */
    private Button criarBotaoPrimario(String titulo) {
        Button btn = new Button(titulo);
        btn.setPrefWidth(300);
        btn.setFont(Font.font("System", FontWeight.BOLD, 15));
        btn.setTextFill(Color.WHITE);
        btn.setStyle(
                "-fx-background-color: " + COR_BOTAO_GRADIENT + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 15 20;" +
                        "-fx-cursor: hand;");

        // Feedback Tatil no Mouse
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-background-color: " + COR_BOTAO_HOVER + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 15 20;" +
                        "-fx-cursor: hand;"));

        // Retirada de Mouse, volta para a cor original
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-background-color: " + COR_BOTAO_GRADIENT + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 15 20;" +
                        "-fx-cursor: hand;"));
        return btn;
    }

    /**
     * Exibicao do Modal Sobre. Congela virtualmente a Main Thread
     * focando unicamente na sobreposicao textual da Explicacao Tecnica em tela
     * cheia.
     */
    private void exibirModalSobre() {
        Stage modal = new Stage();
        // Intercepta todos os cliques do Desktop enquanto visivel
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle("Sobre o Projeto & Arquitetura da Solucao");

        File iconFile = new File("view/icon.png");
        if (iconFile.exists()) {
            modal.getIcons().add(new Image(iconFile.toURI().toString()));
        }

        VBox painel = new VBox(15);
        painel.setPadding(new Insets(30));
        painel.setStyle("-fx-background-color: #1a1a2e;");

        Label modalTitle = new Label("Arquitetura e Otimizacoes");
        modalTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        modalTitle.setTextFill(Color.web("#c084fc"));

        TextFlow textoExplicativo = new TextFlow();
        textoExplicativo.setLineSpacing(5.0);

        Text p1 = formatarTextoGeral(
                "Este projeto visa simular o classico algoritmo de roteamento por inundacao, provendo um controle " +
                        "flexivel as Threads com interface moldada para explicar o funcionamento interno do Grafo (Model-View-Controller).\n\n");

        Text p2Title = formatarTextoGeral("IMPLEMENTACAO DA SOLUCAO CUSTOMIZADA (OPCAO 4)\n");
        p2Title.setFont(Font.font("System", FontWeight.BOLD, 15));
        p2Title.setFill(Color.web("#f472b6"));

        Text p2Corpo = formatarTextoGeral(
                "Criei uma estrutura propria em utils/TabelaHash.java para blindar com complexidade O(1) a busca local na Rede.\n"
                        +
                        "A logica dessa estrutura atua como uma 'Memoria de Visita Historica' inabalavel.\n" +
                        "Ao invez de retroceder e vagar aos quatro ventos causando loopers como na Opcao 1, todo Pacote que "
                        +
                        "alcanca um No TENTA se inscrever na placa desse Roteador Central via Tabela Hash nativa. " +
                        "Caso outro Pacote de uma Rota mais Rapida ja tenha batido la primeiro, matematicamente este roteamento secundario "
                        +
                        "sera Descartado em Tempo Real. " +
                        "O Paradigma de checagem O(1) esmaga a curva Exponencial em um grafo de espelhos simples de menor percurso.\n\n");

        Text p3Title = formatarTextoGeral("BLINDAGEM MECANICA E CUSTO MULTITHREAD (CONDICAO DE CORRIDA)\n");
        p3Title.setFont(Font.font("System", FontWeight.BOLD, 15));
        p3Title.setFill(Color.web("#7dd3fc"));

        Text p3Corpo = formatarTextoGeral(
                "Evitamos que Threads perdessem integridade de estado usando Mutex (Exclusao Mutua - Synchronized).\n" +
                        "Nesse sistema de Inundacao O(1), estritamente UMA Thread acessa e trava ('Lock') o banco de dados do Roteador Virtual "
                        +
                        "barrando que pacotes gemeos que cheguem na mesma fracao de nanossegundo sobrescrevam variaveis e criem bifurcoes desapropriadas.");

        textoExplicativo.getChildren().addAll(p1, p2Title, p2Corpo, p3Title, p3Corpo);

        ScrollPane scroll = new ScrollPane(textoExplicativo);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #1a1a2e; -fx-border-color: transparent;");
        scroll.setPrefViewportHeight(350);

        Button btnFechar = criarBotaoPrimario("FECHAR EXPLICACAO");
        btnFechar.setOnAction(e -> modal.close());

        painel.getChildren().addAll(modalTitle, scroll, btnFechar);

        Scene scene = new Scene(painel, 650, 500);
        modal.setScene(scene);
        modal.showAndWait();
    }

    /**
     * @param conteudo O Texto literal provindo do Dicionario
     * @return O Objeto visual padronizado formatado
     */
    private Text formatarTextoGeral(String conteudo) {
        Text t = new Text(conteudo);
        t.setFont(Font.font("System", FontWeight.NORMAL, 14));
        t.setFill(Color.web(COR_TEXTO_SECUNDARIO));
        return t;
    }
}
