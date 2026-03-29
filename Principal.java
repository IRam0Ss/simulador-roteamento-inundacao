/* ***************************************************************
* Autor............: Iury Ramos Sodre
* Matricula........: 202310440
* Inicio...........: 16/03/2026
* Ultima alteracao.: 29/03/2026
* Nome.............: NeonFlood Simulator
* Funcao...........: Simulacao de roteamento por inundacao
*************************************************************** */

import controller.SimulacaoControler;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import javafx.scene.image.Image;

// Imports centralizados aqui para garantir compilacao correta via terminal
import view.AppDesign;
import view.TelaInicial;
import model.Conexao;
import model.Pacote;
import model.Rede;
import model.No;
import utils.TabelaHash;

/**
 * Ponto de entrada da aplicacao JavaFX.
 * Inicializa o controller, monta a cena inicial e configura a janela principal.
 */
@SuppressWarnings("unused")
public class Principal extends Application {

    /**
     * Metodo chamado pelo JavaFX para montar a aplicacao.
     * Segue o padrao MVC: cria o controller primeiro, depois a view.
     *
     * @param primaryStage Janela principal alocada pelo JavaFX.
     */
    @Override
    public void start(Stage primaryStage) {

        SimulacaoControler controller = new SimulacaoControler();
        controller.setStageContext(primaryStage);

        // Tela de boas-vindas vinculada ao controller
        view.TelaInicial initScreen = new view.TelaInicial(controller);

        Scene scene = new Scene(initScreen.getRoot(), 1100, 700);
        primaryStage.setTitle("NeonFlood Simulator");

        // Icone na barra de tarefas
        File iconFile = new File("view/icon.png");
        if (iconFile.exists()) {
            primaryStage.getIcons().add(new Image(iconFile.toURI().toString()));
        }

        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        // Ao fechar a janela, forca o encerramento da JVM para matar todas as threads
        // de simulacao que possam estar rodando em background
        primaryStage.setOnCloseRequest(e -> System.exit(0));
    }

    /**
     * Ponto de entrada da JVM. Delega para o mecanismo de boot do JavaFX.
     *
     * @param args Argumentos da linha de comando (nao utilizados).
     */
    public static void main(String[] args) {
        launch(args);
    }
}
