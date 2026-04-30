package com.gerenciador.doacoes.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	@PostMapping("/login")
	public String entrar(@RequestParam String usuario, @RequestParam String senha) {
		if (usuario == null || usuario.isBlank() || senha == null || senha.isBlank()) {
			return "redirect:/login?error";
		}
		return "redirect:/";
	}
}
