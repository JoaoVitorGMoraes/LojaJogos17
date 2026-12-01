package br.com.lojajogos.support;

/**
 * Gera CPFs válidos para os testes a partir de uma base de 9 dígitos,
 * evitando depender de números "mágicos".
 */
public final class DocumentosTeste {

    private DocumentosTeste() {
    }

    public static String cpf(String base9) {
        if (!base9.matches("\\d{9}")) {
            throw new IllegalArgumentException("Base do CPF deve ter 9 dígitos");
        }
        int primeiro = digito(base9, 10);
        int segundo = digito(base9 + primeiro, 11);
        return base9 + primeiro + segundo;
    }

    private static int digito(String base, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += Character.getNumericValue(base.charAt(i)) * (pesoInicial - i);
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
