package com.educoins.servidor;

public class Resultado extends Comunicado {
	private double valor;

	public Resultado(double valor) {
		this.type = "Resultado"; // Adicionar esta linha
		this.valor = valor;
	}

	public double getValor() {
		return this.valor;
	}
	
	public String toString() {
		return ("" + this.valor);
	}

}
