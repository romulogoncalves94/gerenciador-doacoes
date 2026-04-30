package com.gerenciador.doacoes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.gerenciador.doacoes.service.BeneficiarioService;
import com.gerenciador.doacoes.service.DoacaoService;
import com.gerenciador.doacoes.service.DoadorService;
import com.gerenciador.doacoes.service.InstituicaoService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class HomeController {

	private final DoacaoService doacaoService;
	private final DoadorService doadorService;
	private final BeneficiarioService beneficiarioService;
	private final InstituicaoService instituicaoService;

	@GetMapping("/")
	public String index(Model model) {
		model.addAttribute("totalDoacoes", doacaoService.contarTodas());
		model.addAttribute("doacoesPendentes", doacaoService.contarPendentes());
		model.addAttribute("doacoesEntregues", doacaoService.contarEntregues());
		model.addAttribute("totalDoadores", doadorService.contarDoadores());
		model.addAttribute("beneficiariosAtendidos", doacaoService.contarBeneficiariosAtendidos());
		model.addAttribute("totalInstituicoes", instituicaoService.contarInstituicoes());
		model.addAttribute("ultimasDoacoes", doacaoService.listarUltimas());
		return "index";
	}
}
