package com.gerenciador.doacoes.service.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.gerenciador.doacoes.model.enums.CategoriaDoacao;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DoacaoDTO {

	private Long id;

	@NotNull(message = "{doacao.instituicao.notnull}")
	private Long instituicaoId;

	@NotNull(message = "{doacao.doador.notnull}")
	private Long doadorId;

	@NotBlank(message = "{doacao.descricao.notblank}")
	private String descricao;

	@NotNull(message = "{doacao.categoria.notnull}")
	private CategoriaDoacao categoria;

	@NotNull
	@Min(value = 1, message = "{doacao.quantidade.min}")
	private Integer quantidade;

	@NotNull(message = "{doacao.dataRecebimento.notnull}")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate dataRecebimento;

}
