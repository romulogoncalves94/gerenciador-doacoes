package com.gerenciador.doacoes.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "beneficiarios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiario {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "{beneficiario.nome.notblank}")
	@Size(max = 120)
	@Column(nullable = false, length = 120)
	private String nome;

	@Size(max = 14)
	@Column(unique = true, length = 14)
	private String cpf;

	@Size(max = 20)
	@Column(length = 20)
	private String telefone;

	@NotBlank(message = "{beneficiario.necessidadePrincipal.notblank}")
	@Size(max = 255)
	@Column(nullable = false, length = 255)
	private String necessidadePrincipal;

	@Min(value = 1, message = "{beneficiario.numeroPessoas.min}")
	private Integer numeroPessoas;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	public void prePersist() {
		LocalDateTime now = LocalDateTime.now();
		createdAt = now;
		updatedAt = now;
	}

	@PreUpdate
	public void preUpdate() {
		updatedAt = LocalDateTime.now();
	}

}
