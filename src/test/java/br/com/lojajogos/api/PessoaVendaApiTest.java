package br.com.lojajogos.api;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.JogoRepository;
import br.com.lojajogos.support.DocumentosTeste;
import com.jayway.jsonpath.JsonPath;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Transactional
class PessoaVendaApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private JogoRepository jogoRepository;

    @Test
    void deveRejeitarCpfInvalido() throws Exception {
        mockMvc.perform(post("/api/pessoas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nome":"Ana","email":"ana.invalida@teste.com","cpf":"12345678900"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.cpf").value("CPF inválido"));
    }

    @Test
    void deveRejeitarCpfDuplicado() throws Exception {
        String cpf = DocumentosTeste.cpf("987654321");
        cadastrarPessoa("Primeira", "primeira@teste.com", cpf);

        mockMvc.perform(post("/api/pessoas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pessoaJson("Segunda", "segunda@teste.com", cpf)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("CPF já cadastrado"));
    }

    @Test
    void deveRealizarVendaCompletaPelaApi() throws Exception {
        Long pessoaCliente = cadastrarPessoa("Cliente API", "cliente.api@teste.com", DocumentosTeste.cpf("111222333"));
        Long pessoaVendedor = cadastrarPessoa("Vendedor API", "vendedor.api@teste.com", DocumentosTeste.cpf("444555666"));

        Long clienteId = idDe(mockMvc.perform(post("/api/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pessoaId\":%d,\"telefone\":\"(17) 90000-0000\"}".formatted(pessoaCliente)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        Long vendedorId = idDe(mockMvc.perform(post("/api/colaboradores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"pessoaId":%d,"matricula":"API-VEN-1","funcao":"VENDEDOR","dataAdmissao":"2026-09-29"}
                                """.formatted(pessoaVendedor)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());

        Categoria categoria = categoriaRepository.save(new Categoria("Categoria venda API"));
        Jogo jogo = new Jogo("VENDA-API-1", "Jogo vendido", "Descrição", new BigDecimal("4.000"),
                new BigDecimal("100.00"), LocalDate.now());
        categoria.adicionarJogo(jogo);
        jogoRepository.save(jogo);

        Long vendaId = idDe(mockMvc.perform(post("/api/vendas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"clienteId\":%d,\"vendedorId\":%d}".formatted(clienteId, vendedorId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABERTA"))
                .andReturn().getResponse().getContentAsString());

        mockMvc.perform(post("/api/vendas/{id}/itens", vendaId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jogoId\":%d,\"quantidade\":2}".formatted(jogo.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(200.0));

        mockMvc.perform(post("/api/vendas/{id}/finalizacao", vendaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FINALIZADA"));

        mockMvc.perform(get("/api/jogos/{id}", jogo.getId()))
                .andExpect(jsonPath("$.saldoEstoque").value(2.0));

        mockMvc.perform(post("/api/vendas/{id}/cancelamento", vendaId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Somente vendas abertas podem ser alteradas"));
    }

    private Long cadastrarPessoa(String nome, String email, String cpf) throws Exception {
        return idDe(mockMvc.perform(post("/api/pessoas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pessoaJson(nome, email, cpf)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString());
    }

    private static String pessoaJson(String nome, String email, String cpf) {
        return "{\"nome\":\"%s\",\"email\":\"%s\",\"cpf\":\"%s\"}".formatted(nome, email, cpf);
    }

    private static Long idDe(String json) {
        return ((Number) JsonPath.read(json, "$.id")).longValue();
    }
}
