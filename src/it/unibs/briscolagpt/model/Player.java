package it.unibs.briscolagpt.model;

import java.util.ArrayList;

/**
 * Rappresenta un giocatore nel gioco, con informazioni sul punteggio, la mano di carte, e lo stato del giocatore.
 */
public class Player {

	private String name;
	private int score;
	private int id;
	private int counter;
	private boolean played = false;
	private int turn;
	private int color;
	protected ArrayList<Card> hand = new ArrayList <Card>();
	private ArrayList<Card> wonCards = new ArrayList <Card>();

	/**
	 * Costruttore per creare un nuovo giocatore con nome, ID, contatore e colore.
	 *
	 * @param name Nome del giocatore.
	 * @param id ID del giocatore.
	 * @param counter Contatore per il giocatore.
	 * @param color Colore associato al giocatore.
	 */
	public Player(String name, int id, int counter, int color) {
		this.name = name;
		this.id = id;
		this.counter = counter;
		this.played = false;
		this.turn = 0;
		this.score = 0;
		this.color = color;
	}

	/**
	 * Getter per il nome del giocatore.
	 *
	 * @return Il nome del giocatore.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Setter per il nome del giocatore.
	 *
	 * @param _nome Il nuovo nome del giocatore.
	 */
	public void setName(String _nome) {
		name = _nome;
	}

	/**
	 * Getter per il punteggio del giocatore.
	 *
	 * @return Il punteggio del giocatore.
	 */
	public int getScore() {
		return score;
	}

	/**
	 * Getter per l'ID del giocatore.
	 *
	 * @return L'ID del giocatore.
	 */
	public int getId() {
		return id;
	}

	/**
	 * Getter per l'indice del giocatore.
	 *
	 * @return L'indice del giocatore.
	 */
	public int getCounter() {
		return counter;
	}

	/**
	 * Getter per il turno del giocatore.
	 *
	 * @return Il turno del giocatore.
	 */
	public int getTurn() {
		return turn;
	}

	/**
	 * Getter per il colore associato al giocatore.
	 *
	 * @return Il colore del giocatore.
	 */
	public int getColor() {
		return color;
	}

	/**
	 * Getter per la mano di carte del giocatore.
	 *
	 * @return La mano di carte del giocatore.
	 */
	public ArrayList<Card> getHand() {
		return hand;
	}

	/**
	 * Setter per il fatto che il giocatore ha giocato.
	 *
	 * @param giocato Stato del gioco (true se ha giocato, false altrimenti).
	 */
	public void setPlayed(boolean giocato) {
		played = giocato;
	}

	/**
	 * Setter per il turno del giocatore.
	 *
	 * @param turno Il nuovo turno del giocatore.
	 */
	public void setTurn(int turno) {
		this.turn = turno;
	}

	/**
	 * Setter per il punteggio del giocatore.
	 *
	 * @param score Il nuovo punteggio del giocatore.
	 */
	public void setScore(int score) {
		this.score = score;
	}

	/**
	 * Setter per la mano del giocatore.
	 *
	 * @param hand La nuova mano di carte del giocatore.
	 */
	public void setHand(ArrayList<Card> hand) {
		this.hand = hand;
	}

	/**
	 * Incrementa il punteggio del giocatore.
	 *
	 * @param punteggio Il punteggio da aggiungere.
	 */
	public void addScore(int punteggio) {
		this.score += punteggio;
	}

	/**
	 * Verifica se il giocatore ha già giocato o meno.
	 *
	 * @return true se ha giocato, false altrimenti.
	 */
	public boolean played() {
		return played;
	}

	/**
	 * Permette al giocatore di giocare una carta dalla sua mano.
	 *
	 * @param card La carta da giocare.
	 */
	public void playCard(Card card) {
		for(int i = 0; i< hand.size(); i++)
			if(hand.get(i)!=null && hand.get(i).equals(card))
				hand.set(i,null);
	}

	/**
	 * Aggiunge una carta alla mano del giocatore.
	 *
	 * @param card La carta da aggiungere alla mano.
	 */
	public void drawCards(Card card) {
		if(card != null)
			for(int i = 0; i< hand.size(); i++)
				if(hand.get(i)==null)
					hand.set(i, card);
	}

	/**
	 * Aggiunge una carta alla lista delle carte vinte dal giocatore.
	 *
	 * @param card La carta da aggiungere.
	 */
	public void addWinnerCard(Card card) {
		wonCards.add(card);
	}

	/**
	 * Verifica se il giocatore ha ancora carte nella sua mano.
	 *
	 * @return true se il giocatore ha carte, false altrimenti.
	 */
	public boolean hasCards() {
		boolean cards = false;
		for(Card handCard : hand)
			if(handCard != null)
				cards = true;
		return cards;
	}

	/**
	 * Verifica se il giocatore ha carte vinte.
	 *
	 * @return true se ha carte vinte, false altrimenti.
	 */
	public boolean hasWonCards() {
		return !wonCards.isEmpty();
	}

	/**
	 * Verifica se il giocatore è un bot.
	 *
	 * @return false, in quanto questo è un giocatore umano.
	 */
	public boolean isBot() {
		return false;
	}

	/**
	 * Verifica se il giocatore è un player.
	 *
	 * @return true, in quanto questo è un giocatore umano.
	 */
	public boolean isPlayer() {
		return true;
	}
}