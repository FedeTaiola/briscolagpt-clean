package it.unibs.briscolagpt.model;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import it.unibs.briscolagpt.controller.BriscolaController;

public class Game {

	private ArrayList<Player> players = new ArrayList <Player>();
	private Deck deck;
	private ArrayList<Card> table = new ArrayList <Card> ();
	private Card briscola;
	private int winnerPosition;
	private Card firstCard;
	private int botDifficulty;
	private int currentTurn;
	private  int[] colors = {BriscolaController.PLAYER_GREEN,BriscolaController.PLAYER_BLUE,BriscolaController.PLAYER_RED,BriscolaController.PLAYER_YELLOW};

	/**
	 * Costruttore della partita che crea il mazzo e i giocatori.
	 * Imposta l'ordine di inizio partita in modo casuale e inizializza il tavolo vuoto.
	 *
	 * @param numberOfPlayers Numero di giocatori umani.
	 * @param numberOfBot Numero di bot da includere nella partita.
	 */
	public Game(int numberOfPlayers, int numberOfBot) {
		this.deck = new Deck();
		deck.shuffleDeck();
		createPlayers(numberOfPlayers, numberOfBot);

		for(int i=0; i<4; i++) {
			table.add(null);
		}

		currentTurn = new Random().nextInt(getPlayers().size());
		if(currentTurn %2==1) {
			currentTurn++;
			if(currentTurn >=players.size())
				currentTurn =0;
		}
	}

	/**
	 * Costruttore della partita con livello di difficoltà dei bot.
	 *
	 * @param numberOfPlayers Numero di giocatori umani.
	 * @param numberOfBot Numero di bot da includere nella partita.
	 * @param botDifficulty Livello di difficoltà dei bot.
	 */
	public Game(int numberOfPlayers, int numberOfBot, int botDifficulty) {
		this.botDifficulty = botDifficulty;
		this.deck = new Deck();
		deck.shuffleDeck();
		createPlayers(numberOfPlayers, numberOfBot);

		for(int i=0; i<4; i++) {
			table.add(null);
		}

		currentTurn = new Random().nextInt(getPlayers().size());
		if(currentTurn %2==1) {
			currentTurn++;
			if(currentTurn >=players.size())
				currentTurn =0;
		}
	}

	/**
	 * Imposta la carta di briscola.
	 */
	public void setBriscola() {
		briscola = deck.drawBriscola();
	}

	/**
	 * Imposta la prima carta giocata.
	 *
	 * @param card Carta da impostare come prima carta.
	 */
	public void setFirstCard(Card card) {
		firstCard = card;
	}

	/**
	 * Imposta le mani iniziali dei giocatori.
	 */
	public void setStartHand() {
		for(Player player : players) {
			player.setHand(createHand());
		}
	}

	/**
	 * Imposta il turno di ciascun giocatore.
	 */
	public void setTurns() {
		int turn = 0;
		for(Player player : players) {
			if(players.size()==2) {
				player.setTurn(turn);
				turn += 2;
			}
			else {
				player.setTurn(turn);
				turn++;
			}
		}
	}

	/**
	 * Aggiunge un turno alla sequenza dei turni.
	 */
	public void addTurn() {
		if(players.size()==2) {
			currentTurn += 2;
			if(currentTurn >2)
				currentTurn =0;
		}
		else {
			currentTurn++;
			if(currentTurn >3)
				currentTurn =0;
		}
		System.out.println(currentTurn);
	}

	/**
	 * Restituisce il turno corrente.
	 *
	 * @return Il turno corrente.
	 */
	public int getCurrentTurn() {
		return currentTurn;
	}

	/**
	 * Restituisce la lista dei giocatori.
	 *
	 * @return La lista dei giocatori.
	 */
	public ArrayList<Player> getPlayers() {
		return players;
	}

	/**
	 * Imposta il nome dell'host (giocatore con ID 0).
	 *
	 * @param hostName Il nome da assegnare all'host.
	 */
	public void setHostName(String hostName) {
		getPlayerDaId(0).setName(hostName);
	}

	/**
	 * Resetta lo stato dei giocatori che hanno giocato durante il turno.
	 */
	public void resetPlayedPlayers() {
		for(Player player : players)
			player.setPlayed(false);
	}

	/**
	 * Restituisce la prima carta giocata.
	 *
	 * @return La prima carta giocata.
	 */
	public Card getFirstCard() {
		return firstCard;
	}

	/**
	 * Restituisce il giocatore alla posizione indicata.
	 *
	 * @param pos La posizione del giocatore da restituire.
	 * @return Il giocatore alla posizione specificata.
	 */
	public Player getPlayerByPosition(int pos) {
		return players.get(pos);
	}

