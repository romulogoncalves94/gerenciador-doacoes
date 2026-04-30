package com.gerenciador.doacoes.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.gerenciador.doacoes.model.Beneficiario;
import com.gerenciador.doacoes.model.Doacao;
import com.gerenciador.doacoes.model.Doador;
import com.gerenciador.doacoes.model.Instituicao;
import com.gerenciador.doacoes.model.enums.CategoriaDoacao;
import com.gerenciador.doacoes.model.enums.StatusDoacao;
import com.gerenciador.doacoes.repository.BeneficiarioRepository;
import com.gerenciador.doacoes.repository.DoadorRepository;
import com.gerenciador.doacoes.repository.InstituicaoRepository;
import com.gerenciador.doacoes.service.dto.DoacaoDTO;
import com.gerenciador.doacoes.service.dto.EntregaDoacaoDTO;

@SpringBootTest
@Transactional
class DoacaoServiceIntegrationTest {

	@Autowired
	private DoacaoService doacaoService;

	@Autowired
	private InstituicaoRepository instituicaoRepository;

	@Autowired
	private DoadorRepository doadorRepository;

	@Autowired
	private BeneficiarioRepository beneficiarioRepository;

	@Test
	void deveRegistrarDoacaoComoPendente() {
		Instituicao instituicao = instituicaoRepository.save(Instituicao.builder()
			.nome("Casa Esperanca")
			.cnpj("00.000.000/0001-00")
			.endereco("Rua A, 10")
			.build());
		Doador doador = doadorRepository.save(Doador.builder()
			.nome("Maria")
			.telefone("11999999999")
			.build());

		Doacao doacao = doacaoService.registrarDoacao(DoacaoDTO.builder()
			.instituicaoId(instituicao.getId())
			.doadorId(doador.getId())
			.descricao("Cestas basicas")
			.categoria(CategoriaDoacao.ALIMENTO)
			.quantidade(5)
			.dataRecebimento(LocalDate.now())
			.build());

		assertNotNull(doacao.getId());
		assertEquals(StatusDoacao.PENDENTE, doacao.getStatus());
		assertEquals(instituicao.getId(), doacao.getInstituicao().getId());
	}

	@Test
	void deveExigirBeneficiarioParaConfirmarEntrega() {
		Instituicao instituicao = instituicaoRepository.save(Instituicao.builder()
			.nome("Casa Esperanca")
			.cnpj("00.000.000/0001-01")
			.endereco("Rua A, 10")
			.build());
		Doador doador = doadorRepository.save(Doador.builder()
			.nome("Joao")
			.telefone("11988888888")
			.build());
		beneficiarioRepository.save(Beneficiario.builder()
			.nome("Ana")
			.necessidadePrincipal("Alimentacao")
			.build());

		Doacao doacao = doacaoService.registrarDoacao(DoacaoDTO.builder()
			.instituicaoId(instituicao.getId())
			.doadorId(doador.getId())
			.descricao("Cobertores")
			.categoria(CategoriaDoacao.ROUPA)
			.quantidade(2)
			.dataRecebimento(LocalDate.now())
			.build());

		assertThrows(RegraNegocioException.class,
			() -> doacaoService.confirmarEntrega(doacao.getId(), EntregaDoacaoDTO.builder()
				.dataEntrega(LocalDate.now())
				.build()));
	}
}
