import controller.SimulacaoControler;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.File;
import javafx.scene.image.Image;

/**
 * Ponto de Inicialização Global da Máquina Virtual JavaFX.
 * Opera como o Bootloader da aplicação, instanciando os contextos de Memória (Controller)
 * e acoplando-os as primitivas gráficas do Sistema Operacional (Stage e Scene).
 */
public class Principal extends Application {

    /**
     * Ciclo de Vida do JavaFX. Engatilha a Montagem do Padrão MVC.
     * 
     * @param primaryStage Janela Mestra (Window) alocada nativamente pelo SO Operacional.
     */
    @Override
    public void start(Stage primaryStage) {
        
        // Inicialização do Cérebro Lógico (Controller) - Regras de Negócio e I/O de Discos
        SimulacaoControler controller = new SimulacaoControler();
        controller.setStageContext(primaryStage); // Injeção de Dependencia da Janela

        // Levanta a GUI de Boas-Vindas ancorada ao controller recém incializado.
        view.TelaInicial initScreen = new view.TelaInicial(controller);

        // Renderiza no monitor do usuário. Configurado para aspect-ratio responsivo 1100x700
        Scene scene = new Scene(initScreen.getRoot(), 1100, 700);
        primaryStage.setTitle("NeonFlood Simulator");

        // Assinatura Visual: Ícone Global na Taskbar
        File iconFile = new File("view/icon.png");
        if (iconFile.exists()) {
            primaryStage.getIcons().add(new Image(iconFile.toURI().toString()));
        }

        // Aplicação de Estados
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();

        // 🛡️ Segurança Crítica de ProcessThreading
        // Intercepta a tentativa nativa de fechar janela e Força a Parada da Máquina Virtual
        // Previne vazamento (Memory Leak) em que as Threads de Inundação continuam vivas no Backgroud.
        primaryStage.setOnCloseRequest(e -> System.exit(0));
    }

    /**
     * Ponto de Início da JVM (Java Main). Aciona a Thread especial reservada pelo FX.
     * @param args Array de parâmetros da CLI.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
