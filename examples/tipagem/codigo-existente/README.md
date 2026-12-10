# Uso em código existente

Cópias de quatro exemplos do repositório do Jason (pasta `examples`), com declarações de tipo.
O código dos agentes e do ambiente é o original; a única alteração é o bloco `types` acrescentado
ao `.mas2j` de cada exemplo.

| Pasta | Exemplo original | Declarações |
|---|---|---|
| `jarros-de-agua` | `water-jugs` | 9 |
| `dilema-do-prisioneiro` | `iterated-prisoners-dilemma` | 13 |
| `robo-domestico` | `domestic-robot` | 22 |
| `gold-miners-II` | `gold-miners-II` | 26 |

## Como executar

Os exemplos têm partes em Java, que precisam ser compiladas antes. Dentro da pasta do exemplo,
depois de compilar o Jason (o caminho abaixo aponta para o `.jar` gerado na raiz do repositório):

```
J=../../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar
mkdir -p classes
javac -cp "$J:lib/*" -d classes $(find . -name "*.java" -not -path "./classes/*")
java -cp "$J:classes:lib/*" jason.infra.local.RunLocalMAS <arquivo>.mas2j
```

Os arquivos `.mas2j` são `water_jugs.mas2j`, `ipd.mas2j`, `DomesticRobot.mas2j` e `miners.mas2j`.
Em todos, a verificação estática termina com `[OK]` e nenhum problema é reportado durante a execução.

Observações:

- `jarros-de-agua`: o `.mas2j` usa o agente `agent_simple`; para usar o `agent_a_star`, troque a
  linha `agents:` pela que está comentada logo abaixo dela. As declarações valem para os dois.
- `dilema-do-prisioneiro` e `robo-domestico` abrem uma janela. No robô doméstico, é possível rodar
  sem janela trocando `HouseEnv(gui)` por `HouseEnv(nogui)`.
- `gold-miners-II`: o bloco `types` precisa vir antes de `aslSourcePath`. A crença `last_dir` foi
  declarada como `atom`, e não como um enumerado de direções, porque o programa usa `last_dir(null)`
  e a mesma variável é enviada ao ambiente na ação `do`.
