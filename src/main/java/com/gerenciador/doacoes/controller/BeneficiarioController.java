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

import com.gerenciador.doacoes.service.BeneficiarioService;
import com.gerenciador.doacoes.service.RegraNegocioException;
import com.gerenciador.doacoes.service.dto.BeneficiarioDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/beneficiarios")
@RequiredArgsConstructor
public class BeneficiarioController {

	private final BeneficiarioService beneficiarioService;

	@GetMapping
	public String listar(@RequestParam(required = false) String nome, Model model) {
		model.addAttribute("beneficiarios", beneficiarioService.listarTodos(nome));
		model.addAttribute("nome", nome);
		return "beneficiarios/lista";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		prepararFormulario(model, new BeneficiarioDTO(), "Novo Beneficiário");
		return "beneficiarios/form";
	}

	@GetMapping("/{id}/editar")
	public String editar(@PathVariable Long id, Model model) {
		prepararFormulario(model, beneficiarioService.montarFormulario(beneficiarioService.buscarPorId(id)), "Editar Beneficiário");
		return "beneficiarios/form";
	}

	@PostMapping
	public String criar(@Valid @ModelAttribute("form") BeneficiarioDTO form, BindingResult bindingResult,
                        Model model, RedirectAttributes redirectAttributes) {
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}")
	public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") BeneficiarioDTO form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		form.setId(id);
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			beneficiarioService.excluir(id);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Beneficiário excluído com sucesso!");
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
		}

		return "redirect:/beneficiarios";
	}

	private String processarFormulario(BeneficiarioDTO form, BindingResult bindingResult, Model model,
                                       RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			prepararFormulario(model, form, tituloFormulario(form));
			return "beneficiarios/form";
		}

		try {
			beneficiarioService.salvar(form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Beneficiário salvo com sucesso!");
			return "redirect:/beneficiarios";
		} catch (RegraNegocioException ex) {
			prepararFormulario(model, form, tituloFormulario(form));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "beneficiarios/form";
		}
	}

	private void prepararFormulario(Model model, BeneficiarioDTO form, String titulo) {
		model.addAttribute("form", form);
		model.addAttribute("paginaTitulo", titulo);
	}

	private String tituloFormulario(BeneficiarioDTO form) {
		return form.getId() == null ? "Novo Beneficiário" : "Editar Beneficiário";
	}
}
