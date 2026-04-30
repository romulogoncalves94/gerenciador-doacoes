package com.gerenciador.doacoes.service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BeneficiarioDTO {

	private Long id;

	@NotBlank(message = "{beneficiario.nome.notblank}")
	@Size(max = 120)
	private String nome;

	@Size(max = 14)
	private String cpf;

	@Size(max = 20)
	private String telefone;

	@NotBlank(message = "{beneficiario.necessidadePrincipal.notblank}")
	@Size(max = 255)
	private String necessidadePrincipal;

	@Min(value = 1, message = "{beneficiario.numeroPessoas.min}")
	private Integer numeroPessoas;

}
