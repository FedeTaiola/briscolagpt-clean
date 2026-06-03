package it.unibs.briscolagpt.model;

import java.util.ArrayList;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.controller.Controller;
import it.unibs.briscolagpt.controller.MenuController;
import it.unibs.briscolagpt.online.Client;
import it.unibs.briscolagpt.utils.Node;

public class MenuModel extends Model {

    private Node<MenuOption> options;//Nodo radice vuoto.

    private static final String STRING_LOCAL = "LOCAL GAME";
    private static final String CMD_LOCAL = "local game";
    private static final String STRING_ONLINE = "ONLINE GAME";
    private static final String CMD_ONLINE = "online game";
    private static final String STRING_EXIT = "EXIT";
    private static final String CMD_EXIT = "exit";

    private static final String STRING_SINGLE_ONE_BOT = "VS 1 BOT";
    private static final String CMD_SINGLE_ONE_BOT = "single_one_bot";
    private static final String STRING_SINGLE_THREE_BOTS = "VS 3 BOTS";
    private static final String CMD_SINGLE_THREE_BOTS = "single_three_bots";

    private static final String STRING_SINGLE_GAME = "SINGLE GAME";
    private static final String CMD_STRING_SINGLE_GAME = "single_game";
    private static final String CMD_STRING_SERIES_GAME = "series_game";

    private static final String STRING_CHAT_GPT_GAME = "VS CHATGPT";
    private static final String CMD_STRING_CHAT_GPT_GAME = "chatgpt_game";

    private static final String STRING_HOST = "HOST";
    private static final String CMD_HOST = "multi_host";
    private static final String STRING_JOIN = "JOIN";
    private static final String CMD_SHOW_JOIN = "show_join";

    private static final String STRING_HOST_NO_BOTS = "2 PLAYERS";
    private static final String CMD_HOST_NO_BOTS = "multi_two_players";
    private static final String STRING_HOST_ONE_BOT = "4 PLAYERS";
    private static final String CMD_HOST_ONE_BOT = "multi_four_players";

    private static final String CMD_BACK = "back";
    private static final String STRING_BACK = "BACK";
    private static final String LOADING_MESSAGE = "Waiting for the other players...";
    private static final String DEFAULT_NAME = "Player";

    private Node<MenuOption> selected;
    private MenuOption backOption;
    private Node<MenuOption> multiPlayerNode;
    private int port;
    private String name;
    private int botsAmount;
    private Node<MenuOption> hostNode;

    /**
     * Costruttore di default con opzioni di default.
     *
     * @param controller Controller a cui è registrato questo model.
     */
    public MenuModel(Controller controller) {
        super();
        this.name = DEFAULT_NAME;
        initializeOptions();
        this.selected = options;
        this.addPropertyChangeListener(controller);
        showOptions();
        firePropertyChange(MenuController.SET_BACK_PROPERTY, null, backOption);
    }

