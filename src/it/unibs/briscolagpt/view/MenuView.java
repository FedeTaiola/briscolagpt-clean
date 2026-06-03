package it.unibs.briscolagpt.view;

import javafx.application.Platform;
import java.beans.PropertyChangeEvent;
import java.util.ArrayList;

import it.unibs.briscolagpt.controller.Controller;
import it.unibs.briscolagpt.controller.MenuController;
import it.unibs.briscolagpt.model.MenuOption;

/**
 * Rappresenta la vista del menu, gestendo le interazioni dell'utente con l'interfaccia grafica.
 */
public class MenuView extends View {

	private MenuFrame frame;
	private int port;

	/**
	 * Costruttore della vista del menu.
	 *
	 * @param controller Il controller che gestisce la logica del menu.
	 * @param idView L'ID della vista.
	 */
	public MenuView(Controller controller, int idView) {
		super(controller, idView);
		Platform.startup(() -> Platform.runLater(this::createGraphics));
	}

	/**
	 * Crea la grafica della vista, includendo il frame del menu.
	 */
	private void createGraphics() {
		this.frame = new MenuFrame();
		this.frame.setActionListener(this);
		setReady();
	}

	/**
	 * Gestisce gli eventi provenienti dalle azioni dell'utente.
	 *
	 * @param e L'evento che rappresenta l'azione dell'utente.
	 */
	public void actionPerformed(ViewEvent e) {
		String id = String.valueOf(e.getID());
		switch (id) {
			case MenuController.IP_ADDRESS_PROPERTY:
				((MenuController) getController()).joinServer(e.getValue());
				break;
			case MenuController.NAME_PROPERTY:
				((MenuController) getController()).setName(e.getValue());
				break;
			case MenuController.PORT_PROPERTY:
				if (checkPort(e.getValue())) ((MenuController) getController()).setPort(port);
				break;
			case MenuController.SELECTED_OPTION_PROPERTY:
				((MenuController) getController()).selectedOption(e.getValue());
				break;
			case MenuController.HOST_PORT_PROPERTY:
				if (checkPort(e.getValue())) ((MenuController) getController()).hostMultiplayer(port);
				break;
			default:
				break;
		}
	}

	/**
	 * Gestisce i cambiamenti delle proprietà del modello e aggiorna la vista di conseguenza.
	 *
	 * @param evt L'evento che rappresenta il cambiamento di proprietà nel modello.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void modelPropertyChange(PropertyChangeEvent evt) {
		String property = evt.getPropertyName();
		Platform.runLater(() -> {
			switch (property) {
				case MenuController.MENU_OPTIONS_PROPERTY:
					this.frame.showOptions((ArrayList<MenuOption>) evt.getNewValue());
					break;
				case MenuController.SHOW_JOIN_PROPERTY:
					this.frame.showJoin();
					break;
				case MenuController.SET_BACK_PROPERTY:
					this.frame.setBackOption((MenuOption) evt.getNewValue());
					break;
				case MenuController.SHOW_HOST_PROPERTY:
					this.frame.showHost();
					break;
				default:
					break;
			}
		});
	}

	/**
	 * Verifica se la porta fornita è valida.
	 *
	 * @param portToCheck La porta da verificare.
	 * @return true se la porta è valida, false altrimenti.
	 */
	private boolean checkPort(String portToCheck) {
		try {
			port = Integer.parseInt(portToCheck);
			return true;
		} catch (NumberFormatException exc) {
			Platform.runLater(() -> this.frame.showHost());
			return false;
		}
	}

	/**
	 * Gestisce l'errore di connessione. Non viene mai chiamato in questo caso.
	 */
	@Override
	public void connectionError() {
		//Never used
	}
}
