package com.biblioteca.livro.controller;

import com.biblioteca.livro.business.LivroService;
import com.biblioteca.livro.business.dtos.LivroAtualizacaoDTO;
import com.biblioteca.livro.business.dtos.LivroDisponibilidadeResponseDTO;
import com.biblioteca.livro.business.dtos.LivroRequestDTO;
import com.biblioteca.livro.business.dtos.LivroResponseDTO;
import com.biblioteca.livro.infrastructure.client.UsuarioClient;
import com.biblioteca.livro.infrastructure.exception.LivroNaoEncontradoException;
import com.biblioteca.livro.infrastructure.security.JwtUtil;
import com.biblioteca.livro.infrastructure.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.cors.CorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LivroController.class)
@Import(SecurityConfig.class)
class LivroControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private LivroService livroService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UsuarioClient usuarioClient;

    @MockitoBean
    private CorsConfigurationSource corsConfigurationSource;

    private LivroResponseDTO criarLivroEsperado() {
        return new LivroResponseDTO(
                1L,
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                5,
                5
        );
    }

    @Test
    void deveCadastrarLivroComoAdminERetornarCreated() throws Exception {
        LivroRequestDTO request = new LivroRequestDTO(
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                5
        );

        when(livroService.cadastrar(any(LivroRequestDTO.class)))
                .thenReturn(criarLivroEsperado());

        mockMvc.perform(post("/livros")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5));
    }

    @Test
    void deveNegarCadastroParaUsuarioComum() throws Exception {
        LivroRequestDTO request = new LivroRequestDTO(
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro",
                "Literatura Brasileira",
                1899,
                5
        );

        mockMvc.perform(post("/livros")
                        .with(user("lucas@email.com").roles("USER"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveRetornarBadRequestQuandoCadastroForInvalido() throws Exception {
        LivroRequestDTO request = new LivroRequestDTO(
                "",
                "",
                "",
                "",
                null,
                -1
        );

        mockMvc.perform(post("/livros")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"));
    }

    @Test
    void deveNegarConsultaQuandoNaoEstiverAutenticado() throws Exception {
        mockMvc.perform(get("/livros"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deveListarLivrosPaginadosComoUser() throws Exception {
        when(livroService.listarLivros(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(criarLivroEsperado()), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/livros")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].titulo").value("Dom Casmurro"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deveBuscarLivroPorIdERetornarOk() throws Exception {
        when(livroService.buscarPorId(1L)).thenReturn(criarLivroEsperado());

        mockMvc.perform(get("/livros/1")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("978-8535902778"));
    }

    @Test
    void deveRetornarNotFoundQuandoLivroNaoExiste() throws Exception {
        when(livroService.buscarPorId(99L))
                .thenThrow(new LivroNaoEncontradoException("Livro não encontrado."));

        mockMvc.perform(get("/livros/99")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Não encontrado"))
                .andExpect(jsonPath("$.mensagem").value("Livro não encontrado."));
    }

    @Test
    void devePesquisarPorTituloAutorIsbnECategoria() throws Exception {
        PageImpl<LivroResponseDTO> pagina =
                new PageImpl<>(List.of(criarLivroEsperado()), PageRequest.of(0, 10), 1);

        when(livroService.buscarPorTitulo(eq("Dom"), any(Pageable.class))).thenReturn(pagina);
        when(livroService.buscarPorAutor(eq("Machado"), any(Pageable.class))).thenReturn(pagina);
        when(livroService.buscarPorISBN("978-8535902778")).thenReturn(criarLivroEsperado());
        when(livroService.buscarPorCategoria(eq("Literatura"), any(Pageable.class))).thenReturn(pagina);

        mockMvc.perform(get("/livros/titulo")
                        .param("titulo", "Dom")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].titulo").value("Dom Casmurro"));

        mockMvc.perform(get("/livros/autor")
                        .param("autor", "Machado")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].autor").value("Machado de Assis"));

        mockMvc.perform(get("/livros/isbn/978-8535902778")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-8535902778"));

        mockMvc.perform(get("/livros/categoria")
                        .param("categoria", "Literatura")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].categoria").value("Literatura Brasileira"));
    }

    @Test
    void deveAtualizarLivroComoAdminERetornarOk() throws Exception {
        LivroAtualizacaoDTO request = new LivroAtualizacaoDTO(
                null,
                null,
                "Dom Casmurro - Revisado",
                null,
                null,
                null
        );

        LivroResponseDTO atualizado = new LivroResponseDTO(
                1L,
                "978-8535902778",
                "Machado de Assis",
                "Dom Casmurro - Revisado",
                "Literatura Brasileira",
                1899,
                5,
                5
        );

        when(livroService.atualizar(eq(1L), any(LivroAtualizacaoDTO.class)))
                .thenReturn(atualizado);

        mockMvc.perform(patch("/livros/1")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Dom Casmurro - Revisado"));
    }

    @Test
    void deveListarDisponiveisEVerificarDisponibilidade() throws Exception {
        when(livroService.listarDisponiveis(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(criarLivroEsperado()), PageRequest.of(0, 10), 1));

        when(livroService.verificarDisponibilidade(1L))
                .thenReturn(new LivroDisponibilidadeResponseDTO(1L, "Dom Casmurro", 5, 5, true));

        mockMvc.perform(get("/livros/disponiveis")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].quantidadeDisponivel").value(5));

        mockMvc.perform(get("/livros/1/disponibilidade")
                        .with(user("lucas@email.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disponivel").value(true))
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5));
    }

    @Test
    void deveDiminuirEAumentarDisponibilidadeComoAdmin() throws Exception {
        LivroResponseDTO aposDiminuir = new LivroResponseDTO(
                1L, "978-8535902778", "Machado de Assis", "Dom Casmurro",
                "Literatura Brasileira", 1899, 5, 4
        );
        LivroResponseDTO aposAumentar = criarLivroEsperado();

        when(livroService.diminuirQuantidadeDisponivel(1L, 1)).thenReturn(aposDiminuir);
        when(livroService.aumentarQuantidadeDisponivel(1L, 1)).thenReturn(aposAumentar);

        mockMvc.perform(patch("/livros/1/disponibilidade/diminuir")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeDisponivel").value(4));

        mockMvc.perform(patch("/livros/1/disponibilidade/aumentar")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeDisponivel").value(5));
    }

    @Test
    void deveExcluirLivroComoAdminERetornarNoContent() throws Exception {
        doNothing().when(livroService).excluir(1L);

        mockMvc.perform(delete("/livros/1")
                        .with(user("admin@email.com").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNoContent());
    }
}
