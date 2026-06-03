package it.unibs.briscolagpt.view;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.ArrayList;

import it.unibs.briscolagpt.model.MenuOption;

/**
 * Classe che rappresenta il frame del menu principale del gioco.
 */
public class MenuFrame extends Stage {

	private MenuListPanel contentPane;
	private double mousePressedX;
	private double mousePressedY;

	/**
	 * Costruttore che inizializza il frame del menu.
	 * Configura la finestra senza bordi, imposta la dimensione e aggiunge i componenti grafici.
	 */
	public MenuFrame() {
		initStyle(StageStyle.UNDECORATED); // Rimuove i bordi della finestra
		setWidth(800);
		setHeight(550);

		StackPane root = new StackPane(); // Contenitore principale
		Rectangle background = new Rectangle(800, 550); // Sfondo rettangolare
		background.setFill(Color.web("#4B0082")); // Colore di sfondo

		// Crea il pannello delle opzioni del menu
		contentPane = new MenuListPanel();
		contentPane.setStyle("-fx-background-color: transparent;"); // Imposta lo sfondo trasparente

		StackPane.setAlignment(contentPane, Pos.CENTER); // Allinea il pannello al centro

		// Aggiunge il background e il pannello delle opzioni al contenitore
		root.getChildren().addAll(background, contentPane);

		// Crea la scena con il pannello radice
		Scene scene = new Scene(root, 800, 550);
		setScene(scene);

		// Gestisce il movimento della finestra tramite il mouse
		scene.setOnMousePressed(event -> {
			mousePressedX = event.getSceneX();
			mousePressedY = event.getSceneY();
		});

		scene.setOnMouseDragged(event -> {
			setX(event.getScreenX() - mousePressedX);
			setY(event.getScreenY() - mousePressedY);
		});

		show(); // Mostra la finestra
	}

	/**
	 * Aggiorna le opzioni visualizzate nel menu con un elenco di opzioni.
	 *
	 * @param options L'elenco delle opzioni da visualizzare nel menu.
	 */
	public void showOptions(ArrayList<MenuOption> options) {
		contentPane.setOptions(options);
	}

	/**
	 * Mostra l'opzione di unione a una partita.
	 */
	public void showJoin() {
		contentPane.showJoin();
	}

	/**
	 * Mostra l'opzione di creare una nuova partita (host).
	 */
	public void showHost() {
		contentPane.showHost();
	}

	/**
	 * Imposta l'opzione di "indietro" nel menu.
	 *
	 * @param option L'opzione da impostare come "indietro".
	 */
	public void setBackOption(MenuOption option) {
		contentPane.setBackOption(option);
	}

	/**
	 * Imposta il listener per le azioni del menu.
	 *
	 * @param listener Il listener per gestire le azioni nel menu.
	 */
	public void setActionListener(MenuView listener) {
		contentPane.setActionListener(listener);
	}
}
