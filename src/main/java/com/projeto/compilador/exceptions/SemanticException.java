package com.projeto.compilador.exceptions;

import org.antlr.v4.runtime.Token;

public class SemanticException extends CompilerException {

    public SemanticException(String fileName, Token token, String message) {
        super("erro semântico", fileName, token.getLine(), token.getCharPositionInLine(),
                message, token.getInputStream(), null);
    }
}
