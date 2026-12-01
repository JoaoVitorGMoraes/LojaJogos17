package br.com.lojajogos;

import br.com.lojajogos.domain.Categoria;
import br.com.lojajogos.domain.Jogo;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("test")
class PersistenciaJpaTest {

    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void devePersistirERelerCategoriaEJogo() {
        Categoria categoria = new Categoria("Ação");

        Jogo jogo = new Jogo(
                "7891000000019",
                "Elden Ring",
                "RPG de ação",
                new BigDecimal("10.000"),
                new BigDecimal("89.90"),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 3, 10)
        );

        categoria.adicionarJogo(jogo);

        entityManager.persist(categoria);
        entityManager.persist(jogo);
        entityManager.flush();

        Long jogoId = jogo.getId();

        entityManager.clear();

        Jogo recuperado = entityManager.find(Jogo.class, jogoId);

        assertEquals(
                "Ação",
                recuperado.getCategoria().getNome()
        );
    }


    @Test
    @Transactional
    void deveTerTodosOsChangeSetsRegistrados() {
        var registros = entityManager.createNativeQuery("""
            SELECT id, filename, exectype
            FROM databasechangelog
            ORDER BY orderexecuted
            """)
                .getResultList();

        System.out.println("=== CHANGESETS REGISTRADOS ===");

        for (Object registro : registros) {
            Object[] colunas = (Object[]) registro;
            System.out.println(
                    colunas[0] + " | " + colunas[1] + " | " + colunas[2]
            );
        }

        System.out.println("=== TOTAL: " + registros.size() + " ===");

        assertEquals(33, registros.size());
    }

    @Test
    @Transactional
    void deveRejeitarCodigoDuplicado() {
        Categoria categoria = new Categoria("Ação");

        Jogo jogo = new Jogo(
                "7891000000020",
                "Cyberpunk 2077",
                "RPG de mundo aberto",
                new BigDecimal("10.000"),
                new BigDecimal("100.00"),
                new BigDecimal("1.000"),
                LocalDate.of(2026, 3, 10)
        );

        categoria.adicionarJogo(jogo);

        entityManager.persist(categoria);
        entityManager.persist(jogo);
        entityManager.flush();

        assertThrows(
                PersistenceException.class,
                () -> entityManager.createNativeQuery("""
                        INSERT INTO jogo
                            (codigo, nome, saldo_estoque,
                             valor_unitario, data_cadastro, status,
                             categoria_id, estoque_minimo)
                        VALUES
                            ('7891000000020', 'Outro jogo', 5.000,
                             50.00, '2026-03-10', 'ATIVO',
                             :categoriaId, 0)
                        """)
                        .setParameter("categoriaId", categoria.getId())
                        .executeUpdate()
        );
    }

    @Test
    @Transactional
    void deveRejeitarSaldoNegativo() {
        Categoria categoria = new Categoria("Ação");

        entityManager.persist(categoria);
        entityManager.flush();

        assertThrows(
                PersistenceException.class,
                () -> entityManager.createNativeQuery("""
                        INSERT INTO jogo
                            (codigo, nome, saldo_estoque,
                             valor_unitario, data_cadastro, status,
                             categoria_id, estoque_minimo)
                        VALUES
                            ('7891000000021', 'Jogo inválido', -1.000,
                             50.00, '2026-03-10', 'ATIVO',
                             :categoriaId, 0)
                        """)
                        .setParameter("categoriaId", categoria.getId())
                        .executeUpdate()
        );
    }
}
