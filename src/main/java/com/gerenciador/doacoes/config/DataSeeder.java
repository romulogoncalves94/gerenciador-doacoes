package com.gerenciador.doacoes.config;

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
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

	private final InstituicaoRepository instituicaoRepository;
	private final DoadorRepository doadorRepository;
	private final BeneficiarioRepository beneficiarioRepository;
	private final DoacaoRepository doacaoRepository;

	@Override
	public void run(String... args) throws Exception {
		if (instituicaoRepository.count() > 0) {
			return;
		}

		var ong1 = Instituicao.builder()
			.nome("Associação Beneficente Solidariedade")
			.cnpj("12.345.678/0001-90")
			.endereco("Rua das Flores, 123 - Centro")
			.telefone("(11) 3333-4444")
			.email("contato@solidariedade.org.br")
			.build();

		var ong2 = Instituicao.builder()
			.nome("Instituto Esperança Social")
			.cnpj("98.765.432/0001-11")
			.endereco("Avenida Paulista, 1000 - Bela Vista")
			.telefone("(11) 3444-5555")
			.email("info@esperanca.org.br")
			.build();

		var ong3 = Instituicao.builder()
			.nome("Casa do Menor Abrigo")
			.cnpj("56.789.123/0001-45")
			.endereco("Rua da Paz, 456 - Vila Nova")
			.telefone("(11) 3555-6666")
			.email("casa@menor.org.br")
			.build();

		ong1 = instituicaoRepository.save(ong1);
		ong2 = instituicaoRepository.save(ong2);
		ong3 = instituicaoRepository.save(ong3);

		var doador1 = Doador.builder()
			.nome("João Silva Santos")
			.cpf("123.456.789-00")
			.telefone("(11) 98765-4321")
			.email("joao.silva@email.com")
			.endereco("Rua A, 100 - Apto 502")
			.build();

		var doador2 = Doador.builder()
			.nome("Maria Oliveira Costa")
			.cpf("987.654.321-00")
			.telefone("(11) 99876-5432")
			.email("maria.oliveira@email.com")
			.endereco("Avenida B, 250")
			.build();

		var doador3 = Doador.builder()
			.nome("Carlos Mendes Ferreira")
			.cpf(null)
			.telefone("(11) 97654-3210")
			.email("carlos.ferreira@email.com")
			.endereco("Rua C, 75 - Apto 301")
			.build();

		var doador4 = Doador.builder()
			.nome("Ana Souza Lima")
			.cpf("456.789.123-00")
			.telefone("(21) 98765-4321")
			.email("ana.souza@email.com")
			.endereco("Rua das Acácias, 888")
			.build();

		var doador5 = Doador.builder()
			.nome("Pedro Alves Ribeiro")
			.cpf(null)
			.telefone("(11) 96543-2109")
			.email("pedro.alves@email.com")
			.endereco("Avenida C, 500 - Sala 1001")
			.build();

		doador1 = doadorRepository.save(doador1);
		doador2 = doadorRepository.save(doador2);
		doador3 = doadorRepository.save(doador3);
		doador4 = doadorRepository.save(doador4);
		doador5 = doadorRepository.save(doador5);

		var beneficiario1 = Beneficiario.builder()
			.nome("Família Gonçalves")
			.cpf(null)
			.telefone("(11) 3333-7777")
			.necessidadePrincipal("Alimentação e roupas para crianças")
			.numeroPessoas(4)
			.build();

		var beneficiario2 = Beneficiario.builder()
			.nome("Dona Rosa Martins")
			.cpf("111.222.333-00")
			.telefone(null)
			.necessidadePrincipal("Medicamentos e alimentos especiais")
			.numeroPessoas(1)
			.build();

		var beneficiario3 = Beneficiario.builder()
			.nome("Grupo de Adolescentes - Projeto Futuro")
			.cpf(null)
			.telefone("(11) 3222-5555")
			.necessidadePrincipal("Materiais escolares e livros")
			.numeroPessoas(15)
			.build();

		var beneficiario4 = Beneficiario.builder()
			.nome("Senhor Antônio Jorge")
			.cpf("444.555.666-00")
			.telefone("(11) 9999-1111")
			.necessidadePrincipal("Higiene pessoal e limpeza da casa")
			.numeroPessoas(1)
			.build();

		beneficiario1 = beneficiarioRepository.save(beneficiario1);
		beneficiario2 = beneficiarioRepository.save(beneficiario2);
		beneficiario3 = beneficiarioRepository.save(beneficiario3);
		beneficiario4 = beneficiarioRepository.save(beneficiario4);

		var doacao1 = Doacao.builder()
			.descricao("50 kg de arroz")
			.categoria(CategoriaDoacao.ALIMENTO)
			.quantidade(50)
			.dataRecebimento(LocalDate.now().minusDays(15))
			.dataEntrega(LocalDate.now().minusDays(10))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong1)
			.doador(doador1)
			.beneficiario(beneficiario1)
			.build();

		var doacao2 = Doacao.builder()
			.descricao("30 latas de feijão")
			.categoria(CategoriaDoacao.ALIMENTO)
			.quantidade(30)
			.dataRecebimento(LocalDate.now().minusDays(12))
			.dataEntrega(LocalDate.now().minusDays(5))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong1)
			.doador(doador2)
			.beneficiario(beneficiario1)
			.build();

		var doacao3 = Doacao.builder()
			.descricao("100 peças de roupa infantil")
			.categoria(CategoriaDoacao.ROUPA)
			.quantidade(100)
			.dataRecebimento(LocalDate.now().minusDays(8))
			.dataEntrega(null)
			.status(StatusDoacao.PENDENTE)
			.instituicao(ong2)
			.doador(doador3)
			.beneficiario(null)
			.build();

		var doacao4 = Doacao.builder()
			.descricao("2 geladeiras")
			.categoria(CategoriaDoacao.MOVEL)
			.quantidade(2)
			.dataRecebimento(LocalDate.now().minusDays(20))
			.dataEntrega(LocalDate.now().minusDays(12))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong3)
			.doador(doador4)
			.beneficiario(beneficiario2)
			.build();

		var doacao5 = Doacao.builder()
			.descricao("Kits de higiene pessoal (50 unidades)")
			.categoria(CategoriaDoacao.HIGIENE_LIMPEZA)
			.quantidade(50)
			.dataRecebimento(LocalDate.now().minusDays(6))
			.dataEntrega(null)
			.status(StatusDoacao.PENDENTE)
			.instituicao(ong1)
			.doador(doador5)
			.beneficiario(null)
			.build();

		var doacao6 = Doacao.builder()
			.descricao("500 cadernos e 1000 lápis")
			.categoria(CategoriaDoacao.EDUCACAO)
			.quantidade(500)
			.dataRecebimento(LocalDate.now().minusDays(10))
			.dataEntrega(LocalDate.now().minusDays(2))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong2)
			.doador(doador1)
			.beneficiario(beneficiario3)
			.build();

		var doacao7 = Doacao.builder()
			.descricao("20 livros infantis diversos")
			.categoria(CategoriaDoacao.LIVROS)
			.quantidade(20)
			.dataRecebimento(LocalDate.now().minusDays(7))
			.dataEntrega(null)
			.status(StatusDoacao.PENDENTE)
			.instituicao(ong2)
			.doador(doador2)
			.beneficiario(null)
			.build();

		var doacao8 = Doacao.builder()
			.descricao("Medicamentos (diversos)")
			.categoria(CategoriaDoacao.MEDICAMENTOS)
			.quantidade(15)
			.dataRecebimento(LocalDate.now().minusDays(5))
			.dataEntrega(LocalDate.now().minusDays(1))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong3)
			.doador(doador3)
			.beneficiario(beneficiario2)
			.build();

		var doacao9 = Doacao.builder()
			.descricao("50 brinquedos educativos")
			.categoria(CategoriaDoacao.BRINQUEDOS)
			.quantidade(50)
			.dataRecebimento(LocalDate.now().minusDays(14))
			.dataEntrega(LocalDate.now().minusDays(8))
			.status(StatusDoacao.ENTREGUE)
			.instituicao(ong1)
			.doador(doador4)
			.beneficiario(beneficiario3)
			.build();

		var doacao10 = Doacao.builder()
			.descricao("Eletrônicos diversos (celulares e fones)")
			.categoria(CategoriaDoacao.ELETRONICO)
			.quantidade(5)
			.dataRecebimento(LocalDate.now().minusDays(3))
			.dataEntrega(null)
			.status(StatusDoacao.PENDENTE)
			.instituicao(ong3)
			.doador(doador5)
			.beneficiario(null)
			.build();

		doacaoRepository.save(doacao1);
		doacaoRepository.save(doacao2);
		doacaoRepository.save(doacao3);
		doacaoRepository.save(doacao4);
		doacaoRepository.save(doacao5);
		doacaoRepository.save(doacao6);
		doacaoRepository.save(doacao7);
		doacaoRepository.save(doacao8);
		doacaoRepository.save(doacao9);
		doacaoRepository.save(doacao10);

		System.out.println("✓ Dados de teste carregados com sucesso!");
	}
}
