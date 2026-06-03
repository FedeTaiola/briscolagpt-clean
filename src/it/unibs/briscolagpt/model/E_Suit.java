package it.unibs.briscolagpt.model;

public enum E_Suit {
	COPPE(0),
	DENARI(1),
	BASTONI(2),
	SPADE(3);

	private int value;

	/**
	 * Costruttore dell'enumerazione E_Suit.
	 *
	 * @param value Il valore associato al seme.
	 */
	private E_Suit(int value) {
		this.value = value;
	}

	/**
	 * Restituisce il valore associato al seme.
	 *
	 * @return Il valore del seme.
	 */
	public int getValue() {
		return value;
	}

	/**
	 * Restituisce il seme corrispondente al nome passato come parametro.
	 *
	 * @param nome Nome del seme (case insensitive).
	 * @return Il seme corrispondente.
	 * @throws IllegalArgumentException Se il nome non corrisponde a nessun seme valido.
	 */
	public static E_Suit fromString(String nome) {
		for (E_Suit seme : E_Suit.values()) {
			if (seme.name().equalsIgnoreCase(nome)) {
				return seme;
			}
		}
		throw new IllegalArgumentException("Seme non valido: " + nome);
	}

	/**
	 * Restituisce una rappresentazione stringa del seme.
	 *
	 * @return La rappresentazione stringa del seme.
	 */
	@Override
	public String toString() {
		switch (this) {
			case COPPE: return "Coppe";
			case DENARI: return "Denari";
			case BASTONI: return "Bastoni";
			case SPADE: return "Spade";
			default: throw new IllegalArgumentException("Unknown suit");
		}
	}
}
