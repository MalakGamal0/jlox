# jlox

My Java implementation of Lox, the interpreter from
[Crafting Interpreters](https://craftinginterpreters.com/).

## Build

Requires a JDK (11+).

```bash
javac -d out $(find src -name "*.java")
```

## Run

```bash
java -cp out com.craftinginterpreters.lox.Lox            # REPL
java -cp out com.craftinginterpreters.lox.Lox file.lox   # run a script
```