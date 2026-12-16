package com.projeto.compilador.semantic;

public record Symbol(
        String name,
        String type,
        Object value) {
}
