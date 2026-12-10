# Type declarations in existing code

Copies of four examples of the Jason repository (folder `examples`), with type declarations. The code
of the agents and of the environment is the original one; the only change is the `types` block added
to the `.mas2j` file of each example.

| Folder | Original example | Declarations |
|---|---|---|
| `jarros-de-agua` | `water-jugs` | 9 |
| `dilema-do-prisioneiro` | `iterated-prisoners-dilemma` | 13 |
| `robo-domestico` | `domestic-robot` | 22 |
| `gold-miners-II` | `gold-miners-II` | 26 |

## Running

The examples have parts written in Java, which must be compiled first. Build Jason in the root of the
repository with `./gradlew config` and then, inside the folder of the example, run (the path below
points to the jar file built in the root of the repository):

```
J=../../../../jason-cli/build/bin/jason-cli-all-3.3.3-tipos.jar
mkdir -p classes
javac -cp "$J:lib/*" -d classes $(find . -name "*.java" -not -path "./classes/*")
java -cp "$J:classes:lib/*" jason.infra.local.RunLocalMAS <file>.mas2j
```

The `.mas2j` files are `water_jugs.mas2j`, `ipd.mas2j`, `DomesticRobot.mas2j` and `miners.mas2j`.
In all of them, the static stage ends with `[OK]` and no problem is reported at runtime.

Notes:

- `jarros-de-agua`: the `.mas2j` file uses the agent `agent_simple`; to use `agent_a_star`, replace the
  `agents:` line by the commented line below it. The declarations are valid for both agents.
- `dilema-do-prisioneiro` and `robo-domestico` open a window. The domestic robot can run without a
  window by replacing `HouseEnv(gui)` with `HouseEnv(nogui)`.
- `gold-miners-II`: the `types` block must come before `aslSourcePath`. The belief `last_dir` is
  declared as `atom`, and not as an enumerated type of directions, because the program uses
  `last_dir(null)` and the same variable is sent to the environment in the action `do`, which is
  declared with a different enumerated type.
