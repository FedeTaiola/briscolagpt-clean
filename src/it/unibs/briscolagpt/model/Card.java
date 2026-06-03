package it.unibs.briscolagpt.model;

import java.io.Serializable;

public class Card implements Serializable {

	private static final long serialVersionUID = -1075105880506263729L;

	private final E_Suit suit;
	private final int points;
	private final int number;

	/**
	 * Costruttore della classe Card.
	 *
	 * @param points Punti della carta (ad esempio, 11 per l'asso, 10 per il tre, ecc.)
	 * @param number Numero della carta (1 per l'asso, 10 per il re, ecc.)
	 * @param suit Seme della carta (Coppe, Bastoni, Spade, Denari)
	 */
	public Card(int points, int number, E_Suit suit) {
		this.points = points;
		this.number = number;
		this.suit = suit;
	}

	/**
	 * Restituisce il seme della carta.
	 *
	 * @return Il seme della carta.
	 */
	public E_Suit getSuit() {
		return suit;
	}

	/**
	 * Restituisce i punti associati alla carta.
	 *
	 * @return I punti della carta.
	 */
	public int getPoints() {
		return points;
	}

	/**
	 * Restituisce il numero della carta.
	 *
	 * @return Il numero della carta.
	 */
	public int getNumber() {
		return number;
	}

	/**
	 * Controlla se due carte sono uguali.
	 * Due carte sono considerate uguali se hanno lo stesso numero e lo stesso seme.
	 *
	 * @param card Carta con cui confrontare.
	 * @return true se le carte sono uguali, altrimenti false.
	 */
	public boolean equals(Card card) {
		if (number == card.getNumber() && suit.equals(card.getSuit())) {
			return true;
		}
		return false;
	}

	/**
	 * Verifica se la carta è una figura.
	 * Le figure sono il Fante (2 punti), Cavallo (3 punti) e Re (4 punti).
	 *
	 * @return true se la carta è una figura, altrimenti false.
	 */
	public boolean getCardPoints() {
		if (points == 2 || points == 3 || points == 4) {
			return true;
		}
		return false;
	}

	/**
	 * Verifica se la carta è un carico (Asso o Tre).
	 * I carichi sono l'Asso (11 punti) e il Tre (10 punti).
	 *
	 * @return true se la carta è un carico, altrimenti false.
	 */
	public boolean isHighValueCard() {
		if (points == 10 || points == 11) {
			return true;
		}
		return false;
	}

	/**
	 * Restituisce la rappresentazione testuale della carta nel formato "numero di seme".
	 *
	 * @return Stringa che rappresenta la carta.
	 */
	public String toString() {
		return number + " of " + suit;
	}
}
