package com.projeto.compilador.interpreter;

import static com.projeto.compilador.parser.CompilerUEPBParser.*;

import com.projeto.compilador.exceptions.SemanticException;
import com.projeto.compilador.parser.CompilerUEPBBaseVisitor;
import com.projeto.compilador.semantic.Symbol;
import com.projeto.compilador.semantic.SymbolTable;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;

/**
 * Intérprete da linguagem UEPB. Program, block, statement e expression usam o
 * visitChildren padrão; aqui ficam só as regras que fazem algo.
 */
public class CompilerUEPBInterpreter extends CompilerUEPBBaseVisitor<Object> {

    private final SymbolTable symbols = new SymbolTable();
    private final String fileName;
    private final Scanner in;
    private final PrintStream out;

    public CompilerUEPBInterpreter(String fileName, InputStream in, PrintStream out) {
        this.fileName = fileName;
        this.in = new Scanner(in);
        this.out = out;
    }

    // ======================================
    // COMANDOS
    // ======================================

    @Override
    public Object visitVariableDeclaration(VariableDeclarationContext ctx) {
        Token id = ctx.ID().getSymbol();
        String type = ctx.type().getText();

        Object value;
        if (ctx.expression() != null) {
            value = visit(ctx.expression());
            checkType(type, value, ctx.expression().getStart());
        } else {
            value = defaultValue(type);
        }

        if (symbols.exists(id.getText())) {
            throw error(id, "Variável já declarada: " + id.getText());
        }
        symbols.declare(id.getText(), type, value);
        return null;
    }

    @Override
    public Object visitAssignment(AssignmentContext ctx) {
        Symbol symbol = lookup(ctx.ID().getSymbol());
        Object value = visit(ctx.expression());

        checkType(symbol.type(), value, ctx.expression().getStart());
        symbols.update(symbol.name(), value);
        return null;
    }

    @Override
    public Object visitPrintStatement(PrintStatementContext ctx) {
        out.println(visit(ctx.expression()));
        return null;
    }

    // Comando de domínio: <id> = input();  declara <id> como string ou atribui a uma string existente
    @Override
    public Object visitInputStatement(InputStatementContext ctx) {
        String name = ctx.ID().getText();

        if (!symbols.exists(name)) {
            symbols.declare(name, "string", in.nextLine());
            return null;
        }
        String type = symbols.get(name).type();
        if (!type.equals("string")) {   // checa antes de ler, para não esperar entrada à toa
            throw error(ctx.INPUT().getSymbol(), "Tipo incompatível. Esperado: " + type);
        }
        symbols.update(name, in.nextLine());
        return null;
    }

    // Comando de domínio: typeof(<expressao>);
    @Override
    public Object visitTypeofStatement(TypeofStatementContext ctx) {
        out.println(typeName(visit(ctx.expression())));
        return null;
    }

    @Override
    public Object visitIfStatement(IfStatementContext ctx) {
        if (condition(ctx.expression())) {
            visit(ctx.block(0));
        } else if (ctx.ifStatement() != null) {
            visit(ctx.ifStatement());
        } else if (ctx.block().size() > 1) {
            visit(ctx.block(1));
        }
        return null;
    }

    @Override
    public Object visitWhileStatement(WhileStatementContext ctx) {
        while (condition(ctx.expression())) {
            visit(ctx.block());
        }
        return null;
    }

    // ======================================
    // EXPRESSÕES
    // ======================================

    @Override
    public Object visitLogicalOr(LogicalOrContext ctx) {
        if (ctx.logicalAnd().size() == 1) {
            return visit(ctx.logicalAnd(0));
        }
        for (var operand : ctx.logicalAnd()) {
            if (condition(operand)) return true;   // curto-circuito
        }
        return false;
    }

    @Override
    public Object visitLogicalAnd(LogicalAndContext ctx) {
        if (ctx.equality().size() == 1) {
            return visit(ctx.equality(0));
        }
        for (var operand : ctx.equality()) {
            if (!condition(operand)) return false; // curto-circuito
        }
        return true;
    }

    @Override
    public Object visitEquality(EqualityContext ctx) {
        return fold(ctx, ctx.comparison(), (left, op, right) -> switch (op.getType()) {
            case EQUAL -> left.equals(right);
            case NOT_EQUAL -> !left.equals(right);
            default -> throw unexpected(op);
        });
    }

    @Override
    public Object visitComparison(ComparisonContext ctx) {
        return fold(ctx, ctx.additive(), (left, op, right) -> {
            double a = number(left, op);
            double b = number(right, op);
            return switch (op.getType()) {
                case GREATER -> a > b;
                case LESS -> a < b;
                case GREATER_EQUAL -> a >= b;
                case LESS_EQUAL -> a <= b;
                default -> throw unexpected(op);
            };
        });
    }

    @Override
    public Object visitAdditive(AdditiveContext ctx) {
        return fold(ctx, ctx.multiplicative(), this::arithmetic);
    }

    @Override
    public Object visitMultiplicative(MultiplicativeContext ctx) {
        return fold(ctx, ctx.unary(), this::arithmetic);
    }

