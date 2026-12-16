package com.projeto.compilador;

import com.projeto.compilador.exceptions.CompilerException;
import com.projeto.compilador.exceptions.SemanticException;
import com.projeto.compilador.exceptions.SyntaxException;
import com.projeto.compilador.interpreter.CompilerUEPBRunner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class CompilerUEPBTest {

    private static final Path EXAMPLES = Path.of("src/main/resources/examples");

    /** Executa um exemplo com a entrada dada e devolve o que foi impresso. */
    private static String run(String example, String stdin) throws Exception {
        var out = new ByteArrayOutputStream();
        var in = new ByteArrayInputStream(stdin.getBytes(StandardCharsets.UTF_8));
        new CompilerUEPBRunner(in, new PrintStream(out, true, StandardCharsets.UTF_8))
                .execute(EXAMPLES.resolve(example), false);
        return out.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static String run(String example) throws Exception {
        return run(example, "");
    }

    @Test
    void basico() throws Exception {
        assertEquals("10\n20\nCompilador UEPB\ntrue\n30\n", run("basico.uepb"));
    }

    @Test
    void expressoes() throws Exception {
        assertEquals("8\n2\n15\n1\n2\n12.5\n-5\n84.0\n11\n", run("expressoes.uepb"));
    }

    @Test
    void condicionais() throws Exception {
        assertEquals("Maior de idade\nAprovado\nDiferentes\nCondicao composta verdadeira\n",
                run("condicionais.uepb"));
    }

    @Test
    void loops() throws Exception {
        assertEquals("0\n1\n2\n3\n4\n55\n", run("loops.uepb"));
    }

    @Test
    void inputETypeof() throws Exception {
        assertEquals("Ola, Maria\nint\nstring\n", run("dominio_input_typeof.uepb", "Maria\n"));
    }

    @Test
    void inputSemLetDeclaraEAtribui() throws Exception {
        assertEquals("Cidade: Campina Grande\nNova cidade: Patos\n",
                run("dominio_input_atribuicao.uepb", "Campina Grande\nPatos\n"));
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "erro_lexico_caractere_invalido.uepb | 2:14: erro léxico",
            "erro_sintatico_ponto_virgula.uepb   | 2:1: erro sintático",
            "erro_sintatico_bloco_esquecido.uepb | 3:5: erro sintático",
    })
    void errosSintaticos(String example, String expected) {
        var e = assertThrows(SyntaxException.class, () -> run(example));
        assertTrue(e.getMessage().contains(expected), e.getMessage());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "erro_variavel_nao_declarada.uepb | 2:7: erro semântico: Variável não declarada: y",
            "erro_tipo_incompativel.uepb      | 1:14: erro semântico: Tipo incompatível. Esperado: int",
            "erro_variavel_ja_declarada.uepb  | 2:5: erro semântico: Variável já declarada: x",
            "erro_divisao_por_zero.uepb       | 3:9: erro semântico: Divisão por zero",
            "erro_condicao_nao_booleana.uepb  | 3:5: erro semântico: A condição precisa ser do tipo boolean.",
            "erro_semantico_string_int.uepb   | 2:9: erro semântico: Não é possível realizar operação aritmética com string.",
            "erro_input_tipo_incompativel.uepb | 2:9: erro semântico: Tipo incompatível. Esperado: int",
    })
    void errosSemanticos(String example, String expected) {
        CompilerException e = assertThrows(SemanticException.class, () -> run(example));
        assertTrue(e.getMessage().contains(expected), e.getMessage());
    }
}
