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
@Table(name = "doadores")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doador {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "{doador.nome.notblank}")
	@Size(max = 120)
	@Column(nullable = false, length = 120)
	private String nome;

	@NotBlank(message = "{doador.telefone.notblank}")
	@Size(max = 20)
	@Column(nullable = false, length = 20)
	private String telefone;

	@Email(message = "{doador.email.invalid}")
	@Size(max = 120)
	@Column(length = 120)
	private String email;

	@Size(max = 14)
	@Column(unique = true, length = 14)
	private String cpf;

	@Size(max = 255)
	@Column(length = 255)
	private String endereco;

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
