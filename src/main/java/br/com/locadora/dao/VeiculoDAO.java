package br.com.locadora.dao;

import br.com.locadora.config.Conexao;
import br.com.locadora.model.*;
import java.sql.*;
import java.util.*;

public class VeiculoDAO {
    private final Conexao conexao;

    public VeiculoDAO(Conexao conexao) { this.conexao = conexao; }

    public void cadastrar(Veiculo veiculo) throws SQLException {
        String sql = "INSERT INTO veiculo (placa, modelo, ano, diaria, disponivel, tipo, portas, cambio, cilindradas, partida_eletrica) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, veiculo.getPlaca()); ps.setString(2, veiculo.getModelo()); ps.setInt(3, veiculo.getAno());
            ps.setBigDecimal(4, veiculo.getDiaria()); ps.setBoolean(5, veiculo.isDisponivel()); ps.setString(6, veiculo.getTipo());
            ps.setNull(7, Types.INTEGER); ps.setNull(8, Types.VARCHAR); ps.setNull(9, Types.INTEGER); ps.setNull(10, Types.BOOLEAN);
            if (veiculo instanceof Carro carro) { ps.setInt(7, carro.getPortas()); ps.setString(8, carro.getCambio().name()); }
            else if (veiculo instanceof Moto moto) { ps.setInt(9, moto.getCilindradas()); ps.setBoolean(10, moto.isPartidaEletrica()); }
            else throw new IllegalArgumentException("Tipo de veículo não suportado.");
            ps.executeUpdate();
        }
    }
    public List<Veiculo> listar() throws SQLException {
        List<Veiculo> veiculos = new ArrayList<>();
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement("SELECT * FROM veiculo ORDER BY placa"); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) veiculos.add(mapear(rs));
        }
        return veiculos;
    }
    public Optional<Veiculo> buscarPorPlaca(String placa) throws SQLException {
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement("SELECT * FROM veiculo WHERE placa = ?")) {
            ps.setString(1, placa);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(mapear(rs)) : Optional.empty(); }
        }
    }
    public boolean alterarDisponibilidade(String placa, boolean disponivel) throws SQLException {
        try (Connection c = conexao.abrir(); PreparedStatement ps = c.prepareStatement("UPDATE veiculo SET disponivel = ? WHERE placa = ? AND disponivel = ?")) {
            ps.setBoolean(1, disponivel); ps.setString(2, placa); ps.setBoolean(3, !disponivel);
            return ps.executeUpdate() == 1;
        }
    }
    private Veiculo mapear(ResultSet rs) throws SQLException {
        String placa = rs.getString("placa"), modelo = rs.getString("modelo");
        int ano = rs.getInt("ano"); var diaria = rs.getBigDecimal("diaria"); boolean disponivel = rs.getBoolean("disponivel");
        return switch (rs.getString("tipo")) {
            case "CARRO" -> new Carro(placa, modelo, ano, diaria, disponivel, rs.getInt("portas"), Cambio.valueOf(rs.getString("cambio")));
            case "MOTO" -> new Moto(placa, modelo, ano, diaria, disponivel, rs.getInt("cilindradas"), rs.getBoolean("partida_eletrica"));
            default -> throw new SQLException("Tipo de veículo desconhecido no banco.");
        };
    }
}
