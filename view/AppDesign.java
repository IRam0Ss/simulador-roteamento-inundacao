package view;

import controller.SimulacaoControler;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import model.Conexao;
import model.No;
import model.Pacote;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe especialista em Construir e Estilizar 100% da Interface Grafica
 * (JavaFX).
 * Atua SOMENTE em UI/UX, delegando a logica de cliques e rede para o
 * SimulacaoControler.
 */
public class AppDesign {

    // --- CORES DO APP ---
    private static final String COR_FUNDO_PRINCIPAL = "#0f0e17";
    private static final String COR_PAINEL_LATERAL = "#1a1a2e";
    private static final String COR_BORDA_SUTIL = "#2a2a4a";
    private static final String COR_TEXTO_PRIMARIO = "#e0def4";
    private static final String COR_TEXTO_SECUNDARIO = "#908caa";
    private static final String COR_DESTAQUE_ROXO = "#c084fc";
    private static final String COR_DESTAQUE_ROSA = "#f472b6";
    private static final String COR_DESTAQUE_AZUL = "#7dd3fc";
    private static final String COR_BOTAO_GRADIENT = "linear-gradient(to right, #7c3aed, #a855f7)";
    private static final String COR_BOTAO_HOVER = "linear-gradient(to right, #8b5cf6, #c084fc)";

    private static final Color COR_NO_FILL = Color.web("#7c3aed");
    private static final Color COR_NO_BORDA = Color.web("#c084fc");

    private BorderPane root;
    private Pane areaDesenho;

    private Label lblPacotes;
    private Label lblChegados;
    private TextArea consoleEventos;
    private Label lblStatus;

    private ComboBox<String> cbVersao;
    private TextField txtTTL;
    private ComboBox<Integer> cbOrigem;
    private ComboBox<Integer> cbDestino;
    private Slider sliderVelocidade;
    private Button btnIniciar;
    private Button btnCarregar;

    private double[][] coords;
    private SimulacaoControler controller;

    /**
     * Construcao parametrica da Interface Grafica Principal.
     * Vincula o Backend ao Frontend atraves da injecao de dependencia.
     * 
     * @param controller Motor de Regras de Negocio e I/O de Discos.
     */
    public AppDesign(SimulacaoControler controller) {
        this.controller = controller;
        construirEstrutura();
        vincularEventosGUI();
    }

    public BorderPane getRoot() {
        return root;
    }

    // --- CONSTRUCAO DA UI ---

    private void construirEstrutura() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: " + COR_FUNDO_PRINCIPAL + ";");

        areaDesenho = new Pane();
        areaDesenho.setStyle("-fx-background-color: " + COR_FUNDO_PRINCIPAL + ";");

