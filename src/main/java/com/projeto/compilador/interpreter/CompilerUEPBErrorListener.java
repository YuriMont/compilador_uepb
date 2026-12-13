package com.projeto.compilador.interpreter;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class CompilerUEPBErrorListener extends BaseErrorListener {

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer,
                            Object offendingSymbol,
                            int line,
                            int charPositionInLine,
                            String msg,
                            RecognitionException e) {

        String source = recognizer.getInputStream().toString();
        String[] lines = source.split("\n", -1);
        String offendingLine = (line > 0 && line <= lines.length)
                ? lines[line - 1]
                : "";

        throw new RuntimeException(
                "Erro na linha " + line + " (coluna " + charPositionInLine + "): "
                        + msg + "\n  -> " + offendingLine.trim()
        );
    }
}
