package com.projeto.compilador.sematic;

public record Symbol(
        String name,
        String type,
        Object value) {
}