        root.setLeft(criarPainelControles());
        root.setRight(criarPainelMetricas());
        root.setCenter(areaDesenho);
    }

    private VBox criarPainelControles() {
        VBox painel = new VBox(12);
        painel.setPadding(new Insets(20));
        painel.setPrefWidth(280);
        painel.setStyle(
                "-fx-background-color: " + COR_PAINEL_LATERAL + ";" +
                        "-fx-border-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-border-width: 0 1 0 0;");

        Label titulo = new Label("NeonFlood Simulator");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 20));
        titulo.setTextFill(Color.web(COR_DESTAQUE_ROXO));
        titulo.setEffect(new Glow(0.3));

        Label subtitulo = new Label("Simulador de Roteamento de Rede por Inundacao");
        subtitulo.setFont(Font.font("System", FontWeight.NORMAL, 11));
        subtitulo.setTextFill(Color.web(COR_TEXTO_SECUNDARIO));

        // Topologia
        VBox secaoTopologia = criarSecao("TOPOLOGIA");
        btnCarregar = criarBotaoSecundario("Carregar Backbone (.txt)");
        secaoTopologia.getChildren().add(btnCarregar);

        // Configuracao
        VBox secaoConfig = criarSecao("CONFIGURACAO");
        cbVersao = new ComboBox<>();
        cbVersao.getItems().addAll("1 - Inundacao Pura", "2 - Sem Retrocesso", "3 - Controle de TTL",
                "4 - Tabela Hash O(1)");
        cbVersao.setValue("1 - Inundacao Pura");
        estilizarComboBoxStr(cbVersao);

        txtTTL = new TextField("10");
        txtTTL.setMaxWidth(Double.MAX_VALUE);
        txtTTL.setFont(Font.font("System", FontWeight.NORMAL, 13));
        txtTTL.setStyle(
                "-fx-background-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-text-fill: " + COR_DESTAQUE_AZUL + ";" +
                        "-fx-prompt-text-fill: " + COR_TEXTO_SECUNDARIO + ";" +
                        "-fx-padding: 6 10;");

        cbOrigem = new ComboBox<>();
        estilizarComboBox(cbOrigem);
        cbDestino = new ComboBox<>();
        estilizarComboBox(cbDestino);

        secaoConfig.getChildren().addAll(
                criarLabel("Versao do Algoritmo"), cbVersao,
                criarLabel("TTL (Time to Live)"), txtTTL,
                criarLabel("No Transmissor"), cbOrigem,
                criarLabel("No Receptor"), cbDestino);

        // Velocidade
        VBox secaoVelocidade = criarSecao("VELOCIDADE");
        sliderVelocidade = new Slider(10, 2000, 500);
        sliderVelocidade.setShowTickLabels(true);
        sliderVelocidade.setShowTickMarks(true);
        sliderVelocidade.setMajorTickUnit(500);
        sliderVelocidade.setStyle("-fx-control-inner-background: " + COR_BORDA_SUTIL + ";");
        secaoVelocidade.getChildren().addAll(criarLabel("Delay do Salto (ms)"), sliderVelocidade);

        // Botao Principal
        btnIniciar = new Button("INICIAR INUNDACAO");
        btnIniciar.setMaxWidth(Double.MAX_VALUE);
        btnIniciar.setFont(Font.font("System", FontWeight.BOLD, 13));
        btnIniciar.setTextFill(Color.WHITE);
        btnIniciar.setStyle(
                "-fx-background-color: " + COR_BOTAO_GRADIENT + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 12 20;" +
                        "-fx-cursor: hand;");
        btnIniciar.setOnMouseEntered(e -> btnIniciar.setStyle(
                "-fx-background-color: " + COR_BOTAO_HOVER + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 12 20;" +
                        "-fx-cursor: hand;"));
        btnIniciar.setOnMouseExited(e -> btnIniciar.setStyle(
                "-fx-background-color: " + COR_BOTAO_GRADIENT + ";" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 12 20;" +
                        "-fx-cursor: hand;"));

        // Botao de Voltar pra Splash
        Button btnVoltar = criarBotaoSecundario("<- Voltar a Tela Inicial");
        btnVoltar.setOnAction(e -> controller.voltarTelaInicial());
        VBox.setMargin(btnVoltar, new Insets(15, 0, 0, 0)); // Um pouco de distancia

        painel.getChildren().addAll(titulo, subtitulo, secaoTopologia, secaoConfig, secaoVelocidade, btnIniciar,
                btnVoltar);
        return painel;
    }

    private VBox criarPainelMetricas() {
        VBox painel = new VBox(12);
        painel.setPadding(new Insets(20));
        painel.setPrefWidth(280);
        painel.setStyle(
                "-fx-background-color: " + COR_PAINEL_LATERAL + ";" +
                        "-fx-border-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-border-width: 0 0 0 1;");

        Label tituloHUD = new Label("Monitoramento");
        tituloHUD.setFont(Font.font("System", FontWeight.BOLD, 20));
        tituloHUD.setTextFill(Color.web(COR_DESTAQUE_ROXO));
        tituloHUD.setEffect(new Glow(0.3));

        VBox painelMetricas = criarSecao("STATUS DA REDE");

        lblPacotes = new Label("0");
        lblPacotes.setFont(Font.font("System", FontWeight.BOLD, 22));
        lblPacotes.setTextFill(Color.web(COR_DESTAQUE_ROSA));
        lblPacotes.setEffect(new Glow(0.2));

        lblChegados = new Label("0");
        lblChegados.setFont(Font.font("System", FontWeight.BOLD, 22));
        lblChegados.setTextFill(Color.web(COR_DESTAQUE_AZUL));
        lblChegados.setEffect(new Glow(0.2));

        consoleEventos = new TextArea();
        consoleEventos.setEditable(false);
        VBox.setVgrow(consoleEventos, Priority.ALWAYS);
        consoleEventos.setWrapText(true);
        consoleEventos.setStyle(
                "-fx-control-inner-background: " + COR_FUNDO_PRINCIPAL + ";" +
                        "-fx-text-fill: " + COR_TEXTO_SECUNDARIO + ";" +
                        "-fx-font-family: 'Consolas';" +
                        "-fx-font-size: 11px;");

        lblStatus = new Label("Aguardando inicio...");
        lblStatus.setFont(Font.font("System", FontWeight.NORMAL, 11));
        lblStatus.setTextFill(Color.web(COR_TEXTO_SECUNDARIO));
        lblStatus.setWrapText(true);

        painelMetricas.getChildren().addAll(
                criarLabel("Total Gerados:"), lblPacotes,
                criarLabel("Chegaram no Destino:"), lblChegados,
                new Separator(),
                criarLabel("Log de Chegada:"), consoleEventos,
                lblStatus);
        VBox.setVgrow(painelMetricas, Priority.ALWAYS);

        painel.getChildren().addAll(tituloHUD, painelMetricas);
        return painel;
    }

    // --- EVENTOS E LOGICA DE UI ---

    private void vincularEventosGUI() {
        areaDesenho.widthProperty().addListener((o, oldV, newV) -> desenharTopologia());
        areaDesenho.heightProperty().addListener((o, oldV, newV) -> desenharTopologia());

        sliderVelocidade.valueProperty().addListener((obs, oldVal, newVal) -> {
            Pacote.tempoSaltoMs = newVal.intValue();
        });

        btnIniciar.setOnAction(e -> {
            if (cbOrigem.getValue() == null || cbDestino.getValue() == null)
                return;

            // Tratamento das caixas de input
            int origem = cbOrigem.getValue() - 1;
            int destino = cbDestino.getValue() - 1;
            int versao = Character.getNumericValue(cbVersao.getValue().charAt(0));
            int ttl;
            try {
                ttl = Integer.parseInt(txtTTL.getText().trim());
                if (ttl < 1)
                    ttl = 1;
            } catch (NumberFormatException ex) {
                ttl = 10;
                txtTTL.setText("10");
            }
            Pacote.tempoSaltoMs = (int) sliderVelocidade.getValue();

            // Limpa as metricas antigas
            lblPacotes.setText("0");
            lblChegados.setText("0");
            consoleEventos.clear();
            lblStatus.setText("Inundacao ativa | Opcao " + versao);

            controller.iniciarSimulacao(origem, destino, versao, ttl);
        });

        btnCarregar.setOnAction(e -> {
            controller.abrirArquivoDialog();
        });

        // Listeners para atualizar os aneis neon em tempo real ao trocar a selecao
        cbOrigem.valueProperty().addListener((obs, oldV, newV) -> desenharTopologia());
        cbDestino.valueProperty().addListener((obs, oldV, newV) -> desenharTopologia());
    }

    /**
     * Listener de Ciclo de Vida do Grafo.
     * Acionado dinamicamente pelo Controller assim que a topologia (arquivo txt) eh
     * relido.
     * 
     * @param totalNos Magnitude do Grafo populado na RAM.
     */
    public void onTopologiaCarregada(int totalNos) {
        if (totalNos == 0)
            return;
        cbOrigem.getItems().clear();
        cbDestino.getItems().clear();
        for (int i = 0; i < totalNos; i++) {
            cbOrigem.getItems().add(i + 1);
            cbDestino.getItems().add(i + 1);
        }
        cbOrigem.setValue(1);
        cbDestino.setValue(totalNos);

        desenharTopologia();
    }

    /**
     * Motor de Renderizacao 2D (Canvas Abstrato).
     * Le os vertices mapeados no Model e traca as coordenadas geometricas da Matriz
     * no componente central, desenhando Bolas (Nos) e Linhas (Arestas/Conexoes).
     */
    public void desenharTopologia() {
        areaDesenho.getChildren().clear();
        No[] nos = controller.getNos();
        int totalNos = controller.getTotalNos();
        if (totalNos == 0 || nos == null)
            return;

        double width = areaDesenho.getWidth();
        double height = areaDesenho.getHeight();
        if (width <= 0)
            width = 500;
        if (height <= 0)
            height = 500;

        double centroX = width / 2.0;
        double centroY = height / 2.0;
        double raioCirculo = Math.min(width, height) / 2.0 - 50;
        if (raioCirculo < 100)
            raioCirculo = 100;

        double anguloPasso = 2 * Math.PI / totalNos;
        this.coords = new double[totalNos][2];

        int selectedOrigem = (cbOrigem.getValue() != null) ? cbOrigem.getValue() - 1 : -1;
        int selectedDestino = (cbDestino.getValue() != null) ? cbDestino.getValue() - 1 : -1;

        for (int i = 0; i < totalNos; i++) {
            coords[i][0] = centroX + raioCirculo * Math.cos(i * anguloPasso - Math.PI / 2);
            coords[i][1] = centroY + raioCirculo * Math.sin(i * anguloPasso - Math.PI / 2);
        }

        for (int i = 0; i < totalNos; i++) {
            No no = nos[i];
            for (int j = 0; j < no.quantidadeVizinhos; j++) {
                Conexao ligacao = no.vizinhos[j];
                int destinoId = ligacao.idDestino;
                if (destinoId > i) {
                    Line linha = new Line(coords[i][0], coords[i][1], coords[destinoId][0], coords[destinoId][1]);
                    linha.setStroke(Color.web("#3b3b5c"));
                    linha.setStrokeWidth(2.5);
                    linha.setStrokeLineCap(StrokeLineCap.ROUND);
                    linha.setOpacity(0.7);
                    areaDesenho.getChildren().add(linha);
                }
            }
        }

        DropShadow sombraNo = new DropShadow();
        sombraNo.setColor(Color.web("#7c3aed", 0.5));
        sombraNo.setRadius(15);
        sombraNo.setSpread(0.2);

        for (int i = 0; i < totalNos; i++) {
            // [ELEMENTO NEON: ANEL DE ORIGEM]
            if (i == selectedOrigem) {
                Circle ring = new Circle(coords[i][0], coords[i][1], 35);
                ring.setFill(Color.TRANSPARENT);
                ring.setStroke(Color.web("#00f2ff")); // Ciano Neon
                ring.setStrokeWidth(3.5);
                DropShadow neonGlow = new DropShadow(25, Color.web("#00f2ff"));
                ring.setEffect(neonGlow);
                areaDesenho.getChildren().add(ring);
            }

            // [ELEMENTO NEON: ANEL DE DESTINO]
            if (i == selectedDestino) {
                Circle ring = new Circle(coords[i][0], coords[i][1], 35);
                ring.setFill(Color.TRANSPARENT);
                ring.setStroke(Color.web("#ff0055")); // Vermelho/Rosa Neon
                ring.setStrokeWidth(3.5);
                DropShadow neonGlow = new DropShadow(25, Color.web("#ff0055"));
                ring.setEffect(neonGlow);
                areaDesenho.getChildren().add(ring);
            }

            Circle c = new Circle(coords[i][0], coords[i][1], 26, COR_NO_FILL);
            c.setStroke(COR_NO_BORDA);
            c.setStrokeWidth(2.5);
            c.setEffect(sombraNo);

            Text t = new Text(coords[i][0] - 5, coords[i][1] + 6, String.valueOf(i + 1));
            t.setFont(Font.font("System", FontWeight.BOLD, 16));
            t.setFill(Color.WHITE);

            areaDesenho.getChildren().addAll(c, t);
        }
    }

    /**
     * Animacao dos pacotes
     * Desenha o vetor direcional deslocando do emissor ao receptor.
     * 
     * @param origemId  Indice do no base da viagem.
     * @param destinoId Indice do no alcancavel da viagem.
     * @param versao    Variante estilistica do design dependendo da Algoritmia
     *                  rodante.
     */
    public void animarPacote(int origemId, int destinoId, int versao) {
        if (this.coords == null || origemId < 0 || destinoId < 0 ||
                origemId >= this.coords.length || destinoId >= this.coords.length)
            return;

        double startX = this.coords[origemId][0];
        double startY = this.coords[origemId][1];
        double endX = this.coords[destinoId][0];
        double endY = this.coords[destinoId][1];

        Color corPacote = Color.web("#f472b6"); // Opcao 1 (Rosa Choque)
        if (versao == 2)
            corPacote = Color.web("#7dd3fc"); // Opcao 2 (Ciano Frio)
        if (versao == 3)
            corPacote = Color.web("#c084fc"); // Opcao 3 (Roxo Vibrante)
        if (versao == 4)
            corPacote = Color.web("#34d399"); // Opcao 4 (Verde Sucesso O(1))

        Polygon pct = new Polygon();
        pct.getPoints().addAll(new Double[] {
                -6.0, -5.0,
                -6.0, 5.0,
                9.0, 0.0
        });
        pct.setFill(corPacote);
        pct.setStroke(Color.web("#ffffff", 0.6));
        pct.setStrokeWidth(1.2);

        DropShadow glowPacote = new DropShadow();
        glowPacote.setColor(corPacote);
        glowPacote.setRadius(12);
        glowPacote.setSpread(0.4);
        pct.setEffect(glowPacote);

        pct.setLayoutX(startX);
        pct.setLayoutY(startY);

        double anguloRad = Math.atan2(endY - startY, endX - startX);
        pct.setRotate(Math.toDegrees(anguloRad));

        areaDesenho.getChildren().add(pct);

        TranslateTransition tt = new TranslateTransition(Duration.millis(Pacote.tempoSaltoMs), pct);
        tt.setToX(endX - startX);
        tt.setToY(endY - startY);
        tt.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(200), pct);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            fade.setOnFinished(ev -> areaDesenho.getChildren().remove(pct));
            fade.play();
        });
        tt.play();
    }

    /** Atualizador Reativo do Mostrador Eletronico de Carga do Sistema (HUD). */
    public void atualizarContadorPacotes(int qtd) {
        lblPacotes.setText(String.valueOf(qtd));
    }

    /** Reativo Ocorrencia: Grava o log Console In-Game do percurso findado. */
    public void registrarChegada(String nomePacote, int qtdChegados) {
        lblChegados.setText(String.valueOf(qtdChegados));
        String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
        consoleEventos.appendText("[" + hora + "] " + nomePacote + " chegou.\n");
    }

    // --- UTILIDADES ESTETICAS ---

    private VBox criarSecao(String tituloSecao) {
        VBox secao = new VBox(6);
        secao.setPadding(new Insets(10));
        secao.setStyle(
                "-fx-background-color: rgba(255,255,255,0.03);" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-border-radius: 8;");
        Label header = new Label(tituloSecao);
        header.setFont(Font.font("System", FontWeight.BOLD, 10));
        header.setTextFill(Color.web(COR_TEXTO_SECUNDARIO));
        secao.getChildren().add(header);
        return secao;
    }

    private Label criarLabel(String texto) {
        Label lbl = new Label(texto);
        lbl.setFont(Font.font("System", FontWeight.NORMAL, 12));
        lbl.setTextFill(Color.web(COR_TEXTO_PRIMARIO));
        return lbl;
    }

    private Button criarBotaoSecundario(String texto) {
        Button btn = new Button(texto);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setFont(Font.font("System", FontWeight.NORMAL, 12));
        btn.setTextFill(Color.web(COR_TEXTO_PRIMARIO));
        btn.setStyle(
                "-fx-background-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 8 12;" +
                        "-fx-cursor: hand;");
        return btn;
    }

    private void estilizarComboBox(ComboBox<Integer> cb) {
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(
                "-fx-background-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-mark-color: " + COR_DESTAQUE_ROXO + ";");
        cb.setButtonCell(criarCelulaEstilizada());
        cb.setCellFactory(list -> criarCelulaEstilizada());
    }

    private void estilizarComboBoxStr(ComboBox<String> cb) {
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle(
                "-fx-background-color: " + COR_BORDA_SUTIL + ";" +
                        "-fx-background-radius: 6;" +
                        "-fx-mark-color: " + COR_DESTAQUE_ROXO + ";");
        cb.setButtonCell(criarCelulaEstilizadaStr());
        cb.setCellFactory(list -> criarCelulaEstilizadaStr());
    }

    private ListCell<Integer> criarCelulaEstilizada() {
        return new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(item));
                    setTextFill(Color.web(COR_DESTAQUE_AZUL));
                    setFont(Font.font("System", FontWeight.BOLD, 13));
                    setStyle("-fx-background-color: " + COR_PAINEL_LATERAL + ";");
                }
            }
        };
    }

    private ListCell<String> criarCelulaEstilizadaStr() {
        return new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setTextFill(Color.web(COR_DESTAQUE_AZUL));
                    setFont(Font.font("System", FontWeight.BOLD, 12));
                    setStyle("-fx-background-color: " + COR_PAINEL_LATERAL + ";");
                }
            }
        };
    }
}
