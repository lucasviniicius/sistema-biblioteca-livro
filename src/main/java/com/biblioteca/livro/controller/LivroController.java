package com.biblioteca.livro.controller;

import com.biblioteca.livro.business.LivroService;
import com.biblioteca.livro.business.dtos.LivroAtualizacaoDTO;
import com.biblioteca.livro.business.dtos.LivroDisponibilidadeResponseDTO;
import com.biblioteca.livro.business.dtos.LivroRequestDTO;
import com.biblioteca.livro.business.dtos.LivroResponseDTO;
import com.biblioteca.livro.infrastructure.security.SecurityConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/livros")
@RequiredArgsConstructor
@Tag(name = "Livro", description = "Microserviço de Livro")
@SecurityRequirement(name = SecurityConfig.SECURITY_SCHEME)
public class LivroController {
    private final LivroService livroService;

    @PostMapping
    @Operation(
            summary = "Cadastrar livro",
            description = "Cadastra um novo livro no sistema da biblioteca."
    )
    public ResponseEntity<LivroResponseDTO> cadastrar(@Valid @RequestBody LivroRequestDTO request){
        LivroResponseDTO livro = livroService.cadastrar(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(livro);
    }

    @GetMapping
    @Operation(
            summary = "Listar livros",
            description = "Lista todos os livros cadastrados no sistema da biblioteca."
    )
    public ResponseEntity<Page<LivroResponseDTO>> listarLivros(
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(livroService.listarLivros(pageable));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar livro por ID",
            description = "Consulta um livro pelo seu ID no sistema da biblioteca."
    )
    public ResponseEntity<LivroResponseDTO> buscarPorId(@PathVariable Long id){
        return ResponseEntity.ok(livroService.buscarPorId(id));
    }

    @GetMapping("/titulo")
    @Operation(
            summary = "Pesquisar livros por título",
            description = "Pesquisa livros cujo título contenha o termo informado."
    )
    public ResponseEntity<Page<LivroResponseDTO>> buscarPorTitulo(
            @RequestParam String titulo,
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(livroService.buscarPorTitulo(titulo, pageable));
    }

    @GetMapping("/autor")
    @Operation(
            summary = "Pesquisar livros por autor",
            description = "Pesquisa livros cujo autor contenha o termo informado."
    )
    public ResponseEntity<Page<LivroResponseDTO>> buscarPorAutor(
            @RequestParam String autor,
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(livroService.buscarPorAutor(autor, pageable));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(
            summary = "Pesquisar livro por ISBN",
            description = "Consulta um livro pelo código ISBN."
    )
    public ResponseEntity<LivroResponseDTO> buscarPorISBN(@PathVariable String isbn){
        return ResponseEntity.ok(livroService.buscarPorISBN(isbn));
    }

    @GetMapping("/categoria")
    @Operation(
            summary = "Pesquisar livros por categoria",
            description = "Pesquisa livros cuja categoria contenha o termo informado."
    )
    public ResponseEntity<Page<LivroResponseDTO>> buscarPorCategoria(
            @RequestParam String categoria,
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(livroService.buscarPorCategoria(categoria, pageable));
    }

    @PatchMapping("/{id}")
    @Operation(
            summary = "Atualizar livro",
            description = "Atualiza parcialmente os dados de um livro existente."
    )
    public ResponseEntity<LivroResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody LivroAtualizacaoDTO request
            ){
        return ResponseEntity.ok(livroService.atualizar(id, request));
    }

    @GetMapping("/disponiveis")
    @Operation(
            summary = "Listar livros disponíveis",
            description = "Lista de forma paginada os livros com exemplares disponíveis."
    )
    public ResponseEntity<Page<LivroResponseDTO>> listarDisponiveis(
            @ParameterObject
            @PageableDefault(size = 10, sort = "titulo", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(livroService.listarDisponiveis(pageable));
    }

    @GetMapping("/{id}/disponibilidade")
    @Operation(
            summary = "Consultar disponibilidade do livro",
            description = "Verifica se o livro possui exemplares disponíveis e retorna as quantidades."
    )
    public ResponseEntity<LivroDisponibilidadeResponseDTO> verificarDisponibilidade(@PathVariable Long id) {
        return ResponseEntity.ok(livroService.verificarDisponibilidade(id));
    }

    @PatchMapping("/{id}/disponibilidade/diminuir")
    @Operation(
            summary = "Diminuir quantidade disponível",
            description = "Reduz a quantidade disponível de exemplares de um livro."
    )
    public ResponseEntity<LivroResponseDTO> diminuirDisponibilidade(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantidade
    ) {
        return ResponseEntity.ok(livroService.diminuirQuantidadeDisponivel(id, quantidade));
    }

    @PatchMapping("/{id}/disponibilidade/aumentar")
    @Operation(
            summary = "Aumentar quantidade disponível",
            description = "Aumenta a quantidade disponível de exemplares de um livro."
    )
    public ResponseEntity<LivroResponseDTO> aumentarDisponibilidade(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int quantidade
    ) {
        return ResponseEntity.ok(livroService.aumentarQuantidadeDisponivel(id, quantidade));
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Excluir livro",
            description = "Exclui um livro pelo seu ID no sistema da biblioteca."
    )
    public ResponseEntity<Void> remover(@PathVariable Long id){
        livroService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
