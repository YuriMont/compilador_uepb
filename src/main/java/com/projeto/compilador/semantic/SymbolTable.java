package com.projeto.compilador.semantic;

import java.util.HashMap;
import java.util.Map;

public class SymbolTable {
    private final Map<String, Symbol> symbols = new HashMap<>();

    public void declare(String name, String type, Object value) {

        if (symbols.containsKey(name)) {
            throw new RuntimeException(
                    "Variável já declarada: " + name);
        }

        symbols.put(name, new Symbol(name, type, value));
    }

    public Symbol get(String name) {

        Symbol symbol = symbols.get(name);

        if (symbol == null) {
            throw new RuntimeException(
                    "Variável não declarada: " + name);
        }

        return symbol;
    }

    public void update(String name, Object value) {

        Symbol old = get(name);

        symbols.put(
                name,
                new Symbol(name, old.type(), value));
    }

    public boolean exists(String name) {
        return symbols.containsKey(name);
    }
}
