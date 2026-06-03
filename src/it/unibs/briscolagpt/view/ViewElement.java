package it.unibs.briscolagpt.view;

/**
 * Rappresenta un elemento di vista con dimensioni e posizione specificate.
 * Può essere utilizzato per definire aree rettangolari o circolari all'interno di una vista.
 */
public class ViewElement {

	private int x; // Posizione X dell'elemento
	private int y; // Posizione Y dell'elemento
	private int height; // Altezza dell'elemento
	private int width; // Larghezza dell'elemento
	private int radius; // Raggio dell'elemento (se applicabile)

	/**
	 * Costruttore per creare un elemento di vista rettangolare.
	 *
	 * @param x La posizione X dell'elemento.
	 * @param y La posizione Y dell'elemento.
	 * @param width La larghezza dell'elemento.
	 * @param height L'altezza dell'elemento.
	 */
	public ViewElement(int x, int y, int width, int height) {
		this.x = x;
		this.y = y;
		this.height = height;
		this.width = width;
	}

	/**
	 * Costruttore per creare un elemento di vista con forma circolare.
	 *
	 * @param x La posizione X dell'elemento.
	 * @param y La posizione Y dell'elemento.
	 * @param width La larghezza dell'elemento (usata anche come diametro per il cerchio).
	 * @param height L'altezza dell'elemento (usata anche come diametro per il cerchio).
	 * @param radius Il raggio dell'elemento.
	 */
	public ViewElement(int x, int y, int width, int height, int radius) {
		this.radius = radius;
		this.width = width;
		this.height = height;
		this.y = y;
		this.x = x;
	}

	/**
	 * Restituisce l'altezza dell'elemento.
	 *
	 * @return L'altezza dell'elemento.
	 */
	public int getHeight() {
		return height;
	}

	/**
	 * Restituisce la larghezza dell'elemento.
	 *
	 * @return La larghezza dell'elemento.
	 */
	public int getWidth() {
		return width;
	}

	/**
	 * Restituisce la posizione X dell'elemento.
	 *
	 * @return La posizione X dell'elemento.
	 */
	public int getX() {
		return x;
	}

	/**
	 * Restituisce la posizione Y dell'elemento.
	 *
	 * @return La posizione Y dell'elemento.
	 */
	public int getY() {
		return y;
	}

	/**
	 * Restituisce il raggio dell'elemento.
	 *
	 * @return Il raggio dell'elemento.
	 */
	public int getRadius() {
		return radius;
	}

	/**
	 * Imposta il raggio dell'elemento.
	 *
	 * @param radius Il nuovo raggio da impostare.
	 */
	public void setRadius(int radius) {
		this.radius = radius;
	}

	/**
	 * Verifica se un dato punto (x, y) si trova all'interno dell'elemento.
	 * Questa funzione è valida per gli elementi rettangolari.
	 *
	 * @param x La coordinata X del punto da verificare.
	 * @param y La coordinata Y del punto da verificare.
	 * @return true se il punto è all'interno dell'elemento, false altrimenti.
	 */
	public boolean contains(int x, int y) {
		if(x >= this.x && x <= this.x + this.width && y >= this.y && y <= this.y + this.height) {
			return true;
		} else {
			return false;
		}
	}
}
