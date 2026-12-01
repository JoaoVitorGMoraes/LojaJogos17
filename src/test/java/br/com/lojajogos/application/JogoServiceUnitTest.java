package br.com.lojajogos.application;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import br.com.lojajogos.domain.Status;
import br.com.lojajogos.exception.RecursoEmUsoException;
import br.com.lojajogos.exception.RecursoNaoEncontradoException;
import br.com.lojajogos.repository.CategoriaRepository;
import br.com.lojajogos.repository.DesenvolvedoraRepository;
import br.com.lojajogos.repository.JogoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JogoServiceUnitTest {

    @Mock
    private JogoRepository jogoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private DesenvolvedoraRepository desenvolvedoraRepository;

    @InjectMocks
    private JogoService service;

    @Test
    void deveAlterarDadosECategoriaDoJogo() {
        Categoria original = new Categoria("Ação");
        Categoria nova = new Categoria("Aventura");
        Jogo jogo = novoJogo();
        original.adicionarJogo(jogo);
        when(jogoRepository.findComCategoriaEDesenvolvedoraById(1L)).thenReturn(Optional.of(jogo));
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(nova));

        Jogo alterado = service.alterar(
                1L, "Nova descrição", new BigDecimal("75.90"), new BigDecimal("3.000"), 2L, null);

        assertEquals("Nova descrição", alterado.getDescricao());
        assertEquals(nova, alterado.getCategoria());
        assertEquals(0, original.getJogos().size());
        assertEquals(1, nova.getJogos().size());
    }

    @Test
    void deveInativarJogo() {
        Jogo jogo = novoJogo();
        new Categoria("Ação").adicionarJogo(jogo);
        when(jogoRepository.findComCategoriaEDesenvolvedoraById(1L)).thenReturn(Optional.of(jogo));

        assertEquals(Status.INATIVO, service.alterarStatus(1L, Status.INATIVO).getStatus());
    }

    @Test
    void deveExcluirJogoEAplicarFlush() {
        Jogo jogo = novoJogo();
        when(jogoRepository.findComCategoriaEDesenvolvedoraById(1L)).thenReturn(Optional.of(jogo));

        service.excluir(1L);

        verify(jogoRepository).delete(jogo);
        verify(jogoRepository).flush();
    }

    @Test
    void deveRejeitarJogoInexistente() {
        when(jogoRepository.findComCategoriaEDesenvolvedoraById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.buscarPorId(99L));
    }

    @Test
    void deveRejeitarOrdenacaoNaoPermitida() {
        PageRequest pagina = PageRequest.of(0, 10, Sort.by("categoria.nome"));

        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> service.listar(null, null, null, null, null, pagina));

        assertEquals("Campo de ordenação inválido: categoria.nome", erro.getMessage());
    }

    @Test
    void categoriaComJogosNaoPodeSerExcluida() {
        CategoriaService categoriaService = new CategoriaService(categoriaRepository, jogoRepository);
        when(categoriaRepository.findById(5L)).thenReturn(Optional.of(new Categoria("Ação")));
        when(jogoRepository.existsByCategoriaId(5L)).thenReturn(true);

        assertThrows(RecursoEmUsoException.class, () -> categoriaService.excluir(5L));
    }

    private Jogo novoJogo() {
        return new Jogo(
                "UNIT-001",
                "Jogo unitário",
                "Descrição",
                new BigDecimal("10.000"),
                new BigDecimal("49.90"),
                new BigDecimal("2.000"),
                LocalDate.of(2026, 9, 29));
    }
}
