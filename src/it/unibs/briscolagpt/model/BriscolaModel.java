package it.unibs.briscolagpt.model;

import java.beans.PropertyChangeEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.view.ViewPlayer;

public class BriscolaModel extends Model {

    Game game;
    private List<Game> series;
    private static int currentGame = 0;
    private Runnable onGameEndListener;
    private static final int TOTAL_GAMES = 3; // Numero di partite
    private static final int THREAD_SLEEP_AMOUNT = 3000;
    public static final String SINGLE_VS_BOT = "single_vs_bot";
    public static final String SERIES_VS_BOT = "series_vs_bot";
    public static final String SINGLE_VS_PLAYER = "single_vs_player";
    public static final String SINGLE_VS_CHATGPT = "single_vs_chatgpt";
    public static final String SINGLE_VS_MULTIBOT = "single_vs_multibot";
    public static final String MULTI_VS_PLAYER = "multi_vs_player";
    public boolean aCardIsSelected = false;
    private String playMode;
    private ArrayList<Card> handNotComplete;
    private boolean viewTeamMate = false;
    private ArrayList<Integer> playersHandCard = new ArrayList<Integer>();
    private ArrayList<Boolean> obtainedCards = new ArrayList<Boolean>();
    private HashMap<Integer, String> tempNameMap = new HashMap<>();
    private int playerAmount;

    /**
     * Inizializza i diversi tipi di partita, setta la briscola,
     * e distribuisce le mani iniziali ai giocatori.
     *
     * @param controller Il controller per la gestione delle azioni.
     * @param playMode   Il tipo di modalità di gioco (singolo contro bot, serie, ecc.).
     * @param nameHost   Il nome dell'host (primo giocatore).
     */
    public BriscolaModel(BriscolaController controller, String playMode, String nameHost) {
        addPropertyChangeListener(controller);
        this.playMode = playMode;
        tempNameMap.put(0, nameHost);
        switch (playMode) {
            case SINGLE_VS_BOT:
            case SERIES_VS_BOT:
            case SINGLE_VS_CHATGPT:
            case SINGLE_VS_PLAYER:
                this.playerAmount = 2;
                break;

            case SINGLE_VS_MULTIBOT:
            case MULTI_VS_PLAYER:
                this.playerAmount = 4;
                break;
        }
    }

    /**
     * Inizializza la partita e invia tutte le proprietà necessarie al controller.
     */
    public void setStartGame() {
        createGame();
        nameCheck();
        firePropertyChange(BriscolaController.SHOW_MESSAGE_PROPERTY, null, null);
        initializeViewProperty();
        playersProperty();

        game.setBriscola();
        setBriscola(game.getBriscola());

        setDeckVisible();
        setObtainedCards();

        game.setStartHand();

        fullHandAmount();
        game.setTurns();
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, game.getCurrentTurn());

        System.out.println("\nStart: " + game.getPlayerByPosition(game.getCurrentTurn()).getName());

        for (Player player : game.getPlayers()) {
            if (!player.isBot())
                setHand(player.getHand(), player.getCounter());
            System.out.println("Hand" +
                    " " + player.getName() + " ID: " + player.getId());
            for (Card cardHand : player.getHand())
                System.out.println(" - " + cardHand.getNumber() + " of " + cardHand.getSuit());
        }

