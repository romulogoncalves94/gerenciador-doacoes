package com.gerenciador.doacoes.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gerenciador.doacoes.model.Instituicao;
import com.gerenciador.doacoes.repository.DoacaoRepository;
import com.gerenciador.doacoes.repository.InstituicaoRepository;
import com.gerenciador.doacoes.service.dto.InstituicaoDTO;

import lombok.RequiredArgsConstructor;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class InstituicaoService {

	private final InstituicaoRepository instituicaoRepository;
	private final DoacaoRepository doacaoRepository;

	public List<Instituicao> listarTodas() {
		return instituicaoRepository.findAll();
	}

	public List<Instituicao> listarFiltradas(String nome) {
		if (nome == null || nome.isBlank()) {
			return listarTodas();
		}
		return instituicaoRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome);
	}

	public long contarInstituicoes() {
		return instituicaoRepository.count();
	}

	public Instituicao buscarPorId(Long id) {
		return instituicaoRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Instituição não encontrada."));
	}

	@Transactional
	public Instituicao salvar(InstituicaoDTO form) {
		var instituicao = isNull(form.getId()) ? new Instituicao() : buscarPorId(form.getId());
		instituicao.setNome(limparObrigatorio(form.getNome()));
		instituicao.setCnpj(limparObrigatorio(form.getCnpj()));
		instituicao.setEndereco(limparObrigatorio(form.getEndereco()));
		instituicao.setTelefone(limparOpcional(form.getTelefone()));
		instituicao.setEmail(limparOpcional(form.getEmail()));
		validarCnpjUnico(instituicao);

		return instituicaoRepository.save(instituicao);
	}

	public InstituicaoDTO montarFormulario(Instituicao instituicao) {
		return InstituicaoDTO.builder()
			.id(instituicao.getId())
			.nome(instituicao.getNome())
			.cnpj(instituicao.getCnpj())
			.endereco(instituicao.getEndereco())
			.telefone(instituicao.getTelefone())
			.email(instituicao.getEmail())
			.build();
	}

	@Transactional
	public void excluir(Long id) {
		if (doacaoRepository.existsByInstituicaoId(id)) {
			throw new RegraNegocioException("Não é possível excluir: existem doações vinculadas.");
		}

		instituicaoRepository.delete(buscarPorId(id));
	}

	private void validarCnpjUnico(Instituicao instituicao) {
		var isInstituicaoDuplicada = isNull(instituicao.getId())
			? instituicaoRepository.existsByCnpj(instituicao.getCnpj())
			: instituicaoRepository.existsByCnpjAndIdNot(instituicao.getCnpj(), instituicao.getId());

		if (isInstituicaoDuplicada) {
			throw new RegraNegocioException("Já existe uma instituição cadastrada com este CNPJ.");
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
