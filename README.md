# Compilador UEPB

Projeto de compilador próprio construído com **ANTLR 4** e **Java 21**, utilizando **Maven** como gerenciador de dependências e build.

## Estrutura do Projeto

```
compilador/
├── pom.xml                                      # Configuração Maven
├── mvnw / mvnw.cmd                              # Maven Wrapper
├── src/
│   ├── main/
│   │   ├── antlr4/
│   │   │   └── com/projeto/compilador/parser/
│   │   │       └── CompilerUEPB.g4              # Gramática ANTLR
│   │   ├── java/com/projeto/compilador/
│   │   │   ├── Main.java                        # Ponto de entrada
│   │   │   ├── cli/
│   │   │   │   └── CompilerCLI.java             # Argumentos de linha de comando (Picocli)
│   │   │   ├── interpreter/
│   │   │   │   ├── CompilerEngine.java          # Interface do pipeline
│   │   │   │   ├── CompilerUEPBRunner.java      # Lexer -> parser -> intérprete
│   │   │   │   ├── CompilerUEPBInterpreter.java # Intérprete (visitor)
│   │   │   │   ├── CompilerUEPBErrorListener.java # Converte erros léxicos/sintáticos em exceção
│   │   │   │   └── CompilerUEPBGuiVizualizer.java # Visualizador GUI da árvore
│   │   │   ├── exceptions/
│   │   │   │   ├── CompilerException.java       # Base: arquivo:linha:coluna + trecho do código
│   │   │   │   ├── SyntaxException.java         # Erros léxicos e sintáticos
│   │   │   │   └── SemanticException.java       # Erros semânticos
│   │   │   └── semantic/
│   │   │       ├── Symbol.java                  # Registro de símbolo
│   │   │       └── SymbolTable.java             # Tabela de símbolos
│   │   └── resources/
│   │       └── examples/                        # Arquivos de exemplo (.uepb)
│   │           ├── basico.uepb
│   │           ├── expressoes.uepb
│   │           ├── condicionais.uepb
│   │           ├── loops.uepb
│   │           ├── erro_variavel_nao_declarada.uepb
│   │           ├── erro_tipo_incompativel.uepb
│   │           ├── erro_variavel_ja_declarada.uepb
│   │           ├── erro_divisao_por_zero.uepb
│   │           ├── erro_condicao_nao_booleana.uepb
│   │           ├── erro_lexico_caractere_invalido.uepb
│   │           ├── erro_sintatico_ponto_virgula.uepb
│   │           ├── erro_sintatico_bloco_esquecido.uepb
│   │           ├── erro_semantico_string_int.uepb
│   │           ├── erro_input_tipo_incompativel.uepb
│   │           ├── dominio_input_typeof.uepb
│   │           └── dominio_input_atribuicao.uepb
│   └── test/
│       └── java/com/projeto/compilador/
│           └── CompilerUEPBTest.java            # Testes que executam os exemplos
└── target/                                      # Diretório gerado pelo build (não editar)
```

## A Gramática (`CompilerUEPB.g4`)

A linguagem suporta:

### Declaração de variáveis
```
let <nome>: <tipo> = <expressao>;
```
Tipos: `int`, `float`, `string`, `boolean`

### Atribuição
```
<nome> = <expressao>;
```

### Saída
```
print(<expressao>);
```

### Condicionais
```
if (<condicao>) {
    <bloco>
} else if (<condicao>) {
    <bloco>
} else {
    <bloco>
}
```

### Laços
```
while (<condicao>) {
    <bloco>
}
```

### Expressões (com precedência)
- `||` (OU), `&&` (E), `!` (NÃO)
- `==`, `!=`, `>`, `<`, `>=`, `<=`
- `+`, `-`, `*`, `/`, `%`
- Unário `-` e `!`
- Literais: inteiros, floats, strings, `true`, `false`
- Parenteses para agrupamento