        botPlay();
    }

    /**
     * Verifica e aggiorna i nomi dei giocatori, se presenti.
     */
    private void nameCheck() {
        if (tempNameMap != null && tempNameMap.size() != 0) {
            for (Integer player : tempNameMap.keySet()) {
                game.getPlayerByPosition(player).setName(tempNameMap.get(player));
            }
        }
    }

    /**
     * Crea una nuova partita in base alla modalità di gioco scelta.
     */
    public void createGame() {
        switch (playMode) {
            case SINGLE_VS_BOT:
                game = new Game(1, 1, 1);
                break;
            case SERIES_VS_BOT:
                game = new Game(1, 1, 1);
                break;
            case SINGLE_VS_CHATGPT:
                game = new Game(1, 1, 2);
                break;
            case SINGLE_VS_PLAYER:
                game = new Game(2, 0, 1);
                break;

            case SINGLE_VS_MULTIBOT:
                game = new Game(1, 3, 1);
                break;

            case MULTI_VS_PLAYER:
                game = new Game(4, 0, 1);
                break;
        }
    }

    /**
     * Inizializza la vista della posizione dei giocatori.
     */
    public void initializeViewProperty() {
        ArrayList<Boolean> position = new ArrayList<>();
        switch (game.getPlayers().size()) {
            case 2:
                for (int i = 0, j = 0; i < 4; i++) {
                    if (i % 2 == 0)
                        position.add(game.getPlayers().get(j++).isPlayer());
                    else
                        position.add(null);
                }
                break;
            case 4:
                for (Player player : game.getPlayers())
                    position.add(player.isPlayer());
                break;
        }
        firePropertyChange(BriscolaController.INITIALIZE_VIEW_PROPERTY, null, position);
    }

    /**
     * Imposta le proprietà dei giocatori da inviare al controller.
     */
    public void playersProperty() {
        ArrayList<ViewPlayer> list = new ArrayList<ViewPlayer>();
        switch (game.getPlayers().size()) {
            case 2:
                for (int i = 0, j = 0; i < 4; i++) {
                    if (i % 2 == 0)
                        list.add(new ViewPlayer(game.getPlayers().get(j).getName(), game.getPlayers().get(j++).getColor()));
                    else
                        list.add(null);
                }
                break;

            case 4:
                for (Player player : game.getPlayers())
                    list.add(new ViewPlayer(player.getName(), player.getColor()));
                break;
        }
        firePropertyChange(BriscolaController.PLAYERS_PROPERTY, null, list);
    }


    /**
     * Metodo che conclude una mano di gioco.
     * Gestisce il calcolo del vincitore della mano e aggiorna lo stato del gioco.
     */
    public void endHand() {
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, null);
        System.out.println("\nTable Card: ");
        for (Card cardTable : game.getTable())
            if (cardTable != null)
                System.out.println(" - " + cardTable.toString());

        // Per visualizzare le carte giocate
        System.out.println("Calculating winner...\n");
        try {
            Thread.sleep(THREAD_SLEEP_AMOUNT);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        game.resultHand();
        setTableCards(game.getTable());
        for (Player player : game.getPlayers())
            System.out.println("Player score " + player.getName() + " : " + player.getScore());
        setObtainedCards();
        game.setFirstCard(null);
        if (!game.isDeckEmpty()) {
            game.draw();
            fullHandAmount();
        }

        game.resetPlayedPlayers();
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, game.getCurrentTurn());

        for (Player player : game.getPlayers()) {
            if (player.isPlayer())
                setHand(player.getHand(), player.getCounter());
            System.out.println("Hand " + player.getName() + " ID: " + player.getId());
            for (Card cardHand : player.getHand())
                if (cardHand != null)
                    System.out.println(" - " + cardHand.getNumber() + " of " + cardHand.getSuit());
        }

        // Controlla se siamo all'ultima mano, toglie il mazzo, la briscola e mostra le carte del compagno
        if (game.isDeckEmpty()) {
            setDeckVisible();
            setBriscola(null);
            if (game.getPlayers().size() == 4 && !viewTeamMate) {
                for (Player player : game.getPlayers())
                    if (player.isPlayer())
                        setTeamMateCards(game.getPlayers().get((player.getCounter() + 2) % 4).getHand(), player.getCounter());
                viewTeamMate = true;
            }
        }

        if (game.end())
            endGame();
        else
            botPlay();
    }

    /**
     * Metodo che conclude il gioco e determina il vincitore.
     */
    public void endGame() {
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, null);
        ArrayList<Integer> winners = new ArrayList<Integer>();
        for (int i = 0; i < 4; i++)
            winners.add(null);

        switch (game.getPlayers().size()) {
            case 2:
                int scoreP1 = game.getPlayerDaId(BriscolaController.PLAYERDOWN).getScore();
                int scoreP2 = game.getPlayerDaId(BriscolaController.PLAYERUP).getScore();

                if (scoreP1 > scoreP2) {
                    winners.set(BriscolaController.PLAYERDOWN, BriscolaController.WINNER);
                    winners.set(BriscolaController.PLAYERUP, BriscolaController.LOSER);
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                } else if (scoreP1 < scoreP2) {
                    winners.set(BriscolaController.PLAYERDOWN, BriscolaController.LOSER);
                    winners.set(BriscolaController.PLAYERUP, BriscolaController.WINNER);
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                } else {
                    winners.set(BriscolaController.PLAYERUP, BriscolaController.DRAW);
                    winners.set(BriscolaController.PLAYERDOWN, BriscolaController.DRAW);
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                }

                firePropertyChange(BriscolaController.SHOW_MESSAGE_PROPERTY, null, "Score: " + scoreP1 + " to " + scoreP2);
                break;
            case 4:
                int scoreTeam1 = game.getPlayerDaId(BriscolaController.PLAYERDOWN).getScore() + game.getPlayerDaId(BriscolaController.PLAYERUP).getScore();
                int scoreTeam2 = game.getPlayerDaId(BriscolaController.PLAYERRIGHT).getScore() + game.getPlayerDaId(BriscolaController.PLAYERLEFT).getScore();

                if (scoreTeam1 > scoreTeam2) {
                    winners.set(BriscolaController.PLAYERDOWN, BriscolaController.WINNER);
                    winners.set(BriscolaController.PLAYERUP, BriscolaController.WINNER);
                    winners.set(BriscolaController.PLAYERRIGHT, BriscolaController.LOSER);
                    winners.set(BriscolaController.PLAYERLEFT, BriscolaController.LOSER);
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                } else if (scoreTeam1 < scoreTeam2) {
                    winners.set(BriscolaController.PLAYERDOWN, BriscolaController.LOSER);
                    winners.set(BriscolaController.PLAYERUP, BriscolaController.LOSER);
                    winners.set(BriscolaController.PLAYERRIGHT, BriscolaController.WINNER);
                    winners.set(BriscolaController.PLAYERLEFT, BriscolaController.WINNER);
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                } else {
                    for (int i = 0; i < 4; i++) {
                        winners.set(i, BriscolaController.DRAW);
                    }
                    firePropertyChange(BriscolaController.GAME_WINNERS_PROPERTY, null, winners);
                }

                firePropertyChange(BriscolaController.SHOW_MESSAGE_PROPERTY, null, "Score: " + scoreTeam1 + " to " + scoreTeam2);
                break;
        }

        firePropertyChange(BriscolaController.GAME_END_PROPERTY, null, true);
    }



    /**
     * Metodo richiamato dal controller per modificare il nome di un giocatore (client).
     *
     * @param nameMap id+name dei giocatori
     */
    public void setPlayerName(HashMap<Integer, String> nameMap) {
        int player = -1;
        String name = "";
        for (Entry<Integer, String> entry : nameMap.entrySet()) {
            player = entry.getKey();
            name = entry.getValue();
            tempNameMap.put(player, name);
        }
        if (tempNameMap.size() == playerAmount) {
            System.out.println("NAMES READY");
            firePropertyChange(BriscolaController.NAMES_READY_PROPERTY, null, true);
        }
    }

    /**
     * Metodo richiamato dal controller quando l'utente clicca su una carta della mano.
     * Gioca la carta selezionata, pesca alla fine della mano e determina il vincitore alla fine della partita.
     *
     * @param selected HashMap contenente l'id del giocatore e l'indice della carta selezionata
     */
    public void setCardSelected(HashMap<Integer, Integer> selected) {
        int player = -1;
        int selectedCard = -1;

        // selected è composto solo da una entry
        for (Entry<Integer, Integer> entry : selected.entrySet()) {
            player = entry.getKey();
            selectedCard = entry.getValue();
        }

        Player currentPlayer = game.getPlayerByPosition(player);
        System.out.println("currentTurn " + game.getCurrentTurn());

        if (game.getCurrentTurn() != currentPlayer.getTurn())
            return;
        if (aCardIsSelected || currentPlayer.played())
            return;

        playPlayer(currentPlayer, selectedCard);

        if (!game.endHand() && !game.end())
            botPlay();

        if (game.endHand())
            endHand();
    }

    /**
     * Metodo che simula la giocata dei bot.
     */
    public void botPlay() {
        for (Player bot : game.getPlayers())
            if (bot.isBot() && bot.getTurn() == game.getCurrentTurn() && !bot.played())
                botPlay((Bot) bot);
    }

    /**
     * Metodo che fa giocare una carta da parte di un bot.
     *
     * @param bot il bot che deve giocare
     */
    public void botPlay(Bot bot) {
        System.out.println("...Bot Turn..." + bot.getName());
        Card botCard;
        if (game.isTableEmpty() || game.getPlayers().size() == 4)
            botCard = game.botGame(bot);
        else
            botCard = game.botGame(bot);
        System.out.println("The bot " + bot.getName() + " selected " + botCard.toString());

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        game.addTable(botCard, bot.getId());
        int handNumber = 2;
        if (game.isDeckEmpty()) {
            for (Card handCard : bot.getHand()) {
                if (handCard == null)
                    handNumber--;
            }
        }
        handAmountProperty(handNumber, bot.getId());

        bot.setPlayed(true);
        game.addTurn();
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, game.getCurrentTurn());
        setTableCards(game.getTable());

        if (game.getFirstCard() == null)
            game.setFirstCard(botCard);
    }

    /**
     * Metodo che fa giocare la carta selezionata da un giocatore.
     *
     * @param currentPlayer il giocatore che sta giocando
     * @param selectedCard  l'indice della carta selezionata
     */
    public void playPlayer(Player currentPlayer, int selectedCard) {
        aCardIsSelected = true;

        System.out.println("..Player Turn.." + currentPlayer.getName());
        Card toPlay = currentPlayer.getHand().get(selectedCard);
        System.out.println("The player " + currentPlayer.getName() + " selected " + toPlay.toString());

        // Copia nell'array la mano per poi eliminare la carta giocata
        handNotComplete = new ArrayList<Card>(currentPlayer.getHand());
        handNotComplete.set(selectedCard, null);
        setHand(handNotComplete, currentPlayer.getCounter());

        game.addTable(toPlay, currentPlayer.getId());
        int handNumber = 2;
        if (game.isDeckEmpty()) {
            for (Card handCard : currentPlayer.getHand()) {
                if (handCard == null)
                    handNumber--;
            }
        }
        handAmountProperty(handNumber, currentPlayer.getId());
        currentPlayer.setPlayed(true);
        game.addTurn();
        firePropertyChange(BriscolaController.SET_TURN_PROPERTY, null, game.getCurrentTurn());
        setTableCards(game.getTable());

        if (game.getFirstCard() == null)
            game.setFirstCard(toPlay);

        aCardIsSelected = false;
    }

    /**
     * Metodo che aggiorna il numero di carte nella mano dei giocatori.
     */
    public void fullHandAmount() {
        if (playersHandCard.size() == 0)
            for (int i = 0; i < 4; i++)
                playersHandCard.add(null);
        switch (game.getPlayers().size()) {
            case 2:
                for (int i = 0; i < 4; i++) {
                    if (i % 2 == 0)
                        playersHandCard.set(i, 3);
                }
                break;
            case 4:
                for (int i = 0; i < 4; i++)
                    playersHandCard.set(i, 3);
                break;
        }
        firePropertyChange(BriscolaController.HAND_AMOUNT_PROPERTY, null, playersHandCard);
    }

    /**
     * Metodo che aggiorna la quantità di carte nella mano di un giocatore specifico.
     *
     * @param cardNumber il numero di carte nel mazzo
     * @param botId      l'id del bot
     */
    public void handAmountProperty(int cardNumber, int botId) {
        playersHandCard.set(botId, cardNumber);
        firePropertyChange(BriscolaController.HAND_AMOUNT_PROPERTY, null, playersHandCard);
    }

    /**
     * Metodo che invia al controller le carte sul tavolo.
     *
     * @param table le carte sul tavolo
     */
    public void setTableCards(ArrayList<Card> table) {
        firePropertyChange(BriscolaController.TABLE_CARDS_PROPERTY, null, table);
    }

    /**
     * Metodo che invia al controller la briscola.
     *
     * @param briscola la briscola della partita
     */
    public void setBriscola(Card briscola) {
        firePropertyChange(BriscolaController.BRISCOLA_PROPERTY, null, briscola);
    }

    /**
     * Metodo che invia al controller se il mazzo è visibile o meno.
     */
    public void setDeckVisible() {
        if (game.isDeckEmpty())
            firePropertyChange(BriscolaController.DECK_VISIBLE_PROPERTY, null, false);
        else
            firePropertyChange(BriscolaController.DECK_VISIBLE_PROPERTY, null, true);
    }

    /**
     * Metodo che invia al controller se i giocatori hanno ottenuto delle carte.
     */
    public void setObtainedCards() {
        if (obtainedCards.size() == 0)
            for (int i = 0; i < 4; i++)
                obtainedCards.add(null);
        switch (game.getPlayers().size()) {
            case 2:
                for (int i = 0; i < 4; i++) {
                    if (i % 2 == 0) {
                        if (game.getPlayerDaId(i).hasWonCards())
                            obtainedCards.set(i, true);
                        else
                            obtainedCards.set(i, false);
                    }
                }
                break;
            case 4:
                for (int i = 0; i < 4; i++) {
                    if (game.getPlayerDaId(i).hasWonCards())
                        obtainedCards.set(i, true);
                    else
                        obtainedCards.set(i, false);
                }
                break;
        }
        firePropertyChange(BriscolaController.OBTAINED_CARDS_PROPERTY, null, obtainedCards);
    }

    /**
     * Metodo che invia al controller le mani dei giocatori.
     *
     * @param hand  la mano del giocatore
     * @param index l'indice del giocatore
     */
    public void setHand(ArrayList<Card> hand, int index) {
        HashMap<Integer, PropertyChangeEvent> playersHandCards = new HashMap<>();
        playersHandCards.put(index, new PropertyChangeEvent(this, BriscolaController.HAND_PROPERTY, null, hand));
        firePropertyChange(BriscolaController.HAND_PROPERTY, null, playersHandCards);
    }

    /**
     * Metodo che invia al controller la mano del compagno.
     *
     * @param mateCards la mano del compagno
     * @param index     l'indice del giocatore
     */
    public void setTeamMateCards(ArrayList<Card> mateCards, int index) {
        HashMap<Integer, PropertyChangeEvent> teamMateCards = new HashMap<>();
        teamMateCards.put(index, new PropertyChangeEvent(this, BriscolaController.TEAMMATE_CARDS_PROPERTY, null, mateCards));
        firePropertyChange(BriscolaController.TEAMMATE_CARDS_PROPERTY, null, teamMateCards);
    }
}