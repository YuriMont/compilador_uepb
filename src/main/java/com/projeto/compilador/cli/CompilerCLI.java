package com.projeto.compilador.cli;

import com.projeto.compilador.exceptions.CompilerException;
import com.projeto.compilador.interpreter.CompilerEngine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "uepb", mixinStandardHelpOptions = true, version = "Compilador UEPB 1.0",
        description = "Interpreta arquivos da linguagem UEPB (.uepb).")
public class CompilerCLI implements Callable<Integer> {

    @Parameters(index = "0", paramLabel = "<arquivo.uepb>", description = "Arquivo fonte a executar.")
    private Path input;

    @Option(names = {"-g", "--gui"}, description = "Abre a árvore sintática antes de executar.")
    private boolean gui;

    private final CompilerEngine engine;

    public CompilerCLI(CompilerEngine engine) {
        this.engine = engine;
    }

    @Override
    public Integer call() {
        try {
            engine.execute(input, gui);
            return 0;
        } catch (CompilerException e) {
            System.err.println(e.getMessage());
        } catch (NoSuchFileException e) {
            System.err.println("Arquivo não encontrado: " + e.getFile());
        } catch (IOException e) {
            System.err.println("Não foi possível ler o arquivo: " + e.getMessage());
        }
        return 1;
    }
}
