/* ***************************************************************
* Autor............: Iury Ramos Sodre
* Matricula........: 202310440
* Inicio...........: 16/03/2026
* Ultima alteracao.: 24/03/2026
* Nome.............: NeonFlood Simulator
* Funcao...........: Simulacao de roteamento por inundacao
*************************************************************** */

import controller.SimulacaoControler;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import javafx.scene.image.Image;

// Realiza os imports todos no Principal.java para garantir que a compilacao ocorra sem problemas via terminal 

import view.AppDesign;
import view.TelaInicial;
import model.Conexao;
import model.Pacote;
import model.Rede;
import model.No;
import utils.TabelaHash;

/**
 * Ponto de Inicializacao Global da Maquina Virtual JavaFX.
 * Opera como o Bootloader da aplicacao, instanciando os contextos de Memoria
 * (Controller)
 * e acoplando-os as primitivas graficas do Sistema Operacional (Stage e Scene).
 */
@SuppressWarnings("unused")
public class Principal extends Application {

    /**
     * Ciclo de Vida do JavaFX. Engatilha a Montagem do Padrao MVC.
     * 
     * @param primaryStage Janela Mestra (Window) alocada nativamente pelo SO
     *                     Operacional.
     */
    @Override
    public void start(Stage primaryStage) {

        // Inicializacao do Cerebro Logico (Controller)
        SimulacaoControler controller = new SimulacaoControler();
        controller.setStageContext(primaryStage); // Injecao de Dependencia da Janela

        // Levanta a GUI de Boas-Vindas ancorada ao controller recem incializado.
        view.TelaInicial initScreen = new view.TelaInicial(controller);

        // Renderiza no monitor do usuario.
        Scene scene = new Scene(initScreen.getRoot(), 1100, 700);
        primaryStage.setTitle("NeonFlood Simulator");

        // Icone Global na Taskbar
        File iconFile = new File("view/icon.png");
        if (iconFile.exists()) {
            primaryStage.getIcons().add(new Image(iconFile.toURI().toString()));
        }

        // Aplicacao de Estados
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        // Seguranca Critica de ProcessThreading
        // Intercepta a tentativa nativa de fechar janela e Forca a Parada da Maquina
        // Virtual
        // Previne que as Threads de Inundacao continuem
        // vivas no Backgroud.
        primaryStage.setOnCloseRequest(e -> System.exit(0));
    }

    /**
     * Ponto de Inicio da JVM (Java Main). Aciona a Thread especial reservada pelo
     * FX.
     * 
     * @param args Array de parametros da CLI.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