	/**
	 * Restituisce il giocatore in base al suo ID.
	 *
	 * @param Id L'ID del giocatore da restituire.
	 * @return Il giocatore con l'ID specificato.
	 */
	public Player getPlayerDaId(Integer Id) {
		for(Player player : players)
			if(Id.equals(player.getId()))
				return player;

		return null;
	}

	/**
	 * Restituisce le carte sul tavolo.
	 *
	 * @return Le carte presenti sul tavolo.
	 */
	public ArrayList<Card> getTable() {
		return table;
	}

	/**
	 * Restituisce il mazzo di carte.
	 *
	 * @return Il mazzo di carte.
	 */
	public Deck getDeck() {
		return deck;
	}

	/**
	 * Restituisce la carta di briscola.
	 *
	 * @return La carta di briscola.
	 */
	public Card getBriscola() {
		return briscola;
	}

	/**
	 * Restituisce la posizione del vincitore della mano.
	 *
	 * @return La posizione del vincitore.
	 */
	public int getWinnerPosition() {
		return winnerPosition;
	}

	/**
	 * Aggiunge una carta al tavolo.
	 *
	 * @param played Carta giocata da aggiungere al tavolo.
	 * @param pos La posizione nel tavolo dove inserire la carta.
	 */
	public void addTable(Card played, int pos) {
		table.set(pos, played);
	}

	/**
	 * Crea i giocatori umani e i bot in base al numero indicato.
	 *
	 * @param numPlayes Numero di giocatori umani.
	 * @param numBot Numero di bot.
	 */
	private void createPlayers(int numPlayes, int numBot) {
		for(int i=0, pos=0; i<numPlayes; i++) {
			players.add(new Player("HUMAN-" + i, pos, i, colors[i] ));
			if(numPlayes==2)
				pos = pos+2;
			else
				pos++;
		}
		if(numBot==1)
			players.add(new Bot("AI-" + 1, 2));
		else if(numBot==3) {
			for(int i=0, pos=1; i<numBot; i++) {
				players.add(new Bot("AI-" + (i + 1), pos));
				if(numBot==2)
					pos = pos+2;
				else
					pos++;
			}
		}
	}

	/**
	 * Crea una mano di tre carte pescate dal mazzo.
	 *
	 * @return La mano creata con le carte pescate.
	 */
	private ArrayList<Card> createHand() {
		ArrayList<Card> hand = new ArrayList <Card>();
		for(int i=0; i<3; i++)
			hand.add(deck.draw());
		return hand;
	}

	/**
	 * Controlla se la mano è finita o è ancora in corso
	 * @return true se la mano è finita, false altrimenti
	 */
	public boolean endHand() {
		boolean endHand = true;
		for(Player player : players)
			if(player.played() == false)
				endHand = false;
		return endHand;
	}

	/**
	 * Fa pescare una carta ad ogni giocatore
	 */
	public void draw() {
		for(Player player : players)
			player.drawCards(deck.draw());
	}

	/**
	 * Assegna le carte vinte al giocatore vincente e toglie le carte giocate dalle mani dei giocatori
	 * Aggiorna punteggio giocatore vincente
	 */
	void resultHand() {
		Player winnerPlayer = winnerPlayer();
		System.out.println("The winner of this hand is the player: " + winnerPlayer.getName());

		for(Card card : table)
		{
			if(card !=null) {
				winnerPlayer.addWinnerCard(card);
				winnerPlayer.addScore(card.getPoints());
			}
		}
		removeUsedCards();
	}

	/**
	 * Determina il giocatore vincente della mano
	 * Ordina il vettore dei giocatori
	 * @return il giocatore vincente
	 */
	public Player winnerPlayer() {
		Card winnerCard = winnerCard();
		Player winnerPlayer = null;

		for(int i=0; i<players.size(); i++) {
			for(Card handCard : players.get(i).getHand()) {
				if(handCard !=null && handCard.equals(winnerCard)) {
					winnerPosition =i;
					winnerPlayer = getPlayerByPosition(winnerPosition);
					currentTurn = winnerPlayer.getTurn();
					return winnerPlayer;
				}
			}
		}
		return null;
	}

