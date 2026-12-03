package br.com.locadora.service;

import br.com.locadora.dao.VeiculoDAO;
import br.com.locadora.model.Veiculo;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.*;

public class Locadora {
    private final String nome;
    private final VeiculoDAO dao;

    public Locadora(String nome, VeiculoDAO dao) { this.nome = nome; this.dao = dao; }
    public String getNome() { return nome; }
    public void cadastrar(Veiculo veiculo) throws SQLException { dao.cadastrar(veiculo); }
    public List<Veiculo> listar() throws SQLException { return dao.listar(); }
    public List<Veiculo> buscar(String termo) throws SQLException {
        if (termo == null || termo.isBlank()) throw new IllegalArgumentException("Informe um termo de busca.");
        return dao.listar().stream().filter(v -> v.buscar(termo)).toList();
    }
    public BigDecimal simular(String placa, int dias) throws SQLException {
        Veiculo v = dao.buscarPorPlaca(normalizar(placa)).orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        return v.calcularValor(dias);
    }
    public void locar(String placa) throws SQLException {
        if (!dao.alterarDisponibilidade(normalizar(placa), false)) throw new IllegalArgumentException("Veículo não encontrado ou já locado.");
    }
    public void devolver(String placa) throws SQLException {
        if (!dao.alterarDisponibilidade(normalizar(placa), true)) throw new IllegalArgumentException("Veículo não encontrado ou já disponível.");
    }
    private String normalizar(String placa) {
        if (placa == null || placa.isBlank()) throw new IllegalArgumentException("Informe a placa.");
        return placa.trim().toUpperCase(Locale.ROOT);
    }
}
