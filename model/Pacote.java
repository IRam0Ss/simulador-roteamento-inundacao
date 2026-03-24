package model;

import utils.TabelaHash;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.application.Platform;
import view.AppDesign;

/**
 * Entidade central do Roteamento por Inundação.
 * Representa a unidade encapsulada de dados (Datagrama/Frame) que trafega fisicamente pela rede.
 * 
 * <p><strong>Restrição Arquitetural:</strong> Cada instância desta classe DEVE operar como um processo
 * isolado do SO (Thread). O roteamento ramifica as Threads nativamente para simular a explosão física
 * de caminhos paralelos na Inundação de Grafo.</p>
 */
public class Pacote extends Thread {
    
    /** Metadado: Identidade de origem da transmissão inicial. */
    private int idOrigem;
    
    /** Metadado: Alvo final do roteamento na topologia. */
    private int idDestino;
    
    /** Estado de Rota: Roteador físico na qual este pacote está alocado atualmente num dado momento(t). */
    private int idNoAtual;
    
    /** Estado de Rota: Hub anterior imediato. Crucial para prevenir ping-pong na Inundação 2 e 3. */
    private int idNoVindoDe; 
    
    /** Time-To-Live (Sobrevivência): Contador de expiração decrementado a cada salto. */
    private int ttl;
    
    /** Metadado Escopo de Algoritmo: Modificador que define a regra operacional (1, 2, 3 ou 4). */
    private int versaoAlgoritmo;
    
    /** Ponteiro Global: Acesso somente-leitura à topologia da rede (Sem locks físicos). */
    private Rede rede; 

    /** Telemetria Thread-Safe: Contagem absoluta de pacotes despachados (Locks O(1) granulares vía CAS). */
    public static AtomicInteger totalPacotesGerados = new AtomicInteger(0);
    
    /** Telemetria Thread-Safe: Contagem absoluta de clones enraizados no destino alvo. */
    public static AtomicInteger totalPacotesChegaram = new AtomicInteger(0);
    
    /** 
     * Engenharia Avançada (Opção 4): Hash set estático projetado manualmente. 
     * Blindado com Synchronized para prevenir corrida de dados (Data Race) em O(1), permitindo o descarte imediato.
     */
    public static TabelaHash tabelaVisitadosHash = new TabelaHash(97);
    
    /** Modificador de Simulação Dinâmico: Escala térmica (em MS) ligada aos Sliders da GUI para ditar fôlego. */
    public static int tempoSaltoMs = 500;
    
    /** Hook Assíncrono GUI: Inversão de controle para despachar repinturas JavaFX sem bloquear o Model. */
    private AppDesign view; 

    /**
     * Construção de um Frame/Datagrama de Inundação.
     * Incrementa automaticamente o censo demográfico (Telemetria) ao Instanciar.
     * 
     * @param rede            Topologia residente atual (Read-only ptr).
     * @param origem          Sede Inicial absoluta.
     * @param destino         Terminal absoluto da transmissão.
     * @param atual           Gateway de Hop atual do pacote.
     * @param vindoDe         Retrocesso Gateway anterior (Pode ser -1 caso pacote Primordial).
     * @param ttl             Métrica Custo vital restante (Hop Limit).
     * @param versaoAlgoritmo Perfil tático (1=Pura, 2=S/Retorno, 3=TTL, 4=Customizada Hash).
     * @param view            Ponteiro de Callback para animações Desktop.
     */
    public Pacote(Rede rede, int origem, int destino, int atual, int vindoDe, int ttl, int versaoAlgoritmo, AppDesign view) {
        this.rede = rede;
        this.idOrigem = origem;
        this.idDestino = destino;
        this.idNoAtual = atual;
        this.idNoVindoDe = vindoDe;
        this.ttl = ttl;
        this.versaoAlgoritmo = versaoAlgoritmo;
        this.view = view;
        
        // Custo amortizado em O(1). IncrementAndGet é um Lock-free CAS (Compare-And-Swap) no Hardware
        int totalAtualizado = totalPacotesGerados.incrementAndGet(); 
        
        // Deferir o IO da placa de vídeo pro Contexto Principal (Evita "Not on FX Application Thread")
        if (this.view != null) {
            Platform.runLater(() -> {
                this.view.atualizarContadorPacotes(totalAtualizado);
            });
        }
    }

    /**
     * Ciclo de Vida Independente (Runnable).
     * Determina a inércia animada de I/O em tela e coordena a Lógica Funcional baseada no tipo Algorítmico do Hop.
     */
    @Override
    public void run() {
        // [Fase de Propagação Visual] Efeito Cinematográfico no JavaFX delegando pintura em 60fps
        if (this.view != null && this.idNoVindoDe != -1) {
            final int de = this.idNoVindoDe;
            final int para = this.idNoAtual;
            final int ver = this.versaoAlgoritmo;
            Platform.runLater(() -> this.view.animarPacote(de, para, ver));
        }

        try {
            // [Simulação de Banda/Físico] Restição da velocidade da luz baseada em Sliders
            Thread.sleep(tempoSaltoMs); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // [Fase Finalizadora: Análise de Alvo] Avaliação se nós somos a cópia que chegou no Destino.
        if (this.idNoAtual == this.idDestino) {
            
            // Avaliação Categórica da Opção 4: Se o destino jé recebeu meu clone, DESTRUA a thread, evitando Lixo Final.
            if (this.versaoAlgoritmo == 4 && !tabelaVisitadosHash.adicionar(this.idNoAtual)) {
                return; // Corta redundância na Raiz do Destino
            }
            
            int qtdChegados = totalPacotesChegaram.incrementAndGet();
            System.out.println(">>> SUCESSO! Pacote " + this.getName() 
                + " alcancou o destino (No " + this.idDestino + "). Total gerados: " 
                + totalPacotesGerados.get() + " | Chegaram: " + qtdChegados);
                
            // Transcreve Conquista para a Interface Gráfica na Pipeline Nativa do Node
            if (this.view != null) {
                Platform.runLater(() -> this.view.registrarChegada(this.getName(), qtdChegados));
            }
            
            return; // Encerro o Lifecycle pacatamente. Zero Overhead póstumo.
        }

        // [Fase Forwarding: Roteio Intermédio] Se sou só um nó no caminho, despacho avante!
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
                System.err.println("Pacote.java: Dialeto de Operação Inválido ou Corrompido -> " + this.versaoAlgoritmo);
        }
    }

