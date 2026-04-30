package com.gerenciador.doacoes.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gerenciador.doacoes.model.Doador;
import com.gerenciador.doacoes.repository.DoadorRepository;
import com.gerenciador.doacoes.repository.DoacaoRepository;
import com.gerenciador.doacoes.service.dto.DoadorDTO;

import lombok.RequiredArgsConstructor;

import static java.util.Objects.isNull;

@Service
@RequiredArgsConstructor
public class DoadorService {

	private final DoadorRepository doadorRepository;
	private final DoacaoRepository doacaoRepository;

	public List<Doador> listarTodos(String nome) {
		if (isNull(nome) || nome.isBlank()) {
			return doadorRepository.findAllByOrderByNomeAsc();
		}

		return doadorRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome.trim());
	}

	public long contarDoadores() {
		return doadorRepository.count();
	}

	public Doador buscarPorId(Long id) {
		return doadorRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Doador não encontrado."));
	}

	@Transactional
	public Doador salvar(DoadorDTO form) {
		var doador = isNull(form.getId()) ? new Doador() : buscarPorId(form.getId());
		doador.setNome(limparObrigatorio(form.getNome()));
		doador.setTelefone(limparObrigatorio(form.getTelefone()));
		doador.setEmail(limparOpcional(form.getEmail()));
		doador.setCpf(limparOpcional(form.getCpf()));
		doador.setEndereco(limparOpcional(form.getEndereco()));
		validarCpfUnico(doador);

		return doadorRepository.save(doador);
	}

	public DoadorDTO montarFormulario(Doador doador) {
		return DoadorDTO.builder()
			.id(doador.getId())
			.nome(doador.getNome())
			.telefone(doador.getTelefone())
			.email(doador.getEmail())
			.cpf(doador.getCpf())
			.endereco(doador.getEndereco())
			.build();
	}

	@Transactional
	public void excluir(Long id) {
		if (doacaoRepository.existsByDoadorId(id)) {
			throw new RegraNegocioException("Não é possível excluir: existem doações vinculadas.");
		}

		doadorRepository.delete(buscarPorId(id));
	}

	private void validarCpfUnico(Doador doador) {
		if (isNull(doador.getCpf())) {
			return;
		}

		var isDoadorDuplicado = isNull(doador.getId())
			? doadorRepository.existsByCpf(doador.getCpf())
			: doadorRepository.existsByCpfAndIdNot(doador.getCpf(), doador.getId());

		if (isDoadorDuplicado) {
			throw new RegraNegocioException("Já existe um doador cadastrado com este CPF.");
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
