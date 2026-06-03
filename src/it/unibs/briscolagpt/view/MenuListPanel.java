package it.unibs.briscolagpt.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import it.unibs.briscolagpt.controller.MenuController;
import it.unibs.briscolagpt.model.MenuOption;

import java.util.ArrayList;

/**
 * Pannello del menu che contiene le opzioni di gioco (ad esempio, unisciti, ospita una partita).
 * Gestisce la visualizzazione delle opzioni, la gestione dell'input e l'interazione con il controller.
 */
public class MenuListPanel extends VBox {

    private static final String STRING_JOIN_BUTTON = "JOIN GAME";
    private static final String JOIN_ACTION_COMMAND = "cmd_join";
    private static final String STRING_HOST_BUTTON = "HOST GAME";
    private static final String HOST_ACTION_COMMAND = "cmd_host";
    private static final String NULL_LISTENER_ERROR_STRING = "Registered listener MenuView";
    private static final String IP_ADDRESS_LENGTH_ERROR = "Corto";

    private static final String IP_ADDRESS_LABEL = "IP:";
    private static final String PORT_LABEL = "Port:";
    private static final String NAME_LABEL = "Username:";
    private static final String DEFAULT_PORT = "25565";

    private static final Color BACKGROUND_COLOR = Color.GRAY;
    private static final int MAX_NAME_SIZE = 12;
    private static final String MAX_NAME_SIZE_ERROR = "Name too long";

    Font customFont = Font.loadFont(getClass().getResourceAsStream("/res/fonts/hello-world.ttf"), 14);

    private MenuView listener;
    private VBox contentPanel;
    private ArrayList<MenuOption> options;
    private TextField ipAddress;
    private MenuOption backOption;
    private TextField name;
    private TextField port;
    private Image logoImage;

    /**
     * Costruttore del pannello del menu. Inizializza il pannello e carica l'immagine del logo.
     */
    public MenuListPanel() {
        this.options = null;
        this.setStyle("-fx-background-color: #4B0082;");
        this.setPadding(new Insets(20, 80, 20, 80));
        this.setSpacing(10);

        // Aggiunge il logo al pannello
        Pane logoPanel = new LogoPanel();
        this.getChildren().add(logoPanel);

        contentPanel = new VBox();
        contentPanel.setStyle("-fx-background-color:#4B0082;");
        this.getChildren().add(contentPanel);
        contentPanel.setAlignment(Pos.CENTER); // Centra l'intero pannello

        loadLogoImage();
    }

    /**
     * Carica l'immagine del logo.
     */
    private void loadLogoImage() {
        try {
            logoImage = new Image(getClass().getResource("/images/game/LOGO.png").toString());
        } catch (Exception e) {
            System.out.println("Logo image not found");
        }
    }

    /**
     * Classe che rappresenta il pannello per il logo.
     */
    private class LogoPanel extends Pane {
        @Override
        protected void layoutChildren() {
            super.layoutChildren();
            getChildren().clear();

            if (logoImage != null) {
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(250);
                logoView.setFitHeight(250);
                logoView.setPreserveRatio(true);

                StackPane centeredLogo = new StackPane();
                centeredLogo.setAlignment(Pos.CENTER);
                centeredLogo.getChildren().addAll(logoView);

                centeredLogo.setLayoutX((getWidth() - 10) / 2); // Centra orizzontalmente
                centeredLogo.setLayoutY((getHeight() - 10) / 2); // Centra verticalmente

                getChildren().add(centeredLogo);
            }
        }
    }

