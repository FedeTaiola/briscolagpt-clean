package it.unibs.briscolagpt.controller;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;

import it.unibs.briscolagpt.model.BriscolaModel;
import it.unibs.briscolagpt.online.Server;
import it.unibs.briscolagpt.view.BriscolaView;
import it.unibs.briscolagpt.view.View;

public class BriscolaController extends Controller {

    public static final int LEFT_CARD = 0;
    public static final int MIDDLE_CARD = 1;
    public static final int RIGHT_CARD = 2;

    public static final int PLAYERDOWN = 0;
    public static final int PLAYERLEFT = 3;
    public static final int PLAYERUP = 2;
    public static final int PLAYERRIGHT = 1;

    public static final int PLAYER_BLUE = 0;
    public static final int PLAYER_RED = 1;
    public static final int PLAYER_GREEN = 2;
    public static final int PLAYER_YELLOW = 3;

    public static final int WINNER = 0;
    public static final int LOSER = 1;
    public static final int DRAW = 2;

    public static final String CONNECTION_ERROR_MESSAGE = "Server connection error!";

    public static final String SINGLE_VS_BOT = "single_vs_bot";
    public static final String SINGLE_VS_MULTIBOT = "single_vs_multibot";
    public static final String SERIES_VS_BOT = "series_vs_bot";
    public static final String SERIES_VS_MULTIBOT = "single_vs_multibot";
    public static final String SINGLE_VS_CHATPGPT = "single_vs_chatgpt";
    public static final String SINGLE_VS_PLAYER = "single_vs_player";
    public static final String MULTI_VS_PLAYER = "multi_vs_player";

    public static final String HAND_PROPERTY = "Hand";
    public static final String HAND_AMOUNT_PROPERTY = "HandAmount";
    public static final String TABLE_CARDS_PROPERTY = "TableCards";
    public static final String BRISCOLA_PROPERTY = "Briscola";
    public static final String PLAYERS_PROPERTY = "Players";
    public static final String TEAMMATE_CARDS_PROPERTY = "TeammateCards";
    public static final String DECK_VISIBLE_PROPERTY = "DeckVisible";
    public static final String SHOW_MESSAGE_PROPERTY = "ShowMessage";
    public static final String SET_TURN_PROPERTY = "SetTurn";
    public static final String SHOW_WINNER_PROPERTY = "ShowWinner";
    public static final String OBTAINED_CARDS_PROPERTY = "ObtainedCards";
    public static final String GAME_WINNERS_PROPERTY = "GameWinners";
    public static final String GAME_DRAW_PROPERTY = "GameDraw";
    public static final String CONNECTION_ERROR_PROPERTY = "ConnectionError";

    public static final String CARD_SELECTED_PROPERTY = "CardSelected";
    public static final String NAME_PROPERTY = "PlayerName";

    public static final String INITIALIZE_VIEW_PROPERTY = "InitializeView";
    public static final String NAMES_READY_PROPERTY = "NamesReady";

    public static final String START_GAME_PROPERTY = "StartGame";
    public static final String GAME_END_PROPERTY = "EndGame";

    private ArrayList<Boolean> viewPositions;
    private boolean namesReady = false;

    /**
     * Costruttore principale della classe BriscolaController.
     *
     * @param playMode La modalità di gioco selezionata.
     * @param loadingMessage Il messaggio di caricamento da visualizzare.
     * @param name Il nome del giocatore.
     */
    public BriscolaController(String playMode, String loadingMessage, String name) {
        initializeGame(playMode, loadingMessage, name);
        setConnectionsReady();
        namesReady = true;
    }

    /**
     * Costruttore per modalità con più partite.
     *
     * @param playMode La modalità di gioco selezionata.
     * @param loadingMessage Il messaggio di caricamento da visualizzare.
     * @param name Il nome del giocatore.
     * @param numberGames Il numero di partite da giocare.
     */
    public BriscolaController(String playMode, String loadingMessage, String name, int numberGames) {
        for (int i = 0; i < 3; i++) {
            initializeGame(playMode, loadingMessage, name);
            setConnectionsReady();
            namesReady = true;
            boolean gameFinished = false;

            while (!gameFinished) {
                try {
                    Thread.sleep(1000); // Pausa di 1 secondo
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Thread interrotto");
                }
            }
        }
    }

    /**
     * Costruttore per modalità multiplayer con server.
     *
     * @param playMode La modalità di gioco selezionata.
     * @param loadingMessage Il messaggio di caricamento da visualizzare.
     * @param port La porta del server.
     * @param name Il nome del giocatore.
     */
    public BriscolaController(String playMode, String loadingMessage, int port, String name) {
        initializeGame(playMode, loadingMessage, name);
        startServer(playMode, port);
    }

    /**
     * Avvia il server per la modalità selezionata.
     *
     * @param playMode La modalità di gioco selezionata.
     * @param port La porta del server.
     */
    private void startServer(String playMode, int port) {
        if (playMode.equals(SINGLE_VS_PLAYER)) {
            Server server = new Server(1, this, port);
            new Thread(server).start();
            this.setServer(server);
        } else if (playMode.equals(MULTI_VS_PLAYER)) {
            Server server = new Server(3, this, port);
            new Thread(server).start();
            this.setServer(server);
        } else {
            System.out.println("Play mode not found");
        }
    }

