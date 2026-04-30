package com.gerenciador.doacoes.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.gerenciador.doacoes.model.enums.CategoriaDoacao;
import com.gerenciador.doacoes.model.enums.StatusDoacao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "doacoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doacao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "{doacao.descricao.notblank}")
	@Column(nullable = false, length = 255)
	private String descricao;

	@NotNull(message = "{doacao.categoria.notnull}")
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private CategoriaDoacao categoria;

	@NotNull
	@Min(value = 1, message = "{doacao.quantidade.min}")
	@Column(nullable = false)
	private Integer quantidade;

	@NotNull(message = "{doacao.dataRecebimento.notnull}")
	@Column(nullable = false)
	private LocalDate dataRecebimento;

	private LocalDate dataEntrega;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	@Builder.Default
	private StatusDoacao status = StatusDoacao.PENDENTE;

	@NotNull(message = "{doacao.instituicao.notnull}")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "instituicao_id", nullable = false)
	private Instituicao instituicao;

	@NotNull(message = "{doacao.doador.notnull}")
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "doador_id", nullable = false)
	private Doador doador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "beneficiario_id")
	private Beneficiario beneficiario;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
		if (status == null) {
			status = StatusDoacao.PENDENTE;
		}
	}

	@PreUpdate
	public void preUpdate() {
		updatedAt = LocalDateTime.now();
	}

}
