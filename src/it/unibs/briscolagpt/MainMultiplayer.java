package it.unibs.briscolagpt;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.online.Client;
import it.unibs.briscolagpt.online.Server;

/**
 * Classe principale per avviare il gioco in modalità multiplayer.
 * Questa classe avvia sia un server che più client per simulare una partita di Briscola.
 */
public class MainMultiplayer {

	// Porta per la connessione dei client
	public static final int PORT = 5000;

	// Porta utilizzata dal server per l'hosting del gioco
	public static final int HOST_PORT = 25565;

	/**
	 * Punto di ingresso dell'applicazione in modalità multiplayer.
	 * Avvia il menu e crea il server e i client per simulare una partita.
	 *
	 * @param args Argomenti passati da linea di comando (non utilizzati in questa classe).
	 */
	public static void main(String[] args) {
		startMenu();
	}

	/**
	 * Avvia il server e crea i client per la partita.
	 * Il server è configurato per ospitare fino a 2 giocatori, mentre i client si connettono alla porta specificata.
	 */
	public static void startMenu() {

		// Crea un server per l'host con un massimo di 2 giocatori e avvia un thread per il server
		Server server = new Server(2, new BriscolaController(null, null, "HostName"), HOST_PORT);
		Thread tServer = new Thread(server);
		tServer.start();

		// Crea e avvia i client, ognuno con un nome e una connessione al server
		Client client1 = new Client("127.0.0.1", PORT, "Davide");
		Thread tClient1 = new Thread(client1);
		tClient1.start();

		Client client2 = new Client("127.0.0.1", PORT, "Matteo");
		Thread tClient2 = new Thread(client2);
		tClient2.start();

		Client client3 = new Client("127.0.0.1", PORT, "Federico");
		Thread tClient3 = new Thread(client3);
		tClient3.start();

		Client client4 = new Client("127.0.0.1", PORT, "Luca");
		Thread tClient4 = new Thread(client4);
		tClient4.start();

		// I client inviano dei messaggi di esempio
		client1.output("I'm Davide");
		client2.output("I'm Matteo");

		// I client chiudono la connessione dopo l'esecuzione
		client1.close();
		client2.close();
		client3.close();
		client4.close();
	}
}
