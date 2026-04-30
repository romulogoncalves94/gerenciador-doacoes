package com.gerenciador.doacoes.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gerenciador.doacoes.model.Beneficiario;
import com.gerenciador.doacoes.repository.BeneficiarioRepository;
import com.gerenciador.doacoes.repository.DoacaoRepository;
import com.gerenciador.doacoes.service.dto.BeneficiarioDTO;

import lombok.RequiredArgsConstructor;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class BeneficiarioService {

	private final BeneficiarioRepository beneficiarioRepository;
	private final DoacaoRepository doacaoRepository;

	public List<Beneficiario> listarTodos(String nome) {
		if (isNull(nome) || nome.isBlank()) {
			return beneficiarioRepository.findAllByOrderByNomeAsc();
		}

		return beneficiarioRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim());
	}

	public Beneficiario buscarPorId(Long id) {
		return beneficiarioRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Beneficiário não encontrado."));
	}

	@Transactional
	public Beneficiario salvar(BeneficiarioDTO form) {
		var beneficiario = isNull(form.getId()) ? new Beneficiario() : buscarPorId(form.getId());
		beneficiario.setNome(limparObrigatorio(form.getNome()));
		beneficiario.setCpf(limparOpcional(form.getCpf()));
		beneficiario.setTelefone(limparOpcional(form.getTelefone()));
		beneficiario.setNecessidadePrincipal(limparObrigatorio(form.getNecessidadePrincipal()));
		beneficiario.setNumeroPessoas(form.getNumeroPessoas());
		validarCpfUnico(beneficiario);
		return beneficiarioRepository.save(beneficiario);
	}

	public BeneficiarioDTO montarFormulario(Beneficiario beneficiario) {
		return BeneficiarioDTO.builder()
			.id(beneficiario.getId())
			.nome(beneficiario.getNome())
			.cpf(beneficiario.getCpf())
			.telefone(beneficiario.getTelefone())
			.necessidadePrincipal(beneficiario.getNecessidadePrincipal())
			.numeroPessoas(beneficiario.getNumeroPessoas())
			.build();
	}

	@Transactional
	public void excluir(Long id) {
		if (doacaoRepository.existsByBeneficiarioId(id)) {
			throw new RegraNegocioException("Não é possível excluir: existem doações vinculadas.");
		}

		beneficiarioRepository.delete(buscarPorId(id));
	}

	private void validarCpfUnico(Beneficiario beneficiario) {
		if (isNull(beneficiario.getCpf())) {
			return;
		}

		var isBeneficiarioExistente = isNull(beneficiario.getId())
			? beneficiarioRepository.existsByCpf(beneficiario.getCpf())
			: beneficiarioRepository.existsByCpfAndIdNot(beneficiario.getCpf(), beneficiario.getId());

		if (isBeneficiarioExistente) {
			throw new RegraNegocioException("Já existe um beneficiário cadastrado com este CPF.");
		}
	}

	private String limparObrigatorio(String valor) {
		return isNull(valor) ? null : valor.trim();
	}

	private String limparOpcional(String valor) {
		if (isNull(valor)) {
			return null;
		}

		var limpo = valor.trim();
		return limpo.isEmpty() ? null : limpo;
	}
}