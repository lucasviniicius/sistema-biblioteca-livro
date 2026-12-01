package com.biblioteca.livro.business.dtos;

public record LivroDisponibilidadeResponseDTO(
        Long id,
        String titulo,
        Integer quantidadeTotal,
        Integer quantidadeDisponivel,
        boolean disponivel
) {
}