    /**
     * Mostra le opzioni nel pannello del menu.
     */
    public void showOptions() {
        contentPanel.getChildren().clear();
        if (options != null) {
            for (int i = 0; i < options.size(); i++) {
                MenuOption option = options.get(i);
                Button button = new Button(option.getName());

                button.setPrefWidth(600);
                button.setPrefHeight(85);
                button.setAlignment(javafx.geometry.Pos.CENTER);
                button.setFont(customFont);
                button.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; " +
                        "-fx-background-color: white; -fx-text-fill: rgb(75, 0, 130); " +
                        "-fx-border-color: transparent; -fx-padding: 10 20 10 20;");

                button.setOnMouseEntered(e -> {
                    button.setStyle("-fx-font-family: 'hello-world'; -fx-font-weight: bold; -fx-font-size: 14px; " +
                            "-fx-background-color: rgb(218, 185, 255); -fx-text-fill: white; " +
                            "-fx-border-color: transparent; -fx-padding: 10 20 10 20;");
                });

                button.setOnMouseExited(e -> {
                    button.setStyle("-fx-font-family: 'hello-world'; -fx-font-weight: bold; -fx-font-size: 14px; " +
                            "-fx-background-color: white; -fx-text-fill: rgb(75, 0, 130); " +
                            "-fx-border-color: transparent; -fx-padding: 10 20 10 20;");
                });
                VBox.setMargin(button, new Insets(0, 0, 10, 0));

                final int index = i;
                button.setOnAction(event -> {
                    if (listener != null) {
                        fireAction(new ViewEvent(MenuController.SELECTED_OPTION_PROPERTY, options.get(index).getId()));
                    } else {
                        System.out.println(NULL_LISTENER_ERROR_STRING);
                    }
                });
                contentPanel.getChildren().add(button);
            }
        }
    }

    /**
     * Mostra il pannello per l'azione di join.
     */
    public void showJoin() {
        contentPanel.getChildren().clear();

        GridPane inputPanel = new GridPane();
        inputPanel.setHgap(10);
        inputPanel.setVgap(10);
        inputPanel.setAlignment(Pos.CENTER); // Centra l'intero pannello

        Label ipLabel = new Label(IP_ADDRESS_LABEL);
        ipLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-alignment: center;");

        Label portLabel = new Label(PORT_LABEL);
        portLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-alignment: center;");

        Label nameLabel = new Label(NAME_LABEL);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-alignment: center;");

        ipAddress = new TextField("127.0.0.1");
        port = new TextField(DEFAULT_PORT);
        name = new TextField();
        Button confirm = new Button(STRING_JOIN_BUTTON);

        // Configurazioni degli stili dei vari bottoni
        ipAddress.setStyle("-fx-padding: 10 10 10 10; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-border-color: gray; -fx-font-size: 14px; -fx-text-fill: black;");

        port.setStyle("-fx-padding: 10 10 10 10; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-border-color: gray; -fx-font-size: 14px; -fx-text-fill: black;");

        name.setStyle("-fx-padding: 10 10 10 10; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-border-color: gray; -fx-font-size: 14px; -fx-text-fill: black;");


        confirm.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; " +
                "-fx-background-color: white; -fx-text-fill: rgb(75, 0, 130); " +
                "-fx-border-color: transparent; -fx-padding: 10 20 10 20;");
        confirm.setOnAction(event -> handleJoinAction());

        VBox.setMargin(confirm, new Insets(40, 0, 0, 0));

        // Aggiungi gli elementi al pannello
        inputPanel.add(ipLabel, 0, 0);
        inputPanel.add(ipAddress, 1, 0);
        inputPanel.add(portLabel, 0, 1);
        inputPanel.add(port, 1, 1);
        inputPanel.add(nameLabel, 0, 2);
        inputPanel.add(name, 1, 2);

        // Centra la schermata
        StackPane container = new StackPane(inputPanel);
        container.setAlignment(Pos.CENTER);

        // Aggiungi tutto al contenitore principale
        contentPanel.getChildren().addAll(container, confirm);
    }

    public void showHost() {
        contentPanel.getChildren().clear();

        GridPane inputPanel = new GridPane();
        inputPanel.setHgap(10);
        inputPanel.setVgap(10);
        inputPanel.setAlignment(Pos.CENTER); // Centra l'intero pannello

        // Configura le etichette con stile personalizzato
        Label portLabel = new Label(PORT_LABEL);
        portLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-alignment: center;");

        Label nameLabel = new Label(NAME_LABEL);
        nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-alignment: center;");

        // Configura i campi di input
        port = new TextField(DEFAULT_PORT);
        port.setStyle("-fx-padding: 10 10 10 10; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-border-color: gray; -fx-font-size: 14px; -fx-text-fill: black;");

        name = new TextField();
        name.setStyle("-fx-padding: 10 10 10 10; -fx-background-radius: 5; -fx-border-radius: 5; " +
                "-fx-border-color: gray; -fx-font-size: 14px; -fx-text-fill: black;");

        // Configura il bottone
        Button confirm = new Button(STRING_HOST_BUTTON);
        confirm.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; " +
                "-fx-background-color: white; -fx-text-fill: rgb(75, 0, 130); " +
                "-fx-border-color: transparent; -fx-padding: 10 20 10 20;");
        confirm.setOnAction(event -> handleHostAction());

        VBox.setMargin(confirm, new Insets(40, 0, 0, 0)); // Margine superiore al bottone

        // Aggiungi gli elementi al pannello
        inputPanel.add(portLabel, 0, 0);
        inputPanel.add(port, 1, 0);
        inputPanel.add(nameLabel, 0, 1);
        inputPanel.add(name, 1, 1);

        // Centra la schermata
        StackPane container = new StackPane(inputPanel);
        container.setAlignment(Pos.CENTER);

        // Aggiungi tutto al contenitore principale
        contentPanel.getChildren().addAll(container, confirm);
    }


    /**
     * Imposta le opzioni da visualizzare nel menu.
     *
     * @param options L'elenco delle opzioni da visualizzare.
     */
    public void setOptions(ArrayList<MenuOption> options) {
        this.options = options;
        showOptions();
    }

    /**
     * Imposta l'opzione di "indietro" nel menu.
     *
     * @param option L'opzione di "indietro".
     */
    public void setBackOption(MenuOption option) {
        this.backOption = option;
    }

    /**
     * Imposta il listener per gestire le azioni nel menu.
     *
     * @param listener Il listener che gestisce le azioni.
     */
    public void setActionListener(MenuView listener) {
        this.listener = listener;
    }

    /**
     * Attiva l'azione associata all'evento del menu.
     *
     * @param e L'evento da gestire.
     */
    public void fireAction(ViewEvent e) {
        if (listener != null) {
            new Thread(() -> listener.actionPerformed(e)).start();
        }
    }

    /**
     * Gestisce l'azione di join (unirsi a una partita).
     */
    private void handleJoinAction() {
        if (name.getText().length() > MAX_NAME_SIZE) {
            name.setText(MAX_NAME_SIZE_ERROR);
            return;
        }
        String ipString = ipAddress.getText();
        String portString = port.getText();
        String nameString = name.getText();

        if (ipString.length() < 7) {
            ipAddress.setText(IP_ADDRESS_LENGTH_ERROR);
        } else {
            fireAction(new ViewEvent(MenuController.NAME_PROPERTY, nameString));
            fireAction(new ViewEvent(MenuController.PORT_PROPERTY, portString));
            fireAction(new ViewEvent(MenuController.IP_ADDRESS_PROPERTY, ipString));
        }
    }

    /**
     * Gestisce l'azione di host (creare una nuova partita).
     */
    private void handleHostAction() {
        if (name.getText().length() > MAX_NAME_SIZE) {
            name.setText(MAX_NAME_SIZE_ERROR);
            return;
        }
        if (port.getText().isEmpty()) {
            port.setText(DEFAULT_PORT);
        }
        fireAction(new ViewEvent(MenuController.NAME_PROPERTY, name.getText()));
        fireAction(new ViewEvent(MenuController.HOST_PORT_PROPERTY, port.getText()));
    }
}