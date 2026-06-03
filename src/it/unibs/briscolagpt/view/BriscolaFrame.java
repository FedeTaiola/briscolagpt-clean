package it.unibs.briscolagpt.view;

import java.awt.Dimension;
import java.util.ArrayList;
import javax.swing.JFrame;

import it.unibs.briscolagpt.model.Card;

/**
 * Rappresenta frame dell'interfaccia del gioco.
 */
public class BriscolaFrame extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final int MIN_HEIGHT = 600;
	private static final int MIN_WIDTH = 800;
	private BriscolaMainPanel contentPane;

	/**
	 * Costruttore che imposta le caratteristiche base del frame.
	 *
	 * @param message Messaggio da visualizzare nel frame.
	 */
	public BriscolaFrame(String message) {
		super.setResizable(true);
		super.setDefaultCloseOperation(EXIT_ON_CLOSE);
		setExtendedState(JFrame.MAXIMIZED_BOTH);
		setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));
		contentPane = new BriscolaMainPanel(message);
		setContentPane(contentPane);
		setVisible(true);
	}

	/**
	 * Usato per impostare la mano da visualizzare.
	 *
	 * @param handCards ArrayList di carte da visualizzare nella mano.
	 */
	public void setMano(ArrayList<Card> handCards) {
		contentPane.setHandCards(handCards);
	}

	/**
	 * Usato per impostare il tavolo da visualizzare.
	 *
	 * @param table ArrayList di carte da visualizzare sul tavolo.
	 */
	public void setTableCards(ArrayList<Card> table) {
		contentPane.setTableCards(table);
	}

	/**
	 * Usato per impostare i giocatori da visualizzare.
	 *
	 * @param players Lista di giocatori da visualizzare.
	 */
	public void setPlayers(ArrayList<ViewPlayer> players) {
		contentPane.setPlayers(players);
	}

	/**
	 * Usato per impostare la briscola da visualizzare.
	 *
	 * @param briscola Carta rappresentante la briscola.
	 */
	public void setBriscola(Card briscola) {
		contentPane.setBriscola(briscola);
	}

	/**
	 * Usato per impostare la quantità di carte da visualizzare nella mano di ciascun giocatore.
	 *
	 * @param handCardsAmount Lista con il numero di carte per ciascun giocatore.
	 */
	public void setHandCardsAmount(ArrayList<Integer> handCardsAmount) {
		contentPane.setHandCardsAmount(handCardsAmount);
	}

	/**
	 * Usato per impostare la quantità di carte ottenute da ciascun giocatore da visualizzare.
	 *
	 * @param obtainedCards Lista con i booleani che indicano se il giocatore ha ottenuto una carta.
	 */
	public void setObtainedCards(ArrayList<Boolean> obtainedCards) {
		contentPane.setObtainedCards(obtainedCards);
	}

	/**
	 * Usato per mostrare le carte del compagno nell'ultima mano della partita.
	 *
	 * @param teammateCards ArrayList di carte del compagno da visualizzare.
	 */
	public void showTeammateCards(ArrayList<Card> teammateCards) {
		contentPane.showTeammateCards(teammateCards);
	}

	/**
	 * Usato per impostare la visibilità del mazzo.
	 *
	 * @param visibility true per rendere visibile il mazzo, false altrimenti.
	 */
	public void setDeckVisible(boolean visibility) {
		contentPane.setDeckVisible(visibility);
	}

	/**
	 * Mostra un messaggio nel frame.
	 *
	 * @param message Messaggio da visualizzare.
	 */
	public void showMessage(String message) {
        contentPane.showMessage(message);
	}

	/**
	 * Imposta il turno da visualizzare.
	 *
	 * @param turn Numero del turno da visualizzare.
	 */
	public void setTurn(int turn) {
		contentPane.setTurn(turn);
	}

	/**
	 * Imposta il vincitore da visualizzare.
	 *
	 * @param isWinner 1 se il giocatore è vincitore, 0 altrimenti.
	 */
	public void setWinner(int isWinner) {
		contentPane.setWinner(isWinner);
	}

	/**
	 * Mostra il messaggio di pareggio (ancora da implementare).
	 */
	public void showDraw() {
		// TODO Auto-generated method stub
	}

	/**
	 * Usato per aggiungere un action listener a contentPane.
	 *
	 * @param listener ActionListener da aggiungere.
	 */
	public void addActionListener(BriscolaView listener) {
		contentPane.addActionListener(listener);
	}
}
