# Exemplos do verificador de tipos

Exemplos do verificador de tipos. Cada pasta é um projeto Jason. Para executar um exemplo, compile o
Jason, entre na pasta do exemplo e rode (o caminho aponta para o `.jar` gerado na raiz do repositório):

```
java -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar jason.infra.local.RunLocalMAS exemplo.mas2j
```

As pastas dos casos de uso usam `cnp.mas2j` ou `nim.mas2j` no lugar de `exemplo.mas2j`.

Cada pasta tem um `logging.properties`, que faz as mensagens aparecerem no terminal. As opções do
verificador são acrescentadas no fim desse arquivo, uma por linha, por exemplo:

```
jason.typecheck.runtime.onfail = reject
```

O exemplo `execucao-percepcoes` tem um ambiente em Java, que precisa ser compilado antes:

```
javac -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar Amb.java
java -cp ../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar:. jason.infra.local.RunLocalMAS exemplo.mas2j
```

## Verificação de Tipos para Jason

| Pasta | Assunto |
|---|---|
| `estatica-locais` | Verificação Estática: tabela dos lugares onde os predicados são verificados |
| `estatica-relatorio` | Verificação Estática: relatório com três inconsistências |
| `estatica-variaveis` | Verificação Estática: Variáveis |
| `estatica-listas` | Verificação Estática: Listas |
| `estatica-enumerados` | Verificação Estática: Enumerados |
| `estatica-operacoes` | Verificação Estática: Operações Aritméticas e Comparações |
| `execucao-mensagens` | Verificação em Tempo de Execução: Mensagens Recebidas |
| `execucao-respostas` | Verificação em Tempo de Execução: Respostas de askOne e askAll |
| `execucao-percepcoes` | Verificação em Tempo de Execução: Percepções do Ambiente (compilar antes o `Amb.java`) |
| `execucao-crencas-objetivos` | Verificação em Tempo de Execução: Crenças, Objetivos e Consultas nos Planos |
| `execucao-criacao` | Verificação em Tempo de Execução: Agentes Criados Durante a Execução |
| `execucao-reacao` | Configuração: reação `fail` com o plano `-!kqml_received` (usar `jason.typecheck.runtime.onfail = fail`) |

## Casos de Uso e Avaliação

As versões corretas estão em `casos/contract-net` e `casos/nim`. As variações com erro são:

| Pasta | Situação |
|---|---|
| `cnp-preco-texto` | Um Preço Escrito como Texto (também com `jason.typecheck.onfail = stop`) |
| `cnp-term2string` | Um Valor Alterado Durante a Execução (também com `reject` e `fail`) |
| `cnp-digitacao` | Um Erro de Digitação |
| `cnp-digitacao-declarada` | Um Erro de Digitação, com `iniciar(number, tarefa)` declarado |
| `cnp-argumentos-trocados` | O que o Verificador Não Resolve |
| `nim-resto-zero` | Uma Jogada Calculada Incorretamente e Reação no Próprio Programa (com `fail`) |
| `nim-trapaceiro` | Uma Jogada Inválida Escrita no Código |
| `nim-pilha-texto` | Um Valor Inicial Escrito como Texto |
| `nim-soma` | O que o Verificador Não Resolve |

Para comparar com o comportamento sem o verificador, use `jason.typecheck = false`.

## Uso em Código Existente

A pasta `codigo-existente` tem quatro exemplos do Jason com declarações de tipo acrescentadas, sem alteração no código. As instruções estão no `README.md` dessa pasta.
