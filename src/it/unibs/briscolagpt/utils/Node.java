package it.unibs.briscolagpt.utils;

import java.util.List;

/**
 * Usata per rappresentare una struttura ad albero.
 * Definisce ciascun nodo dell'albero.
 *
 * @param <T> Tipo dei dati contenuti nel nodo
 */
public class Node<T> {

	/**
	 * Dato contenuto nel nodo.
	 */
	private T data;

	/**
	 * Nodo genitore.
	 */
	private Node<T> parent;

	/**
	 * Nodi figli.
	 */
	private List<Node<T>> children;

	/**
	 * Costruttore per inizializzare il nodo con i dati e il nodo genitore.
	 *
	 * @param data Dato da associare al nodo.
	 * @param parent Nodo genitore.
	 */
	public Node(T data, Node<T> parent) {
		this.data = data;
		this.parent = parent;
	}

	/**
	 * Restituisce il dato contenuto nel nodo.
	 *
	 * @return Il dato contenuto nel nodo.
	 */
	public T getData() {
		return data;
	}

	/**
	 * Restituisce i nodi figli del nodo corrente.
	 *
	 * @return Lista di nodi figli.
	 */
	public List<Node<T>> getChildren() {
		return children;
	}

	/**
	 * Restituisce il nodo genitore.
	 *
	 * @return Nodo genitore.
	 */
	public Node<T> getParent() {
		return parent;
	}

	/**
	 * Imposta i nodi figli del nodo corrente.
	 *
	 * @param children Lista di nodi figli da impostare.
	 */
	public void setChildren(List<Node<T>> children) {
		this.children = children;
	}

	/**
	 * Verifica se il nodo ha figli.
	 *
	 * @return true se il nodo ha figli, false altrimenti.
	 */
	public boolean hasChildren() {
		if (children != null) return true;
		return false;
	}

	/**
	 * Verifica se il nodo ha un genitore.
	 *
	 * @return true se il nodo ha un genitore, false altrimenti.
	 */
	public boolean hasParent() {
		if (parent != null) return true;
		return false;
	}
}