package br.com.lojajogos;

import br.com.lojajogos.domain.Desenvolvedora;
import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
import br.com.lojajogos.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JogoApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private DesenvolvedoraRepository desenvolvedoraRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void configurarMockMvc() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(context)
            .build();
    }

    @Test
    void deveCadastrarJogoERetornar201() throws Exception {

        Categoria categoria = categoriaRepository.save(
            new Categoria("Categoria API"));

        Desenvolvedora desenvolvedora = desenvolvedoraRepository.save(
            new Desenvolvedora(
                "Desenvolvedora API",
                "22222222000192"));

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
                """.formatted(
            categoria.getId(),
            desenvolvedora.getId());

        mockMvc.perform(
                post("/api/jogos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(json))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.codigo")
                .value("API-001"));
    }
}
