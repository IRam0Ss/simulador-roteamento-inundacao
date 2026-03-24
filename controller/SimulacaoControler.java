package controller;

import model.Pacote;
import model.Rede;
import model.No;
import view.AppDesign;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

/**
 * Orquestrador MVC Principal da Aplicação.
 * Age como Ponte Abstrata blindada conectando os disparos visuais (Cliques na GUI JavaFX)
 * aos processamentos Multithread do domínio da Aplicação (model).
 */
public class SimulacaoControler {

    /** Estado Local: Cópia ativa instanciada em RAM do arquivo Topológico atual. */
    private Rede rede;
    
    /** Injeção View: Passarela bi-direcional para que o JavaFX ouça os pacotes em segundo plano. */
    private AppDesign view;
    
    /** Controle de Janela Nativa OS (Fullscreen, Minimizados e Transições) */
    private Stage stage;
    
    /** Ponteiro Físico do ultimo Backbone manuseado na sessão. */
    private String caminhoAtivo = "utils/backbone.txt";

    /**
     * Boot inicial do Controlador do Estado.
     * Previne NullPointerExceptions engatilhando uma Estrutura 'Rede' virtualmente vazia por padrão.
     */
    public SimulacaoControler() {
        this.rede = new Rede();
    }
    
    /**
     * Atualiza dinamicamente a interface-alvo que irá escutar os callbacks da simulação.
     * @param view A cena visual gráfica injetada.
     */
    public void setViewContext(AppDesign view) {
        this.view = view;
    }
    
    /**
     * Instala o Stage primário nativo do S.O. na alçada do controller.
     * @param stage O palco nativo da Janela Windows.
     */
    public void setStageContext(Stage stage) {
        this.stage = stage;
    }
    
    /**
     * Transição de Cena Lógica [Tela Inicial -> Simulador Vivo].
     * Engaveta a tela estática e constrói o AppDesign (Grafo Interativo),
     * repassando o controle para a física gráfica do Grafo.
     */
    public void irParaSimulacao() {
        AppDesign design = new AppDesign(this);
        this.setViewContext(design);
        
        // Memória de UX: Resgata se o usuário estava no F11 (Maximized) e mantém transiente
        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(design.getRoot());
        this.stage.setMaximized(wasMaximized); 
        
        // Autoload do arquivo Default
        this.abrirArquivoPadrao();
    }
    
    /**
     * Transição de Cena Inversa (Soft-Reset).
     * Purga a memória de renderização da simulação e recua para a Splash Menu Inicial.
     */
    public void voltarTelaInicial() {
        view.TelaInicial initScreen = new view.TelaInicial(this);
        
        boolean wasMaximized = this.stage.isMaximized();
        this.stage.getScene().setRoot(initScreen.getRoot());
        this.stage.setMaximized(wasMaximized);
    }
    
    /**
     * Força a releitura Síncrona (Blocking-IO) de um arquivo `.txt` contendo malha.
     * Reinicializa todos os Arrays de adjacências limpando o estado global do Model.
     * 
     * @param pathArquivo Diretório URI (Relativo ou Absoluto) do txt fonte.
     */
    public void carregarRede(String pathArquivo) {
        this.rede = new Rede();
        this.rede.carregarMapa(pathArquivo);
    }
    
    /**
     * Subrotina visual ativada pelo botão de Upload do usuário.
     * Aciona as DLLs do Explorer (Windows UI) suspendendo o thread até o arquivo ser validado.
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
     * Hot-Reload: Recarrega rapidamente o buffer do TXT que já está no CaminhoAtivo.
     * Útil quando o usuário modifica parâmetros na UI e o backend precisa purpurinar
     * as referências velhas que estavam voando na tela.
     */
    public void abrirArquivoPadrao() {
        carregarRede(caminhoAtivo);
        if (view != null) {
            view.onTopologiaCarregada(getTotalNos());
        }
    }
    
    /**
     * Getter Abstrato (Isolamento Arquitetural)
     * @return Vetor bruto de todos os nós em RAM sem precisar expôr a classe Rede.
     */
    public No[] getNos() {
        return this.rede.getNos();
    }
    
    /**
     * @return A contagem escalonada provinda pós-leitura do Header do bloco de Backbone.
     */
    public int getTotalNos() {
        return this.rede.getTotalNos();
    }

    /**
     * Cérebro Operacional de Disparo (Big-Bang da Simulação).
     * Estoura o balão limpando vestígios anteriores e enraíza o pacote nº 0 no motor multithread.
     * 
     * @param origem  Ondulação epicentro iniciante da Transmissão Dinâmica.
     * @param destino Terminação a ser caçada durante Inundação Lógica.
     * @param versao  (1=Pura|2=S-Retrocesso|3=TTL|4=Hash Exclusivo) Seleção Algorítmica da Interface.
     * @param ttl     Capacidade de pulos máximos do Hub permitidos. (Efetivo somente Opção 3)
     */
    public void iniciarSimulacao(int origem, int destino, int versao, int ttl) {
        // [1]: Hot-Reload do Grafo Matriz Puro. Zero referências viciadas.
        carregarRede(caminhoAtivo); 
        
        // [2]: Reset de Atomics Contadores ConcurrentLockFree
        Pacote.totalPacotesGerados.set(0); 
        Pacote.totalPacotesChegaram.set(0);
        
        // [3]: Expurgar sujeiras da Hash Customizada nativa providenciando GC.
        Pacote.tabelaVisitadosHash.limpar();

        // 🚀 O Motor de Ignição: Pacote Primórdial 
        // VindoDe = -1 simboliza 'Deus ex machina' da origem zero. 
        Pacote pacoteGenese = new Pacote(
            this.rede, origem, destino, origem, -1, ttl, versao, view
        );
        
        // Cede a autonomia ao Sistema Operacional. Ele virou uma sub-Thread autônoma.
        pacoteGenese.start();
    }
}