    /**
     * Inizializza le opzioni del menu'.
     *
     * @return Albero delle opzioni.
     */
    private void initializeOptions() {
        backOption = new MenuOption(STRING_BACK, CMD_BACK);
        options = new Node<MenuOption>(null, null);

        ArrayList<Node<MenuOption>> op = new ArrayList<>();

        Node<MenuOption> singlePlayerNode = new Node<>(new MenuOption(STRING_LOCAL, CMD_LOCAL), options);

        ArrayList<Node<MenuOption>> singlePlayerOptions = new ArrayList<>();
        Node<MenuOption> singleOneBotNode = new Node<>(new MenuOption(STRING_SINGLE_ONE_BOT, CMD_SINGLE_ONE_BOT), singlePlayerNode);
        singlePlayerOptions.add(singleOneBotNode);
        singlePlayerOptions.add(new Node<>(new MenuOption(STRING_SINGLE_THREE_BOTS, CMD_SINGLE_THREE_BOTS), singlePlayerNode));
        singlePlayerOptions.add(new Node<>(backOption, singlePlayerNode));

        ArrayList<Node<MenuOption>> seriesPlayerOptions = new ArrayList<>();
        seriesPlayerOptions.add(new Node<>(new MenuOption(STRING_SINGLE_GAME, CMD_STRING_SINGLE_GAME), singlePlayerNode));
        seriesPlayerOptions.add(new Node<>(new MenuOption(STRING_CHAT_GPT_GAME, CMD_STRING_CHAT_GPT_GAME), singlePlayerNode));
        seriesPlayerOptions.add(new Node<>(backOption, singlePlayerNode));

        singleOneBotNode.setChildren(seriesPlayerOptions);
        singlePlayerNode.setChildren(singlePlayerOptions);
        op.add(singlePlayerNode);

        multiPlayerNode = new Node<MenuOption>(new MenuOption(STRING_ONLINE, CMD_ONLINE), options);
        ArrayList<Node<MenuOption>> multiPlayerOptions = new ArrayList<>();
        multiPlayerOptions.add(new Node<MenuOption>(new MenuOption(STRING_JOIN, CMD_SHOW_JOIN), multiPlayerNode));
        hostNode = new Node<MenuOption>(new MenuOption(STRING_HOST, CMD_HOST), multiPlayerNode);
        ArrayList<Node<MenuOption>> hostNodeChildren = new ArrayList<Node<MenuOption>>();
        hostNodeChildren.add(new Node<MenuOption>(new MenuOption(STRING_HOST_NO_BOTS, CMD_HOST_NO_BOTS), hostNode));
        hostNodeChildren.add(new Node<MenuOption>(new MenuOption(STRING_HOST_ONE_BOT, CMD_HOST_ONE_BOT), hostNode));
        hostNodeChildren.add(new Node<MenuOption>(backOption, hostNode));
        hostNode.setChildren(hostNodeChildren);
        multiPlayerOptions.add(hostNode);
        multiPlayerOptions.add(new Node<MenuOption>(backOption, multiPlayerNode));

        multiPlayerNode.setChildren(multiPlayerOptions);
        op.add(multiPlayerNode);

        op.add(new Node<MenuOption>(new MenuOption(STRING_EXIT, CMD_EXIT), options));
        options.setChildren(op);
    }

    /**
     * Se l'opzione è presente nei figli dell'opzione attualmente selezionata la seleziona,
     * altrimenti significa che è da eseguire.
     *
     * @param optionCmd Comando dell'opzione da selezionare o eseguire.
     */
    public void setSelected(String optionCmd) {
        ArrayList<Node<MenuOption>> available = (ArrayList<Node<MenuOption>>) selected.getChildren();
        for (Node<MenuOption> option : available) {
            if (option.getData().equals(optionCmd)) {
                if (option.hasChildren()) {
                    selected = option;
                    showOptions();
                } else
                    executeOption(option);
                break;
            }
        }
    }

    /**
     * Esegue la modalità di partita selezionata.
     *
     * @param option Nodo contenente l'opzione selezionata.
     */
    private void executeOption(Node<MenuOption> option) {
        String optionId = option.getData().getId();
        switch (optionId) {
            case CMD_STRING_SINGLE_GAME:
                System.out.println("Building single game");
                startSingleVsBot(1);
                break;
            case CMD_STRING_CHAT_GPT_GAME:
                System.out.println("Building chatgpt game");
                startGameVsChatgpt(1);
                break;
            case CMD_SINGLE_THREE_BOTS:
                startSingleVsBot(3);
                break;
            case CMD_SHOW_JOIN:
                setSelectedEmptyOption(multiPlayerNode);
                showJoin();
                break;
            case CMD_HOST_NO_BOTS:
                this.botsAmount = 0;
                setSelectedEmptyOption(hostNode);
                showHost();
                break;
            case CMD_HOST_ONE_BOT:
                this.botsAmount = 1;
                setSelectedEmptyOption(hostNode);
                showHost();
                break;
            case CMD_BACK:
                menuBack();
                break;
            case CMD_EXIT:
                close();
                break;
            default:
                break;
        }
    }

