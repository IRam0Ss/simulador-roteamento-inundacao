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

        Label modalTitle = new Label("Arquitetura e Solucao Tecnica");
        modalTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        modalTitle.setTextFill(Color.web("#c084fc"));

        TextFlow textoExplicativo = new TextFlow();
        textoExplicativo.setLineSpacing(6.0);

        Text p1 = formatarTextoGeral(
                "Este projeto implementa e compara quatro variantes do algoritmo de Roteamento por Inundacao (Flooding) " +
                "em uma rede representada por um grafo nao orientado. Cada pacote e modelado como uma Thread Java " +
                "autonoma que percorre a topologia de forma independente, permitindo observar, em tempo real, " +
                "o comportamento explosivo da inundacao e os efeitos de cada tecnica de controle.\n\n");

        Text p2Title = formatarTextoGeral("OPCAO 4 — INUNDACAO OTIMIZADA: TABELA HASH + TTL\n");
        p2Title.setFont(Font.font("System", FontWeight.BOLD, 15));
        p2Title.setFill(Color.web("#f472b6"));

        Text p2Corpo = formatarTextoGeral(
                "O principal problema do Flooding classico e a proliferacao exponencial de pacotes redundantes: " +
                "em uma topologia com ciclos, um mesmo no pode ser visitado inumeras vezes por diferentes copias do mesmo pacote, " +
                "causando uma 'tempestade de broadcast' que consome toda a capacidade da rede.\n\n" +
                "A solucao implementada na Opcao 4 combina dois mecanismos complementares:\n\n" +
                "1) TABELA HASH DE NOS VISITADOS (utils/TabelaHash.java):\n" +
                "Foi desenvolvida do zero uma Tabela Hash com tratamento de colisoes por Encadeamento (Chaining), " +
                "instanciada com 97 buckets (numero primo, para minimizar colisoes pela funcao de divisao). " +
                "Essa estrutura e compartilhada estaticamente entre todas as Threads da simulacao e funciona como " +
                "uma 'memoria global de nos visitados'. " +
                "Quando um pacote chega a um no, ele executa tabelaVisitadosHash.adicionar(idNoAtual): " +
                "se o metodo retorna TRUE, aquele no ainda nao foi processado e a propagacao continua normalmente; " +
                "se retorna FALSE, outro pacote ja registrou aquele no antes, e esta copia e descartada imediatamente. " +
                "Com a funcao hash h(k) = k mod 97, o custo de verificacao e insercao e O(1) em tempo medio, " +
                "eliminando o crescimento exponencial de pacotes sem necessitar de nenhuma estrutura adicional por roteador.\n\n" +
                "2) TIME-TO-LIVE (TTL) COMO BARREIRA DE PROFUNDIDADE:\n" +
                "Cada pacote carrega um contador de saltos (TTL) decrementado a cada hop. " +
                "Quando TTL chega a zero, o pacote e destruido, impedindo que inundacoes circulem indefinidamente " +
                "em subredes nao alcancaveis pelo destino. O TTL atua como uma garantia absoluta de terminacao: " +
                "mesmo que a Tabela Hash nao cubra algum cenario de borda, nenhum pacote vive mais do que N saltos. " +
                "Juntos, Hash e TTL formam uma estrategia de dois niveis: " +
                "a Hash elimina redundancias horizontais (mesmos nos, caminhos paralelos), " +
                "e o TTL elimina redundancias verticais (profundidade excessiva).\n\n");

        Text p3Title = formatarTextoGeral("SEGURANCA CONCORRENTE — EXCLUSAO MUTUA (SYNCHRONIZED)\n");
        p3Title.setFont(Font.font("System", FontWeight.BOLD, 15));
        p3Title.setFill(Color.web("#7dd3fc"));

        Text p3Corpo = formatarTextoGeral(
                "Como cada pacote e uma Thread Java independente, multiplos pacotes podem tentar acessar e escrever " +
                "na Tabela Hash simultaneamente, caracterizando uma Condicao de Corrida (Race Condition). " +
                "Para garantir a corretude atomica da operacao, o metodo adicionar() da TabelaHash foi declarado " +
                "com o modificador synchronized, que implementa um Mutex (Exclusao Mutua) nativo da JVM. " +
                "Isso assegura que apenas uma Thread por vez execute a sequencia verificar-e-inserir, tornando a " +
                "operacao atomica: se dois pacotes chegam ao mesmo no no mesmo instante, " +
                "somente o primeiro a adquirir o lock sera registrado (retorno TRUE) e prosseguira a inundacao; " +
                "o segundo recebera FALSE e sera descartado de forma segura, sem nenhuma inconsistencia de estado ou duplicacao."  );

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