### Comandos de Domínio (instruções nativas exclusivas)

A linguagem inclui dois comandos nativos de domínio:

**`input()`** — Lê uma linha de entrada do usuário e retorna como `string`:
```
let nome: string = input();   // declaração explícita
cidade = input();             // sem let: declara cidade como string
cidade = input();             // cidade já existe (string): atribui o novo valor
```
Usar `input()` em uma variável de outro tipo (ex.: `int`) é erro semântico.

**`typeof(<expressao>)`** — Retorna o tipo de uma expressão como `string`:
```
typeof(x);
print(typeof(10));  // imprime: int
```

### Tokens
Palavras reservadas: `let`, `if`, `else`, `while`, `print`, `int`, `float`, `string`, `boolean`, `true`, `false`, `input`, `typeof`

## Como Rodar

### Pré-requisitos
- Java 21+
- Maven (ou use o `./mvnw` incluído)

### Compilar o projeto
```bash
./mvnw clean compile
```

Isso também gera automaticamente os fontes do ANTLR (parser, lexer, visitor) a partir de `src/main/antlr4/.../CompilerUEPB.g4` em `target/generated-sources/antlr4/`.

**Importante:** Nunca edite arquivos dentro de `target/`. Eles são regenerados a cada build.

### Executar os exemplos

Execute o runner passando o caminho de um arquivo de exemplo. Há três formas equivalentes:

**Forma 1 — Script de conveniência (mais simples):**

Linux/Mac:
```bash
./run.sh src/main/resources/examples/basico.uepb
```

Windows:
```cmd
run.bat src/main/resources\examples\basico.uepb
```

**Forma 2 — Direto pelo Maven (universal, funciona em qualquer SO):**

```bash
./mvnw exec:java -Dexec.args="src/main/resources/examples/basico.uepb"
```

**Forma 3 — Java com classpath manual:**

```bash
./mvnw -q dependency:build-classpath -Dmdep.outputFile=cp.txt
java -cp "target/classes:$(cat cp.txt)" com.projeto.compilador.Main src/main/resources/examples/basico.uepb
```

Opções aceitas: `-g`/`--gui` (abre a árvore sintática), `-h`/`--help` e `-V`/`--version`.

Saída esperada de `basico.uepb`:
```
10
20
Compilador UEPB
true
30
```

Exemplos disponíveis em `src/main/resources/examples/`:

- `basico.uepb` — declarações, atribuição e print
- `expressoes.uepb` — operadores aritméticos, unários e precedência
- `condicionais.uepb` — if/else/else if e operadores lógicos
- `loops.uepb` — laço while

### Arquivos para testar erros

Esses arquivos testam erros léxicos, sintáticos e semânticos:

**Erros léxicos (caracteres inválidos com número da linha):**
- `erro_lexico_caractere_invalido.uepb` — caractere `@` não reconhecido

**Erros sintáticos (estrutura mal formada com número da linha):**
- `erro_sintatico_ponto_virgula.uepb` — ponto e vírgula faltando
- `erro_sintatico_bloco_esquecido.uepb` — bloco `{` esperado após `if`

**Erros semânticos (tabela de símbolos e checagem de tipos):**
- `erro_variavel_nao_declarada.uepb` — usar variável não declarada
- `erro_tipo_incompativel.uepb` — atribuir valor de tipo errado
- `erro_variavel_ja_declarada.uepb` — declarar mesma variável duas vezes
- `erro_divisao_por_zero.uepb` — dividir por zero
- `erro_condicao_nao_booleana.uepb` — usar inteiro como condição de `if`
- `erro_semantico_string_int.uepb` — somar `int` com `string` (não permitido)
- `erro_input_tipo_incompativel.uepb` — ler `input()` em uma variável `int`

Execute qualquer um para ver a mensagem de erro no formato `arquivo:linha:coluna: tipo: mensagem`,
seguida da linha do código. O programa termina com código de saída 1.

