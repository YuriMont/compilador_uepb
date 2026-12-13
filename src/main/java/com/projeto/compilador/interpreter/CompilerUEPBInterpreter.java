package com.projeto.compilador.interpreter;

import com.projeto.compilador.parser.CompilerUEPBBaseVisitor;
import com.projeto.compilador.parser.CompilerUEPBParser;
import com.projeto.compilador.sematic.Symbol;
import com.projeto.compilador.sematic.SymbolTable;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.Scanner;

public class CompilerUEPBInterpreter extends CompilerUEPBBaseVisitor<Object> {
    private final SymbolTable symbols = new SymbolTable();
    private final Scanner scanner = new Scanner(System.in);
    private int currentLine;
    private String fileName;

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    // Programa
    @Override
    public Object visitProgram(CompilerUEPBParser.ProgramContext ctx) {

        for (var statement : ctx.statement()) {
            visit(statement);
        }

        scanner.close();

        return null;
    }

    // Blocos
    @Override
    public Object visitBlock(CompilerUEPBParser.BlockContext ctx) {

        for (var statement : ctx.statement()) {
            visit(statement);
        }

        return null;
    }

    // Declaração de variáveis
    @Override
    public Object visitVariableDeclaration(
            CompilerUEPBParser.VariableDeclarationContext ctx) {

        currentLine = ctx.getStart().getLine();

        String name = ctx.ID().getText();
        String type = ctx.type().getText();

        Object value = ctx.expression() != null
                ? visit(ctx.expression())
                : defaultValue(type);

        checkType(type, value);

        if (symbols.exists(name)) {
            semanticError("Variável já declarada: " + name);
        }

        symbols.declare(name, type, value);

        return null;
    }

    // Atribuição
    @Override
    public Object visitAssignment(
            CompilerUEPBParser.AssignmentContext ctx) {

        currentLine = ctx.getStart().getLine();

        String name = ctx.ID().getText();

        if (!symbols.exists(name)) {
            semanticError("Variável não declarada: " + name);
        }

        Symbol symbol = symbols.get(name);

        Object value = visit(ctx.expression());

        checkType(symbol.type(), value);

        symbols.update(name, value);

        return null;
    }

    // Impressão
    @Override
    public Object visitPrintStatement(
            CompilerUEPBParser.PrintStatementContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object value = visit(ctx.expression());

        System.out.println(value);

        return null;
    }

    // Comando de domínio: input() - leitura de entrada do usuário
    @Override
    public Object visitInputStatement(
            CompilerUEPBParser.InputStatementContext ctx) {

        currentLine = ctx.getStart().getLine();

        String name = ctx.ID().getText();
        String value = scanner.nextLine();

        symbols.declare(name, "string", value);

        return null;
    }

    // Comando de domínio: typeof() - retorna o tipo de uma expressão
    @Override
    public Object visitTypeofStatement(
            CompilerUEPBParser.TypeofStatementContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object value = visit(ctx.expression());
        System.out.println(typeName(value));

        return null;
    }

    // Condicional
    @Override
    public Object visitIfStatement(
            CompilerUEPBParser.IfStatementContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object condition = visit(ctx.expression());

        requireBoolean(condition);

        if ((Boolean) condition) {
            visit(ctx.block(0));
        } else if (ctx.ifStatement() != null) {
            visit(ctx.ifStatement());
        } else if (ctx.block().size() > 1) {
            visit(ctx.block(1));
        }

        return null;
    }

    // Loop while
    @Override
    public Object visitWhileStatement(
            CompilerUEPBParser.WhileStatementContext ctx) {

        currentLine = ctx.getStart().getLine();

        while (true) {

            Object condition = visit(ctx.expression());

            requireBoolean(condition);

            if (!(Boolean) condition) {
                break;
            }

            visit(ctx.block());
        }

        return null;
    }

    // Expressão inicial
    @Override
    public Object visitExpression(
            CompilerUEPBParser.ExpressionContext ctx) {

        return visit(ctx.logicalOr());
    }