	/**
	 * Determina la carta vincente della mano
	 * @return la carta vincente
	 */
	public Card winnerCard() {
		Card winnerCard = firstCard;
		E_Suit winnerCardSuit = winnerCard.getSuit();
		int winnerCardNumber = winnerCard.getNumber();
		int winnerCardPoints = winnerCard.getPoints();

		for(Card card : table)
		{
			if(card !=null) {
				if(card.getSuit() == briscola.getSuit()) {
					if(card.getSuit() == winnerCard.getSuit()) {
						if(card.getPoints() > winnerCardPoints || (card.getPoints() == winnerCardPoints && card.getNumber() > winnerCardNumber)) {
							winnerCard = card;
							winnerCardNumber = card.getNumber();
							winnerCardPoints = card.getPoints();
							winnerCardSuit = card.getSuit();
						}
					}
					else {
						winnerCard = card;
						winnerCardNumber = card.getNumber();
						winnerCardPoints = card.getPoints();
						winnerCardSuit = card.getSuit();
					}
				}
				else if(card.getSuit() == winnerCardSuit) {
					if(card.getPoints() > winnerCardPoints || (card.getPoints() == winnerCardPoints && card.getNumber() > winnerCardNumber)) {
						winnerCard = card;
						winnerCardNumber = card.getNumber();
						winnerCardPoints = card.getPoints();
						winnerCardSuit = card.getSuit();
					}
				}
			}
		}
		return winnerCard;
	}

	/**
	 * Rimuove le carte usate sia dalle mani dei giocatori, sia dal tavolo
	 */
	public void removeUsedCards() {
		Card cardToRemove =null;
		for(Player player : players) {
			for(Card handCard : player.getHand()) {
				if(handCard !=null) {
					for(Card playedCard : table) {
						if(playedCard!= null && handCard.equals(playedCard)) {
							cardToRemove = handCard;
						}
					}
				}
			}
			player.playCard(cardToRemove);
		}
		for(int i=0; i<4; i++) {
			table.set(i, null);
		}
	}

	/**
	 * Logica di gioco per il bot, che gioca una carta in base alla difficoltà
	 * @param bot il bot che deve giocare
	 * @return la carta che il bot gioca
	 */
	public Card botGame(Bot bot) {
		if(isTableEmpty() || (botDifficulty == Bot.BOT_DIFFICULTY_EASY) ){
			Card cartaGiocataChatGPT = giocataChatGPT(bot, true);
			return cartaGiocataChatGPT;
		}
		if (botDifficulty == -1 || (botDifficulty == Bot.BOT_DIFFICULTY_MEDIUM))
		{
			for(Card card : table) {
				if(card !=null) {
					System.out.println(card);
					if(card.getSuit() == briscola.getSuit()) {
						if(bot.hasThrowawayCard(briscola)) {
							return bot.getThrowaway(briscola);
						}
						else if(bot.hasHandPoints(briscola)) {
							return bot.getPoints(briscola);
						}
						else if(bot.hasLowBriscola(briscola)) {
							return bot.getLowBriscola(briscola);
						}
						else if(bot.hasHightValueCard(briscola)) {
							return bot.getHightValueCard(briscola);
						}
						else if(bot.hasBriscola(briscola))
							return bot.getBriscola(briscola);
						else
							return bot.RandomCard();
					}
					else if(card.getCardPoints() && card.getSuit() != briscola.getSuit()){
						if(bot.hasUndermine(card, briscola)) {
							return bot.getUndermine(card, briscola);
						}
						else if(bot.hasLowBriscola(briscola)){
							return bot.getLowBriscola(briscola);
						}
						else if(bot.hasThrowawayCard(briscola)) {
							return bot.getThrowaway(briscola);
						}
						else if(bot.hasHandPoints(briscola)) {
							return bot.getPoints(briscola);
						}
						else if(bot.hasHightValueCard(briscola)) {
							return bot.getHightValueCard(briscola);
						}
						else if(bot.hasBriscola(briscola))
							return bot.getBriscola(briscola);
						else
							return bot.RandomCard();
					}
					else if(card.getPoints() == 10 && card.getSuit() != briscola.getSuit()) {
						if(bot.hasUndermine(card, briscola)) {
							return bot.getUndermine(card, briscola);
						}
						else if(bot.hasLowBriscola(briscola)) {
							return bot.getLowBriscola(briscola);
						}
						else if(bot.hasBriscola(briscola)) {
							return bot.getBriscola(briscola);
						}
						else if(bot.hasThrowawayCard(briscola)) {
							return bot.getThrowaway(briscola);
						}
						else if(bot.hasHandPoints(briscola)) {
							return bot.getPoints(briscola);
						}
						else if(bot.hasHightValueCard(briscola))
							return bot.getHightValueCard(briscola);
						else
							return bot.RandomCard();
					}
					else if(card.getPoints() == 11 && card.getSuit() != briscola.getSuit()) {
						if(bot.hasLowBriscola(briscola)) {
							return bot.getLowBriscola(briscola);
						}
						else if(bot.hasBriscola(briscola)) {
							return bot.getBriscola(briscola);
						}
						else if(bot.hasThrowawayCard(briscola)) {
							return bot.getThrowaway(briscola);
						}
						else if(bot.hasHandPoints(briscola)) {
							return bot.getPoints(briscola);
						}
						else if(bot.hasHightValueCard(briscola))
							return bot.getHightValueCard(briscola);
						else
							return bot.RandomCard();
					}
					else if(card.getPoints() == 0 && card.getSuit() != briscola.getSuit())	{
						if(bot.hasUndermine(card, briscola)) {
							return bot.getUndermine(card, briscola);
						}
						else if(bot.hasThrowawayCard(briscola)) {
							return bot.getThrowaway(briscola);
						}
						else if(bot.hasHandPoints(briscola)) {
							return bot.getPoints(briscola);
						}
						else if(bot.hasLowBriscola(briscola)) {
							return bot.getLowBriscola(briscola);
						}
						else if(bot.hasHightValueCard(briscola)) {
							return bot.getHightValueCard(briscola);
						}
						else if(bot.hasBriscola(briscola))
							return bot.getBriscola(briscola);
						else
							return bot.RandomCard();
					}
				}
			}
		}
		if (botDifficulty == Bot.BOT_DIFFICULTY_HARD)
		{
			Card cartaGiocataChatGPT = giocataChatGPT(bot, false);
			return cartaGiocataChatGPT;
		}

		return bot.RandomCard();
	}

