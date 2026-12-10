# Type checker examples

Examples of the Jason type checker (see `doc/tech/typecheck.adoc`). Each folder is a Jason project.

## Running

First build Jason in the root of the repository with `./gradlew config`. Then, inside the folder of an
example, run (the path below works for the folders directly inside `examples/tipagem`; for the folders
inside `casos`, add one more `../`):

```
java -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar jason.infra.local.RunLocalMAS exemplo.mas2j
```

The Contract Net folders use `cnp.mas2j` and the Nim folders use `nim.mas2j` instead of `exemplo.mas2j`.

The messages of the agents and of the type checker appear in the MAS Console window of Jason. The
options of the type checker are set in a `logging.properties` file in the folder of the example. To
change them, copy `jason-interpreter/src/main/resources/templates/logging.properties` to the folder and
add the options at the end of the file, one per line, for example:

```
jason.typecheck.runtime.onfail = reject
```

In this file, replacing the line `handlers = jason.runtime.MASConsoleLogHandler` by
`handlers = java.util.logging.ConsoleHandler` makes the messages appear in the terminal instead of the
window.

To compare with the behaviour without the type checker, use `jason.typecheck = false`.

The example `execucao-percepcoes` has an environment written in Java, which must be compiled first:

```
javac -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar Amb.java
java -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar:. jason.infra.local.RunLocalMAS exemplo.mas2j
```

## Features of the type checker

| Folder | Topic |
|---|---|
| `estatica-locais` | Static stage: places where declared predicates are checked |
| `estatica-relatorio` | Static stage: report with three problems |
| `estatica-variaveis` | Static stage: variables |
| `estatica-listas` | Static stage: lists |
| `estatica-enumerados` | Static stage: enumerated types |
| `estatica-operacoes` | Static stage: arithmetic operations and comparisons |
| `execucao-mensagens` | Runtime stage: received messages |
| `execucao-respostas` | Runtime stage: answers to `askOne` and `askAll` |
| `execucao-percepcoes` | Runtime stage: environment percepts (compile `Amb.java` first) |
| `execucao-crencas-objetivos` | Runtime stage: beliefs, goals and test goals in plans |
| `execucao-criacao` | Runtime stage: agents created with `.create_agent` |
| `execucao-reacao` | Configuration: reaction to a wrong message with the plan `-!kqml_received` (its `logging.properties` sets `jason.typecheck.runtime.onfail = fail`) |

## Contract Net and Nim

The correct versions of the two systems are in `casos/contract-net` and `casos/nim`. The variations with
errors inserted on purpose are:

| Folder | Error |
|---|---|
| `cnp-preco-texto` | The price of `p2` written as a string (also try `jason.typecheck.onfail = stop`) |
| `cnp-term2string` | The price of `p2` converted to a string with `.term2string` before being sent (also try `reject` and `fail`) |
| `cnp-digitacao` | The task typed as `trasporte` |
| `cnp-digitacao-declarada` | The same error, with `iniciar(number, tarefa)` declared, so it is reported by the static stage |
| `cnp-argumentos-trocados` | The arguments of the proposal swapped (not a type error, so nothing is reported) |
| `nim-resto-zero` | The case of remainder zero not handled by the player (also try `jason.typecheck.runtime.onfail = fail`) |
| `nim-trapaceiro` | A player that removes four pieces |
| `nim-pilha-texto` | The initial pile written as a string |
| `nim-soma` | A sum instead of a subtraction in the referee (not a type error, so nothing is reported) |

## Examples of the Jason repository

The folder `codigo-existente` has four examples of the Jason repository with type declarations added
without changing their code. See the `README.md` in that folder.
