package com.gerenciador.doacoes.model.enums;

public enum StatusDoacao {
	PENDENTE("Pendente"),
	ENTREGUE("Entregue");

	private final String label;

	StatusDoacao(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
