package it.unibs.briscolagpt.view;

import java.io.Serializable;

/**
 * Rappresenta un giocatore nella vista, inclusi i parametri grafici associati a quel giocatore.
 * La classe implementa l'interfaccia {@link Serializable} per permettere la serializzazione.
 */
public class ViewPlayer implements Serializable {

	private static final long serialVersionUID = -6011053309543931186L; // ID di versione per la serializzazione
	private String name; // Nome del giocatore
	private int color; // Colore associato al giocatore per la visualizzazione grafica

	/**
	 * Costruttore per creare un giocatore con nome e colore specificato.
	 *
	 * @param name Il nome del giocatore.
	 * @param color Il colore associato al giocatore.
	 */
	public ViewPlayer(String name, int color) {
		this.name = name;
		this.color = color;
	}

	/**
	 * Restituisce il nome del giocatore.
	 *
	 * @return Il nome del giocatore.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Restituisce il colore associato al giocatore.
	 *
	 * @return Il colore del giocatore.
	 */
	public int getColor() {
		return color;
	}
}
