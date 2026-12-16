package com.projeto.compilador.exceptions;

import org.antlr.v4.runtime.CharStream;

public class SyntaxException extends CompilerException {

    public SyntaxException(String kind, String fileName, int line, int column,
                           String message, CharStream source, Throwable cause) {
        super(kind, fileName, line, column, message, source, cause);
    }
}
