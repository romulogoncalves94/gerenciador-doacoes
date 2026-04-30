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
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "instituicoes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Instituicao {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "{instituicao.nome.notblank}")
	@Size(max = 120)
	@Column(nullable = false, length = 120)
	private String nome;

	@NotBlank(message = "{instituicao.cnpj.notblank}")
	@Size(max = 18)
	@Column(nullable = false, unique = true, length = 18)
	private String cnpj;

	@NotBlank(message = "{instituicao.endereco.notblank}")
	@Size(max = 255)
	@Column(nullable = false)
	private String endereco;

	@Size(max = 20)
	@Column(length = 20)
	private String telefone;

	@Email
	@Size(max = 120)
	@Column(length = 120)
	private String email;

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
