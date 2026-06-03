package it.unibs.briscolagpt.online;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

import it.unibs.briscolagpt.controller.BriscolaController;

/**
 * Server con metodo di invio e ricezione di oggetti.
 */
public class Server implements Runnable {

	private Socket clientSocket;
	private ServerSocket serverSocket;
	protected ArrayList<ClientConnection> registeredClient = new ArrayList<ClientConnection>();
	private BriscolaController controller;

	private int maxConnection;
	private boolean allReady;
	public static final String MENU_OPTIONS_PROPERTY = "Options";
	public static final String SELECTED_OPTION_PROPERTY = "Selected";
	public static final String VIEW_ID_PROPERTY = "ViewId";

	/**
	 * Costruttore Server.
	 *
	 * @param maxConnection numero massimo di client che possono connettersi
	 * @param controller controller associato al server
	 * @param port porta su cui stare in attesa di connessioni
	 */
	public Server(int maxConnection, BriscolaController controller, int port) {
		this.controller = controller;
		try {
			serverSocket = new ServerSocket(port, 2);
		} catch (IOException e) {
			controller.connectionError();
		}
		System.out.println("Server created on port " + port + ".");
		this.maxConnection = maxConnection;
		allReady = false;
	}

	/**
	 * Attende il numero di connessioni stabilito creando le ClientConnection.
	 * In seguito manda segnale di connessioni pronte e chiude il socket di ascolto.
	 */
	@Override
	public void run() {
		int i = 0;
		while (i < maxConnection) {
			try {
				System.out.println("Waiting for " + (maxConnection - registeredClient.size()) + "/" + maxConnection + " connecctions...");
				clientSocket = serverSocket.accept();

				System.out.println("Connection to " + serverSocket.getInetAddress() + " from: " + clientSocket.getInetAddress());

				if (allowedIp(clientSocket.getInetAddress())) {
					ClientConnection client = new ClientConnection(clientSocket, this);
					Thread tClient1 = new Thread(client);
					tClient1.start();

					registeredClient.add(client);
					String ip = clientSocket.getInetAddress().getHostAddress();
					outOneClient(new PropertyChangeEvent(this, VIEW_ID_PROPERTY, null, controller.getViewAmount()), ip);
					controller.addClient(ip);

					i++;
					System.out.println(registeredClient.size());
				} else {
					clientSocket.close();
				}

				StringBuffer s = new StringBuffer();
				s.append("Connected:\n");
				for (ClientConnection client : registeredClient) {
					s.append(client.getSocket().getInetAddress() + "\n");
				}
				System.out.println(s);
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		allReady = true;
		System.out.println("All ready on the server");
		controller.setConnectionsReady();
		try {
			serverSocket.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private boolean allowedIp(InetAddress inetAddress) {
		for (ClientConnection client : registeredClient) {
			if (client.getSocket().getInetAddress().equals(inetAddress)) return false;
		}
		return true;
	}

	/**
	 * Restituisce l'array di connessioni con i client.
	 *
	 * @return connessioni ai client
	 */
	public ArrayList<ClientConnection> getConnections() {
		return registeredClient;
	}

	/**
	 * Verifica che sia stato raggiunto il massimo numero di connessioni.
	 *
	 * @return true se il numero è raggiunto, false altrimenti
	 */
	public boolean allReady() {
		return allReady;
	}

	/**
	 * Invia un evento a tutti i client registrati.
	 *
	 * @param evt evento da propagare
	 */
	public void outAllClient(PropertyChangeEvent evt) {
		for (int i = 0; i < registeredClient.size(); i++) {
			registeredClient.get(i).output(evt);
		}
	}

	/**
	 * Invia un evento ad un unico client per mezzo dell'ip.
	 *
	 * @param evt evento da propagare
	 * @param ip indirizzo IP del client
	 */
	public void outOneClient(PropertyChangeEvent evt, String ip) {
		for (ClientConnection clientConn : registeredClient) {
			if (clientConn.getSocket().getInetAddress().getHostAddress().equals(ip))
				clientConn.output(evt);
		}
	}

	/**
	 * Propaga al controller l'evento ricevuto dai client (carta selezionata).
	 *
	 * @param evt evento ricevuto
	 */
	public void inClient(PropertyChangeEvent evt) {
		controller.setModelProperty(evt.getPropertyName(), evt.getNewValue());
	}

	/**
	 * Richiama il metodo closeConnection dei client registrati.
	 */
	public void closeAllConnection() {
		for (int i = 0; i < registeredClient.size(); i++) {
			registeredClient.get(i).closeConnection();
		}
	}

	/**
	 * Gestisce un errore di connessione e avvisa i client.
	 */
	public void connectionError() {
		outAllClient(new PropertyChangeEvent(this, BriscolaController.CONNECTION_ERROR_PROPERTY, null, BriscolaController.CONNECTION_ERROR_MESSAGE));
		controller.connectionError();
	}
}