    /**
     * [ALGORITMO 1]: Inundação Pura Clássica (Didática Universitaria).
     * O Roteador copia o Frame e o deflete irracionalmente para TODAS interfaces interligadas dele.
     * Resulta em Tormentas de Broadcast em Anéis feios (Loop Exponencial).
     * 
     * @param noAtual Nó base que está invocando as saídas físicas.
     */
    private void inundacaoPura(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];
            
            // Duplicação física O(n) do pacote para todas as vertentes
            Pacote novoPacote = new Pacote(
                this.rede,                 
                this.idOrigem,             
                this.idDestino,            
                ligacao.idDestino,         
                this.idNoAtual,            
                this.ttl,                  
                this.versaoAlgoritmo,      
                this.view                  
            );
            
            novoPacote.start(); // Concede ProcessTime Ocupante do SO (Thread Forks)
        }
    }

    /**
     * [ALGORITMO 2]: Inundação Seletiva Sem Regresso (No Ping-Pong Backtracking).
     * Razoável melhora. Filtra a placa de interface De Entrada, garantindo que o pacote não rebata 
     * como um espelho direto para quem acabou de expedir a mensagem. Ainda falha muito em Topologias Malha.
     * 
     * @param noAtual Nó base operante do Despacho.
     */
    private void inundacaoSemRetrocesso(No noAtual) {
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];
            
            // Regra Primária 2: Bloqueie a emissão se DestinoFísico == QuemMeMandou(Porta Origem)
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                    this.rede,                 
                    this.idOrigem,             
                    this.idDestino,            
                    ligacao.idDestino,         
                    this.idNoAtual,            
                    this.ttl,                  
                    this.versaoAlgoritmo,      
                    this.view
                );
                novoPacote.start();
            }
        }
    }

    /**
     * [ALGORITMO 3]: Inundação Blindada Temporalmente (Ping-Pong Bloqueado + Time-To-Live).
     * Herda os escudos da Etapa 2 e injeta a mecânica "Morte Certeira" se os saltos baterem no Zero (0).
     * Sobrevive na Prática graças a prevenção Global de Memory Leaks a longo prazo, mas gera sobrecarga aguda local.
     */
    private void inundacaoComTTL(No noAtual) {
        // [Filtro 3 Clássico]: Cortador de Corda
        if (this.ttl <= 0) {
            return;
        }

        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];
            
            // Bloqueio do Split-Horizon Reverso
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                    this.rede,                 
                    this.idOrigem,             
                    this.idDestino,            
                    ligacao.idDestino,         
                    this.idNoAtual,            
                    this.ttl - 1, // Decay Linear: Morte lenta e irreversível              
                    this.versaoAlgoritmo,       
                    this.view
                );
                novoPacote.start();
            }
        }
    }

    /**
     * [ALGORITMO 4 VIP]: Busca Otimizada Customizada (Grafo Guiado Pela Memória O(1)).
     * Exclusividade Projetizada em Arquitetura. Ao invéz de deixar instâncias correrem cegas como Cães Guia,
     * foi provisionado um Bloco Assíncrono com Hash. Threads trocam mensagens "Eu já bati nessa porta".
     * Desintegra as Tormentas, operando como o Perfeito de um Djikstra Linear Limitado O(E).
     */
    private void inundacaoOtimizadaHash(No noAtual) {
        // Filtro Atômico 4: Verifico se Alguém neste 1ns milissegundo acessou esse nó simultaneamente
        // TabelaHash.adicionar() tem a trava lock na matriz, se falso, significa "Tarde Demais, Irmão". Morra.
        if (!tabelaVisitadosHash.adicionar(this.idNoAtual)) {
            return; 
        }
        
        // Se sobreviver a Checagem Central de Ineditismo, então sou o Primeiro Mestre neste Nó.
        // Distribuo normalmente prosseguindo a busca linear.
        for (int i = 0; i < noAtual.quantidadeVizinhos; i++) {
            Conexao ligacao = noAtual.vizinhos[i];
            
            // Double Check do Ping-Pong pra poupar processamento
            if (ligacao.idDestino != this.idNoVindoDe) {
                Pacote novoPacote = new Pacote(
                    this.rede,                 
                    this.idOrigem,             
                    this.idDestino,            
                    ligacao.idDestino,         
                    this.idNoAtual,            
                    this.ttl,              
                    this.versaoAlgoritmo,       
                    this.view
                );
                
                novoPacote.start();
            }
        }
    }
}
