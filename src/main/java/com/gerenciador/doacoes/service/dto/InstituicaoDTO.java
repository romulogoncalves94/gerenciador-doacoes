package com.gerenciador.doacoes.service.dto;

import jakarta.validation.constraints.Email;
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
public class InstituicaoDTO {

	private Long id;

	@NotBlank(message = "{instituicao.nome.notblank}")
	@Size(max = 120)
	private String nome;

	@NotBlank(message = "{instituicao.cnpj.notblank}")
	@Size(max = 18)
	private String cnpj;

	@NotBlank(message = "{instituicao.endereco.notblank}")
	@Size(max = 255)
	private String endereco;

	@Size(max = 20)
	private String telefone;

	@Email
	@Size(max = 120)
	private String email;

}