Exemplo de saída:
```
src/main/resources/examples/erro_lexico_caractere_invalido.uepb:2:14: erro léxico: token recognition error at: '@'
  -> let y: int = @x;

src/main/resources/examples/erro_semantico_string_int.uepb:2:9: erro semântico: Não é possível realizar operação aritmética com string.
  -> print(x + "texto");
```

Linux/Mac:
```bash
./run.sh src/main/resources/examples/erro_lexico_caractere_invalido.uepb
```

Windows:
```cmd
run.bat src/main/resources\examples\erro_lexico_caractere_invalido.uepb
```

Ou universal via Maven:
```bash
./mvnw exec:java -Dexec.args="src/main/resources/examples/erro_lexico_caractere_invalido.uepb"
```

### Criar seu próprio arquivo de teste

Crie um arquivo `.uepb` seguindo a gramática. Exemplo:

```text
let x: int = 10;
let y: int = 20;

if (x < y) {
    print("x eh menor que y");
}

let contador: int = 0;
while (contador < 3) {
    print(contador);
    contador = contador + 1;
}
```

Salve em `src/main/resources/examples/meu_teste.uepb` e execute:

Linux/Mac:
```bash
./run.sh src/main/resources/examples/meu_teste.uepb
```

Windows:
```cmd
run.bat src/main/resources\examples\meu_teste.uepb
```

Ou universal via Maven:
```bash
./mvnw exec:java -Dexec.args="src/main/resources/examples/meu_teste.uepb"
```

## Como Criar Novos Testes

### Teste de execução manual (exemplo de arquivo)
1. Crie um arquivo em `src/main/resources/examples/` com extensão `.uepb`.
2. Escreva código seguindo a gramática da linguagem.
3. Execute com o `run.bat`/`run.sh` como mostrado acima.

### Teste automatizado (JUnit)
Os testes usam JUnit Jupiter e ficam em [CompilerUEPBTest.java](src/test/java/com/projeto/compilador/CompilerUEPBTest.java).
Eles executam os arquivos de `examples/` e conferem a saída impressa ou o erro lançado.

Para cobrir um novo exemplo, adicione um método seguindo o mesmo padrão:

```java
@Test
void meuTeste() throws Exception {
    assertEquals("x eh menor que y\n0\n1\n2\n", run("meu_teste.uepb"));
}
```

Para um exemplo que deve falhar, inclua uma linha no `@CsvSource` de `errosSemanticos`
(ou `errosSintaticos`) com o nome do arquivo e um trecho da mensagem esperada.

## Como Rodar os Testes

### Rodar todos os testes
```bash
./mvnw test
```

### Rodar apenas um teste específico
```bash
./mvnw test -Dtest=NomeDaClasseDeTeste
```

### Limpar e rodar testes do zero
```bash
./mvnw clean test
```

Saída esperada:
```
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Comandos Úteis

| Comando | Descrição |
|---------|-----------|
| `./mvnw clean compile` | Limpa e compila o projeto (gera fontes ANTLR) |
| `./mvnw test` | Executa todos os testes unitários |
| `./mvnw clean test` | Limpa, compila e executa os testes |
| `./mvnw generate-sources` | Apenas gera os fontes do ANTLR |
| `./mvnw package` | Gera o JAR do projeto |

## Observações

- O diretório `target/` é gerado automaticamente pelo Maven e pelo ANTLR. Não edite arquivos dentro dele.
- A classe `CompilerUEPBBaseVisitor` é gerada pelo ANTLR a partir do `.g4`. Se precisar alterar a gramática, edite apenas `CompilerUEPB.g4` e rode `./mvnw generate-sources`.
- O interpretador implementa o padrão **Visitor** sobre a árvore de parse gerada pelo ANTLR.
- A tabela de símbolos (`SymbolTable`) controla declarações, buscas e atualizações de variáveis, incluindo verificação de tipos.