	/**
	 * Interazione con ChatGPT per determinare la miglior carta da giocare
	 * @param bot il bot che sta giocando
	 * @param isFirstPlayer se è il primo giocatore
	 * @return la carta scelta da ChatGPT
	 */
	public Card giocataChatGPT(Bot bot, boolean isFirstPlayer) {

		ChatGPTClient chatGPTClient = new ChatGPTClient();

		ArrayList<Card> playedCards = new ArrayList<>();
		ArrayList<Card> manoGiocatore = new ArrayList<>();

		E_Suit trumpSuit = briscola.getSuit();

		for(Card card : table) {
			playedCards.add(card);
		}

		for(Player player : players){
			if (player.isPlayer())
				manoGiocatore = player.getHand();
		}

		try {
			String bestCard = chatGPTClient.getBestCardToPlay(bot.getHand(), playedCards, manoGiocatore, trumpSuit.toString(), isFirstPlayer);

			String[] parts = bestCard.split(" di ");

			if (parts.length != 2) {
				throw new IllegalArgumentException("Invalid card format: " + bestCard);
			}

			int number = Integer.parseInt(parts[0].trim());
			E_Suit suit = E_Suit.valueOf(parts[1].toUpperCase());

			int points = calculatePoints(number);

			Card chatGPTcard = new Card(points, number, suit);
			System.out.println(chatGPTcard.toString());
			return chatGPTcard;

		} catch (IOException e) {
			System.err.println("Error during API call: " + e.getMessage());
		}
		return bot.RandomCard();
	}

	/**
	 * Calcola i punti associati a un numero di carta
	 * @param number il numero della carta
	 * @return i punti della carta
	 */
	public int calculatePoints(int number) {
		switch (number) {
			case 1:
				return 11;
			case 3:
				return 10;
			case 2:
				return 0;
			case 4:
				return 0;
			case 5:
				return 0;
			case 6:
				return 0;
			case 7:
				return 0;
			case 8:
				return 0;
			case 9:
				return 0;
			case 10:
				return 2;
			case 11:
				return 3;
			default:
				return 0;
		}
	}


	/**
	 * Controlla se il tavolo è vuoto, o meglio se è tutto null
	 * @return false se c'è una carta, true altrimenti
	 */
	public boolean isTableEmpty() {
		for(Card card : table) {
			if(card != null)
				return false;
		}
		return true;
	}

	/**
	 * Controlla se tutti i giocatori hanno finito le carte in mano
	 * @return true se tutti i giocatori hanno finito le carte, false altrimenti
	 */
	boolean end() {
		boolean stop = true;
		for(Player player : players)
			if(player.hasCards())
				stop = false;
		return stop;
	}

	/**
	 * Controlla se il mazzo è finito
	 * @return true se il mazzo è finito, altrimenti false
	 */
	public boolean isDeckEmpty() {
		if(deck.getSize() == 0)
			return true;
		return false;
	}
}
