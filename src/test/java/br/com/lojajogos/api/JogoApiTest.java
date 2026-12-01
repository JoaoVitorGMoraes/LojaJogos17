package br.com.lojajogos.api;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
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
class JogoApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private DesenvolvedoraRepository desenvolvedoraRepository;

    @Autowired
    private JogoRepository jogoRepository;

    @Test
    void deveCadastrarJogoERetornar201() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria API"));
        Desenvolvedora desenvolvedora = desenvolvedoraRepository.save(
                new Desenvolvedora("Desenvolvedora API", "11222333000181"));

        String json = """
                {
                  "codigo": "API-001",
                  "nome": "Jogo criado pela API",
                  "saldoEstoque": 10.000,
                  "valorUnitario": 49.90,
                  "estoqueMinimo": 2.000,
                  "categoriaId": %d,
                  "desenvolvedoraId": %d
                }
                """.formatted(categoria.getId(), desenvolvedora.getId());

        mockMvc.perform(post("/api/jogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.codigo").value("API-001"))
                .andExpect(jsonPath("$.categoriaNome").value("Categoria API"))
                .andExpect(jsonPath("$.desenvolvedoraNome").value("Desenvolvedora API"));
    }

    @Test
    void deveRetornar400ComErrosPorCampo() throws Exception {
        mockMvc.perform(post("/api/jogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Um ou mais campos são inválidos"))
                .andExpect(jsonPath("$.fields.codigo").exists())
                .andExpect(jsonPath("$.fields.categoriaId").exists());
    }

    @Test
    void deveRetornar404ParaJogoInexistente() throws Exception {
        mockMvc.perform(get("/api/jogos/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Jogo não encontrado"))
                .andExpect(jsonPath("$.path").value("/api/jogos/" + Long.MAX_VALUE));
    }

    @Test
    void deveAlterarStatusEMovimentarEstoque() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria operações"));
        Jogo jogo = salvarJogo(categoria, "API-OPERACOES-001", "Descrição original");

        String alteracao = """
                {
                  "descricao": "Descrição alterada",
                  "valorUnitario": 59.90,
                  "estoqueMinimo": 4.000,
                  "categoriaId": %d,
                  "desenvolvedoraId": null
                }
                """.formatted(categoria.getId());

        mockMvc.perform(put("/api/jogos/{id}", jogo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(alteracao))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorUnitario").value(59.9));

        mockMvc.perform(put("/api/jogos/{id}/status", jogo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"INATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INATIVO"));

        mockMvc.perform(post("/api/jogos/{id}/estoque/entradas", jogo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":3.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoEstoque").value(13.0));

        mockMvc.perform(post("/api/jogos/{id}/estoque/saidas", jogo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":2.000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldoEstoque").value(11.0));
    }

    @Test
    void devePesquisarJogosComFiltrosEPaginacao() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria pesquisa"));
        salvarJogo(categoria, "API-PESQUISA-001", "Corrida de kart");
        salvarJogo(categoria, "API-PESQUISA-002", "Futebol de rua");

        mockMvc.perform(get("/api/jogos")
                        .param("descricao", "kart")
                        .param("categoriaId", categoria.getId().toString())
                        .param("page", "0")
                        .param("size", "5")
                        .param("sort", "nome,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo.length()").value(1))
                .andExpect(jsonPath("$.conteudo[0].codigo").value("API-PESQUISA-001"))
                .andExpect(jsonPath("$.totalElementos").value(1));
    }

    @Test
    void deveExcluirJogo() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria exclusão"));
        Jogo jogo = salvarJogo(categoria, "API-EXCLUSAO-001", "Jogo descartável");

        mockMvc.perform(delete("/api/jogos/{id}", jogo.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void naoDeveRetirarQuantidadeMaiorQueOSaldo() throws Exception {
        Categoria categoria = categoriaRepository.save(new Categoria("Categoria saldo"));
        Jogo jogo = salvarJogo(categoria, "API-SALDO-001", "Jogo com saldo limitado");

        mockMvc.perform(post("/api/jogos/{id}/estoque/saidas", jogo.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"quantidade\":10.001}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo de estoque insuficiente"));
    }

    @Test
    void deveRejeitarCampoDeOrdenacaoNaoPermitido() throws Exception {
        mockMvc.perform(get("/api/jogos").param("sort", "desenvolvedora.nome,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Campo de ordenação inválido: desenvolvedora.nome"));
    }

    private Jogo salvarJogo(Categoria categoria, String codigo, String descricao) {
        Jogo jogo = new Jogo(
                codigo,
                "Jogo " + codigo,
                descricao,
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
        categoria.adicionarJogo(jogo);
        return jogoRepository.save(jogo);
    }
}
