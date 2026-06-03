package it.unibs.briscolagpt.view;

import java.beans.PropertyChangeEvent;
import it.unibs.briscolagpt.controller.Controller;
import it.unibs.briscolagpt.online.Client;

/**
 * Rappresenta una generica view per il modello MVC.
 * Gestisce la connessione con il controller o il client in caso di applicazioni client-server.
 */
public abstract class View {

	private Controller controller; // Controller locale
	private Client client; // Connessione client-server
	private int id = -1; // Identificativo della view

	/**
	 * Costruttore nel caso non sia necessaria connessione client-server.
	 *
	 * @param controller Il controller associato alla vista.
	 * @param id Il numero progressivo delle view collegate allo stesso controller.
	 */
	public View(Controller controller, int id) {
		this.controller = controller;
		this.client = null;
		this.id = id;
	}

	/**
	 * Costruttore nel caso sia necessaria connessione client-server.
	 * L'ID viene assegnato dopo l'instaurazione della connessione.
	 *
	 * @param client Il client associato alla vista.
	 */
	public View(Client client) {
		this.client = client;
		this.controller = null;
	}

	/**
	 * Costruttore di default.
	 */
	public View() {
		this.controller = null;
	}

	/**
	 * Ciascuna sottoclasse elabora gli eventi ricevuti a modo suo.
	 *
	 * @param evt L'evento di cambiamento delle proprietà nel modello.
	 */
	public abstract void modelPropertyChange(PropertyChangeEvent evt);

	/**
	 * Gestisce gli errori di connessione. Viene chiamato quando si verifica un errore di connessione.
	 */
	public abstract void connectionError();

	/**
	 * Ottiene il controller associato alla vista.
	 *
	 * @return Il controller associato alla vista.
	 */
	public Controller getController() {
		return this.controller;
	}

	/**
	 * Ottiene il client associato alla vista.
	 *
	 * @return Il client associato alla vista.
	 */
	public Client getClient() {
		return client;
	}

	/**
	 * Ottiene l'ID della vista.
	 *
	 * @return L'ID della vista.
	 */
	public int getId() {
		return this.id;
	}

	/**
	 * Imposta l'ID della vista.
	 *
	 * @param id L'ID da impostare.
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * Verifica se la vista è associata a un controller.
	 *
	 * @return true se la vista è associata a un controller, false altrimenti.
	 */
	public boolean isController() {
		return controller != null;
	}

	/**
	 * Invia un evento al modello quando la vista è pronta a ricevere eventi.
	 * Se la vista è associata a un controller, invia l'evento tramite il controller.
	 * Altrimenti, avvia la connessione del client.
	 */
	protected void setReady() {
		if(isController()) {
			this.controller.setViewReady(String.valueOf(getId()));
		} else {
			this.client.startConnection();
		}
	}
}
