package com.projeto.compilador.interpreter;

import com.projeto.compilador.parser.CompilerUEPBLexer;
import com.projeto.compilador.parser.CompilerUEPBParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.nio.file.Paths;

public class CompilerUEPBRunner {

    public static void main(String[] args) throws Exception {
        if (args.length < 1) {
            System.out.println("Uso: java CompilerUEPBRunner [--gui] <arquivo.uepb>");
            return;
        }

        boolean showGui = false;
        String path;

        if (args[0].equals("--gui")) {
            if (args.length < 2) {
                System.out.println("Uso: java CompilerUEPBRunner --gui <arquivo.uepb>");
                return;
            }
            showGui = true;
            path = args[1];
        } else {
            path = args[0];
        }

        CharStream input = CharStreams.fromPath(Paths.get(path));

        CompilerUEPBLexer lexer = new CompilerUEPBLexer(input);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new CompilerUEPBErrorListener(path));

        CommonTokenStream tokens = new CommonTokenStream(lexer);
        CompilerUEPBParser parser = new CompilerUEPBParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new CompilerUEPBErrorListener(path));

        ParseTree tree = parser.program();

        if (showGui) {
            new CompilerUEPBGuiVizualizer(parser, tree, path).open();
        }

        CompilerUEPBInterpreter interpreter = new CompilerUEPBInterpreter();
        interpreter.setFileName(path);
        interpreter.visit(tree);
    }
}
