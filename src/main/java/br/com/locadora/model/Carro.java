package br.com.locadora.model;

import java.math.BigDecimal;
import java.util.Locale;

public class Carro extends Veiculo {
    private final int portas;
    private final Cambio cambio;

    public Carro(String placa, String modelo, int ano, BigDecimal diaria, boolean disponivel, int portas, Cambio cambio) {
        super(placa, modelo, ano, diaria, disponivel);
        if (portas < 2 || portas > 5 || cambio == null) throw new IllegalArgumentException("Portas ou câmbio inválidos.");
        this.portas = portas;
        this.cambio = cambio;
    }
    public int getPortas() { return portas; }
    public Cambio getCambio() { return cambio; }
    @Override public String getTipo() { return "CARRO"; }
    @Override public boolean buscar(String termo) { return super.buscar(termo) || cambio.name().toLowerCase(Locale.ROOT).contains(termo.trim().toLowerCase(Locale.ROOT)); }
    @Override public String toString() { return super.toString() + " | " + portas + " portas | " + cambio; }
}
