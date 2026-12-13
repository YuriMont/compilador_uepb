package com.projeto.compilador.interpreter;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

public class CompilerUEPBErrorListener extends BaseErrorListener {

    private final String fileName;

    public CompilerUEPBErrorListener(String fileName) {
        this.fileName = fileName;
    }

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

        System.err.printf(
                "%s:%d:%d: %s%n  -> %s%n",
                fileName, line, charPositionInLine + 1, msg, offendingLine.trim()
        );

        System.exit(1);
    }
}
