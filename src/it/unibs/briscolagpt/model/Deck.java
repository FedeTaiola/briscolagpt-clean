package it.unibs.briscolagpt.model;

import java.util.ArrayList;
import java.util.Random;

public class Deck {

	ArrayList<Card> mazzo = new ArrayList<Card>();
	ArrayList<Card> carteOrdinate = new ArrayList<Card>();

	/**
	 * Crea un nuovo mazzo di carte, inizializzando le carte.
	 */
	public Deck() {
		inizializzaCarte();
	}

	/**
	 * Inizializza il mazzo di carte, creando un mazzo completo con tutte le carte.
	 */
	public void inizializzaCarte() {
		for(E_Suit e : E_Suit.values()) {
			for(int j = 1; j <= 10; j++) {
				if(j == 1)
					carteOrdinate.add(new Card(11, j, e));
				else if(j == 3)
					carteOrdinate.add(new Card(10, j, e));
				else if(j == 8)
					carteOrdinate.add(new Card(2, j, e));
				else if(j == 9)
					carteOrdinate.add(new Card(3, j, e));
				else if(j == 10)
					carteOrdinate.add(new Card(4, j, e));
				else
					carteOrdinate.add(new Card(0, j, e));
			}
		}
	}

	/**
	 * Mescola il mazzo di carte.
	 */
	public void shuffleDeck() {
		Random r = new Random(System.currentTimeMillis());
		int n_random;
		do {
			for(int i = 0; i < carteOrdinate.size(); i++) {
				n_random = r.nextInt(carteOrdinate.size());
				mazzo.add(i, carteOrdinate.remove(n_random));
			}
		} while(!carteOrdinate.isEmpty());
	}

	/**
	 * Pesca una carta dal mazzo.
	 *
	 * @return Carta pescata o null se il mazzo è vuoto.
	 */
	public Card draw() {
		if(!mazzo.isEmpty())
			return mazzo.remove(0);
		else
			return null;
	}

	/**
	 * Pesca la carta che sarà la briscola e la rimette nel mazzo.
	 *
	 * @return La carta che sarà la briscola.
	 */
	public Card drawBriscola() {
		Card briscola = draw();
		mazzo.add(briscola);
		return briscola;
	}

	/**
	 * Verifica se il mazzo è vuoto.
	 *
	 * @return true se il mazzo è vuoto, false altrimenti.
	 */
	public boolean isEmpty() {
		return mazzo.size() == 0;
	}

	/**
	 * Restituisce la dimensione del mazzo.
	 *
	 * @return La dimensione del mazzo.
	 */
	public int getSize() {
		return mazzo.size();
	}
}
