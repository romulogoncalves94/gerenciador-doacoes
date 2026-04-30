package com.gerenciador.doacoes.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gerenciador.doacoes.model.Doacao;
import com.gerenciador.doacoes.model.enums.CategoriaDoacao;
import com.gerenciador.doacoes.model.enums.StatusDoacao;
import com.gerenciador.doacoes.service.BeneficiarioService;
import com.gerenciador.doacoes.service.DoacaoService;
import com.gerenciador.doacoes.service.DoadorService;
import com.gerenciador.doacoes.service.InstituicaoService;
import com.gerenciador.doacoes.service.RegraNegocioException;
import com.gerenciador.doacoes.service.dto.DoacaoDTO;
import com.gerenciador.doacoes.service.dto.EntregaDoacaoDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/doacoes")
@RequiredArgsConstructor
public class DoacaoController {

	private final DoacaoService doacaoService;
	private final InstituicaoService instituicaoService;
	private final DoadorService doadorService;
	private final BeneficiarioService beneficiarioService;

	@GetMapping
	public String listar(@RequestParam(required = false) StatusDoacao status,
			@RequestParam(required = false) CategoriaDoacao categoria,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
			@RequestParam(required = false) Long instituicaoId,
			Model model
    ) {
		model.addAttribute("doacoes", doacaoService.listarFiltradas(status, categoria, dataInicio, dataFim, instituicaoId));
		model.addAttribute("statusSelecionado", status);
		model.addAttribute("categoriaSelecionada", categoria);
		model.addAttribute("dataInicio", dataInicio);
		model.addAttribute("dataFim", dataFim);
		model.addAttribute("instituicaoId", instituicaoId);
		model.addAttribute("statusDisponiveis", StatusDoacao.values());
		model.addAttribute("categorias", CategoriaDoacao.values());
		model.addAttribute("instituicoes", instituicaoService.listarTodas());

		return "doacoes/lista";
	}

	@GetMapping("/nova")
	public String nova(Model model) {
		prepararFormulario(model, DoacaoDTO.builder().dataRecebimento(LocalDate.now()).build(), "Nova Doação");
		return "doacoes/form";
	}

	@GetMapping("/{id}/editar")
	public String editar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			prepararFormulario(model, doacaoService.montarFormulario(doacaoService.buscarPorId(id)), "Editar Doação");
			return "doacoes/form";
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
			return "redirect:/doacoes";
		}
	}

	@PostMapping
	public String salvar(@Valid @ModelAttribute("form") DoacaoDTO form, BindingResult bindingResult, Model model,
                         RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			prepararFormulario(model, form, tituloFormulario(form));
			return "doacoes/form";
		}

        try {
			doacaoService.registrarDoacao(form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Doação cadastrada com sucesso!");
			return "redirect:/doacoes";
		} catch (RegraNegocioException ex) {
			prepararFormulario(model, form, tituloFormulario(form));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "doacoes/form";
		}
	}

	@PostMapping("/{id}")
	public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") DoacaoDTO form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		form.setId(id);
		if (bindingResult.hasErrors()) {
			prepararFormulario(model, form, tituloFormulario(form));
			return "doacoes/form";
		}

		try {
			doacaoService.atualizarDoacao(id, form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Doação atualizada com sucesso!");
			return "redirect:/doacoes";
		} catch (RegraNegocioException ex) {
			prepararFormulario(model, form, tituloFormulario(form));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "doacoes/form";
		}
	}

	@GetMapping("/{id}/entregar")
	public String entregar(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
		try {
			Doacao doacao = doacaoService.buscarPorId(id);
			if (doacao.getStatus() == StatusDoacao.ENTREGUE) {
				throw new RegraNegocioException("Esta doação já foi entregue.");
			}
			model.addAttribute("doacao", doacao);
			model.addAttribute("form", doacaoService.montarFormularioEntrega());
			model.addAttribute("beneficiarios", beneficiarioService.listarTodos(null));
			return "doacoes/entrega";
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
			return "redirect:/doacoes";
		}
	}

	@PostMapping("/{id}/confirmar-entrega")
	public String confirmarEntrega(@PathVariable Long id, @Valid @ModelAttribute("form") EntregaDoacaoDTO form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		Doacao doacao = doacaoService.buscarPorId(id);
		if (bindingResult.hasErrors()) {
			model.addAttribute("doacao", doacao);
			model.addAttribute("beneficiarios", beneficiarioService.listarTodos(null));
			return "doacoes/entrega";
		}
		try {
			doacaoService.confirmarEntrega(id, form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Entrega confirmada com sucesso!");
			return "redirect:/doacoes";
		} catch (RegraNegocioException ex) {
			model.addAttribute("doacao", doacao);
			model.addAttribute("beneficiarios", beneficiarioService.listarTodos(null));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "doacoes/entrega";
		}
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			doacaoService.excluir(id);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Doação excluída com sucesso!");
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
		}
		return "redirect:/doacoes";
	}

	private void prepararFormulario(Model model, DoacaoDTO form, String titulo) {
		model.addAttribute("form", form);
		model.addAttribute("paginaTitulo", titulo);
		model.addAttribute("categorias", CategoriaDoacao.values());
		model.addAttribute("instituicoes", instituicaoService.listarTodas());
		model.addAttribute("doadores", doadorService.listarTodos(null));
	}

	private String tituloFormulario(DoacaoDTO form) {
		return form.getId() == null ? "Nova Doação" : "Editar Doação";
	}
}
