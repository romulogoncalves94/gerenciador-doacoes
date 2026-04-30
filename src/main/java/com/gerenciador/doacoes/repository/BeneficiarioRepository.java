package com.gerenciador.doacoes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gerenciador.doacoes.model.Beneficiario;

public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

	List<Beneficiario> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
	List<Beneficiario> findAllByOrderByNomeAsc();
	boolean existsByCpf(String cpf);
	boolean existsByCpfAndIdNot(String cpf, Long id);

}
