package com.projeto.compilador.interpreter;

import com.projeto.compilador.exceptions.SyntaxException;
import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

/** Converte o primeiro erro léxico ou sintático em uma {@link SyntaxException}. */
public class CompilerUEPBErrorListener extends BaseErrorListener {

    private final String fileName;

    public CompilerUEPBErrorListener(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String msg,
                            RecognitionException e) {

        boolean lexical = recognizer instanceof Lexer;
        CharStream source = lexical
                ? ((Lexer) recognizer).getInputStream()
                : ((Token) offendingSymbol).getInputStream();

        throw new SyntaxException(lexical ? "erro léxico" : "erro sintático",
                fileName, line, charPositionInLine, msg, source, e);
    }
}
