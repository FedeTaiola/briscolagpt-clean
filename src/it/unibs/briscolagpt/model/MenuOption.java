package it.unibs.briscolagpt.model;

/**
 * Rappresenta ciascuna opzione del menu'.
 */
public class MenuOption {

	/**
	 * Stringa mostrata all'utente.
	 */
	private String name;

	/**
	 * Identificativo univoco dell'opzione.
	 */
	private String id;

	/**
	 * Costruttore di un'opzione del menu.
	 *
	 * @param name Nome dell'opzione da visualizzare nel menu.
	 * @param id Identificativo univoco dell'opzione.
	 */
	public MenuOption(String name, String id) {
		this.name = name;
		this.id = id;
	}

	/**
	 * Getter dell'id dell'opzione.
	 *
	 * @return id dell'opzione.
	 */
	public String getId() {
		return id;
	}

	/**
	 * Getter del nome dell'opzione.
	 *
	 * @return nome dell'opzione.
	 */
	public String getName() {
		return name;
	}

	/**
	 * Confronta due opzioni per determinare se sono uguali in base all'id.
	 *
	 * @param option Opzione da confrontare.
	 * @return True se le opzioni sono uguali (hanno lo stesso id), false altrimenti.
	 */
	public boolean equals(MenuOption option) {
		return id.equals(option.getId());
	}

	/**
	 * Confronta un'opzione con una stringa per determinare se l'id dell'opzione è uguale alla stringa.
	 *
	 * @param string Stringa da confrontare con l'id dell'opzione.
	 * @return True se l'id dell'opzione corrisponde alla stringa, false altrimenti.
	 */
	public boolean equals(String string) {
		return id.equals(string);
	}
}
