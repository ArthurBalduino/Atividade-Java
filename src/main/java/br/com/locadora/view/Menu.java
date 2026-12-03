package br.com.locadora.view;

import br.com.locadora.model.*;
import br.com.locadora.service.Locadora;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

public class Menu {
    private final Locadora locadora;
    private final Scanner scanner;

    public Menu(Locadora locadora, Scanner scanner) { this.locadora = locadora; this.scanner = scanner; }
    public void executar() {
        while (true) {
            System.out.println("\n=== " + locadora.getNome() + " ===");
            System.out.println("1 - Cadastrar carro\n2 - Cadastrar moto\n3 - Listar veículos\n4 - Buscar veículo\n5 - Simular locação\n6 - Locar veículo\n7 - Devolver veículo\n0 - Sair");
            if (!scanner.hasNextLine()) return;
            try {
                switch (ler("Opção")) {
                    case "1" -> cadastrar(true);
                    case "2" -> cadastrar(false);
                    case "3" -> exibir(locadora.listar());
                    case "4" -> exibir(locadora.buscar(ler("Termo")));
                    case "5" -> System.out.println("Total: R$ " + locadora.simular(ler("Placa"), inteiro("Dias")).toPlainString());
                    case "6" -> { locadora.locar(ler("Placa")); System.out.println("Veículo locado!"); }
                    case "7" -> { locadora.devolver(ler("Placa")); System.out.println("Veículo devolvido!"); }
                    case "0" -> { System.out.println("Até logo!"); return; }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException e) { System.out.println("Entrada inválida: " + e.getMessage()); }
            catch (SQLException e) {
                if ("23000".equals(e.getSQLState()) || "23505".equals(e.getSQLState())) System.out.println("Cadastro rejeitado: placa duplicada ou restrição do banco.");
                else System.out.println("Erro no banco: " + e.getMessage());
            } catch (NoSuchElementException e) { return; }
        }
    }
    private void cadastrar(boolean carro) throws SQLException {
        String placa = ler("Placa (ABC1234 ou ABC1D23)"), modelo = ler("Modelo");
        int ano = inteiro("Ano"); BigDecimal diaria = new BigDecimal(ler("Diária (R$)").replace(',', '.'));
        Veiculo veiculo;
        if (carro) {
            int portas = inteiro("Portas (2 a 5)");
            Cambio cambio = Cambio.valueOf(ler("Câmbio (MANUAL/AUTOMATICO)").toUpperCase(Locale.ROOT));
            veiculo = new Carro(placa, modelo, ano, diaria, true, portas, cambio);
        } else {
            int cilindradas = inteiro("Cilindradas");
            String resposta = ler("Partida elétrica (S/N)").toUpperCase(Locale.ROOT);
            if (!resposta.equals("S") && !resposta.equals("N")) throw new IllegalArgumentException("Responda S ou N.");
            veiculo = new Moto(placa, modelo, ano, diaria, true, cilindradas, resposta.equals("S"));
        }
        locadora.cadastrar(veiculo);
        System.out.println("Veículo cadastrado com sucesso!");
    }
    private String ler(String mensagem) { System.out.print(mensagem + ": "); return scanner.nextLine().trim(); }
    private int inteiro(String mensagem) { return Integer.parseInt(ler(mensagem)); }
    private void exibir(List<Veiculo> veiculos) {
        if (veiculos.isEmpty()) System.out.println("Nenhum veículo encontrado.");
        else veiculos.forEach(System.out::println);
    }
}