    // OR
    @Override
    public Object visitLogicalOr(
            CompilerUEPBParser.LogicalOrContext ctx) {

        currentLine = ctx.getStart().getLine();

        if (ctx.logicalAnd().size() == 1) {
            return visit(ctx.logicalAnd(0));
        }

        boolean result = requireBoolean(visit(ctx.logicalAnd(0)));

        for (int i = 1; i < ctx.logicalAnd().size(); i++) {

            if (result) {
                continue;
            }

            result = requireBoolean(visit(ctx.logicalAnd(i)));
        }

        return result;
    }

    // AND
    @Override
    public Object visitLogicalAnd(
            CompilerUEPBParser.LogicalAndContext ctx) {

        currentLine = ctx.getStart().getLine();

        if (ctx.equality().size() == 1) {
            return visit(ctx.equality(0));
        }

        boolean result = requireBoolean(visit(ctx.equality(0)));

        for (int i = 1; i < ctx.equality().size(); i++) {

            if (!result) {
                continue;
            }

            result = requireBoolean(visit(ctx.equality(i)));
        }

        return result;
    }

    // Igualdade
    @Override
    public Object visitEquality(
            CompilerUEPBParser.EqualityContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object result = visit(ctx.comparison(0));

        for (int i = 1; i < ctx.comparison().size(); i++) {

            String operator = ctx.getChild(2 * i - 1).getText();

            Object right = visit(ctx.comparison(i));

            result = switch (operator) {
                case "==" -> result.equals(right);
                case "!=" -> !result.equals(right);
                default -> semanticError("Operador inválido: " + operator);
            };
        }

        return result;
    }

    // Comparações
    @Override
    public Object visitComparison(
            CompilerUEPBParser.ComparisonContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object result = visit(ctx.additive(0));

        for (int i = 1; i < ctx.additive().size(); i++) {

            String operator = ctx.getChild(2 * i - 1).getText();

            Object right = visit(ctx.additive(i));

            double leftNumber = number(result);
            double rightNumber = number(right);

            result = switch (operator) {
                case ">" -> leftNumber > rightNumber;
                case "<" -> leftNumber < rightNumber;
                case ">=" -> leftNumber >= rightNumber;
                case "<=" -> leftNumber <= rightNumber;
                default -> semanticError("Operador inválido: " + operator);
            };
        }

        return result;
    }

    // Soma e subtração
    @Override
    public Object visitAdditive(
            CompilerUEPBParser.AdditiveContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object result = visit(ctx.multiplicative(0));

        for (int i = 1; i < ctx.multiplicative().size(); i++) {

            String operator = ctx.getChild(2 * i - 1).getText();

            Object right = visit(ctx.multiplicative(i));

            result = arithmetic(result, right, operator);
        }

        return result;
    }

    // Multiplicação, divisão e módulo
    @Override
    public Object visitMultiplicative(
            CompilerUEPBParser.MultiplicativeContext ctx) {

        currentLine = ctx.getStart().getLine();

        Object result = visit(ctx.unary(0));

        for (int i = 1; i < ctx.unary().size(); i++) {

            String operator = ctx.getChild(2 * i - 1).getText();

            Object right = visit(ctx.unary(i));

            result = arithmetic(result, right, operator);
        }

        return result;
    }

    // Operadores unários
    @Override
    public Object visitUnary(CompilerUEPBParser.UnaryContext ctx) {

        currentLine = ctx.getStart().getLine();

        if (ctx.primary() != null) {
            return visit(ctx.primary());
        }

        Object value = visit(ctx.unary());

        return switch (ctx.getChild(0).getText()) {
            case "-" -> -number(value);
            case "!" -> !requireBoolean(value);
            default -> semanticError("Operador unário inválido");
        };
    }

