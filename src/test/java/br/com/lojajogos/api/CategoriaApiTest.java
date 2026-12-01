package br.com.lojajogos.api;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.JogoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class CategoriaApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private JogoRepository jogoRepository;

    @Test
    void deveCadastrarCategoriaERetornar201() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  Corrida API  \"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.nome").value("Corrida API"))
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void deveRejeitarNomeDuplicadoSemDiferenciarMaiusculas() throws Exception {
        categoriaRepository.save(new Categoria("Estratégia API"));

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"estratégia api\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Nome da categoria já cadastrado"));
    }

    @Test
    void deveAlterarNomeEStatus() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Puzzle API"));

        mockMvc.perform(put("/api/categorias/{id}", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Quebra-cabeça API\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Quebra-cabeça API"));

        mockMvc.perform(put("/api/categorias/{id}/status", categoria.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));
    }

    @Test
    void devePesquisarComFiltroEPaginacao() throws Exception {
        categoriaRepository.save(new Categoria("Plataforma API"));
        categoriaRepository.save(new Categoria("Simulação API"));

        mockMvc.perform(get("/api/categorias")
                        .param("nome", "plataforma api")
                        .param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].nome").value("Plataforma API"))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.tamanho").value(5));
    }

    @Test
    void deveExcluirCategoriaSemJogos() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Descartável API"));

        mockMvc.perform(delete("/api/categorias/{id}", categoria.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveExcluirCategoriaComJogos() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Em uso API"));
        Jogo jogo = new Jogo(
                "CAT-EM-USO-001",
                "Jogo vinculado",
                "Jogo que impede a exclusão",
                new BigDecimal("1.000"),
                new BigDecimal("99.90"),
                LocalDate.of(2026, 9, 29));
        categoria.adicionarJogo(jogo);
        jogoRepository.save(jogo);

        mockMvc.perform(delete("/api/categorias/{id}", categoria.getId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Categoria não pode ser excluída porque possui jogos"));
    }

    @Test
    void deveRetornar404ParaCategoriaInexistente() throws Exception {
        mockMvc.perform(get("/api/categorias/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Categoria não encontrada"));
    }

    @Test
    void deveRetornar400ParaJsonInvalido() throws Exception {
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{nome:"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("JSON ausente ou inválido"));
    }

    @Test
    void deveRejeitarCampoDeOrdenacaoNaoPermitido() throws Exception {
        mockMvc.perform(get("/api/categorias").param("sort", "jogos,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Campo de ordenação inválido: jogos"));
    }
}
