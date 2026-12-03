package br.com.locadora.config;

import java.sql.*;

public class Conexao {
    private final String url;
    private final String usuario;
    private final String senha;

    public Conexao(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }
    public static Conexao ambiente() {
        return new Conexao(System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/locadora"),
                System.getenv().getOrDefault("DB_USER", "locadora"), System.getenv().getOrDefault("DB_PASSWORD", "locadora_dev"));
    }
    public Connection abrir() throws SQLException { return DriverManager.getConnection(url, usuario, senha); }
}
