package com.gerenciador.doacoes.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gerenciador.doacoes.model.Instituicao;
import java.util.List;

public interface InstituicaoRepository extends JpaRepository<Instituicao, Long> {

	boolean existsByCnpj(String cnpj);
	boolean existsByCnpjAndIdNot(String cnpj, Long id);
	List<Instituicao> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

}
