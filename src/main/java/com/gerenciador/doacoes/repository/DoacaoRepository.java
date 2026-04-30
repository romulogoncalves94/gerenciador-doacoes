package com.gerenciador.doacoes.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.gerenciador.doacoes.model.Doacao;
import com.gerenciador.doacoes.model.enums.StatusDoacao;

public interface DoacaoRepository extends JpaRepository<Doacao, Long>, JpaSpecificationExecutor<Doacao> {

	boolean existsByInstituicaoId(Long instituicaoId);
	boolean existsByDoadorId(Long doadorId);
	boolean existsByBeneficiarioId(Long beneficiarioId);
	long countByStatus(StatusDoacao status);
	List<Doacao> findTop5ByOrderByCreatedAtDesc();

	@Query("select count(distinct d.beneficiario.id) from Doacao d where d.status = com.gerenciador.doacoes.model.enums.StatusDoacao.ENTREGUE and d.beneficiario is not null")
	long contarBeneficiariosAtendidos();
}
