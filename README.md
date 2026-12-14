# Bomberman POO

Jogo **Bomberman** desenvolvido em **Java** (Swing / Java 2D) como projeto da disciplina de **Programação Orientada a Objetos** do curso de ADS, com o professor Antonio Dias (período 2026.2).

O jogador percorre 3 fases colocando bombas para destruir blocos, derrotar inimigos e coletar power-ups, até enfrentar o chefão na fase final. As melhores pontuações ficam salvas em um ranking entre as execuções.

## Integrantes

- Igor Marques de Figueirêdo
- Evandro Alves
- Jonathas Kayk
- Gabriela Dias Vaz

---

## Como executar

### Pré-requisitos

- **Java 17** ou superior
- **Maven** (apenas para compilar e gerar o JAR)

### Executar pelo JAR

```bash
java -jar bomberman-poo-1.0-SNAPSHOT.jar
```

O ranking é gravado na pasta `dados/`, criada automaticamente **ao lado do JAR** na primeira vez em que uma pontuação é salva.

### Gerar o JAR

Na raiz do projeto:

```bash
mvn clean package
```

O fat JAR (com todas as dependências incluídas) é gerado em `target/bomberman-poo-1.0-SNAPSHOT.jar`.

### Executar direto pelo Maven

```bash
mvn compile exec:java
```

Ou, pela IDE, execute a classe `com.bomberman.Main`.

---

## Controles

| Tecla / ação | Função |
|---|---|
| `W` `A` `S` `D` | Mover o personagem |
| `Espaço` | Colocar bomba |
| `ESC` | Pausar / retomar a partida |
| Mouse (clique) | Escolher **Começar** ou **Sair** no menu inicial |
| `Enter` | Voltar ao menu após o game over / confirmar o nome no novo recorde |
| `N` | Atalho de demonstração: pula para a próxima fase |

---

## Funcionalidades

### Telas e estados do jogo

O fluxo do jogo é controlado por uma máquina de estados (`enum Estado`):

- **Menu inicial:** opções *Começar* e *Sair*
- **Em jogo:** partida em andamento, com HUD
- **Pausa:** congela a partida sem perder o progresso
- **Game over:** quando as vidas ou o tempo acabam
- **Vitória:** ao derrotar o chefão da fase 3
- **Novo recorde:** quando a pontuação entra no top 10, o jogador digita o nome para o ranking

### Fases

São 3 fases, carregadas de arquivos JSON (`src/main/resources/persistencia/faseN.json`). Cada arquivo define o fundo, as imagens dos blocos, a posição inicial do jogador e os inimigos. Os blocos destrutíveis são distribuídos aleatoriamente a cada partida.

| Fase | Inimigos | Como avançar |
|---|---|---|
| 1 | 3 inimigos aleatórios | Ao chegar a 300 pontos, surge um **portal** para a próxima fase |
| 2 | 2 inimigos perseguidores | Ao chegar a 600 pontos, surge o portal |
| 3 | 3 inimigos aleatórios + **chefão** | Derrotar o chefão vence o jogo |

### Bombas e explosões

- A bomba explode após alguns segundos e gera uma explosão em **cruz**, com alcance definido pelo jogador.
- A explosão para em blocos fixos e destrói o primeiro bloco destrutível de cada direção (+10 pontos por bloco).
- Uma explosão que atinge outra bomba a detona na hora (**reação em cadeia**).
- O jogador tem um limite de bombas simultâneas. Depois de colocar uma bomba, ele pode sair de cima dela, mas depois ela vira obstáculo.

### Inimigos

| Inimigo | Comportamento |
|---|---|
| **Aleatório** | Anda pelo mapa escolhendo direções livres ao acaso |
| **Perseguidor** | Calcula o caminho até o jogador com o algoritmo **A\*** |
| **Chefão** | Tem 8 vidas e fica invencível por um instante após cada dano. Periodicamente lança um ataque em cruz |

Encostar em um inimigo ou ser atingido por uma explosão tira 1 vida do jogador, que fica invencível por 2 segundos.

### Power-ups

Ficam escondidos embaixo dos blocos destrutíveis (cerca de 20% dos blocos nas fases 1 e 2, e todos na fase 3) e aparecem quando o bloco é destruído. O efeito é aplicado ao coletar:

| Power-up | Efeito | Duração |
|---|---|---|
| **Mais bombas** | Aumenta o número de bombas simultâneas | Temporário |
| **Mais alcance** | Aumenta o alcance da explosão | Temporário |
| **Mais velocidade** | Aumenta a velocidade do jogador | Temporário |
| **Mais vida** | +1 vida | Permanente |

