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

import com.gerenciador.doacoes.service.DoadorService;
import com.gerenciador.doacoes.service.RegraNegocioException;
import com.gerenciador.doacoes.service.dto.DoadorDTO;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/doadores")
@RequiredArgsConstructor
public class DoadorController {

	private final DoadorService doadorService;

	@GetMapping
	public String listar(@RequestParam(required = false) String nome, Model model) {
		model.addAttribute("doadores", doadorService.listarTodos(nome));
		model.addAttribute("nome", nome);
		return "doadores/lista";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		prepararFormulario(model, new DoadorDTO(), "Novo Doador");
		return "doadores/form";
	}

	@GetMapping("/{id}/editar")
	public String editar(@PathVariable Long id, Model model) {
		prepararFormulario(model, doadorService.montarFormulario(doadorService.buscarPorId(id)), "Editar Doador");
		return "doadores/form";
	}

	@PostMapping
	public String criar(@Valid @ModelAttribute("form") DoadorDTO form, BindingResult bindingResult, Model model,
                        RedirectAttributes redirectAttributes) {
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}")
	public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("form") DoadorDTO form,
			BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
		form.setId(id);
		return processarFormulario(form, bindingResult, model, redirectAttributes);
	}

	@PostMapping("/{id}/excluir")
	public String excluir(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		try {
			doadorService.excluir(id);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Doador excluído com sucesso!");
		} catch (RegraNegocioException ex) {
			redirectAttributes.addFlashAttribute("mensagemErro", ex.getMessage());
		}

		return "redirect:/doadores";
	}

	private String processarFormulario(DoadorDTO form, BindingResult bindingResult, Model model,
                                       RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			prepararFormulario(model, form, tituloFormulario(form));
			return "doadores/form";
		}

        try {
			doadorService.salvar(form);
			redirectAttributes.addFlashAttribute("mensagemSucesso", "Doador salvo com sucesso!");
			return "redirect:/doadores";
		} catch (RegraNegocioException ex) {
			prepararFormulario(model, form, tituloFormulario(form));
			model.addAttribute("mensagemErro", ex.getMessage());
			return "doadores/form";
		}
	}

	private void prepararFormulario(Model model, DoadorDTO form, String titulo) {
		model.addAttribute("form", form);
		model.addAttribute("paginaTitulo", titulo);
	}

	private String tituloFormulario(DoadorDTO form) {
		return form.getId() == null ? "Novo Doador" : "Editar Doador";
	}
}
