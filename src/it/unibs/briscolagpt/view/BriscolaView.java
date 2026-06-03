package it.unibs.briscolagpt.view;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.HashMap;

import javax.swing.SwingUtilities;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.model.Card;
import it.unibs.briscolagpt.online.Client;
import it.unibs.briscolagpt.online.Server;

/**
 * Implementazione della view della partita di briscola.
 */
public class BriscolaView extends View {

	/**
	 * Frame che realizza la grafica.
	 */
	private BriscolaFrame frame;

	/**
	 * Costruttore nel caso non sia client-server.
	 *
	 * @param client Il client che gestisce la connessione.
	 * @param message Messaggio visualizzato al momento della creazione della grafica (es. visualizzare attesa di caricamento).
	 */
	public BriscolaView(Client client, String message) {
		super(client);
		SwingUtilities.invokeLater(() -> {createGraphics(message);});
	}

	/**
	 * Costruttore nel caso sia client-server.
	 *
	 * @param controller Il controller che gestisce la logica della partita.
	 * @param idView L'ID della vista.
	 * @param message Messaggio visualizzato al momento della creazione della grafica (es. visualizzare attesa di caricamento).
	 */
	public BriscolaView(BriscolaController controller, int idView, String message) {
		super(controller, idView);
		SwingUtilities.invokeLater(() -> {createGraphics(message);});
	}

	/**
	 * Viene eseguito da invokeLater di Swing sul thread di gestione eventi (Event Dispatching Thread).
	 * Crea la grafica del gioco.
	 *
	 * @param message Il messaggio da visualizzare all'avvio.
	 */
	private void createGraphics(String message) {
		this.frame = new BriscolaFrame(message);
		this.frame.addActionListener(this);
		new Thread(() -> {setReady();}).start();
	}

	/**
	 * Gestisce gli eventi dalla grafica, come il clic su un bottone, e invia gli eventi al controller.
	 *
	 * @param e L'evento che è stato attivato.
	 */
	public void actionPerformed(ViewEvent e) {
		if(e.getID().equals(BriscolaController.CARD_SELECTED_PROPERTY)) {
			Integer value = Integer.parseInt(e.getValue());
			HashMap<Integer,Integer> selected = new HashMap<>();
			selected.put(getId(), value);
			if(isController())
				((BriscolaController)getController()).selectedCard(selected);
			else
				getClient().output(new PropertyChangeEvent(this, BriscolaController.CARD_SELECTED_PROPERTY, null, selected));
		}
	}

	/**
	 * Elabora gli eventi provenienti dal modello e aggiorna la vista di conseguenza.
	 *
	 * @param evt L'evento di cambiamento di proprietà.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void modelPropertyChange(PropertyChangeEvent evt) {
		String property = evt.getPropertyName();
		switch (property) {
			case BriscolaController.HAND_PROPERTY:
				this.frame.setMano((ArrayList<Card>)evt.getNewValue());
				break;
			case BriscolaController.TABLE_CARDS_PROPERTY:
				this.frame.setTableCards((ArrayList<Card>)evt.getNewValue());
				break;
			case BriscolaController.BRISCOLA_PROPERTY:
				this.frame.setBriscola((Card)evt.getNewValue());
				break;
			case BriscolaController.HAND_AMOUNT_PROPERTY:
				this.frame.setHandCardsAmount((ArrayList<Integer>) evt.getNewValue());
				break;
			case BriscolaController.OBTAINED_CARDS_PROPERTY:
				this.frame.setObtainedCards((ArrayList<Boolean>) evt.getNewValue());;
				break;
			case BriscolaController.PLAYERS_PROPERTY:
				this.frame.setPlayers((ArrayList<ViewPlayer>) evt.getNewValue());
				break;
			case BriscolaController.TEAMMATE_CARDS_PROPERTY:
				this.frame.showTeammateCards((ArrayList<Card>) evt.getNewValue());
				break;
			case BriscolaController.DECK_VISIBLE_PROPERTY:
				this.frame.setDeckVisible((boolean) evt.getNewValue());
				break;
			case BriscolaController.SHOW_MESSAGE_PROPERTY:
				this.frame.showMessage((String) evt.getNewValue());
				break;
			case BriscolaController.SET_TURN_PROPERTY:
				this.frame.setTurn((int) evt.getNewValue());
				break;
			case BriscolaController.GAME_WINNERS_PROPERTY:
				this.frame.setWinner(((ArrayList<Integer>) evt.getNewValue()).get(BriscolaController.PLAYERDOWN));
				break;
			case BriscolaController.GAME_DRAW_PROPERTY:
				this.frame.showDraw();
				break;
			case BriscolaController.CONNECTION_ERROR_PROPERTY:
				connectionError();
				break;
			case Server.VIEW_ID_PROPERTY:
				int id =(int) evt.getNewValue();
				setId(id);
				if(!isController()) getClient().sendName(id);
				break;
			default:
				break;
		}
	}

	/**
	 * Gestisce un errore di connessione e aggiorna la vista di conseguenza.
	 */
	@Override
	public void connectionError() {
		this.frame.showMessage(BriscolaController.CONNECTION_ERROR_MESSAGE);
		this.frame.setTurn(-1); // Blocca la vista.
	}
}
