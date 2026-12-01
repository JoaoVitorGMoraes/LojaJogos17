package br.com.lojajogos.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentoFiscalTest {

    @Test
    void deveValidarCpf() {
        assertTrue(DocumentoFiscal.cpfValido("52998224725"));
        assertFalse(DocumentoFiscal.cpfValido("52998224724"));
        assertFalse(DocumentoFiscal.cpfValido("11111111111"));
        assertFalse(DocumentoFiscal.cpfValido("529.982.247-25"));
        assertFalse(DocumentoFiscal.cpfValido(null));
    }

    @Test
    void deveValidarCnpj() {
        assertTrue(DocumentoFiscal.cnpjValido("11222333000181"));
        assertFalse(DocumentoFiscal.cnpjValido("11222333000182"));
        assertFalse(DocumentoFiscal.cnpjValido("00000000000000"));
        assertFalse(DocumentoFiscal.cnpjValido("1122233300018"));
    }

    @Test
    void pessoaDeveRejeitarCpfInvalidoENormalizarEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Pessoa("Ana", "ana@exemplo.com", "12345678900", java.time.LocalDate.now()));

        Pessoa pessoa = new Pessoa("Ana", "  ANA@Exemplo.com ", "52998224725", java.time.LocalDate.now());
        org.junit.jupiter.api.Assertions.assertEquals("ana@exemplo.com", pessoa.getEmail());
    }
}
