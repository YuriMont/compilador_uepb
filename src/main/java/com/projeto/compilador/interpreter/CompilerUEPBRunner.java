package com.projeto.compilador.interpreter;

import com.projeto.compilador.parser.CompilerUEPBLexer;
import com.projeto.compilador.parser.CompilerUEPBParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.nio.file.Files;
import java.nio.file.Paths;

public class CompilerUEPBRunner {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Uso: java CompilerUEPBRunner <arquivo.uepb>");
            return;
        }

        String path = args[0];
        CharStream input = CharStreams.fromPath(Paths.get(path));

        CompilerUEPBLexer lexer = new CompilerUEPBLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new CompilerUEPBErrorListener(path));

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CompilerUEPBParser parser = new CompilerUEPBParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new CompilerUEPBErrorListener(path));

        ParseTree tree = parser.program();

        CompilerUEPBInterpreter interpreter = new CompilerUEPBInterpreter();
        interpreter.setFileName(path);
        interpreter.visit(tree);
    }
}
