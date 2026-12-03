package br.com.locadora.model;

import java.math.BigDecimal;
import java.util.Locale;

public abstract class Veiculo {
    private final String placa;
    private final String modelo;
    private final int ano;
    private final BigDecimal diaria;
    private final boolean disponivel;

    protected Veiculo(String placa, String modelo, int ano, BigDecimal diaria, boolean disponivel) {
        this.placa = texto(placa).toUpperCase(Locale.ROOT);
        if (!this.placa.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) throw new IllegalArgumentException("Placa inválida.");
        this.modelo = texto(modelo);
        if (this.modelo.length() > 100) throw new IllegalArgumentException("Modelo muito longo.");
        if (ano < 1900 || ano > java.time.Year.now().getValue() + 1) throw new IllegalArgumentException("Ano inválido.");
        if (diaria == null || diaria.signum() <= 0 || diaria.scale() > 2 || diaria.compareTo(new BigDecimal("99999999.99")) > 0) throw new IllegalArgumentException("Diária inválida.");
        this.ano = ano;
        this.diaria = diaria;
        this.disponivel = disponivel;
    }
    protected static String texto(String valor) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException("Campo obrigatório.");
        return valor.trim();
    }
    public String getPlaca() { return placa; }
    public String getModelo() { return modelo; }
    public int getAno() { return ano; }
    public BigDecimal getDiaria() { return diaria; }
    public boolean isDisponivel() { return disponivel; }
    public BigDecimal calcularValor(int dias) {
        if (dias <= 0) throw new IllegalArgumentException("Quantidade de dias inválida.");
        return diaria.multiply(BigDecimal.valueOf(dias));
    }
    public abstract String getTipo();
    public boolean buscar(String termo) {
        String t = texto(termo).toLowerCase(Locale.ROOT);
        return placa.toLowerCase(Locale.ROOT).contains(t) || modelo.toLowerCase(Locale.ROOT).contains(t) || getTipo().toLowerCase(Locale.ROOT).contains(t);
    }
    @Override public String toString() {
        return String.format("%s | %s | %s | %d | R$ %s/dia | %s", getTipo(), placa, modelo, ano, diaria.toPlainString(), disponivel ? "Disponível" : "Locado");
    }
}
