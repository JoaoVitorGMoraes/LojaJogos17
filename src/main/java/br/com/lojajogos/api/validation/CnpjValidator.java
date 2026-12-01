package br.com.lojajogos.api.validation;

import br.com.lojajogos.domain.DocumentoFiscal;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class CnpjValidator implements ConstraintValidator<CnpjValido, String> {

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // nulo é tratado por @NotBlank; aqui só conferimos os dígitos verificadores
        return value == null || DocumentoFiscal.cnpjValido(value);
    }
}
