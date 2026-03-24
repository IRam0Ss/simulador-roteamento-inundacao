# NeonFlood Simulator

<div align="center">
  <!-- Substitua pelo caminho correto do seu ícone -->
  <img src="view/icon.png" alt="NeonFlood Logo" width="120"/>
</div>

<p align="center">
  <strong>Simulador desktop em Java 8 + JavaFX do algoritmo de roteamento por inundação (Flooding)</strong><br>
  <em>com execução multithread e visualização interativa</em>
</p>

### Simulador em Ação
<div align="center">
  <img src="view/media/gifNeonFlood.gif" alt="Simulador executando" width="720"/>
</div>

---

## 🔍 Sobre

O **NeonFlood Simulator** simula o comportamento do flooding em uma rede representada como grafo.  
Cada "pacote" é modelado como uma **Thread** (`model/Pacote extends Thread`), se propagando entre nós e gerando ramificações, o que permite observar:

- 💥 Crescimento explosivo de mensagens em flooding puro
- 🛡️ Efeitos de regras de contenção (sem retrocesso, TTL e poda por histórico)
- ⚡ Impacto de concorrência (muitas threads atingindo o mesmo nó simultaneamente)
- 📊 Telemetria básica (total de pacotes gerados e pacotes que chegaram ao destino)

---

## ⚙️ Funcionalidades

- **🖥️ UI em JavaFX** com tela inicial (`TelaInicial`) e tela principal (`AppDesign`)
- **📁 Carregamento de topologia** via arquivo `.txt` (padrão e via seletor de arquivo)
- **🔄 Simulação com 4 estratégias** (selecionadas por `versao`):
  - **Opção 1 — Inundação pura**: encaminha para todos os vizinhos
  - **Opção 2 — Sem retrocesso**: bloqueia envio de volta para o nó de onde veio
  - **Opção 3 — TTL**: opção 2 + limite de saltos (`ttl`)
  - **Opção 4 — Hash (visitados)**: poda concorrente por histórico com `utils/TabelaHash`
- **🔢 Contadores thread-safe** com `AtomicInteger`
- **🎨 Atualizações de UI** feitas corretamente via `Platform.runLater(...)`

---

## 📸 Screenshots

### Tela Inicial
<div align="center">
  <img src="view/media/TelaInicialNeonFlood.png" alt="Tela inicial do simulador" width="720"/>
</div>

### Tela Sobre
<div align="center">
  <img src="view/media/telaSobre.png" alt="Tela detalhes do simulador" width="720"/>
</div>

### Tela Principal
<div align="center">
  <img src="view/media/TelaPrincipalNeonFlood.png" alt="Tela principal do simulador" width="720"/>
</div>

---

## 🚀 Como executar

### 📋 Requisitos

- **Java 8 (JDK 8)**
- JavaFX (no Java 8 geralmente já vem integrado)

### 💻 Executar (CLI)

Na raiz do repositório:

```bash
javac Principal.java
java Principal
```

> **Nota:** Dependendo do ambiente, pode ser necessário compilar os arquivos dos pacotes também:

```bash
javac */*.java *.java
java Principal
```

### 🎯 Entry point

**`Principal.java`** (JavaFX `Application`):
- Cria o `SimulacaoControler`
- Injeta `Stage` no controller (`controller.setStageContext(primaryStage)`)
- Inicia a `TelaInicial`
- Ao fechar a janela, força encerramento do processo (`System.exit(0)`) para evitar threads em background

---

## 📄 Formato das topologias (`.txt`)

Arquivos de topologia ficam em `utils/` (ex.: `backbone_20.txt`, `backbone_30.txt`, etc.).

**Formato:**

1. **Primeira linha:** total de nós (termina com `;`)
2. **Demais linhas:** arestas no formato `origem;destino;peso`

**Exemplo (real):**

```txt
30;
1;2;93
2;3;90
3;4;78
4;5;19
...
```

| Campo | Detalhe |
|-------|---------|
| **Separador** | `;` (ponto e vírgula) |
| **Nós** | Inteiros (ex.: `1..N`) |
| **`peso`** | Custo/latência associado à conexão |

---

## 🧠 Estratégias (implementação em `model/Pacote.java`)

A classe `Pacote` é o núcleo da simulação:

- Cada instância é uma **Thread**
- Ao ser criada, incrementa `totalPacotesGerados`
- Anima a UI com `view.animarPacote(de, para, versao)` via `Platform.runLater`
- Ao chegar ao destino, incrementa `totalPacotesChegaram` e registra na UI

### 🔴 Opção 1 — Flooding puro

Encaminha o pacote para **todos os vizinhos**, criando um novo `Pacote` por vizinho (fork de threads).  
É o baseline didático e pode gerar tempestade de broadcast e loops em grafos cíclicos.

### 🟡 Opção 2 — Sem retrocesso

Evita "ping-pong" imediato: não encaminha de volta para `idNoVindoDe`.

### 🟠 Opção 3 — TTL

Mesma regra da opção 2, mas com contador de saltos: se `ttl <= 0`, o pacote morre.  
Cada salto decrementa `ttl - 1`.

### 🟢 Opção 4 — Otimizada com hash de visitados

Aplica **poda por histórico** usando `utils/TabelaHash`:

- Antes de encaminhar, o pacote tenta registrar o nó atual em `Pacote.tabelaVisitadosHash`
- Se o nó já foi registrado, a thread encerra imediatamente (reduz redundância)
- O registro é adequado para concorrência (a estrutura é protegida para evitar corrida)

Isso reduz drasticamente o número de pacotes/threads em topologias com ciclos.

---

## 🧪 Como reproduzir o cenário de teste

