package it.unibs.briscolagpt.online;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.HashMap;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.view.BriscolaView;
import it.unibs.briscolagpt.view.View;

/**
 * Client per la gestione della comunicazione con il server tramite oggetti.
 */
public class Client extends Thread {

	private Socket socket;
	private ObjectInputStream ois;
	private ObjectOutputStream oos;
	private String nome;
	private View view;
	private String ip;
	private int port;

	/**
	 * Costruttore della classe Client.
	 *
	 * @param ip   L'indirizzo IP a cui connettersi.
	 * @param port La porta a cui connettersi.
	 * @param nome Il nome utente.
	 */
	public Client(String ip, int port, String nome) {
		this.nome = nome;
		this.ip = ip;
		this.port = port;
		this.view = new BriscolaView(this, "Waiting for other players...");
	}

	/**
	 * Restituisce il nome dell'utente.
	 *
	 * @return Il nome utente.
	 */
	public String getNome() {
		return nome;
	}

	/**
	 * Inizializza la connessione client-server creando il socket e gli stream,
	 * quindi avvia il thread.
	 */
	public void startConnection() {
		try {
			socket = new Socket(ip, port);
			ois = new ObjectInputStream(socket.getInputStream());
			oos = new ObjectOutputStream(socket.getOutputStream());
			System.out.println("Stream Client-Server created");
			this.start();
		} catch (IOException e) {
			System.out.println("Connection refused by " + ip);
			view.connectionError();
		}
	}

	/**
	 * Esegue il thread leggendo continuamente gli oggetti ricevuti dal server
	 * e propagandoli alla view.
	 */
	@Override
	public void run() {
		Object obj = null;
		while ((obj = input()) != null) {
			System.out.println("Client " + nome + ": Item received.. " + obj.toString());
			view.modelPropertyChange((PropertyChangeEvent) obj);
		}
	}

	/**
	 * Legge un oggetto ricevuto dal server.
	 *
	 * @return L'oggetto ricevuto o null in caso di errore.
	 */
	public Object input() {
		Object obj = null;
		try {
			obj = ois.readObject();
		} catch (IOException | ClassNotFoundException e) {
			view.connectionError();
		}
		return obj;
	}

	/**
	 * Invia un oggetto al server.
	 *
	 * @param obj L'oggetto da inviare.
	 */
	public void output(Object obj) {
		try {
			oos.writeObject(obj);
			oos.reset();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Chiude il socket e gli stream del client.
	 */
	public void close() {
		try {
			ois.close();
			oos.close();
			socket.close();
			System.out.println("Stream Client-Server closed");
		} catch (IOException e) {
			System.out.println("Unable to close streams");
		}
	}

	/**
	 * Invia il nome del client al server associandolo all'ID specificato.
	 *
	 * @param id L'ID del client.
	 */
	public void sendName(int id) {
		HashMap<Integer, String> toSend = new HashMap<>();
		toSend.put(id, nome);
		output(new PropertyChangeEvent(this, BriscolaController.NAME_PROPERTY, null, toSend));
	}
}