    // Valores primitivos e variáveis
    @Override
    public Object visitPrimary(CompilerUEPBParser.PrimaryContext ctx) {

        currentLine = ctx.getStart().getLine();

        if (ctx.INT() != null) {
            return Integer.parseInt(ctx.INT().getText());
        }

        if (ctx.FLOAT() != null) {
            return Double.parseDouble(ctx.FLOAT().getText());
        }

        if (ctx.STRING() != null) {
            String value = ctx.STRING().getText();

            return value.substring(1, value.length() - 1);
        }

        if (ctx.TRUE() != null) return true;

        if (ctx.FALSE() != null) return false;

        if (ctx.ID() != null) {
            if (!symbols.exists(ctx.ID().getText())) {
                semanticError("Variável não declarada: " + ctx.ID().getText());
            }
            return symbols.get(ctx.ID().getText()).value();
        }

        if (ctx.INPUT() != null) {
            return scanner.nextLine();
        }

        if (ctx.TYPEOF() != null) {
            Object value = visit(ctx.expression());
            return typeName(value);
        }

        return visit(ctx.expression());
    }

    // ======================================
    // OPERAÇÕES E TIPOS
    // ======================================

    private Object arithmetic(
            Object left,
            Object right,
            String operator) {

        // Concatenação de strings
        if (operator.equals("+")
                && left instanceof String
                && right instanceof String) {
            return (String) left + right;
        }

        // Rejeita mistura de string com número em operações aritméticas
        if (left instanceof String || right instanceof String) {
            semanticError(
                    "Não é possível realizar operação aritmética com string."
            );
        }

        double a = number(left);
        double b = number(right);

        if (left instanceof Integer && right instanceof Integer) {

            int x = (int) a;
            int y = (int) b;

            return switch (operator) {
                case "+" -> x + y;
                case "-" -> x - y;
                case "*" -> x * y;
                case "/" -> {
                    if (y == 0) semanticError("Divisão por zero");
                    yield x / y;
                }
                case "%" -> x % y;
                default -> semanticError("Operador inválido");
            };
        }

        return switch (operator) {
            case "+" -> a + b;
            case "-" -> a - b;
            case "*" -> a * b;
            case "/" -> {
                if (b == 0) semanticError("Divisão por zero");
                yield a / b;
            }
            case "%" -> a % b;
            default -> semanticError("Operador inválido");
        };
    }

    private double number(Object value) {

        if (value instanceof Number n) {
            return n.doubleValue();
        }

        semanticError("Era esperado um valor numérico.");
        return 0;
    }

    private boolean requireBoolean(Object value) {

        if (value instanceof Boolean b) {
            return b;
        }

        semanticError("A condição precisa ser do tipo boolean.");
        return false;
    }

    private void checkType(String type, Object value) {

        boolean valid = switch (type) {
            case "int" -> value instanceof Integer;
            case "float" -> value instanceof Double
                    || value instanceof Integer;
            case "string" -> value instanceof String;
            case "boolean" -> value instanceof Boolean;
            default -> false;
        };

        if (!valid) {
            semanticError("Tipo incompatível. Esperado: " + type);
        }
    }

    private Object defaultValue(String type) {

        return switch (type) {
            case "int" -> 0;
            case "float" -> 0.0;
            case "string" -> "";
            case "boolean" -> false;
            default -> semanticError("Tipo desconhecido: " + type);
        };
    }

    private Object semanticError(String msg) {
        String prefix = (fileName != null ? fileName + ":" : "") + currentLine + ":";
        throw new RuntimeException(
                prefix + " " + msg
        );
    }

    @Override
    public Object visitTerminal(TerminalNode node) {
        return null;
    }

    @Override
    public Object visitErrorNode(ErrorNode node) {
        return null;
    }

    private String typeName(Object value) {

        if (value instanceof Integer) {
            return "int";
        }

        if (value instanceof Double) {
            return "float";
        }

        if (value instanceof String) {
            return "string";
        }

        if (value instanceof Boolean) {
            return "boolean";
        }

        return "desconhecido";
    }
}
