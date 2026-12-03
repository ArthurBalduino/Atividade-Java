package br.com.locadora.model;

import java.math.BigDecimal;

public class Moto extends Veiculo {
    private final int cilindradas;
    private final boolean partidaEletrica;

    public Moto(String placa, String modelo, int ano, BigDecimal diaria, boolean disponivel, int cilindradas, boolean partidaEletrica) {
        super(placa, modelo, ano, diaria, disponivel);
        if (cilindradas <= 0 || cilindradas > 10000) throw new IllegalArgumentException("Cilindradas inválidas.");
        this.cilindradas = cilindradas;
        this.partidaEletrica = partidaEletrica;
    }
    public int getCilindradas() { return cilindradas; }
    public boolean isPartidaEletrica() { return partidaEletrica; }
    @Override public String getTipo() { return "MOTO"; }
    @Override public boolean buscar(String termo) { return super.buscar(termo) || Integer.toString(cilindradas).contains(termo.trim()); }
    @Override public String toString() { return super.toString() + " | " + cilindradas + " cc | Partida elétrica: " + (partidaEletrica ? "sim" : "não"); }
}
