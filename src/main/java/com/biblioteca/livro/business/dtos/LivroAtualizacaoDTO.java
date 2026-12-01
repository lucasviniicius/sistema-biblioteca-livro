package com.biblioteca.livro.business.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record LivroAtualizacaoDTO(
        @Size(max = 20)
        String isbn,

        @Size(max = 150)
        String autor,

        @Size(max = 200)
        String titulo,

        @Size(max = 100)
        String categoria,

        Integer anoPublicacao,

        @Min(0)
        Integer quantidadeTotal
) {
}