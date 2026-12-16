package com.projeto.compilador.exceptions;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.misc.Interval;

/**
 * Base de todos os erros reportados ao usuário (léxicos, sintáticos e semânticos).
 * Formato: arquivo:linha:coluna: tipo: mensagem, seguido da linha do código-fonte.
 */
public abstract class CompilerException extends RuntimeException {

    protected CompilerException(String kind, String fileName, int line, int column,
                                String message, CharStream source, Throwable cause) {
        super("%s:%d:%d: %s: %s%n  -> %s".formatted(
                fileName, line, column + 1, kind, message, sourceLine(source, line)), cause);
    }

    private static String sourceLine(CharStream source, int line) {
        if (source == null || source.size() == 0) {
            return "";
        }
        String[] lines = source.getText(Interval.of(0, source.size() - 1)).split("\\R", -1);
        return line > 0 && line <= lines.length ? lines[line - 1].trim() : "";
    }
}
