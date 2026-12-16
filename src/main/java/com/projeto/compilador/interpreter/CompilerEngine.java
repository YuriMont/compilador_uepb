package com.projeto.compilador.interpreter;

import java.io.IOException;
import java.nio.file.Path;

/** Executa um arquivo fonte. Erros da linguagem chegam como CompilerException. */
public interface CompilerEngine {
    void execute(Path input, boolean showGui) throws IOException;
}
