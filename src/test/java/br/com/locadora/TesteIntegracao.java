package br.com.locadora;

import br.com.locadora.config.Conexao;
import br.com.locadora.dao.VeiculoDAO;
import br.com.locadora.model.*;
import br.com.locadora.service.Locadora;
import br.com.locadora.view.Menu;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.Scanner;

public class TesteIntegracao {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) throw new AssertionError(mensagem);
        System.out.println("OK - " + mensagem);
    }
    public static void main(String[] args) throws Exception {
        boolean mysql = args.length > 0 && args[0].equals("mysql");
        Conexao conexao;
        if (mysql) {
            conexao = Conexao.ambiente();
        } else {
            Class.forName("org.hsqldb.jdbcDriver");
            conexao = new Conexao("jdbc:hsqldb:mem:locadora_teste", "sa", "");
            String schema = Files.readString(Path.of("database/schema.sql"));
            String ddl = schema.substring(schema.indexOf("CREATE TABLE")).replace("IF NOT EXISTS ", "").replace("BOOLEAN NOT NULL DEFAULT TRUE", "BOOLEAN NOT NULL");
            // HSQLDB 1.8 representa BOOLEAN como TRUE/FALSE; o MySQL aceita 0/1.
            ddl = ddl.replace("partida_eletrica IN (0,1)", "partida_eletrica IN (FALSE,TRUE)");
            try (var c = conexao.abrir(); var st = c.createStatement()) { st.execute(ddl); }
        }
        VeiculoDAO dao = new VeiculoDAO(conexao);
        Locadora locadora = new Locadora("Teste", dao);
        String carro = "ZZZ1A01", moto = "ZZZ1A02";
        {
            try (var c = conexao.abrir(); var ps = c.prepareStatement("SELECT placa FROM veiculo WHERE placa IN (?, ?)")) {
                ps.setString(1, carro); ps.setString(2, moto);
                try (var rs = ps.executeQuery()) { if (rs.next()) throw new IllegalStateException("Placas reservadas para teste já existem. Use um banco de teste vazio."); }
            }
            // Exercita o menu, não apenas o DAO.
            String entrada = "1\n" + carro + "\nCarro Teste\n2024\n120,50\n4\nAUTOMATICO\n2\n" + moto + "\nMoto Teste\n2025\n75\n160\nS\n3\n4\n160\n5\n" + carro + "\n3\n6\n" + carro + "\n0\n";
            new Menu(locadora, new Scanner(entrada)).executar();
            Carro c = (Carro) dao.buscarPorPlaca(carro).orElseThrow();
            Moto m = (Moto) dao.buscarPorPlaca(moto).orElseThrow();
            verificar(c.getPortas() == 4 && c.getCambio() == Cambio.AUTOMATICO, "Carro e atributos específicos persistidos");
            verificar(m.getCilindradas() == 160 && m.isPartidaEletrica(), "Moto e atributos específicos persistidos");
            verificar(locadora.listar().stream().filter(v -> v.getPlaca().equals(carro) || v.getPlaca().equals(moto)).count() == 2, "Listagem do banco");
            verificar(locadora.buscar("160").stream().anyMatch(v -> v.getPlaca().equals(moto)), "Busca polimórfica por cilindradas");
            verificar(locadora.buscar("automatico").stream().anyMatch(v -> v.getPlaca().equals(carro)), "Busca por câmbio");
            verificar(locadora.simular(carro, 3).compareTo(new BigDecimal("361.50")) == 0, "Simulação de preço");
            verificar(!c.isDisponivel(), "Locação persistida pelo menu");
            locadora.devolver(carro);
            verificar(dao.buscarPorPlaca(carro).orElseThrow().isDisponivel(), "Devolução persistida");
            try { locadora.cadastrar(c); throw new AssertionError("Placa duplicada aceita"); }
            catch (java.sql.SQLException esperado) { System.out.println("OK - Placa duplicada rejeitada"); }
            try { new Moto("INVALIDA", "Teste", 2024, BigDecimal.ONE, true, 160, true); throw new AssertionError("Placa inválida aceita"); }
            catch (IllegalArgumentException esperado) { System.out.println("OK - Placa inválida rejeitada"); }
        }
    }
}
