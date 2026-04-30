package com.gerenciador.doacoes.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gerenciador.doacoes.model.Beneficiario;
import com.gerenciador.doacoes.model.Doacao;
import com.gerenciador.doacoes.model.Doador;
import com.gerenciador.doacoes.model.Instituicao;
import com.gerenciador.doacoes.model.enums.CategoriaDoacao;
import com.gerenciador.doacoes.model.enums.StatusDoacao;
import com.gerenciador.doacoes.repository.BeneficiarioRepository;
import com.gerenciador.doacoes.repository.DoacaoRepository;
import com.gerenciador.doacoes.repository.DoadorRepository;
import com.gerenciador.doacoes.repository.InstituicaoRepository;
import com.gerenciador.doacoes.service.dto.DoacaoDTO;
import com.gerenciador.doacoes.service.dto.EntregaDoacaoDTO;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

@Service
@RequiredArgsConstructor
public class DoacaoService {

	private final DoacaoRepository doacaoRepository;
	private final InstituicaoRepository instituicaoRepository;
	private final DoadorRepository doadorRepository;
	private final BeneficiarioRepository beneficiarioRepository;

	public List<Doacao> listarFiltradas(StatusDoacao status, CategoriaDoacao categoria, LocalDate dataInicio, LocalDate dataFim, Long instituicaoId) {
		Specification<Doacao> specification = (root, query, criteriaBuilder) -> {
			var predicate = criteriaBuilder.conjunction();

            if (nonNull(status)) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
			}

			if (nonNull(categoria)) {
				predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("categoria"), categoria));
			}

			if (nonNull(dataInicio)) {
				predicate = criteriaBuilder.and(predicate,
					criteriaBuilder.greaterThanOrEqualTo(root.get("dataRecebimento"), dataInicio));
			}

			if (nonNull(dataFim)) {
				predicate = criteriaBuilder.and(predicate,
					criteriaBuilder.lessThanOrEqualTo(root.get("dataRecebimento"), dataFim));
			}

			if (nonNull(instituicaoId)) {
				predicate = criteriaBuilder.and(predicate,
					criteriaBuilder.equal(root.get("instituicao").get("id"), instituicaoId));
			}

			return predicate;
		};

		return doacaoRepository.findAll(specification, Sort.by(Sort.Direction.DESC, "dataRecebimento", "createdAt"));
	}

	public List<Doacao> listarUltimas() {
		return doacaoRepository.findTop5ByOrderByCreatedAtDesc();
	}

	public Doacao buscarPorId(Long id) {
		return doacaoRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Doação não encontrada."));
	}

	public long contarTodas() {
		return doacaoRepository.count();
	}

	public long contarPendentes() {
		return doacaoRepository.countByStatus(StatusDoacao.PENDENTE);
	}

	public long contarEntregues() {
		return doacaoRepository.countByStatus(StatusDoacao.ENTREGUE);
	}

	public long contarBeneficiariosAtendidos() {
		return doacaoRepository.contarBeneficiariosAtendidos();
	}

	@Transactional
	public Doacao registrarDoacao(DoacaoDTO dados) {
		var instituicao = buscarInstituicao(dados.getInstituicaoId());
		var doador = buscarDoador(dados.getDoadorId());

		var doacao = Doacao.builder()
			.descricao(limparObrigatorio(dados.getDescricao()))
			.categoria(dados.getCategoria())
			.quantidade(dados.getQuantidade())
			.dataRecebimento(dados.getDataRecebimento())
			.instituicao(instituicao)
			.doador(doador)
			.status(StatusDoacao.PENDENTE)
			.build();

		return doacaoRepository.save(doacao);
	}

	@Transactional
	public Doacao atualizarDoacao(Long id, DoacaoDTO dados) {
		var doacao = buscarPorId(id);
		validarDoacaoPendente(doacao);
		doacao.setDescricao(limparObrigatorio(dados.getDescricao()));
		doacao.setCategoria(dados.getCategoria());
		doacao.setQuantidade(dados.getQuantidade());
		doacao.setDataRecebimento(dados.getDataRecebimento());
		doacao.setInstituicao(buscarInstituicao(dados.getInstituicaoId()));
		doacao.setDoador(buscarDoador(dados.getDoadorId()));

        return doacaoRepository.save(doacao);
	}

	@Transactional
	public void excluir(Long id) {
		var doacao = buscarPorId(id);
		validarDoacaoPendente(doacao);
		doacaoRepository.delete(doacao);
	}

	@Transactional
	public Doacao confirmarEntrega(Long id, EntregaDoacaoDTO dados) {
		var doacao = buscarPorId(id);
		validarDoacaoPendente(doacao);
		var beneficiario = buscarBeneficiario(dados.getBeneficiarioId());
		doacao.setBeneficiario(beneficiario);
		doacao.setStatus(StatusDoacao.ENTREGUE);
		doacao.setDataEntrega(isNull(dados.getDataEntrega()) ? LocalDate.now() : dados.getDataEntrega());

        return doacaoRepository.save(doacao);
	}

	public DoacaoDTO montarFormulario(Doacao doacao) {
		return DoacaoDTO.builder()
			.id(doacao.getId())
			.instituicaoId(doacao.getInstituicao().getId())
			.doadorId(doacao.getDoador().getId())
			.descricao(doacao.getDescricao())
			.categoria(doacao.getCategoria())
			.quantidade(doacao.getQuantidade())
			.dataRecebimento(doacao.getDataRecebimento())
			.build();
	}

	public EntregaDoacaoDTO montarFormularioEntrega() {
		return EntregaDoacaoDTO.builder()
			.dataEntrega(LocalDate.now())
			.build();
	}

	private void validarDoacaoPendente(Doacao doacao) {
		if (doacao.getStatus() == StatusDoacao.ENTREGUE) {
			throw new RegraNegocioException("Doações entregues não podem ser alteradas ou excluídas.");
		}
	}

    /* TODO: migrar essa lógica para a classe responsável */
	private Instituicao buscarInstituicao(Long id) {
		return instituicaoRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Instituição não encontrada."));
	}

	private Doador buscarDoador(Long id) {
		return doadorRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Doador não encontrado."));
	}

	private Beneficiario buscarBeneficiario(Long id) {
		if (isNull(id)) {
			throw new RegraNegocioException("Selecione o beneficiário para confirmar a entrega.");
		}

		return beneficiarioRepository.findById(id)
			.orElseThrow(() -> new RegraNegocioException("Beneficiário não encontrado."));
	}

    /* TODO: criar um utils para migrar métodos similares */
	private String limparObrigatorio(String valor) {
		return isNull(valor) ? null : valor.trim();
	}
}
