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
public class DoadorDTO {

	private Long id;

	@NotBlank(message = "{doador.nome.notblank}")
	@Size(max = 120)
	private String nome;

	@NotBlank(message = "{doador.telefone.notblank}")
	@Size(max = 20)
	private String telefone;

	@Email(message = "{doador.email.invalid}")
	@Size(max = 120)
	private String email;

	@Size(max = 14)
	private String cpf;

	@Size(max = 255)
	private String endereco;

}