Topologia utilizada: **`utils/backbone_20.txt`**

| Opção | Origem | Destino | TTL |
|-------|--------|---------|-----|
| 🔴 Opção 1 — Flooding puro | `1` | `2` | — |
| 🟡 Opção 2 — Sem retrocesso | `1` | `2` | — |
| 🟠 Opção 3 — TTL | `1` | `10` | `5` |
| 🟢 Opção 4 — Hash | `1` | `20` | — |

> **⚠️ Atenção:** a opção 1 pode travar dependendo da topologia e do tempo de salto configurado (`Pacote.tempoSaltoMs`) por conta da explosão de threads. Esse comportamento é **intencional** e faz parte da demonstração didática.

---

## ⚠️ Limitações conhecidas

- **🔴 Opção 1 (flooding puro)** pode travar a aplicação (alto consumo de CPU/memória), especialmente em grafos densos ou com muitos ciclos. Isso é **esperado** e faz parte do objetivo didático de demonstrar a tempestade de broadcast.

- O projeto usa threads por pacote; em cenários grandes, isso pode pressionar o escalonador e a JVM.  
  *(Uma evolução natural seria usar `ExecutorService`/pool de threads, mas isso mudaria o caráter didático do modelo atual.)*

- **🟡 Opção 2 (Sem retrocesso)** pode travar a aplicação (alto consumo de CPU/memória), em grafos densos ou com muitos ciclos. Isso é **esperado** e faz parte do objetivo didático de demonstrar a tempestade de broadcast.



---

## 🏗️ Arquitetura (MVC)

| Camada | Localização | Responsabilidade |
|--------|-------------|------------------|
| **Model** | `model/` | `Rede`, `No`, `Conexao`, `Pacote` — lógica de domínio e simulação |
| **View** | `view/` | `TelaInicial`, `AppDesign` — interface JavaFX |
| **Controller** | `controller/` | `SimulacaoControler` — coordenação entre view e model |
| **Utils** | `utils/` | `TabelaHash`, `GeradorBackbone` — estruturas auxiliares |

---

## 📂 Estrutura do repositório

```text
simulador-roteamento-inundacao/
├── 🚀 Principal.java                    # Entry point da aplicação
├── 📁 controller/
│   └── 🎮 SimulacaoControler.java       # Controlador MVC principal
├── 📁 docs/                             # Documentação e resultados
│   ├── 📄 relatorio_limpo.txt
│   ├── 📊 resultados.txt
│   ├── 📊 resultados_utf8.txt
│   ├── 📄 saida_opcao1.txt
│   ├── 📄 saida_opcao2.txt
│   └── 📁 test/                         # Testes automatizados
│       ├── 🧪 TesteComparativo.java
│       ├── 🧪 TesteInundacao.java
│       └── 🔧 run_tests.ps1
├── 📁 model/                            # Lógica de negócio
│   ├── 🔗 Conexao.java                  # Representa arestas do grafo
│   ├── 🔵 No.java                       # Representa vértices do grafo
│   ├── 📦 Pacote.java                   # Thread de simulação
│   └── 🌐 Rede.java                     # Grafo principal
├── 📁 utils/                            # Utilitários e dados
│   ├── 🔧 GeradorBackbone.java          # Gerador de topologias
│   ├── 🗂️ TabelaHash.java               # Hash table customizada
│   ├── 📄 backbone.txt                  # Topologia padrão
│   ├── 📄 backbone_20.txt               # Topologia 20 nós
│   ├── 📄 backbone_30.txt               # Topologia 30 nós
│   ├── 📄 backbone_50.txt               # Topologia 50 nós
│   └── 📄 backbone_60.txt               # Topologia 60 nós
└── 📁 view/                             # Interface gráfica
    ├── 🎨 AppDesign.java                # Tela principal do simulador
    ├── 🏠 TelaInicial.java              # Tela de boas-vindas
    └── 🖼️ icon.png                      # Ícone da aplicação
```

---

## 📈 Resultados e Análise

Os resultados das simulações e análises comparativas estão disponíveis em:

| Arquivo | Conteúdo |
|---------|----------|
| `docs/resultados.txt` | Métricas de performance |
| `docs/saida_opcao1.txt` | Log detalhado da opção 1 |
| `docs/saida_opcao2.txt` | Log detalhado da opção 2 |
| `docs/relatorio_limpo.txt` | Relatório técnico completo |

### 🧪 Testes Automatizados

Execute os testes na pasta `docs/test/`:

```bash
cd docs/test/
javac *.java
java TesteComparativo
java TesteInundacao
```

Ou use o script PowerShell:

```powershell
./run_tests.ps1
```

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Versão | Uso |
|------------|--------|-----|
| **Java** | 8+ | Linguagem principal |
| **JavaFX** | 8+ | Interface gráfica |
| **Threads** | Nativo | Simulação concorrente |
| **AtomicInteger** | `java.util.concurrent` | Contadores thread-safe |

---

## 🤝 Contribuições

Contribuições são bem-vindas! Para contribuir:

1. Fork o projeto
2. Crie sua feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

---

## 👤 Autor

<div align="center">
  <a href="https://github.com/iram0ss">
    <img src="https://github.com/iram0ss.png" width="100px;" style="border-radius:50%" alt="Iram"/>
    <br/>
    <sub><b>Iram</b></sub>
  </a>
  <br/><br/>
  <p>Desenvolvido com ❤️ por <strong><a href="https://github.com/iram0ss">@iram0ss</a></strong></p>
</div>

---

<div align="center">
  <sub>⭐ Se este projeto te ajudou, considere dar uma estrela!</sub>
</div>
