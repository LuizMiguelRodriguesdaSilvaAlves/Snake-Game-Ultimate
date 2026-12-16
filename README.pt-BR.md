# Snake Game Ultimate

**English version:** [Read the original documentation in English](README.md)

Um jogo da cobrinha expandido, desenvolvido em Java e Swing. O projeto tem como foco o design orientado a objetos, regras de jogo modulares, contratos reutilizáveis para modos de jogo, elementos visuais personalizáveis e recordes independentes.

[![Licença: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

## Funcionalidades

- Interface desktop em Java Swing, com controles pelo teclado e HUD dedicado à sessão.
- Dez modos de jogo padrão e cinco modos exclusivos desbloqueados pelo Código Konami.
- O modo Chaos pode combinar até treze modos compatíveis, entre padrão e exclusivos; Boss Rush permanece como um desafio independente.
- Multiplayer em LAN para até quatro jogadores, com votação por maioria para selecionar o modo e voto de desempate do anfitrião.
- Skins personalizadas para a cobrinha e temas visuais.
- Recordes independentes para cada modo.
- Contrato modular `GameMode`, que permite adicionar novas mecânicas sem transformar o painel do jogo em uma coleção de condicionais específicas para cada modo.
- Combate do Boss Rush com quatro guardiões distintos, ataques telegrafados, disparos com energia limitada, vidas e ciclos de dificuldade crescente.
- O dano de explosões no Minefield remove tanto pontos da pontuação quanto a quantidade correspondente de segmentos da cauda da cobrinha.

## Modos de jogo padrão

| Modo | Descrição |
|---|---|
| Normal | Regras clássicas de Snake. Colete frutas, cresça e evite colisões. |
| Minefield | Minas aparecem durante a partida. Quando o jogador está na identidade de cobrinha, uma mina surge a cada posicionamento regular de fruta; na identidade de fruta perseguida, de uma a cinco minas aparecem a cada dez pontos. Quando combinado com Run & Gun, cada inimigo-fruta derrotado também cria uma onda aleatória de uma a cinco minas. A distribuição das minas evita paredes e obstáculos selecionados, e uma mina acionada é fatal para o jogador na identidade de fruta perseguida. |
| Portal | Ao coletar uma fruta, a cobrinha inteira é teleportada para uma posição segura. |
| Reverse | O jogador assume a identidade de uma fruta perseguida por cobras controladas pela IA. |
| Progressive Speed | O jogo fica mais rápido conforme a pontuação aumenta. |
| Mirrored Controls | Os comandos direcionais são espelhados para a direção oposta. |
| Obstacle Maze | Blocos estáticos são distribuídos pelo tabuleiro. |
| Wraparound | Ao sair por uma das extremidades do tabuleiro, a cobrinha reaparece pela extremidade oposta. |
| Combo | Coletas consecutivas de frutas concedem bônus de pontuação progressivamente maiores. |
| Golden Fruit | Uma fruta bônus aparece periodicamente e concede pontos e crescimento extras. |

## Modos secretos

Digite a sequência a seguir enquanto o menu principal estiver em foco para abrir o seletor de modos secretos:

`Up, Up, Down, Down, Left, Right, Left, Right, B, A`

| Modo | Descrição |
|---|---|
| Chaos | Ativa aleatoriamente de zero a treze modos compatíveis distintos (dez modos padrão, além de Run & Gun, Time Attack e Glitch); Boss Rush e outra instância de Chaos não são permitidos. |
| Run & Gun | Pressione `Space` para atirar em frutas hostis. Os oponentes-fruta desviam do jogador e também atiram de volta. |
| Boss Rush | Derrote quatro guardiões únicos usando disparos com energia limitada enquanto desvia de investidas telegrafadas, feixes elétricos, minas e ataques de vazio. A sequência recomeça com dificuldade aumentada. |
| Time Attack | Colete o máximo de frutas possível antes que o cronômetro de 90 segundos termine. |
| Glitch | Os controles direcionais giram periodicamente em incrementos aleatórios de 90 graus. |

### Regras do Chaos

Quando Chaos é selecionado, o jogador escolhe uma intensidade de 0 a 13. O valor zero ativa a experiência base do modo Normal; valores de 1 a 13 selecionam aleatoriamente essa quantidade de modos distintos e compatíveis a partir do conjunto de treze opções (os dez modos padrão, além de Run & Gun, Time Attack e Glitch). Boss Rush e instâncias aninhadas de Chaos são excluídos.

Se Normal e Reverse forem selecionados juntos, a ordem relativa de execução entre eles é definida aleatoriamente, com 50% de chance para cada possibilidade. O primeiro modo na ordem de composição determina se a rodada utilizará comida convencional e se o jogador será representado como uma cobrinha ou como a fruta perseguida.

Se Minefield for selecionado enquanto Reverse estabelece a identidade de fruta perseguida, Minefield gera de uma a cinco minas aleatórias a cada marco de dez pontos. Tocar em uma delas encerra a rodada com a exceção `MinaExplodiuException`.

Quando Minefield e Run & Gun estão ativos simultaneamente no Chaos, cada fruta hostil destruída por um projétil do jogador gera uma onda aleatória de uma a cinco minas após a recompensa de 10 pontos. Se Reverse também estabelecer a identidade de fruta perseguida, Minefield utiliza o tratamento já existente de marcos de dez pontos para essa eliminação; assim, a mesma derrota nunca gera duas ondas de minas.

Quando Golden Fruit está ativo, sua fruta bônus só pode aparecer em uma célula interna livre: ela nunca surge nas paredes externas do tabuleiro, sobre a cobrinha, sobre a fruta comum ou dentro de um obstáculo adicionado por outro modo selecionado.

Quando Portal e Obstacle Maze estão ativos simultaneamente, Portal verifica o destino de cada segmento da cobrinha deslocada em relação ao mapa combinado de obstáculos. A cobrinha só é teleportada para uma área interna completamente livre, mantendo todo o corpo afastado das paredes, dos obstáculos e da fruta reposicionada.

### Regras de compatibilidade do Chaos

Chaos pode selecionar os dez modos padrão e três modos exclusivos compatíveis: Run & Gun, Time Attack e Glitch. Ele nunca seleciona Boss Rush nem outra instância de Chaos.

Se Normal vier antes de Reverse na ordem de composição, Reverse será completamente suprimido, incluindo suas atualizações de IA e renderização. Dessa forma, o jogador permanece como cobrinha e não é perseguido pelos inimigos de Reverse.

Golden Fruit possui uma regra explícita de identidade de cobrinha: sempre que Golden Fruit for selecionado, Reverse será suprimido independentemente da ordem de seleção, a comida convencional continuará disponível e o jogador nunca será representado como a fruta perseguida.

Se Reverse for selecionado sem que Golden Fruit ou Normal tenha prioridade, o jogador se tornará a fruta perseguida e Reverse ficará ativo. Run & Gun pode coexistir com Reverse: as frutas hostis de Run & Gun continuam mirando no alvo do jogador enquanto as cobras de Reverse perseguem esse mesmo alvo.

### Regras do Run & Gun

- Utilize as setas do teclado ou `W`, `A`, `S`, `D` para se movimentar.
- Pressione `Space` para disparar um projétil na direção atual do movimento.
- Os oponentes-fruta hostis se movimentam para desviar da cobrinha e disparam periodicamente projéteis direcionados.
- Dois projéteis são removidos quando colidem na mesma célula ou cruzam seus trajetos durante um ciclo de movimento.
- Um projétil do jogador destrói um oponente-fruta e concede 10 pontos. Um projétil inimigo que atinge a cobrinha encerra a rodada.

### Regras do Boss Rush

- Enfrente quatro guardiões em sequência: Crimson Hunter, Volt Sentinel, Rift Bomber e Void Sovereign.
- Comece com três vidas e duas cargas de energia. O limite é de três cargas.
- Pressione `Space` para disparar na direção atual da cobrinha. Cada disparo consome uma carga; coletar uma fruta comum restaura uma carga.
- Os chefes possuem barras de vida e padrões de ataque individuais. Trilhas de investida vermelhas, faixas de feixes azuis, minas roxas temporizadas e o marcador de teleporte do Void Sovereign avisam o jogador antes da execução dos ataques.
- Sofrer dano remove uma vida e concede uma breve janela de invulnerabilidade. Derrotar um guardião concede cinco pontos, restaura até uma vida e uma carga de energia.
- Derrotar os quatro guardiões inicia um ciclo mais rápido, com chefes mais difíceis. Concluir um ciclo concede dez pontos adicionais.

## Controles

- Movimentação: setas do teclado ou `W`, `A`, `S`, `D`.
- Disparo no Run & Gun: `Space`.
- Disparo no Boss Rush: `Space`.
- Reiniciar após a tela de fim de jogo: selecione **Play Again**.

## Multiplayer em LAN

O subsistema multiplayer em LAN oferece suporte a até quatro jogadores (um anfitrião e até três clientes). Os jogadores votam em um de quatro conjuntos de regras para o multiplayer: Classic, Combo, Progressive Speed ou Wraparound. Todos os jogadores conectados precisam votar antes que o anfitrião possa iniciar a partida. O conjunto de regras com mais votos vence; em caso de empate, o voto do anfitrião define o resultado.

Cada computador carrega suas próprias cores salvas para a cabeça, o corpo e o contorno da cobrinha e envia somente esses valores RGB durante a negociação inicial do lobby. O anfitrião executa a simulação autoritativa da partida e transmite snapshots do tabuleiro aos clientes conectados.

O protocolo limita o tamanho das mensagens e aplica um tempo limite de cinco segundos para conexão e handshake. Reverse, Boss Rush e Run & Gun são intencionalmente excluídos, pois suas mecânicas atuais pressupõem a existência de uma única entidade controlada pelo jogador.

O modo LAN não possui autenticação de jogadores nem criptografia de transporte e foi desenvolvido para uso somente em redes locais confiáveis.

## Estrutura do projeto

O repositório é organizado por responsabilidade. A árvore abaixo destaca os diretórios versionados e os pacotes de código-fonte utilizados pela aplicação.

```text
Snake-Game-Ultimate/
├── .github/
│   └── workflows/
│       └── java-ci.yml
├── .classpath
├── .settings/
│   ├── org.eclipse.core.resources.prefs
│   └── org.eclipse.jdt.core.prefs
├── docs/
│   ├── CODE_DOCUMENTATION.md
│   └── PROJECT_AUDIT.md
├── scripts/
│   └── test.sh
├── src/
│   ├── configuracoes/
│   │   └── GameConfig.java
│   ├── configuracoesGerais/
│   │   ├── TemaVisual.java
│   │   └── Temas.java
│   ├── customizacao/
│   │   └── UserSettings.java
│   ├── exceptions/
│   │   ├── BossRushException.java
│   │   ├── CampoMinadoException.java
│   │   ├── ChaosModeException.java
│   │   ├── ComboModeException.java
│   │   ├── CorInvalidaException.java
│   │   ├── CobraPersonalizacaoException.java
│   │   ├── FoodGenerationException.java
│   │   ├── GameInitializationException.java
│   │   ├── GameModeException.java
│   │   ├── GlitchModeException.java
│   │   ├── GoldenFruitException.java
│   │   ├── HighScorePersistenceException.java
│   │   ├── KonamiCodeException.java
│   │   ├── MenuNavigationException.java
│   │   ├── MinaExplodiuException.java
│   │   ├── MirroredControlsException.java
│   │   ├── MultiplayerConnectionException.java
│   │   ├── MultiplayerException.java
│   │   ├── MultiplayerLobbyException.java
│   │   ├── MultiplayerProtocolException.java
│   │   ├── MovementException.java
│   │   ├── NoWallsException.java
│   │   ├── ObstacleModeException.java
│   │   ├── PortalException.java
│   │   ├── ReversoException.java
│   │   ├── RunAndGunException.java
│   │   ├── ScoreException.java
│   │   ├── SnakeCustomizationException.java
│   │   ├── SpeedModeException.java
│   │   ├── StateValidationException.java
│   │   ├── TemaInvalidoException.java
│   │   ├── TemaNaoEncontradoException.java
│   │   ├── TemaNuloException.java
│   │   └── TimeAttackException.java
│   ├── extras/
│   │   └── TelaExtras.java
│   ├── modosDeJogo/
│   │   ├── CampoMinadoCell.java
│   │   ├── CompositeGameMode.java
│   │   ├── GameMode.java
│   │   ├── GameModeContext.java
│   │   ├── GameModeRegistry.java
│   │   ├── GameModeType.java
│   │   ├── ModoBossRush.java
│   │   ├── ModoCaos.java
│   │   ├── ModoCampoMinado.java
│   │   ├── ModoCombo.java
│   │   ├── ModoContrarrelogio.java
│   │   ├── ModoEspelho.java
│   │   ├── ModoFrutaDourada.java
│   │   ├── ModoGlitch.java
│   │   ├── ModoObstaculos.java
│   │   ├── ModoPadrao.java
│   │   ├── ModoPortal.java
│   │   ├── ModoReverso.java
│   │   ├── ModoRunGun.java
│   │   ├── ModoSemParedes.java
│   │   └── ModoVelocidade.java
│   ├── multiplayer/
│   │   ├── LanClient.java
│   │   ├── LanServer.java
│   │   ├── MultiplayerGamePanel.java
│   │   ├── MultiplayerLobbyPanel.java
│   │   ├── MultiplayerMenuPanel.java
│   │   ├── MultiplayerProfile.java
│   │   └── MultiplayerRuleset.java
│   ├── personalizacaoCobra/
│   │   ├── SkinType.java
│   │   ├── SnakeCustomizer.java
│   │   ├── SnakeSkin.java
│   │   └── SnakeSkinManager.java
│   ├── pontuacao/
│   │   └── ScoreManager.java
│   ├── sistemaDeMovimentacaoGeral/
│   │   ├── Direction.java
│   │   └── Snake.java
│   ├── tela/
│   │   ├── GameOverScreen.java
│   │   ├── GamePanel.java
│   │   ├── Main.java
│   │   ├── MenuInicial.java
│   │   ├── TelaConfiguracaoMapa.java
│   │   ├── TelaPersonalizacaoCobra.java
│   │   ├── TelaSelecaoModoJogo.java
│   │   └── TelaSelecaoTema.java
│   └── module-info.java
├── tests/
│   └── ModeSystemSmokeTest.java
├── .gitignore
├── .project
├── LICENSE
└── README.md
```

### Responsabilidades dos diretórios

| Diretório | Responsabilidade |
|---|---|
| `src/configuracoes` | Dimensões do tabuleiro, tamanho das células e temporização básica do jogo. |
| `src/configuracoesGerais` | Definições e predefinições dos temas visuais. |
| `src/customizacao` | Preferências persistentes do jogador. |
| `src/exceptions` | Exceções específicas para jogabilidade, validação, persistência e multiplayer. |
| `src/extras` | Acesso aos modos de jogo exclusivos desbloqueados pelo Código Konami. |
| `src/modosDeJogo` | Modos padrão e secretos, contratos compartilhados, registro e composição de modos. |
| `src/multiplayer` | Comunicação de rede entre anfitrião e clientes, lobby, conjuntos de regras e interface multiplayer. |
| `src/personalizacaoCobra` | Skins, personalização e persistência da aparência da cobrinha. |
| `src/pontuacao` | Gerenciamento de pontuação e persistência de recordes por modo. |
| `src/sistemaDeMovimentacaoGeral` | Movimento, direção e estado do corpo da cobrinha. |
| `src/tela` | Telas principais da aplicação e interface compartilhada de jogo. |
| `tests` | Testes smoke independentes de dependências para mecânicas centrais e comportamento dos modos. |
| `docs` | Documentação técnica e referência de arquitetura. |
| `scripts` | Scripts auxiliares de build e testes. |
| `.github/workflows` | Automação do GitHub Actions para compilação com Java 17 e execução dos testes smoke. |

## Arquitetura

O projeto utiliza composição e polimorfismo orientados a objetos:

- `GameMode` define o ciclo de vida comum e as capacidades opcionais de um modo.
- `GameModeContext` disponibiliza o estado da rodada às implementações dos modos sem acoplá-las aos componentes Swing.
- `GameModeRegistry` funciona como catálogo único dos modos padrão e secretos.
- `CompositeGameMode` coordena múltiplos modos em uma mesma rodada.
- `ModoCaos` constrói uma composição aleatória a partir de treze opções compatíveis: os dez modos padrão, além de Run & Gun, Time Attack e Glitch. Boss Rush e instâncias aninhadas de Chaos são excluídos.
- `GamePanel` controla o ciclo compartilhado de movimentação, colisões comuns, posicionamento de frutas, renderização e exibição da pontuação. As regras específicas de cada modo permanecem em suas respectivas classes.
- `Snake` controla a movimentação do corpo, crescimento, redução, movimento pelas extremidades do tabuleiro e teletransporte.
- `multiplayer.LanServer` controla a partida TCP autoritativa, valida os comandos dos jogadores e resolve votações por maioria com desempate do anfitrião.
- `multiplayer.LanClient` trata o protocolo LAN baseado em linhas; `MultiplayerGamePanel` renderiza snapshots enviados pelo servidor sem desserialização de objetos Java.
- Falhas de transporte, protocolo e lobby do multiplayer utilizam tipos de exceção dedicados no pacote `exceptions`.
- `ScoreManager` armazena um recorde por identificador estável de modo.
- As exceções específicas de cada modo herdam de `GameModeException`, permitindo diagnósticos precisos e preservando o fluxo compartilhado de recuperação da tela de fim de jogo.

Consulte [Code Documentation](docs/CODE_DOCUMENTATION.md) para obter detalhes sobre as responsabilidades dos pacotes, as classes e o ciclo de execução de cada atualização do jogo.

## Armazenamento de recordes

Cada modo possui seu próprio arquivo de recorde em:

`~/.snakeultimate/scores/<mode-id>.score`

Quando ainda não existe um novo recorde para o modo Normal, o jogo importa o valor antigo de `~/.snake_highscore`, preservando assim um recorde anterior do modo clássico. Chaos possui um registro próprio, separado dos dez modos padrão.

## Requisitos

- JDK 17 ou superior.
- Qualquer IDE Java é compatível. Os metadados de projeto do Eclipse estão incluídos.
- Nenhuma biblioteca de terceiros é necessária; a interface utiliza Java Swing.

## Compilação e execução

A partir da raiz do projeto no macOS/Linux:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out tela.Main
```

No Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out tela.Main
```

No Eclipse, importe a pasta como um projeto Java existente, selecione um runtime JDK 17+ e execute `tela.Main`.

## Executar os testes smoke

O projeto inclui um teste smoke que não depende de bibliotecas externas:

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
javac -encoding UTF-8 -cp out -d out tests/ModeSystemSmokeTest.java
java -ea -Djava.awt.headless=true -cp out ModeSystemSmokeTest
```

Os testes verificam o tamanho do catálogo de modos, a composição do Chaos e sua precedência aleatória de 50/50, a validação estrita da intensidade de Chaos entre 0 e 13, a continuidade e a redução do corpo da cobrinha, os arquivos independentes de recordes, o dano de explosões do Minefield, o comportamento dos projéteis de Run & Gun e as ondas de minas após derrotar frutas hostis, a energia, os disparos, a derrota de chefes, a progressão de confrontos e a proteção contra dano do Boss Rush, o posicionamento de Golden Fruit e Minefield evitando paredes e obstáculos, os marcos de pontuação e o tratamento de explosões fatais do Minefield na identidade de fruta perseguida, o teletransporte do Portal em áreas com obstáculos de modos combinados e o contrato de exceções dedicado aos onze novos modos.

O GitHub Actions executa esse mesmo script em pushes e pull requests direcionados à branch `main`. O workflow utiliza JDK 17 e possui um limite de tempo definido para a execução do job.

## Limitações conhecidas

- Os testes de integração do multiplayer utilizam sockets de loopback. Eles validam o comportamento local do protocolo, mas não substituem testes entre computadores separados, pontos de acesso Wi-Fi, roteadores ou firewalls do anfitrião.
- O GitHub Actions compila e testa a aplicação em modo headless. As telas Swing, o dimensionamento, o foco e o layout visual ainda exigem uma revisão manual em uma sessão desktop.
- As conexões LAN não possuem autenticação nem criptografia. Não exponha a porta multiplayer a redes não confiáveis ou à internet pública.

## Status do projeto

**Versão 1.0.0 — Concluído / Modo de manutenção**

A jogabilidade principal, a interface Swing e o multiplayer em LAN concluíram a validação manual. A lista final de regressão do multiplayer foi aprovada em 02/12/2026, com todos os 14 testes, abrangendo limite de jogadores, sincronização, configuração do anfitrião, desconexão e reconexão, limites do protocolo e tempos limite de conexão. O workflow de CI com Java 17 também compila o projeto e aprova a suíte automatizada de testes smoke.

O projeto está completo em termos de funcionalidades e permanecerá em modo de manutenção. Alterações futuras devem se limitar a correções de bugs verificadas, atualizações de compatibilidade ou melhorias de segurança. Não há novas funcionalidades de jogabilidade planejadas.

O pacote executável e as notas de lançamento estão disponíveis na página de [GitHub Releases](https://github.com/LuizMiguelRodriguesdaSilvaAlves/Snake-Game-Ultimate/releases/latest).

## Licença

Este projeto é licenciado sob a [MIT License](LICENSE). Você pode utilizar, copiar, modificar, mesclar, publicar, distribuir, sublicenciar e/ou vender cópias do projeto, desde que o aviso de direitos autorais e a declaração de permissão sejam incluídos em todas as cópias ou em partes substanciais do software. Consulte o arquivo [LICENSE](LICENSE) para acessar os termos completos.