Os power-ups temporários duram cerca de 20 segundos e aparecem no HUD enquanto estão ativos.

### HUD

Mostra a pontuação, o tempo restante (5 minutos por partida), as vidas, o perfil do jogador e os power-ups ativos.

### Sons

Músicas diferentes para o menu, cada fase, a luta com o chefão e o game over, além de efeitos sonoros de explosão e de coleta de power-up.

### Persistência de dados (ranking)

- O ranking guarda as **10 melhores pontuações** (nome, pontos, fase alcançada e data).
- É salvo em `dados/ranking.json`, ao lado do JAR (ou na pasta do projeto, quando executado pela IDE).
- A pontuação é registrada **ao vencer o jogo**, se entrar no top 10.
- A gravação é segura: o jogo escreve primeiro em `ranking.tmp` e só depois substitui o `ranking.json`, para o arquivo não corromper se o jogo fechar no meio.
- Se o arquivo não existir ou estiver corrompido, o jogo começa com um ranking vazio em vez de fechar.

---

## Estrutura do sistema

```
src/main/java/com/bomberman/
├── Main.java              Ponto de entrada: cria a janela do jogo
├── Bomberman.java         Classe principal (extends Jogo): estados, fases, regras e colisões
├── base/                  Motor do jogo
├── entidades/             Jogador, inimigos, bombas, explosões e itens
├── mapa/                  Mapa, blocos e carregamento das fases
├── telas/                 Menu, HUD, pausa, game over, vitória e novo recorde
└── persistencia/          Ranking e gravação em arquivo

src/main/resources/
├── imagens/               Sprites, fundos e blocos
├── Audios/                Músicas e efeitos sonoros
└── persistencia/          faseN.json e mapeamentos de animação
```

### Pacotes

| Pacote | Responsabilidade |
|---|---|
| `base` | Game loop (`Janela`, a 60 FPS), classe abstrata `Jogo`, classe abstrata `ObjetoJogo`, interfaces `Hitbox` e `Atualizavel`, `enum Estado` e a classe `Sons` |
| `entidades` | `Jogador`, `Bomba`, `Explosao`, hierarquia de inimigos e de itens |
| `mapa` | `Mapa` (matriz de blocos sobre uma imagem de fundo), hierarquia de blocos, `Fase` (record) e `CarregadorDeFase` (leitura do JSON com Jackson) |
| `telas` | Desenho de cada tela e do HUD |
| `persistencia` | `Pontuacao` (record), `Ranking` (regras do top 10) e `RankingRepositorio` (leitura e gravação do arquivo) |

### Principais hierarquias

```
ObjetoJogo (abstrata)
├── Jogador
├── Bomba
├── Explosao
│   └── ExplosaoCruzChefao
├── Bloco (abstrata)
│   ├── BlocoFixo
│   └── BlocoDestrutivel
├── Inimigo (abstrata)
│   ├── InimigoAleatorio
│   ├── InimigoPerseguidor
│   └── InimigoChefao
└── Item (abstrata)
    ├── MaisVida
    ├── Portal
    └── ItemTemporizado (abstrata, implements PowerUpTemporizado)
        ├── MaisBombas
        ├── MaisAlcance
        └── MaisVelocidade
```

### Conceitos de orientação a objetos aplicados

- **Herança e polimorfismo:** blocos, inimigos e itens são tratados pelo tipo da superclasse. Cada `Inimigo` decide sua direção com `escolherDirecao()`, cada `Bloco` responde a `isDestrutivel()` e cada `Item` aplica seu efeito com `ativarPowerUp()`.
- **Classes abstratas:** `Jogo`, `ObjetoJogo`, `Bloco`, `Inimigo`, `Item` e `ItemTemporizado`, que compartilham estado (posição, tamanho, vida) e comportamento comum.
- **Interfaces:** `Hitbox` (colisão), `Atualizavel` (atualização a cada frame) e `PowerUpTemporizado` (contrato dos efeitos com duração).
- **Encapsulamento:** atributos privados acessados por métodos, como `levarDano()`, `ganharPontos()` e `colocarBomba()` no `Jogador`.
- **Composição:** o `Mapa` é composto de blocos, a `Fase` agrupa as informações lidas do JSON e o `Ranking` é composto de `Pontuacao`.
- **Records:** `Fase` e `Pontuacao`, para dados imutáveis lidos e gravados em JSON.

---

## Tecnologias

- Java 17
- Swing / Java 2D (interface gráfica e renderização)
- `javax.sound.sampled` (áudio)
- Jackson (leitura e gravação de JSON)
- Maven, com `maven-shade-plugin` para gerar o fat JAR
