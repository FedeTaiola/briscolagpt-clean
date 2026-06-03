package it.unibs.briscolagpt.controller;

import it.unibs.briscolagpt.model.MenuModel;
import it.unibs.briscolagpt.view.MenuView;

public class MenuController extends Controller {

	public static final String MENU_OPTIONS_PROPERTY = "Options";
	public static final String SHOW_JOIN_PROPERTY = "ShowJoin";
	public static final String SET_BACK_PROPERTY = "SetBack";
	public static final String SHOW_HOST_PROPERTY = "ShowHost";

	public static final String SELECTED_OPTION_PROPERTY = "Selected";
	public static final String IP_ADDRESS_PROPERTY = "JoinIp";
	public static final String HOST_PORT_PROPERTY = "HostPort";
	public static final String NAME_PROPERTY = "Name";
	public static final String PORT_PROPERTY = "Port";

	/**
	 * Costruttore della classe MenuController.
	 * Inizializza una nuova vista di tipo MenuView e imposta le connessioni come pronte.
	 */
	public MenuController() {
		super();
		addView(new MenuView(this, getViewAmount()));
		setConnectionsReady();
	}

	/**
	 * Invia al model l'opzione selezionata dalla view.
	 *
	 * @param optionCmd L'ID dell'opzione selezionata.
	 */
	public void selectedOption(String optionCmd) {
		setModelProperty(SELECTED_OPTION_PROPERTY, optionCmd);
	}

	/**
	 * Invia l'indirizzo IP del server al model per la connessione.
	 *
	 * @param ipAddress L'indirizzo IP del server.
	 */
	public void joinServer(String ipAddress) {
		setModelProperty(IP_ADDRESS_PROPERTY, ipAddress);
	}

	/**
	 * Invia al model la porta per ospitare una partita multiplayer.
	 *
	 * @param port La porta da utilizzare per ospitare.
	 */
	public void hostMultiplayer(Integer port) {
		setModelProperty(HOST_PORT_PROPERTY, port);
	}

	/**
	 * Imposta il nome del giocatore.
	 *
	 * @param name Il nome del giocatore.
	 */
	public void setName(String name) {
		setModelProperty(NAME_PROPERTY, name);
	}

	/**
	 * Imposta la porta di connessione.
	 *
	 * @param port La porta di connessione.
	 */
	public void setPort(int port) {
		setModelProperty(PORT_PROPERTY, port);
	}

	/**
	 * Aggiunge il modello MenuModel una volta che tutte le view sono pronte.
	 */
	@Override
	protected void allViewsReady() {
		addModel(new MenuModel(this));
	}
}
