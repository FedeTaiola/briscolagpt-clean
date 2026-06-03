package it.unibs.briscolagpt.model;

import it.unibs.briscolagpt.controller.BriscolaController;

public class Bot extends Player {

	public static final int BOT_DIFFICULTY_EASY = 0;
	public static final int BOT_DIFFICULTY_MEDIUM = 1;
	public static final int BOT_DIFFICULTY_HARD = 2;

	private int botDifficulty;

	/**
	 * Costruttore del bot senza difficoltà specificata.
	 *
	 * @param BotName Il nome del bot.
	 * @param BotId L'ID del bot.
	 */
	public Bot(String BotName, int BotId) {
		super(BotName, BotId, -1, BriscolaController.PLAYER_RED);
		this.botDifficulty = -1;
	}

	/**
	 * Costruttore del bot con difficoltà specificata.
	 *
	 * @param BotName Il nome del bot.
	 * @param BotId L'ID del bot.
	 * @param difficulty La difficoltà del bot.
	 */
	public Bot(String BotName, int BotId, int difficulty) {
		super(BotName, BotId, -1, BriscolaController.PLAYER_RED);
		this.botDifficulty = difficulty;
	}

	/**
	 * Seleziona la prima carta in mano del bot.
	 *
	 * @return Carta random dalla mano del bot.
	 */
	public Card RandomCard() {
		Card trick;
		int i = 0;
		do {
			trick = getHand().get(i);
			i++;
		} while (trick == null);
		return trick;
	}

	/**
	 * Controlla se il bot ha briscole in mano solo figurate (dal fante in su).
	 *
	 * @param briscola La carta di briscola.
	 * @return true se ha briscola figurata, altrimenti false.
	 */
	public boolean hasBriscola(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getSuit() == briscola.getSuit() && (card.getPoints() == 2 || card.getPoints() == 3 || card.getPoints() == 4 || card.getPoints() == 10 || card.getPoints() == 11))
				return true;
		}
		return false;
	}

	/**
	 * Controlla se il bot ha dei punti nella mano.
	 *
	 * @param briscola La carta di briscola.
	 * @return true se ha punti nella mano, altrimenti false.
	 */
	public boolean hasHandPoints(Card briscola) {
		for (Card card : hand) {
			if (card != null && (card.getPoints() == 2 || card.getPoints() == 3 || card.getPoints() == 4) && card.getSuit() != briscola.getSuit())
				return true;
		}
		return false;
	}

	/**
	 * Controlla se il bot ha dei carichi nella mano.
	 *
	 * @param briscola La carta di briscola.
	 * @return true se ha carichi nella mano, altrimenti false.
	 */
	public boolean hasHightValueCard(Card briscola) {
		for (Card card : hand) {
			if (card != null && (card.getPoints() == 10 || card.getPoints() == 11) && card.getSuit() != briscola.getSuit())
				return true;
		}
		return false;
	}

	/**
	 * Controlla se il bot può giocare liscio.
	 *
	 * @param briscola La carta di briscola.
	 * @return true se ha un liscio, altrimenti false.
	 */
	public boolean hasThrowawayCard(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getPoints() == 0 && card.getSuit() != briscola.getSuit())
				return true;
		}
		return false;
	}

	/**
	 * Controlla se il bot ha una briscola senza punti.
	 *
	 * @param briscola La carta di briscola.
	 * @return true se ha una briscola senza punti, altrimenti false.
	 */
	public boolean hasLowBriscola(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getPoints() == 0 && card.getSuit() == briscola.getSuit())
				return true;
		}
		return false;
	}

	/**
	 * Controlla se il bot può strozzare una carta.
	 *
	 * @param daStrozzare La carta da strozzare.
	 * @param briscola La carta di briscola.
	 * @return true se può strozzare, altrimenti false.
	 */
	public boolean hasUndermine(Card daStrozzare, Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getSuit() == daStrozzare.getSuit() && card.getPoints() > daStrozzare.getPoints() && daStrozzare.getSuit() != briscola.getSuit() && card.getSuit() != briscola.getSuit())
				return true;
		}
		return false;
	}

	/**
	 * Restituisce il primo liscio trovato.
	 *
	 * @param briscola La carta di briscola.
	 * @return Il liscio trovato, se presente.
	 */
	public Card getThrowaway(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getPoints() == 0 && card.getSuit() != briscola.getSuit())
				return card;
		}
		return null;
	}

	/**
	 * Restituisce in ordine, se trovati, fante, cavallo o re.
	 *
	 * @param briscola La carta di briscola.
	 * @return La carta con punti.
	 */
	public Card getPoints(Card briscola) {
		for (Card card : hand) {
			if (card != null && (card.getPoints() == 2 || card.getPoints() == 3 || card.getPoints() == 4) && card.getSuit() != briscola.getSuit())
				return card;
		}
		return null;
	}

	public int getBotDifficulty() {
		return botDifficulty;
	}

	/**
	 * Restituisce la prima briscola senza punti trovata.
	 *
	 * @param briscola La carta di briscola.
	 * @return La briscola senza punti, se presente.
	 */
	public Card getLowBriscola(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getPoints() == 0 && card.getSuit() == briscola.getSuit())
				return card;
		}
		return null;
	}

	/**
	 * Restituisce il primo carico trovato.
	 *
	 * @param briscola La carta di briscola.
	 * @return Il carico trovato, se presente.
	 */
	public Card getHightValueCard(Card briscola) {
		for (Card card : hand) {
			if (card != null && (card.getPoints() == 10 || card.getPoints() == 11) && card.getSuit() != briscola.getSuit())
				return card;
		}
		return null;
	}

	/**
	 * Restituisce la prima briscola con punti trovata.
	 *
	 * @param briscola La carta di briscola.
	 * @return La briscola con punti trovata, se presente.
	 */
	public Card getBriscola(Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getSuit() == briscola.getSuit() && (card.getPoints() == 2 || card.getPoints() == 3 || card.getPoints() == 4 || card.getPoints() == 10 || card.getPoints() == 11))
				return card;
		}
		return null;
	}

	/**
	 * Restituisce il primo strozzo trovato.
	 *
	 * @param undermine La carta da strozzare.
	 * @param briscola La carta di briscola.
	 * @return Lo strozzo trovato, se presente.
	 */
	public Card getUndermine(Card undermine, Card briscola) {
		for (Card card : hand) {
			if (card != null && card.getSuit() == undermine.getSuit() && card.getPoints() > undermine.getPoints() && undermine.getSuit() != briscola.getSuit() && card.getSuit() != briscola.getSuit())
				return card;
		}
		return null;
	}

	/**
	 * Determina che il giocatore è un bot.
	 *
	 * @return true se è un bot.
	 */
	@Override
	public boolean isBot() {
		return true;
	}

	/**
	 * Determina che il giocatore non è un player umano.
	 *
	 * @return false, poiché il giocatore è un bot.
	 */
	@Override
	public boolean isPlayer() {
		return false;
	}
}
