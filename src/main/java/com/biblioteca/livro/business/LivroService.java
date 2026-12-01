package com.biblioteca.livro.business;

import com.biblioteca.livro.business.dtos.LivroAtualizacaoDTO;
import com.biblioteca.livro.business.dtos.LivroDisponibilidadeResponseDTO;
import com.biblioteca.livro.business.dtos.LivroRequestDTO;
import com.biblioteca.livro.business.dtos.LivroResponseDTO;
import com.biblioteca.livro.business.mapper.LivroMapper;
import com.biblioteca.livro.infrastructure.entity.Livro;
import com.biblioteca.livro.infrastructure.exception.LivroNaoEncontradoException;
import com.biblioteca.livro.infrastructure.repository.LivroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class LivroService {
    private final LivroRepository livroRepository;
    private final LivroMapper livroMapper;

    @Transactional
    public LivroResponseDTO cadastrar(LivroRequestDTO request){
        if(livroRepository.existsByIsbn(request.isbn())){
            throw new IllegalArgumentException("ISBN já cadastrado.");
        }

        if (request.quantidadeTotal() < 0) {
            throw new IllegalArgumentException("A quantidade total não pode ser negativa.");
        }

        Livro livro = livroMapper.toEntity(request);
        Livro livroSalvo = livroRepository.save(livro);

        return livroMapper.toResponseDTO(livroSalvo);
    }

    @Transactional(readOnly = true)
    public Page<LivroResponseDTO> listarLivros(Pageable pageable) {
        return livroRepository.findAll(pageable)
                .map(livroMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public LivroResponseDTO buscarPorId(Long id){
        return livroMapper.toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public Page<LivroResponseDTO> buscarPorTitulo(String titulo, Pageable pageable) {
        return livroRepository.findByTituloContainingIgnoreCase(titulo, pageable)
                .map(livroMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public Page<LivroResponseDTO> buscarPorAutor(String autor, Pageable pageable) {
        return livroRepository.findByAutorContainingIgnoreCase(autor, pageable)
                .map(livroMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public LivroResponseDTO buscarPorISBN(String isbn){
        Livro livro = livroRepository.findByIsbn(isbn).orElseThrow(
                () -> new LivroNaoEncontradoException("Livro não encontrado.")
        );

        return livroMapper.toResponseDTO(livro);
    }

    @Transactional(readOnly = true)
    public Page<LivroResponseDTO> buscarPorCategoria(String categoria, Pageable pageable) {
        return livroRepository.findByCategoriaContainingIgnoreCase(categoria, pageable)
                .map(livroMapper::toResponseDTO);
    }

    @Transactional
    public LivroResponseDTO atualizar(Long id, LivroAtualizacaoDTO request) {
        Livro livro = buscarEntidadePorId(id);

        if (request.isbn() != null) {
            if (request.isbn().isBlank()) {
                throw new IllegalArgumentException("O ISBN não pode ficar em branco.");
            }

            boolean isbnEmUso = livroRepository.existsByIsbn(request.isbn())
                    && !livro.getIsbn().equalsIgnoreCase(request.isbn());

            if (isbnEmUso) {
                throw new IllegalArgumentException("Este ISBN já está cadastrado.");
            }

            livro.setIsbn(request.isbn());
        }

        if (request.autor() != null) {
            if (request.autor().isBlank()) {
                throw new IllegalArgumentException("O autor não pode ficar em branco.");
            }
            livro.setAutor(request.autor());
        }

        if (request.titulo() != null) {
            if (request.titulo().isBlank()) {
                throw new IllegalArgumentException("O título não pode ficar em branco.");
            }
            livro.setTitulo(request.titulo());
        }

        if (request.categoria() != null) {
            if (request.categoria().isBlank()) {
                throw new IllegalArgumentException("A categoria não pode ficar em branco.");
            }
            livro.setCategoria(request.categoria());
        }

        if (request.anoPublicacao() != null) {
            livro.setAnoPublicacao(request.anoPublicacao());
        }

        if (request.quantidadeTotal() != null) {
            if (request.quantidadeTotal() < 0) {
                throw new IllegalArgumentException("A quantidade total não pode ser negativa.");
            }

            int emprestados = livro.getQuantidadeTotal() - livro.getQuantidadeDisponivel();
            int novaQuantidadeDisponivel = request.quantidadeTotal() - emprestados;

            if (novaQuantidadeDisponivel < 0) {
                throw new IllegalArgumentException(
                        "A quantidade total não pode ser menor que a quantidade de livros emprestados."
                );
            }

            livro.setQuantidadeTotal(request.quantidadeTotal());
            livro.setQuantidadeDisponivel(novaQuantidadeDisponivel);
        }

        Livro livroAtualizado = livroRepository.save(livro);
        return livroMapper.toResponseDTO(livroAtualizado);
    }

    @Transactional(readOnly = true)
    public Page<LivroResponseDTO> listarDisponiveis(Pageable pageable) {
        return livroRepository.findByQuantidadeDisponivelGreaterThan(0, pageable)
                .map(livroMapper::toResponseDTO);
    }

    @Transactional(readOnly = true)
    public LivroDisponibilidadeResponseDTO verificarDisponibilidade(Long id) {
        Livro livro = buscarEntidadePorId(id);

        return new LivroDisponibilidadeResponseDTO(
                livro.getId(),
                livro.getTitulo(),
                livro.getQuantidadeTotal(),
                livro.getQuantidadeDisponivel(),
                livro.getQuantidadeDisponivel() > 0
        );
    }

    @Transactional
    public LivroResponseDTO diminuirQuantidadeDisponivel(Long id, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade informada deve ser maior que zero.");
        }

        Livro livro = buscarEntidadePorId(id);

        if (livro.getQuantidadeDisponivel() < quantidade) {
            throw new IllegalArgumentException("Quantidade disponível insuficiente.");
        }

        livro.setQuantidadeDisponivel(livro.getQuantidadeDisponivel() - quantidade);

        Livro livroAtualizado = livroRepository.save(livro);
        return livroMapper.toResponseDTO(livroAtualizado);
    }

    @Transactional
    public LivroResponseDTO aumentarQuantidadeDisponivel(Long id, int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("A quantidade informada deve ser maior que zero.");
        }

        Livro livro = buscarEntidadePorId(id);
        int novaQuantidade = livro.getQuantidadeDisponivel() + quantidade;

        if (novaQuantidade > livro.getQuantidadeTotal()) {
            throw new IllegalArgumentException(
                    "A quantidade disponível não pode ser maior que a quantidade total."
            );
        }

        livro.setQuantidadeDisponivel(novaQuantidade);

        Livro livroAtualizado = livroRepository.save(livro);
        return livroMapper.toResponseDTO(livroAtualizado);
    }

    @Transactional
    public void excluir(Long id){
        Livro livro = buscarEntidadePorId(id);
        livroRepository.delete(livro);
    }

    private Livro buscarEntidadePorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro não encontrado."));
    }
}
