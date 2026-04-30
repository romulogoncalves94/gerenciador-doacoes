package com.gerenciador.doacoes.controller;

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

import com.gerenciador.doacoes.service.InstituicaoService;
import com.gerenciador.doacoes.service.RegraNegocioException;
import com.gerenciador.doacoes.service.dto.InstituicaoDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/instituicoes")
@RequiredArgsConstructor
public class InstituicaoController {

	private final InstituicaoService instituicaoService;

	@GetMapping
	public String listar(@RequestParam(required = false) String nome, Model model) {
		model.addAttribute("instituicoes", instituicaoService.listarFiltradas(nome));
		model.addAttribute("nome", nome);
		return "instituicoes/lista";
	}

	@GetMapping("/nova")
	public String nova(Model model) {
		prepararFormulario(model, new InstituicaoDTO(), "Nova Instituição");
		return "instituicoes/form";
	}

	@GetMapping("/{id}/editar")
	public String editar(@PathVariable Long id, Model model) {
		prepararFormulario(model, instituicaoService.montarFormulario(instituicaoService.buscarPorId(id)), "Editar Instituição");
		return "instituicoes/form";
	}

	@PostMapping
	public String criar(@Valid @ModelAttribute("form") InstituicaoDTO form, BindingResult bindingResult,
                        Model model, RedirectAttributes redirectAttributes) {
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}")
	public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") InstituicaoDTO form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		form.setId(id);
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			instituicaoService.excluir(id);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Instituição excluída com sucesso!");
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
		}

		return "redirect:/instituicoes";
	}

	private String processarFormulario(InstituicaoDTO form, BindingResult bindingResult, Model model,
                                       RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			prepararFormulario(model, form, tituloFormulario(form));
			return "instituicoes/form";
		}

		try {
			instituicaoService.salvar(form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Instituição salva com sucesso!");
			return "redirect:/instituicoes";
		} catch (RegraNegocioException ex) {
			prepararFormulario(model, form, tituloFormulario(form));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "instituicoes/form";
		}
	}

	private void prepararFormulario(Model model, InstituicaoDTO form, String titulo) {
		model.addAttribute("form", form);
		model.addAttribute("paginaTitulo", titulo);
	}

	private String tituloFormulario(InstituicaoDTO form) {
		return form.getId() == null ? "Nova Instituição" : "Editar Instituição";
	}
}
