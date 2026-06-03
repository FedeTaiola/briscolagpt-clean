package it.unibs.briscolagpt.view;

/**
 * Rappresenta un evento generato dalla vista, come la pressione di un bottone o altre azioni.
 */
public class ViewEvent {

	private String id; // Identificatore dell'evento
	private String value; // Valore associato all'evento (ad esempio, il testo di un bottone)

	/**
	 * Costruttore per creare un evento con un ID e un valore associato.
	 *
	 * @param id L'identificatore dell'evento.
	 * @param value Il valore associato all'evento.
	 */
	ViewEvent(String id, String value) {
		this.id = id;
		this.value = value;
	}

	/**
	 * Restituisce l'ID dell'evento.
	 *
	 * @return L'ID dell'evento.
	 */
	public String getID() {
		return id;
	}

	/**
	 * Restituisce il valore associato all'evento.
	 *
	 * @return Il valore dell'evento.
	 */
	public String getValue() {
		return value;
	}
}