    /**
     * Mostra le opzioni del menu'.
     */
    private void showOptions() {
        ArrayList<MenuOption> optionsToShow = new ArrayList<>();
        ArrayList<Node<MenuOption>> opts = new ArrayList<>();
        opts = (ArrayList<Node<MenuOption>>) selected.getChildren();
        for (Node<MenuOption> option : opts) {
            optionsToShow.add(option.getData());
        }
        firePropertyChange(MenuController.MENU_OPTIONS_PROPERTY, null, optionsToShow);
    }

    /**
     * Mostra la possibilità di partecipare ad una partita già esistente.
     */
    private void showJoin() {
        firePropertyChange(MenuController.SHOW_JOIN_PROPERTY, null, null);
    }

    /**
     * Metodo per tornare indietro nel menu'.
     */
    private void menuBack() {
        if (selected.getParent() != null)
            selected = selected.getParent();
        showOptions();
    }

    /**
     * Chiusura del menu'.
     */
    private void close() {
        System.exit(0);
    }

    /**
     * Lancia un nuovo thread creando il controller relativo al single vs bot.
     *
     * @param botsAmount Numero di bot con cui giocare.
     */
    private void startSingleVsBot(int botsAmount) {
        if (botsAmount == 1) {
            new Thread(() -> new BriscolaController(BriscolaController.SINGLE_VS_BOT, LOADING_MESSAGE, name)).start();
        }
        if (botsAmount == 3) {
            new Thread(() -> new BriscolaController(BriscolaController.SINGLE_VS_MULTIBOT, LOADING_MESSAGE, name)).start();
        }
    }

    /**
     * Lancia un nuovo thread creando il controller per una serie contro il bot.
     *
     * @param botsAmount Numero di bot con cui giocare.
     */
    private void startSeriesVsBot(int botsAmount) {
        Thread myThread = new Thread(() -> new BriscolaController(BriscolaController.SERIES_VS_BOT, LOADING_MESSAGE, name, 3));
        myThread.start();
    }

    /**
     * Lancia un nuovo thread creando il controller per il gioco contro ChatGPT.
     *
     * @param botsAmount Numero di bot con cui giocare.
     */
    private void startGameVsChatgpt(int botsAmount) {
        if (botsAmount == 1) {
            new Thread(() -> new BriscolaController(BriscolaController.SINGLE_VS_CHATPGPT, LOADING_MESSAGE, name)).start();
        }
    }

    /**
     * Imposta il nome del giocatore.
     *
     * @param name Nome del giocatore.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Imposta la porta del server.
     *
     * @param port Numero di porta.
     */
    public void setPort(Integer port) {
        this.port = port;
    }

    /**
     * Metodo per hostare una partita multiplayer.
     *
     * @param port Numero di porta per la partita multiplayer.
     */
    public void setHostPort(Integer port) {
        if (botsAmount == 0) {
            new Thread(() -> new BriscolaController(BriscolaController.SINGLE_VS_PLAYER, LOADING_MESSAGE, port, name)).start();
        }
        if (botsAmount == 1) {
            new Thread(() -> new BriscolaController(BriscolaController.MULTI_VS_PLAYER, LOADING_MESSAGE, port, name)).start();
        }
        if (botsAmount == 2) {

        }
    }

    /**
     * Metodo per l'inserimento di tutti i parametri necessari alla partecipazione ad una partita.
     * Indirizzo IP, Numero Porta, Nome giocatore.
     *
     * @param ip Indirizzo IP del server a cui connettersi.
     */
    public void setJoinIp(String ip) {
        new Thread(new Client(ip, port, name));
    }

    /**
     * Crea un'opzione vuota con figlia un'opzione back. Necessaria per come è fatto setSelected.
     */
    private void setSelectedEmptyOption(Node<MenuOption> parent) {
        ArrayList<Node<MenuOption>> children = new ArrayList<Node<MenuOption>>();
        children.add(new Node<MenuOption>(backOption, null));
        selected = new Node<MenuOption>(null, parent);
        selected.setChildren(children);
    }

    /**
     * Mostra l'opzione per fare da host in una partita multiplayer.
     */
    private void showHost() {
        firePropertyChange(MenuController.SHOW_HOST_PROPERTY, null, null);
    }

}
