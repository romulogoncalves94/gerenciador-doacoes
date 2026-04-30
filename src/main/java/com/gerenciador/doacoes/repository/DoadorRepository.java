package com.gerenciador.doacoes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gerenciador.doacoes.model.Doador;

public interface DoadorRepository extends JpaRepository<Doador, Long> {

	List<Doador> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);
	List<Doador> findAllByOrderByNomeAsc();
	boolean existsByCpf(String cpf);
	boolean existsByCpfAndIdNot(String cpf, Long id);

}
