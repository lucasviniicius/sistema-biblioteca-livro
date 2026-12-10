package com.biblioteca.livro.infrastructure.exception;

public class LivroNaoEncontradoException extends RuntimeException {
    public LivroNaoEncontradoException(String menssagem) {
        super(menssagem);
    }
}
