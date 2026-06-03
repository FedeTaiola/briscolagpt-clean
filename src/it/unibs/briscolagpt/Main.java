package it.unibs.briscolagpt;

import it.unibs.briscolagpt.controller.MenuController;

/**
 * Classe principale che avvia l'applicazione.
 * L'esecuzione del programma inizia da questo punto con la creazione di un controller per il menu.
 */
public class Main {

	/**
	 * Punto di ingresso dell'applicazione.
	 * Avvia l'esecuzione creando una nuova istanza di {@link MenuController}.
	 *
	 * @param args Argomenti passati da linea di comando (non utilizzati in questa classe).
	 */
	public static void main(String[] args) {
		new MenuController();
	}
}
