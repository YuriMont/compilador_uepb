package com.projeto.compilador.interpreter;

import com.projeto.compilador.parser.CompilerUEPBLexer;
import com.projeto.compilador.parser.CompilerUEPBParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.file.Path;

/** Pipeline completo: análise léxica, sintática e interpretação de um arquivo .uepb. */
public class CompilerUEPBRunner implements CompilerEngine {

    private final InputStream in;
    private final PrintStream out;

    public CompilerUEPBRunner() {
        this(System.in, System.out);
    }

    public CompilerUEPBRunner(InputStream in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    @Override
    public void execute(Path input, boolean showGui) throws IOException {
        String fileName = input.toString();
        var errorListener = new CompilerUEPBErrorListener(fileName);

        var lexer = new CompilerUEPBLexer(CharStreams.fromPath(input));
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        var parser = new CompilerUEPBParser(new CommonTokenStream(lexer));
        parser.removeErrorListeners();
        parser.addErrorListener(errorListener);

        ParseTree tree = parser.program();

        if (showGui) {
            new CompilerUEPBGuiVizualizer(parser, tree, fileName).open();
        }

        new CompilerUEPBInterpreter(fileName, in, out).visit(tree);
    }
}
