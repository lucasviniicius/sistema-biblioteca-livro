package com.biblioteca.livro.business;

import com.biblioteca.livro.business.dtos.LivroAtualizacaoDTO;
import com.biblioteca.livro.business.dtos.LivroDisponibilidadeResponseDTO;
import com.biblioteca.livro.business.dtos.LivroRequestDTO;
import com.biblioteca.livro.business.dtos.LivroResponseDTO;
import com.biblioteca.livro.business.mapper.LivroMapper;
import com.biblioteca.livro.infrastructure.entity.Livro;
import com.biblioteca.livro.infrastructure.exception.LivroNaoEncontradoException;
import com.biblioteca.livro.infrastructure.repository.LivroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LivroServiceTest {

    @Mock
    private LivroRepository livroRepository;

    @Mock
    private LivroMapper livroMapper;

    @InjectMocks
    private LivroService livroService;

    private Livro criarLivroEntity(Long id, int total, int disponivel) {
        return Livro.builder()
                .id(id)
                .isbn("978-8535902778")
                .autor("Machado de Assis")
                .titulo("Dom Casmurro")
                .categoria("Literatura Brasileira")
                .anoPublicacao(1899)
                .quantidadeTotal(total)
                .quantidadeDisponivel(disponivel)
                .build();
    }

    private LivroResponseDTO criarLivroResponse(Long id, int total, int disponivel) {
        return new LivroResponseDTO(
                id,
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                total,
                disponivel
        );
    }

    @Test
    void deveCadastrarLivroComSucesso() {
        LivroRequestDTO request = new LivroRequestDTO(
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                5
        );

        Livro livro = criarLivroEntity(null, 5, 5);
        Livro livroSalvo = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO respostaEsperada = criarLivroResponse(1L, 5, 5);

        when(livroRepository.existsByIsbn("978-8535902778")).thenReturn(false);
        when(livroMapper.toEntity(request)).thenReturn(livro);
        when(livroRepository.save(livro)).thenReturn(livroSalvo);
        when(livroMapper.toResponseDTO(livroSalvo)).thenReturn(respostaEsperada);

        LivroResponseDTO resultado = livroService.cadastrar(request);

        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Dom Casmurro", resultado.titulo());
        assertEquals(5, resultado.quantidadeDisponivel());

        verify(livroRepository).existsByIsbn("978-8535902778");
        verify(livroRepository).save(livro);
        verify(livroMapper).toResponseDTO(livroSalvo);
    }

    @Test
    void deveLancarExcecaoQuandoIsbnJaCadastrado() {
        LivroRequestDTO request = new LivroRequestDTO(
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                5
        );

        when(livroRepository.existsByIsbn("978-8535902778")).thenReturn(true);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.cadastrar(request)
        );

        assertEquals("ISBN já cadastrado.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
        verifyNoInteractions(livroMapper);
    }

    @Test
    void deveLancarExcecaoAoCadastrarComQuantidadeNegativa() {
        LivroRequestDTO request = new LivroRequestDTO(
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                -1
        );

        when(livroRepository.existsByIsbn("978-8535902778")).thenReturn(false);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.cadastrar(request)
        );

        assertEquals("A quantidade total não pode ser negativa.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
        verifyNoInteractions(livroMapper);
    }

    @Test
    void deveListarLivrosPaginados() {
        Pageable pageable = PageRequest.of(0, 10);
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(livro), pageable, 1));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        Page<LivroResponseDTO> resultado = livroService.listarLivros(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Dom Casmurro", resultado.getContent().get(0).titulo());
        verify(livroRepository).findAll(pageable);
    }

    @Test
    void deveBuscarLivroPorIdComSucesso() {
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        LivroResponseDTO resultado = livroService.buscarPorId(1L);

        assertEquals(1L, resultado.id());
        assertEquals("978-8535902778", resultado.isbn());
    }

    @Test
    void deveLancarExcecaoQuandoLivroNaoEncontradoPorId() {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        LivroNaoEncontradoException excecao = assertThrows(
                LivroNaoEncontradoException.class,
                () -> livroService.buscarPorId(99L)
        );

        assertEquals("Livro não encontrado.", excecao.getMessage());
        verifyNoInteractions(livroMapper);
    }

    @Test
    void deveBuscarPorTituloPaginado() {
        Pageable pageable = PageRequest.of(0, 10);
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findByTituloContainingIgnoreCase("Dom", pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        Page<LivroResponseDTO> resultado = livroService.buscarPorTitulo("Dom", pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Dom Casmurro", resultado.getContent().get(0).titulo());
    }

    @Test
    void deveBuscarPorAutorPaginado() {
        Pageable pageable = PageRequest.of(0, 10);
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findByAutorContainingIgnoreCase("Machado", pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        Page<LivroResponseDTO> resultado = livroService.buscarPorAutor("Machado", pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Machado de Assis", resultado.getContent().get(0).autor());
    }

    @Test
    void deveBuscarPorIsbnComSucesso() {
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findByIsbn("978-8535902778")).thenReturn(Optional.of(livro));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        LivroResponseDTO resultado = livroService.buscarPorISBN("978-8535902778");

        assertEquals("Dom Casmurro", resultado.titulo());
    }

    @Test
    void deveLancarExcecaoQuandoLivroNaoEncontradoPorIsbn() {
        when(livroRepository.findByIsbn("000")).thenReturn(Optional.empty());

        LivroNaoEncontradoException excecao = assertThrows(
                LivroNaoEncontradoException.class,
                () -> livroService.buscarPorISBN("000")
        );

        assertEquals("Livro não encontrado.", excecao.getMessage());
        verifyNoInteractions(livroMapper);
    }

    @Test
    void deveBuscarPorCategoriaPaginado() {
        Pageable pageable = PageRequest.of(0, 10);
        Livro livro = criarLivroEntity(1L, 5, 5);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 5);

        when(livroRepository.findByCategoriaContainingIgnoreCase("Literatura", pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        Page<LivroResponseDTO> resultado = livroService.buscarPorCategoria("Literatura", pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals("Literatura Brasileira", resultado.getContent().get(0).categoria());
    }

    @Test
    void deveAtualizarLivroParcialmentePreservandoEmprestados() {
        Livro livroExistente = criarLivroEntity(1L, 10, 7);

        LivroAtualizacaoDTO request = new LivroAtualizacaoDTO(
                null,
                null,
                "Dom Casmurro - Edição Revisada",
                null,
                null,
                12
        );

        LivroResponseDTO respostaEsperada = new LivroResponseDTO(
                1L,
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro - Edição Revisada",
                "Literatura Brasileira",
                1899,
                12,
                9
        );

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));
        when(livroRepository.save(livroExistente)).thenReturn(livroExistente);
        when(livroMapper.toResponseDTO(livroExistente)).thenReturn(respostaEsperada);

        LivroResponseDTO resultado = livroService.atualizar(1L, request);

        assertEquals("Dom Casmurro - Edição Revisada", livroExistente.getTitulo());
        assertEquals(12, livroExistente.getQuantidadeTotal());
        assertEquals(9, livroExistente.getQuantidadeDisponivel());
        assertEquals("Dom Casmurro - Edição Revisada", resultado.titulo());
        verify(livroRepository).save(livroExistente);
    }

    @Test
    void deveImpedirAtualizacaoParaIsbnDeOutroLivro() {
        Livro livroExistente = criarLivroEntity(1L, 5, 5);
        LivroAtualizacaoDTO request = new LivroAtualizacaoDTO(
                "978-0000000000",
                null,
                null,
                null,
                null,
                null
        );

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));
        when(livroRepository.existsByIsbn("978-0000000000")).thenReturn(true);

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.atualizar(1L, request)
        );

        assertEquals("Este ISBN já está cadastrado.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deveImpedirAtualizacaoComTituloEmBranco() {
        Livro livroExistente = criarLivroEntity(1L, 5, 5);
        LivroAtualizacaoDTO request = new LivroAtualizacaoDTO(
                null,
                null,
                "   ",
                null,
                null,
                null
        );

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.atualizar(1L, request)
        );

        assertEquals("O título não pode ficar em branco.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deveImpedirAtualizacaoQuandoQuantidadeTotalMenorQueEmprestados() {
        Livro livroExistente = criarLivroEntity(1L, 10, 7);
        LivroAtualizacaoDTO request = new LivroAtualizacaoDTO(
                null,
                null,
                null,
                null,
                null,
                2
        );

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroExistente));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.atualizar(1L, request)
        );

        assertEquals(
                "A quantidade total não pode ser menor que a quantidade de livros emprestados.",
                excecao.getMessage()
        );
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deveListarLivrosDisponiveis() {
        Pageable pageable = PageRequest.of(0, 10);
        Livro livro = criarLivroEntity(1L, 5, 2);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 2);

        when(livroRepository.findByQuantidadeDisponivelGreaterThan(0, pageable))
                .thenReturn(new PageImpl<>(List.of(livro), pageable, 1));
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        Page<LivroResponseDTO> resultado = livroService.listarDisponiveis(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(2, resultado.getContent().get(0).quantidadeDisponivel());
    }

    @Test
    void deveVerificarDisponibilidadeQuandoDisponivelEIndisponivel() {
        Livro livroDisponivel = criarLivroEntity(1L, 5, 2);
        Livro livroIndisponivel = criarLivroEntity(2L, 5, 0);

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livroDisponivel));
        when(livroRepository.findById(2L)).thenReturn(Optional.of(livroIndisponivel));

        LivroDisponibilidadeResponseDTO resp1 = livroService.verificarDisponibilidade(1L);
        LivroDisponibilidadeResponseDTO resp2 = livroService.verificarDisponibilidade(2L);

        assertTrue(resp1.disponivel());
        assertEquals(2, resp1.quantidadeDisponivel());

        assertFalse(resp2.disponivel());
        assertEquals(0, resp2.quantidadeDisponivel());
    }

    @Test
    void deveDiminuirQuantidadeDisponivelComSucesso() {
        Livro livro = criarLivroEntity(1L, 5, 3);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 1);

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        LivroResponseDTO resultado = livroService.diminuirQuantidadeDisponivel(1L, 2);

        assertEquals(1, livro.getQuantidadeDisponivel());
        assertEquals(1, resultado.quantidadeDisponivel());
    }

    @Test
    void deveLancarExcecaoQuandoQuantidadeDisponivelInsuficiente() {
        Livro livro = criarLivroEntity(1L, 5, 1);
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.diminuirQuantidadeDisponivel(1L, 2)
        );

        assertEquals("Quantidade disponível insuficiente.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deveLancarExcecaoAoDiminuirComQuantidadeNaoPositiva() {
        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.diminuirQuantidadeDisponivel(1L, 0)
        );

        assertEquals("A quantidade informada deve ser maior que zero.", excecao.getMessage());
        verifyNoInteractions(livroRepository);
    }

    @Test
    void deveAumentarQuantidadeDisponivelComSucesso() {
        Livro livro = criarLivroEntity(1L, 5, 2);
        LivroResponseDTO dto = criarLivroResponse(1L, 5, 4);

        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));
        when(livroRepository.save(livro)).thenReturn(livro);
        when(livroMapper.toResponseDTO(livro)).thenReturn(dto);

        LivroResponseDTO resultado = livroService.aumentarQuantidadeDisponivel(1L, 2);

        assertEquals(4, livro.getQuantidadeDisponivel());
        assertEquals(4, resultado.quantidadeDisponivel());
    }

    @Test
    void deveLancarExcecaoAoAumentarAlemDaQuantidadeTotal() {
        Livro livro = criarLivroEntity(1L, 5, 4);
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));

        IllegalArgumentException excecao = assertThrows(
                IllegalArgumentException.class,
                () -> livroService.aumentarQuantidadeDisponivel(1L, 2)
        );

        assertEquals("A quantidade disponível não pode ser maior que a quantidade total.", excecao.getMessage());
        verify(livroRepository, never()).save(any(Livro.class));
    }

    @Test
    void deveExcluirLivroComSucesso() {
        Livro livro = criarLivroEntity(1L, 5, 5);
        when(livroRepository.findById(1L)).thenReturn(Optional.of(livro));

        livroService.excluir(1L);

        verify(livroRepository).delete(livro);
    }

    @Test
    void deveLancarExcecaoAoExcluirLivroInexistente() {
        when(livroRepository.findById(99L)).thenReturn(Optional.empty());

        LivroNaoEncontradoException excecao = assertThrows(
                LivroNaoEncontradoException.class,
                () -> livroService.excluir(99L)
        );

        assertEquals("Livro não encontrado.", excecao.getMessage());
        verify(livroRepository, never()).delete(any(Livro.class));
    }
}
