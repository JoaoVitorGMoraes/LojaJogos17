package br.com.lojajogos;

import br.com.lojajogos.application.JogoService;
import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.JogoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class JogoServiceTest {

    @Autowired
    private JogoService jogoService;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private JogoRepository jogoRepository;

    @Test
    void deveCadastrarJogoComCategoria() {
        Categoria categoria = categoriaRepository.save(
                new Categoria("Ação")
        );

        Jogo cadastrado = jogoService.cadastrar(
                novoJogo("TESTE-001"),
                categoria.getId(),
                null
        );

        assertNotNull(cadastrado.getId());
        assertEquals(categoria.getId(), cadastrado.getCategoria().getId());
    }

    private Jogo novoJogo(String codigo) {
        return new Jogo(
                codigo,
                "Minecraft",
                "Jogo de construção",
                new BigDecimal("10.000"),
                new BigDecimal("12.90"),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 8, 20)
        );
    }
}