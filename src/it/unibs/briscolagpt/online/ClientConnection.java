package it.unibs.briscolagpt.online;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Gestisce la connessione del server a un singolo client.
 */
public class ClientConnection implements Runnable {

	private Socket clientSocket;
	private ObjectOutputStream oos;
	private ObjectInputStream ois;
	private Server server;

	/**
	 * Costruttore della classe ClientConnection.
	 * Inizializza la connessione verso il client e crea gli stream per la comunicazione server-client.
	 *
	 * @param socket Il socket del client.
	 * @param _server L'istanza del server.
	 */
	public ClientConnection(Socket socket, Server _server) {
		clientSocket = socket;
		this.server = _server;
		try {
			oos = new ObjectOutputStream(clientSocket.getOutputStream());
			ois = new ObjectInputStream(clientSocket.getInputStream());
			System.out.println("Stream Server-Client created");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * Restituisce il socket del client.
	 *
	 * @return Il socket del client.
	 */
	public Socket getSocket() {
		return clientSocket;
	}

	/**
	 * Esegue il thread leggendo continuamente gli oggetti ricevuti dal client e propagandoli al server.
	 */
	@Override
	public void run() {
		Object obj = null;
		while ((obj = input()) != null) {
			System.out.println("Server: Item received.. " + obj.toString());
			server.inClient((PropertyChangeEvent) obj);
		}
	}

	/**
	 * Legge un oggetto ricevuto dal client.
	 *
	 * @return L'oggetto ricevuto o null in caso di errore.
	 */
	public Object input() {
		Object obj = null;
		try {
			obj = ois.readObject();
		} catch (Exception e) {
			server.connectionError();
		}
		return obj;
	}

	/**
	 * Invia un oggetto al client.
	 *
	 * @param obj L'oggetto da inviare.
	 */
	public void output(Object obj) {
		try {
			oos.writeObject(obj);
			oos.reset();
		} catch (IOException e) {
			System.out.println("Output connection error");
		}
	}

	/**
	 * Chiude gli stream e il socket della connessione server-client.
	 */
	public void closeConnection() {
		try {
			ois.close();
			oos.close();
			clientSocket.close();
		} catch (IOException e) {
			System.out.println("Unable to close streams");
		}
		System.out.println("Stream Server-Client closed");
	}
}
