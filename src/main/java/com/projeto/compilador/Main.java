package com.projeto.compilador;

import com.projeto.compilador.cli.CompilerCLI;
import com.projeto.compilador.interpreter.CompilerUEPBRunner;
import picocli.CommandLine;

public class Main {

    public static void main(String[] args) {
        int exitCode = new CommandLine(new CompilerCLI(new CompilerUEPBRunner())).execute(args);
        System.exit(exitCode);
    }
}
