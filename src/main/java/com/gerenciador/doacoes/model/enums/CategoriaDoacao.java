package com.gerenciador.doacoes.model.enums;

public enum CategoriaDoacao {
	ALIMENTO("Alimento"),
	ROUPA("Roupa"),
	MOVEL("Móvel"),
	ELETRONICO("Eletrônico"),
	HIGIENE_LIMPEZA("Higiene e Limpeza"),
	MEDICAMENTOS("Medicamentos"),
	EDUCACAO("Educação"),
	LIVROS("Livros"),
	BRINQUEDOS("Brinquedos"),
	OUTROS("Outros");

	private final String label;

	CategoriaDoacao(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
