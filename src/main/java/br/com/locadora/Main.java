package br.com.locadora;

import br.com.locadora.config.Conexao;
import br.com.locadora.dao.VeiculoDAO;
import br.com.locadora.service.Locadora;
import br.com.locadora.view.Menu;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Conexao conexao = Conexao.ambiente();
        try (var c = conexao.abrir()) {
            System.out.println("Conectado ao banco.");
        } catch (SQLException e) {
            System.err.println("Não foi possível conectar ao banco: " + e.getMessage());
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            new Menu(new Locadora("ViaLivre Locadora", new VeiculoDAO(conexao)), scanner).executar();
        }
    }
}