    @Override
    public Object visitUnary(UnaryContext ctx) {
        if (ctx.primary() != null) {
            return visit(ctx.primary());
        }
        Token op = ((TerminalNode) ctx.getChild(0)).getSymbol();
        Object value = visit(ctx.unary());

        return switch (op.getType()) {
            case MINUS -> value instanceof Integer i ? (Object) (-i) : (Object) (-number(value, op));
            case NOT -> !requireBoolean(value, op);
            default -> throw unexpected(op);
        };
    }

    @Override
    public Object visitPrimary(PrimaryContext ctx) {
        if (ctx.INT() != null) return Integer.parseInt(ctx.INT().getText());
        if (ctx.FLOAT() != null) return Double.parseDouble(ctx.FLOAT().getText());
        if (ctx.STRING() != null) {
            String text = ctx.STRING().getText();
            return text.substring(1, text.length() - 1);
        }
        if (ctx.TRUE() != null) return true;
        if (ctx.FALSE() != null) return false;
        if (ctx.ID() != null) return lookup(ctx.ID().getSymbol()).value();
        if (ctx.INPUT() != null) return in.nextLine();
        if (ctx.TYPEOF() != null) return typeName(visit(ctx.expression()));
        return visit(ctx.expression()); // ( expressao )
    }

    // ======================================
    // OPERAÇÕES
    // ======================================

    @FunctionalInterface
    private interface BinaryOperation {
        Object apply(Object left, Token operator, Object right);
    }

    /** Avalia operandos ligados por operadores binários da esquerda para a direita. */
    private Object fold(ParserRuleContext ctx, List<? extends ParserRuleContext> operands,
                        BinaryOperation operation) {
        Object result = visit(operands.get(0));
        for (int i = 1; i < operands.size(); i++) {
            Token operator = ((TerminalNode) ctx.getChild(2 * i - 1)).getSymbol();
            result = operation.apply(result, operator, visit(operands.get(i)));
        }
        return result;
    }

    private Object arithmetic(Object left, Token op, Object right) {
        if (op.getType() == PLUS && left instanceof String a && right instanceof String b) {
            return a + b;
        }
        if (left instanceof String || right instanceof String) {
            throw error(op, "Não é possível realizar operação aritmética com string.");
        }

        if (left instanceof Integer x && right instanceof Integer y) {
            if (y == 0 && isDivision(op)) throw error(op, "Divisão por zero");
            return switch (op.getType()) {
                case PLUS -> x + y;
                case MINUS -> x - y;
                case MULTIPLY -> x * y;
                case DIVIDE -> x / y;
                case MODULO -> x % y;
                default -> throw unexpected(op);
            };
        }

        double a = number(left, op);
        double b = number(right, op);
        if (b == 0 && isDivision(op)) throw error(op, "Divisão por zero");
        return switch (op.getType()) {
            case PLUS -> a + b;
            case MINUS -> a - b;
            case MULTIPLY -> a * b;
            case DIVIDE -> a / b;
            case MODULO -> a % b;
            default -> throw unexpected(op);
        };
    }

    private static boolean isDivision(Token op) {
        return op.getType() == DIVIDE || op.getType() == MODULO;
    }

    // ======================================
    // TIPOS E SÍMBOLOS
    // ======================================

    private boolean condition(ParserRuleContext expression) {
        return requireBoolean(visit(expression), expression.getStart());
    }

    private boolean requireBoolean(Object value, Token at) {
        if (value instanceof Boolean b) return b;
        throw error(at, "A condição precisa ser do tipo boolean.");
    }

    private double number(Object value, Token at) {
        if (value instanceof Number n) return n.doubleValue();
        throw error(at, "Era esperado um valor numérico.");
    }

    private Symbol lookup(Token id) {
        if (!symbols.exists(id.getText())) {
            throw error(id, "Variável não declarada: " + id.getText());
        }
        return symbols.get(id.getText());
    }

    private void checkType(String type, Object value, Token at) {
        boolean valid = switch (type) {
            case "int" -> value instanceof Integer;
            case "float" -> value instanceof Double || value instanceof Integer;
            case "string" -> value instanceof String;
            case "boolean" -> value instanceof Boolean;
            default -> false;
        };
        if (!valid) {
            throw error(at, "Tipo incompatível. Esperado: " + type);
        }
    }

    private static Object defaultValue(String type) {
        return switch (type) {
            case "int" -> 0;
            case "float" -> 0.0;
            case "string" -> "";
            case "boolean" -> false;
            default -> throw new IllegalStateException("Tipo desconhecido: " + type);
        };
    }

    private static String typeName(Object value) {
        return switch (value) {
            case Integer i -> "int";
            case Double d -> "float";
            case String s -> "string";
            case Boolean b -> "boolean";
            default -> "desconhecido";
        };
    }

    private SemanticException error(Token at, String message) {
        return new SemanticException(fileName, at, message);
    }

    /** Operador que a gramática aceita mas o intérprete não trata: indica bug no intérprete. */
    private static IllegalStateException unexpected(Token op) {
        return new IllegalStateException("Operador não tratado: " + op.getText());
    }
}
