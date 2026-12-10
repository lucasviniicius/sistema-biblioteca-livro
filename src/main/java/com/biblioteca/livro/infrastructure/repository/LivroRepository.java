package com.biblioteca.livro.infrastructure.repository;

import com.biblioteca.livro.infrastructure.entity.Livro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LivroRepository extends JpaRepository<Livro, Long> {
    boolean existsByIsbn(String isbn);

    Optional<Livro> findByIsbn(String isbn);

    Page<Livro> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    Page<Livro> findByAutorContainingIgnoreCase(String autor, Pageable pageable);

    Page<Livro> findByCategoriaContainingIgnoreCase(String categoria, Pageable pageable);

    Page<Livro> findByQuantidadeDisponivelGreaterThan(Integer quantidade, Pageable pageable);
}
