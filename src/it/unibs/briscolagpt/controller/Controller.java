package it.unibs.briscolagpt.controller;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;

import it.unibs.briscolagpt.model.Model;
import it.unibs.briscolagpt.online.Server;
import it.unibs.briscolagpt.view.View;

public abstract class Controller implements PropertyChangeListener {
	
    public static final String VIEW_READY_PROPERTY = "ViewReady";
	private ArrayList<Model> registeredModels = new ArrayList<>();
    private ArrayList<View> registeredViews = new ArrayList<>();
    private LinkedHashMap<String,Boolean> mapViews = new LinkedHashMap<>();
    private LinkedHashMap<String, Boolean> readyViews = new LinkedHashMap<>();
    private boolean connectionsReady = false;
	private Server server;

	/**
	 * Aggiunge un modello all'elenco dei modelli registrati.
	 *
	 * @param model Il modello da aggiungere.
	 */
	public void addModel(Model model) {
		registeredModels.add(model);
	}

	/**
	 * Rimuove un modello dall'elenco dei modelli registrati.
	 *
	 * @param model Il modello da rimuovere.
	 */
	public void removeModel(Model model) {
		registeredModels.remove(model);
	}

	/**
	 * Aggiunge una vista all'elenco delle viste registrate e ne configura lo stato iniziale.
	 *
	 * @param view La vista da aggiungere.
	 */
	public void addView(View view) {
		this.registeredViews.add(view);
		this.mapViews.put(String.valueOf(view.getId()), false); // False perche' non usa client-server.
		this.readyViews.put(String.valueOf(view.getId()), false); // Inizialmente le view non sono pronte.
	}

	/**
	 * Aggiunge un client con l'indirizzo IP specificato.
	 *
	 * @param ip L'indirizzo IP del client.
	 */
	public void addClient(String ip) {
		this.mapViews.put(ip, true);
		connectionsReady = false;
	}

	/**
	 * Imposta il server per il controller.
	 *
	 * @param server Il server da configurare.
	 */
	public void setServer(Server server) {
		this.server = server;
	}

	/**
	 * Imposta lo stato di una vista come pronta.
	 *
	 * @param id L'ID della vista pronta.
	 */
	public void setReadyView(String id) {
		this.readyViews.put(id, true);
	}

	/**
	 * Verifica se tutte le viste sono pronte.
	 *
	 * @return true se tutte le viste sono pronte, false altrimenti.
	 */
	public boolean areAllReady() {
		if (connectionsReady) {
			for (boolean isReady : readyViews.values()) {
				if (!isReady) return false;
			}
			return true;
		} else {
			return false;
		}
	}

	/**
	 * Imposta lo stato delle connessioni come pronte e verifica lo stato delle viste.
	 */
	public void setConnectionsReady() {
		this.connectionsReady = true;
		if (areAllReady()) allViewsReady();
	}

	/**
	 * Rimuove una vista dall'elenco delle viste registrate.
	 *
	 * @param view La vista da rimuovere.
	 */
	public void removeView(View view) {
		this.registeredViews.remove(view);
	}

	/**
	 * Restituisce il numero totale delle viste registrate.
	 *
	 * @return Il numero delle viste registrate.
	 */
	public int getViewAmount() {
		return this.mapViews.size();
	}

	/**
	 * Restituisce l'elenco delle viste registrate.
	 *
	 * @return Una lista delle viste registrate.
	 */
	public ArrayList<View> getRegisteredViews() {
		return this.registeredViews;
	}

	/**
	 * Restituisce la mappa delle viste con il loro stato di connessione.
	 *
	 * @return Una mappa con ID vista e stato connessione.
	 */
	public HashMap<String, Boolean> getMapViews() {
		return this.mapViews;
	}

	/**
	 * Imposta una vista come pronta e verifica lo stato generale delle viste.
	 *
	 * @param id L'ID della vista pronta.
	 */
	public void setViewReady(String id) {
		setReadyView(id);
		if (areAllReady()) allViewsReady();
	}

	/**
	 * Metodo astratto da implementare nelle sottoclassi per gestire lo stato "tutte le viste pronte".
	 */
	protected abstract void allViewsReady();

	/**
	 * Propaga un evento di modifica delle proprietà del model a tutte le viste registrate.
	 *
	 * @param evt L'evento di modifica.
	 */
	public void propertyChange(PropertyChangeEvent evt) {
		for (View view : registeredViews) {
			view.modelPropertyChange(evt);
		}
		if (server != null) server.outAllClient(evt);
	}

	/**
	 * Propaga un evento di modifica a una specifica vista o client in base all'indice.
	 *
	 * @param evt   L'evento di modifica.
	 * @param index L'indice della vista o client.
	 */
	public void propertyChange(PropertyChangeEvent evt, int index) {
		ArrayList<String> keys = new ArrayList<>(mapViews.keySet());
		String key = keys.get(index);
		boolean b = mapViews.get(key);
		if (b) server.outOneClient(evt, key);
		else registeredViews.get(index).modelPropertyChange(evt);
	}

	/**
	 * Modifica una proprietà del modello tramite reflection. La proprietà deve seguire un pattern specifico.
	 *
	 * @param propertyName Il nome della proprietà.
	 * @param newValue     Il nuovo valore della proprietà.
	 */
	public void setModelProperty(String propertyName, Object newValue) {
		for (Model model : registeredModels) {
			try {
				Method method = model.getClass().getMethod("set" + propertyName, newValue.getClass());
				method.invoke(model, newValue);
			} catch (Exception ex) {
				System.out.print("Method with parameter not found\n");
				ex.printStackTrace();
			}
		}
	}

	/**
	 * Modifica una proprietà del modello senza parametri tramite reflection.
	 *
	 * @param propertyName Il nome della proprietà.
	 */
	protected void setModelProperty(String propertyName) {
		for (Model model : registeredModels) {
			try {
				Method method = model.getClass().getMethod("set" + propertyName);
				method.invoke(model);
			} catch (Exception ex) {
				System.out.print("Method without parameter not found\n");
				ex.printStackTrace();
			}
		}
	}
}