    /**
     * Inizializza e avvia il gioco.
     *
     * @param playMode La modalità di gioco selezionata.
     * @param loadingMessage Il messaggio di caricamento da visualizzare.
     * @param name Il nome del giocatore.
     */
    private void initializeGame(String playMode, String loadingMessage, String name) {
        addView(new BriscolaView(this, getViewAmount(), loadingMessage));
        addModel(new BriscolaModel(this, playMode, name));
    }

    /**
     * Eseguito quando tutte le view sono pronte.
     */
    @Override
    protected void allViewsReady() {
        if (namesReady)
            setModelProperty(START_GAME_PROPERTY);
        else
            System.out.println("NAMES NOT READY");
    }

    /**
     * Invia la carta selezionata dal giocatore al model.
     *
     * @param selected La mappa contenente l'id del giocatore e la carta selezionata.
     */
    public void selectedCard(Map<Integer, Integer> selected) {
        setModelProperty(CARD_SELECTED_PROPERTY, selected);
    }

    /**
     * Gestisce i cambiamenti di proprietà notificati dal modello e aggiorna la vista o
     * il controller di conseguenza.
     *
     * @param evt L'evento di cambiamento di proprietà contenente il nome della proprietà
     *            modificata e il suo nuovo valore.
     */
    @SuppressWarnings("unchecked")
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        switch (evt.getPropertyName()) {
            case HAND_PROPERTY:
                Map<Integer, PropertyChangeEvent> playersHandCards = (Map<Integer, PropertyChangeEvent>) evt.getNewValue();
                for (Map.Entry<Integer, PropertyChangeEvent> entry : playersHandCards.entrySet()) {
                    super.propertyChange(entry.getValue(), entry.getKey());
                }
                break;
            case TEAMMATE_CARDS_PROPERTY:
                Map<Integer, PropertyChangeEvent> teamMateCards = (Map<Integer, PropertyChangeEvent>) evt.getNewValue();
                for (Map.Entry<Integer, PropertyChangeEvent> entry : teamMateCards.entrySet()) {
                    super.propertyChange(entry.getValue(), entry.getKey());
                }
                break;
            case INITIALIZE_VIEW_PROPERTY:
                initializeViewPositions((ArrayList<Boolean>) evt.getNewValue());
                break;
            case TABLE_CARDS_PROPERTY:
                firePropertyWithRotation(evt);
                break;
            case PLAYERS_PROPERTY:
                firePropertyWithRotation(evt);
                break;
            case GAME_WINNERS_PROPERTY:
                firePropertyWithRotation(evt);
                break;
            case NAMES_READY_PROPERTY:
                namesReady = true;
                if (areAllReady()) allViewsReady();
                break;
            case OBTAINED_CARDS_PROPERTY:
                firePropertyWithRotation(evt);
                break;
            case HAND_AMOUNT_PROPERTY:
                firePropertyWithRotation(evt);
                break;
            case SET_TURN_PROPERTY:
                for (int i = 0, j = 0; i < 4; i++) {
                    if (viewPositions.get(i) != null && viewPositions.get(i)) {
                        int turnToSend;
                        if (evt.getNewValue() != null)
                            turnToSend = (4 + (int) evt.getNewValue() - i) % 4;
                        else
                            turnToSend = -1;
                        super.propertyChange(new PropertyChangeEvent(evt.getSource(), SET_TURN_PROPERTY, null, turnToSend), j++);
                    }
                }
                break;
            default:
                super.propertyChange(evt);
                break;
        }
    }

    /**
     * Notifica un cambiamento di proprietà alle viste registrate, adattando i dati in base alla rotazione
     * richiesta dalla posizione delle view.
     *
     * @param evt L'evento di cambiamento di proprietà contenente il nome della proprietà
     *            modificata e il suo nuovo valore.
     */
    private void firePropertyWithRotation(PropertyChangeEvent evt) {
        if (viewPositions == null) {
            System.out.println("ARRAY VIEW POSITIONS NULL\nHas it been initialized?");
        } else {
            for (int i = 0, j = 0; i < 4; i++) {
                if (viewPositions.get(i) != null && viewPositions.get(i)) {
                    ArrayList<?> arrayToSend = new ArrayList<>((ArrayList<?>) evt.getNewValue());
                    Collections.rotate(arrayToSend, -i);
                    super.propertyChange(new PropertyChangeEvent(evt.getSource(), evt.getPropertyName(), null, arrayToSend), j++);
                }
            }
        }
    }

    /**
     * Inizializza le posizioni delle view associate ai giocatori.
     *
     * @param players Lista che indica la presenza o assenza di view per ogni posizione.
     */
    public void initializeViewPositions(ArrayList<Boolean> players) {
        if (players.size() == 4)
            viewPositions = players;
    }

    /**
     * Notifica un errore di connessione a tutte le view registrate.
     */
    public void connectionError() {
        for (View v : getRegisteredViews()) {
            v.connectionError();
        }
    }
}