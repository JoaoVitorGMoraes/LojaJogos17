package br.com.lojajogos.api.dto;

import br.com.lojajogos.api.validation.CnpjValido;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DesenvolvedoraRequest(

    @NotBlank(message = "Nome é obrigatório")
    @Size(max = 150, message = "Nome deve possuir no máximo 150 caracteres")
    String nome,

    @NotBlank(message = "CNPJ é obrigatório")
    @CnpjValido
    String cnpj

) {
}
