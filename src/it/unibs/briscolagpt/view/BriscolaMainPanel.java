package it.unibs.briscolagpt.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;


import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.border.Border;

import it.unibs.briscolagpt.controller.BriscolaController;
import it.unibs.briscolagpt.model.Card;
import it.unibs.briscolagpt.model.E_Suit;

public class BriscolaMainPanel extends JPanel implements MouseListener, MouseMotionListener {

    private static final long serialVersionUID = 1L;
    private ArrayList<BriscolaView> listeners;

    private static final String IMG_BACKGROUND = "table_background.png";
    private static final String IMG_BACK_CARD = "Background.png";
    private static final String[] PLAYER_COLORS = {"BLUE", "RED", "GREEN", "YELLOW"};

    private static final String[] ENDGAME_IMAGES = {"WINNER", "LOSER", "DRAW"};

    private static final int IMG_BACKGROUND_INDEX = 40;
    private static final int IMG_BACK_CARD_INDEX = 41;
    private static final int IMG_PLAYERS_OFFSET = 42;
    private static final int IMG_ENDGAME_OFFSET = 46;

    private static final int PLAYERS_THRESHOLD = 4;
    private static final Stroke SELECTED_STROKE = new BasicStroke(3);
    private static final Stroke PLAYER_BORDER_STROKE = new BasicStroke(0);
    private static final String WINNER_STRING = "Hai vinto!";
    private static final String LOSER_STRING = "Hai perso!";
    private static final String DRAW_STRING = "Hai pareggiato!";

    private static final Color CROSS_DEFAULT_COLOR = Color.WHITE;
    private static final Color CROSS_SELECTED_COLOR = Color.GREEN;
    private static final Color PRESSED_CARD_COLOR = Color.GREEN;
    private static final Color OVER_CARD_COLOR = Color.BLACK;
    private static final Color TABLE_LINE_COLOR = new Color(255, 255, 255, 50);
    private static final Color MESSAGE_COLOR = Color.LIGHT_GRAY;
    private static final Color CARD_DEFAULT_COLOR = Color.WHITE;
    private static final Color TEAMMATECARDS_BACKGROUND_COLOR = new Color(11, 57, 46, 230);
    private static final Color CARD_BACK_DEFAULT_COLOR = Color.DARK_GRAY;
    private static final Color MESSAGE_BACKGROUND_COLOR = new Color(11, 57, 46, 120);
    private static final Color TURN_COLOR = Color.MAGENTA;
    private static final Color PLAYERS_DEFAULT_COLOR = Color.DARK_GRAY;
    private static final Color DEFAULT_COLOR = Color.DARK_GRAY;
    private static final Color PLAYER_NAME_COLOR = Color.WHITE;
    private static final Color PLAYER_BORDER_COLOR = Color.WHITE;
    private static final Color ENDGAME_BACKGROUND_COLOR = Color.WHITE;
    private Color closeTeamWindowButtonColor;
    private Color selectedColor;

    private int cardWidth;
    private int cardHeight;
    private int tableWidth;
    private int tableHeight;
    private int tableX;
    private int tableDeckSectionWidth;
    private int playerSquareDim;
    private int reducedCardWidth;
    private int reducedCardHeight;
    private int spaceBetweenCards;
    private int messageZoneWidth;
    private int messageZoneHeight;
    private int spaceUnderPlayerName;
    private int tableCardsSectionWidth;
    private int handCardsHeight;
    private int handCardsWidth;
    private int playerNameHeight;
    private int playerImageHeight;
    private int width;
    private int height;
    private Border border;
    private int windowMargin = 3;
    private int handY;
    private int tableNorthSouthX;
    private int tableWestEastY;

    private ViewElement deck;
    private ViewElement table;
    private ViewElement tablePlayerUp;
    private ViewElement tablePlayerDown;
    private ViewElement playerUp;
    private ViewElement playerDown;
    private ViewElement handLeftCard;
    private ViewElement handMiddleCard;
    private ViewElement handRightCard;
    private ViewElement briscolaElement;
    private ViewElement messageZone;
    private ViewElement obtainedCardDown;
    private ViewElement obtainedCardUp;
    private ViewElement playerUpName;
    private ViewElement playerDownName;
    private ViewElement playerLeftName;
    private ViewElement playerRightName;
    private ViewElement tablePlayerLeft;
    private ViewElement tablePlayerRight;
    private ViewElement closeTeamWindowButton;
    private ViewElement playerLeft;
    private ViewElement playerRight;
    private ViewElement selected;

    private ArrayList<Card> handCards;
    private ArrayList<Card> tableCards;
    private ArrayList<Card> teammateCards;
    private Card briscola;
    private ArrayList<Integer> handCardsAmount;
    private ArrayList<Boolean> obtainedCards;
    private int turn;
    private String message;
    private boolean deckVisible;
    private int isWinner;

    private ArrayList<BufferedImage> images;
    private ArrayList<ViewPlayer> players;

    private Graphics2D g2d;
    private BufferedImage background;
    private BufferedImage backCard;
    private ViewElement obtainedCardLeft;
    private ViewElement obtainedCardRight;
    private ViewElement endgame;
    private int endgameHalfWidth;
    private int endgameHalfHeight;

    /**
     * Costruttore per inizializzare il pannello principale del gioco.
     *
     * @param message Messaggio da visualizzare nel pannello.
     */
    public BriscolaMainPanel(String message) {
        this.message = message;
        this.images = new ArrayList<>();
        this.players = new ArrayList<>();
        this.handCards = new ArrayList<>();
        this.tableCards = new ArrayList<>();
        this.handCardsAmount = new ArrayList<>();
        this.obtainedCards = new ArrayList<>();
        this.listeners = new ArrayList<>();
        this.briscola = null;
        this.deckVisible = false;
        this.closeTeamWindowButtonColor = CROSS_DEFAULT_COLOR;
        this.turn = -1;
        this.isWinner = -1;

        for (int i = 0; i < PLAYERS_THRESHOLD; i++) {
            tableCards.add(null);
            players.add(null);
            handCardsAmount.add(0);
            obtainedCards.add(false);
        }
        addMouseListener(this);
        addMouseMotionListener(this);
        loadImages();
    }

    /**
     * Carica le immagini necessarie per il gioco, comprese le carte, il background, e le immagini di fine partita.
     * Gestisce anche eventuali errori nel caricamento delle immagini.
     */
    private void loadImages() {
        ArrayList<BufferedImage> img = new ArrayList<>();

        // Carica le immagini delle carte
        for (E_Suit seme : E_Suit.values()) {
            for (int numero = 1; numero < 11; numero++) {
                try {
                    img.add(ImageIO.read(getClass().getResource("/images/cards/bresciane/" + seme + "_" + numero + ".png")));
                } catch (IOException e) {
                    System.out.println("(I/O) CARD NOT FOUND: " + seme + "_" + numero);
                    img.add(null);
                } catch (IllegalArgumentException e) {
                    System.out.println("(null) CARD NOT FOUND: " + seme + "_" + numero);
                    img.add(null);
                }
            }
        }

        // Carica l'immagine di background
        try {
            img.add(ImageIO.read(getClass().getResource("/images/game/" + IMG_BACKGROUND)));
        } catch (IOException e) {
            System.out.println("(I/O) BACKGROUND IMAGE NOT FOUND");
            img.add(null);
        } catch (IllegalArgumentException e) {
            System.out.println("(null) BACKGROUND IMAGE NOT FOUND");
            img.add(null);
        }

        // Carica l'immagine della carta coperta
        try {
            img.add(ImageIO.read(getClass().getResource("/images/game/" + IMG_BACK_CARD)));
        } catch (IOException e) {
            System.out.println("(I/O) BACK CARD IMAGE NOT FOUND");
            img.add(null);
        } catch (IllegalArgumentException e) {
            System.out.println("(null) BACK CARD IMAGE NOT FOUND");
            img.add(null);
        }

        // Carica le immagini dei giocatori
        for (int i = 0; i < PLAYER_COLORS.length; i++) {
            try {
                img.add(ImageIO.read(getClass().getResource("/images/game/" + PLAYER_COLORS[i] + "_PLAYER.png")));
            } catch (IOException e) {
                System.out.println("(I/O) PLAYER IMAGE " + PLAYER_COLORS[i] + " NOT FOUND");
                img.add(null);
            } catch (IllegalArgumentException e) {
                System.out.println("(null) PLAYER IMAGE " + PLAYER_COLORS[i] + " NOT FOUND");
                img.add(null);
            }
        }

        // Carica le immagini di fine partita
        for (int i = 0; i < ENDGAME_IMAGES.length; i++) {
            try {
                img.add(ImageIO.read(getClass().getResource("/images/game/" + ENDGAME_IMAGES[i] + ".png")));
            } catch (IOException e) {
                System.out.println("(I/O) END GAME IMAGE " + ENDGAME_IMAGES[i] + " NOT FOUND");
                img.add(null);
            } catch (IllegalArgumentException e) {
                System.out.println("(null) END GAME IMAGE " + ENDGAME_IMAGES[i] + " NOT FOUND");
                img.add(null);
            }
        }

        this.images = img;
    }

    /*
     *
     *-------------------PAINT COMPONENT-------------------
     *
     */

    /**
     * Disegna la componente grafica sul pannello.
     *
     * Questa funzione sovrascrive il metodo `paintComponent` di `JPanel` per gestire il disegno
     * delle carte, dei giocatori, e degli altri elementi grafici nel gioco.
     * Vengono utilizzate varie variabili per calcolare le dimensioni e le posizioni degli
     * elementi, e vengono applicati i dettagli grafici come il colore, la trasparenza e l'antialiasing.
     * Vengono disegnati anche i vari oggetti di gioco come le carte in mano, le carte sul tavolo,
     * i giocatori e le informazioni di gioco come il messaggio o lo stato di fine partita.
     *
     * @param g Il contesto grafico (oggetto Graphics) utilizzato per disegnare sulla componente.
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        width = getWidth();
        height = getHeight();
        border = getBorder();

        cardHeight = Math.min(width / 8, height / 5);
        cardWidth = cardHeight / 2;
        handCardsHeight = (int) (cardHeight * 1.2);
        handCardsWidth = handCardsHeight / 2;
        tableWidth = width / 2;
        tableHeight = height / 2;
        tableX = width / 4;

        playerSquareDim = Math.min(width / 6, height / 5);
        playerNameHeight = playerSquareDim / 5;
        playerImageHeight = playerSquareDim - playerNameHeight;
        tableDeckSectionWidth = tableWidth / 5 + cardWidth;
        tableCardsSectionWidth = tableWidth - tableDeckSectionWidth;
        handY = height - handCardsHeight;
        reducedCardHeight = (int) (cardHeight * 0.6);
        reducedCardWidth = (int) (cardWidth * 0.6);
        spaceBetweenCards = cardWidth / 10;
        messageZoneHeight = height / 20;
        messageZoneWidth = tableX;
        endgameHalfWidth = Math.min(tableWidth / 2, tableHeight / 2);
        endgameHalfHeight = endgameHalfWidth / 2;
        int buttonSide = cardWidth / 2;
        g2d = (Graphics2D) g;

        g2d.setFont(new Font(Font.SANS_SERIF, Font.BOLD, height / 40));
        g2d.setColor(DEFAULT_COLOR);

        HashMap<RenderingHints.Key, Object> renderingHints = new HashMap<>();
        renderingHints.put(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        renderingHints.put(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        renderingHints.put(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        renderingHints.put(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        g2d.setRenderingHints(renderingHints);

        handLeftCard = new ViewElement(width / 2 - handCardsWidth / 2 - handCardsWidth - width / 100, handY, handCardsWidth, handCardsHeight);
        handMiddleCard = new ViewElement(width / 2 - handCardsWidth / 2, handY, handCardsWidth, handCardsHeight);
        handRightCard = new ViewElement(width / 2 + handCardsWidth / 2 + width / 100, handY, handCardsWidth, handCardsHeight);

        background = images.get(IMG_BACKGROUND_INDEX);
        backCard = images.get(IMG_BACK_CARD_INDEX);
        drawImageOrColor(background, CARD_BACK_DEFAULT_COLOR, 0, 0, width, height, null);

        spaceUnderPlayerName = (int) (playerNameHeight * 0.3);
        playerUp = new ViewElement(width / 2 - playerSquareDim, windowMargin, playerSquareDim, playerImageHeight);
        playerUpName = new ViewElement(playerUp.getX(), playerUp.getY() + playerSquareDim, playerSquareDim, -playerNameHeight);
        playerDown = new ViewElement(handLeftCard.getX() - spaceBetweenCards - playerSquareDim, height - playerSquareDim - windowMargin, playerSquareDim, playerImageHeight);
        playerDownName = new ViewElement(playerDown.getX(), playerDown.getY() + playerSquareDim, playerSquareDim, -playerNameHeight);
        playerLeft = new ViewElement(windowMargin, height / 2 - playerSquareDim, playerSquareDim, playerImageHeight);
        playerLeftName = new ViewElement(playerLeft.getX(), playerLeft.getY() + playerSquareDim, playerSquareDim, -playerNameHeight);
        playerRight = new ViewElement(width - playerSquareDim - windowMargin, height / 2 - playerSquareDim, playerSquareDim, playerImageHeight);
        playerRightName = new ViewElement(playerRight.getX(), playerRight.getY() + playerSquareDim, playerSquareDim, -playerNameHeight);
        obtainedCardDown = new ViewElement(playerDown.getX() - spaceBetweenCards - reducedCardWidth, playerDown.getY() + playerSquareDim - reducedCardHeight, reducedCardWidth, reducedCardHeight);
        obtainedCardUp = new ViewElement(playerUp.getX() - reducedCardWidth - spaceBetweenCards, playerUp.getY(), reducedCardWidth, reducedCardHeight);
        obtainedCardLeft = new ViewElement(playerLeft.getY() - reducedCardWidth - spaceBetweenCards, -(playerLeft.getX() + reducedCardHeight), reducedCardWidth, reducedCardHeight);
        obtainedCardRight = new ViewElement(playerRight.getY() - reducedCardWidth - spaceBetweenCards, -(playerRight.getX() + playerRight.getWidth()), reducedCardWidth, reducedCardHeight);
        endgame = new ViewElement(width / 2 - endgameHalfWidth, height / 2 - endgameHalfHeight, 2 * endgameHalfWidth, 2 * endgameHalfHeight);

        //-------------------TABLE-------------------

        table = new ViewElement(tableX, (height / 2) - (tableHeight / 2), tableWidth, tableHeight);
        deck = new ViewElement(table.getX() + tableWidth / 100, table.getY() + tableHeight / 2 - cardHeight / 2, cardWidth, cardHeight);
        tableWestEastY = table.getY() + tableHeight / 2 - cardWidth / 2;
        tableNorthSouthX = table.getX() + tableDeckSectionWidth + tableCardsSectionWidth / 2 - cardWidth / 2;

        tablePlayerDown = new ViewElement(tableNorthSouthX, table.getY() + tableHeight - tableHeight / 100 - cardHeight, cardWidth, cardHeight);
        tablePlayerUp = new ViewElement(tableNorthSouthX, table.getY() + tableHeight / 100 + cardHeight, cardWidth, -cardHeight);
        tablePlayerLeft = new ViewElement(tableWestEastY, -(table.getX() + tableDeckSectionWidth + tableCardsSectionWidth / 2 - cardWidth / 2 - spaceBetweenCards), cardWidth, cardHeight);
        tablePlayerRight = new ViewElement(tableWestEastY, -(table.getX() + tableDeckSectionWidth + tableCardsSectionWidth / 2 + cardWidth / 2 + spaceBetweenCards), cardWidth, -cardHeight);

        g2d.setColor(TABLE_LINE_COLOR);
        g2d.drawRect(table.getX(), table.getY(), table.getWidth(), table.getHeight());
        g2d.setColor(DEFAULT_COLOR);

        //-------------------MESSAGE-------------------

        if (message != null) {
            messageZone = new ViewElement(0, 0, messageZoneWidth, messageZoneHeight);
            g2d.setColor(MESSAGE_BACKGROUND_COLOR);
            g2d.fillRect(messageZone.getX(), messageZone.getY(), messageZone.getWidth(), messageZone.getHeight());
            g2d.setColor(MESSAGE_COLOR);
            g2d.drawString(message, messageZone.getX(), messageZone.getY() + (int) (messageZone.getHeight() * 0.75));
            g2d.setColor(DEFAULT_COLOR);
        }

        //-------------------HAND CARDS-------------------

        if (handCards != null) {
            for (int i = 0; i < handCards.size(); i++) {
                if (i == BriscolaController.LEFT_CARD && handCards.get(BriscolaController.LEFT_CARD) != null) {
                    int leftCardImageOffset = getCardIndex(handCards.get(BriscolaController.LEFT_CARD));
                    BufferedImage cardLeft = images.get(leftCardImageOffset);
                    drawImageOrColor(cardLeft, CARD_DEFAULT_COLOR, handLeftCard.getX(), handLeftCard.getY(), handLeftCard.getWidth(), handLeftCard.getHeight(),
                            handCards.get(BriscolaController.LEFT_CARD).getNumber() + handCards.get(BriscolaController.LEFT_CARD).getSuit().toString());
                }
                if (i == BriscolaController.MIDDLE_CARD && handCards.get(BriscolaController.MIDDLE_CARD) != null) {
                    int middleCardImageOffset = getCardIndex(handCards.get(BriscolaController.MIDDLE_CARD));
                    BufferedImage cardMiddle = images.get(middleCardImageOffset);
                    drawImageOrColor(cardMiddle, CARD_DEFAULT_COLOR, handMiddleCard.getX(), handMiddleCard.getY(), handMiddleCard.getWidth(), handMiddleCard.getHeight(),
                            handCards.get(BriscolaController.MIDDLE_CARD).getNumber() + handCards.get(BriscolaController.MIDDLE_CARD).getSuit().toString());
                }
                if (i == BriscolaController.RIGHT_CARD && handCards.get(BriscolaController.RIGHT_CARD) != null) {
                    int rightCardImageOffset = getCardIndex(handCards.get(BriscolaController.RIGHT_CARD));
                    BufferedImage cardRight = images.get(rightCardImageOffset);
                    drawImageOrColor(cardRight, CARD_DEFAULT_COLOR, handRightCard.getX(), handRightCard.getY(), handRightCard.getWidth(), handRightCard.getHeight(),
                            handCards.get(BriscolaController.RIGHT_CARD).getNumber() + handCards.get(BriscolaController.RIGHT_CARD).getSuit().toString());
                }
            }
        }

        //-------------------SELECTED CARD-------------------

        if (handCards != null && selected != null) {
            drawSelected(selected, selectedColor, SELECTED_STROKE);
        }

        //-------------------OPPONENT VERTICAL CARDS-------------------

        if (handCardsAmount != null && handCardsAmount.get(BriscolaController.PLAYERUP) != null) {
            for (int i = 0; i < handCardsAmount.get(BriscolaController.PLAYERUP); i++) {
                drawImageOrColor(backCard, CARD_DEFAULT_COLOR,
                        playerUp.getX() + playerUp.getWidth() + spaceBetweenCards + (reducedCardWidth + spaceBetweenCards) * i,
                        playerUp.getY(),
                        reducedCardWidth,
                        reducedCardHeight,
                        null);
            }
        }

        //-------------------TABLE VERTICAL CARDS-------------------

        if (tableCards != null) {
            if (tableCards.get(BriscolaController.PLAYERDOWN) != null) {
                int tableDownImageOffset = getCardIndex(tableCards.get(BriscolaController.PLAYERDOWN));
                BufferedImage tableDown = images.get(tableDownImageOffset);
                drawImageOrColor(tableDown, CARD_DEFAULT_COLOR, tablePlayerDown.getX(), tablePlayerDown.getY(), tablePlayerDown.getWidth(), tablePlayerDown.getHeight(),
                        tableCards.get(BriscolaController.PLAYERDOWN).getNumber() + tableCards.get(BriscolaController.PLAYERDOWN).getSuit().toString());
            }
            if (tableCards.get(BriscolaController.PLAYERUP) != null) {
                int tableUpImageOffset = getCardIndex(tableCards.get(BriscolaController.PLAYERUP));
                BufferedImage tableUp = images.get(tableUpImageOffset);
                drawImageOrColor(tableUp, CARD_DEFAULT_COLOR, tablePlayerUp.getX(), tablePlayerUp.getY(), tablePlayerUp.getWidth(), tablePlayerUp.getHeight(),
                        tableCards.get(BriscolaController.PLAYERUP).getNumber() + tableCards.get(BriscolaController.PLAYERUP).getSuit().toString());
            }
        }

        switch (turn) {
            case BriscolaController.PLAYERDOWN:
                drawSelected(tablePlayerDown, TURN_COLOR, SELECTED_STROKE);
                break;
            case BriscolaController.PLAYERUP:
                drawSelected(tablePlayerUp, TURN_COLOR, SELECTED_STROKE);
                break;
            default:
                break;
        }

        //-------------------PLAYERS-------------------

        if (players != null) {
            if (players.get(BriscolaController.PLAYERDOWN) != null) {
                BufferedImage image = images.get(IMG_PLAYERS_OFFSET + players.get(BriscolaController.PLAYERDOWN).getColor());
                drawImageOrColor(image, PLAYERS_DEFAULT_COLOR, playerDown.getX(), playerDown.getY(), playerDown.getWidth(), playerDown.getHeight(), players.get(BriscolaController.PLAYERDOWN).getName());
                drawSelected(playerDown, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(playerDownName, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(obtainedCardDown, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE); //CARTE OTTENUTE
                g2d.setColor(PLAYER_NAME_COLOR);
                g2d.drawString(players.get(BriscolaController.PLAYERDOWN).getName(), playerDownName.getX() + spaceUnderPlayerName, playerDownName.getY() - spaceUnderPlayerName);
            }
            if (players.get(BriscolaController.PLAYERLEFT) != null) {
                BufferedImage image = images.get(IMG_PLAYERS_OFFSET + players.get(BriscolaController.PLAYERLEFT).getColor());
                drawImageOrColor(image, PLAYERS_DEFAULT_COLOR, playerLeft.getX(), playerLeft.getY(), playerLeft.getWidth(), playerLeft.getHeight(), players.get(BriscolaController.PLAYERLEFT).getName());
                drawSelected(playerLeft, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(playerLeftName, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                g2d.setColor(PLAYER_NAME_COLOR);
                g2d.drawString(players.get(BriscolaController.PLAYERLEFT).getName(), playerLeftName.getX() + spaceUnderPlayerName, playerLeftName.getY() - spaceUnderPlayerName);
            }
            if (players.get(BriscolaController.PLAYERRIGHT) != null) {
                BufferedImage image = images.get(IMG_PLAYERS_OFFSET + players.get(BriscolaController.PLAYERRIGHT).getColor());
                drawImageOrColor(image, PLAYERS_DEFAULT_COLOR, playerRight.getX(), playerRight.getY(), playerRight.getWidth(), playerRight.getHeight(), players.get(BriscolaController.PLAYERRIGHT).getName());
                drawSelected(playerRight, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(playerRightName, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                g2d.setColor(PLAYER_NAME_COLOR);
                g2d.drawString(players.get(BriscolaController.PLAYERRIGHT).getName(), playerRightName.getX() + spaceUnderPlayerName, playerRightName.getY() - spaceUnderPlayerName);
            }
            if (players.get(BriscolaController.PLAYERUP) != null) {
                BufferedImage image = images.get(IMG_PLAYERS_OFFSET + players.get(BriscolaController.PLAYERUP).getColor());
                drawImageOrColor(image, PLAYERS_DEFAULT_COLOR, playerUp.getX(), playerUp.getY(), playerUp.getWidth(), playerUp.getHeight(), players.get(BriscolaController.PLAYERUP).getName());
                drawSelected(playerUp, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(playerUpName, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE);
                drawSelected(obtainedCardUp, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE); //CARTE OTTENUTE
                g2d.setColor(PLAYER_NAME_COLOR);
                g2d.drawString(players.get(BriscolaController.PLAYERUP).getName(), playerUpName.getX() + spaceUnderPlayerName, playerUpName.getY() - spaceUnderPlayerName);
            }
            g2d.setColor(DEFAULT_COLOR);
        }

        //-------------------OBTAINED VERTICAL CARDS-------------------

        if (obtainedCards != null) {
            if (obtainedCards.get(BriscolaController.PLAYERDOWN) != null && obtainedCards.get(BriscolaController.PLAYERDOWN)) {
                drawImageOrColor(backCard, CARD_DEFAULT_COLOR, obtainedCardDown.getX(), obtainedCardDown.getY(), obtainedCardDown.getWidth(), obtainedCardDown.getHeight(), null);
            }
            if (obtainedCards.get(BriscolaController.PLAYERUP) != null && obtainedCards.get(BriscolaController.PLAYERUP)) {
                drawImageOrColor(backCard, CARD_DEFAULT_COLOR, obtainedCardUp.getX(), obtainedCardUp.getY(), obtainedCardUp.getWidth(), obtainedCardUp.getHeight(), null);
            }
        }

        //-------------------ORIZZONTAL CARDS-------------------

        g2d.rotate(Math.toRadians(90)); //Ruota gli assi di riferimento.

        //-------------------OBTAINED ORIZZONTAL CARDS-------------------

        if (obtainedCards.get(BriscolaController.PLAYERLEFT) != null && obtainedCards.get(BriscolaController.PLAYERLEFT)) {
            drawImageOrColor(backCard, CARD_DEFAULT_COLOR, obtainedCardLeft.getX(), obtainedCardLeft.getY(), obtainedCardLeft.getWidth(), obtainedCardLeft.getHeight(), null);
        }
        if (obtainedCards.get(BriscolaController.PLAYERRIGHT) != null && obtainedCards.get(BriscolaController.PLAYERRIGHT)) {
            drawImageOrColor(backCard, CARD_DEFAULT_COLOR, obtainedCardRight.getX(), obtainedCardRight.getY(), obtainedCardRight.getWidth(), obtainedCardRight.getHeight(), null);
        }
        if (players != null) {
            if (players.get(BriscolaController.PLAYERLEFT) != null)
                drawSelected(obtainedCardLeft, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE); //Carte ottenute
            if (players.get(BriscolaController.PLAYERRIGHT) != null)
                drawSelected(obtainedCardRight, PLAYER_BORDER_COLOR, PLAYER_BORDER_STROKE); //Carte ottenute
        }

        //-------------------BRISCOLA-------------------

        if (briscola != null) {
            int briscolaIndex = getCardIndex(briscola);
            BufferedImage briscolaImage = images.get(briscolaIndex);
            briscolaElement = new ViewElement(deck.getY() + cardWidth / 2, -(deck.getX() + cardWidth / 2 + cardHeight), cardWidth, cardHeight);
            drawImageOrColor(briscolaImage, CARD_DEFAULT_COLOR, briscolaElement.getX(), briscolaElement.getY(), briscolaElement.getWidth(), briscolaElement.getHeight(),
                    briscola.getNumber() + briscola.getSuit().toString());
        }

        //-------------------TABLE ORIZZONTAL CARDS-------------------

        if (tableCards != null) {
            if (tableCards.get(BriscolaController.PLAYERLEFT) != null) {
                int tableLeftImageOffset = getCardIndex(tableCards.get(BriscolaController.PLAYERLEFT));
                BufferedImage tableLeft = images.get(tableLeftImageOffset);
                drawImageOrColor(tableLeft, CARD_DEFAULT_COLOR, tablePlayerLeft.getX(), tablePlayerLeft.getY(), tablePlayerLeft.getWidth(), tablePlayerLeft.getHeight(),
                        tableCards.get(BriscolaController.PLAYERLEFT).getNumber() + tableCards.get(BriscolaController.PLAYERLEFT).getSuit().toString());
            }
            if (tableCards.get(BriscolaController.PLAYERRIGHT) != null) {
                int tableRightImageOffset = getCardIndex(tableCards.get(BriscolaController.PLAYERRIGHT));
                BufferedImage tableRight = images.get(tableRightImageOffset);
                drawImageOrColor(tableRight, CARD_DEFAULT_COLOR, tablePlayerRight.getX(), tablePlayerRight.getY(), tablePlayerRight.getWidth(), tablePlayerRight.getHeight(),
                        tableCards.get(BriscolaController.PLAYERRIGHT).getNumber() + tableCards.get(BriscolaController.PLAYERRIGHT).getSuit().toString());
            }
        }

        //-------------------OPPONENT ORIZZONTAL CARDS-------------------

        if (handCardsAmount != null) {
            if (handCardsAmount.get(BriscolaController.PLAYERLEFT) != null) {
                for (int i = 0; i < handCardsAmount.get(BriscolaController.PLAYERLEFT); i++) {
                    drawImageOrColor(backCard, CARD_DEFAULT_COLOR,
                            playerLeft.getY() + playerSquareDim + spaceBetweenCards + (reducedCardWidth + spaceBetweenCards) * i,
                            -playerLeft.getX() - reducedCardHeight,
                            reducedCardWidth,
                            reducedCardHeight,
                            null);
                }
            }
            if (handCardsAmount.get(BriscolaController.PLAYERRIGHT) != null) {
                for (int i = 0; i < handCardsAmount.get(BriscolaController.PLAYERRIGHT); i++) {
                    drawImageOrColor(backCard, CARD_DEFAULT_COLOR,
                            playerLeft.getY() + playerSquareDim + spaceBetweenCards + (reducedCardWidth + spaceBetweenCards) * i,
                            -(playerRight.getX() + playerRight.getWidth()),
                            reducedCardWidth,
                            reducedCardHeight,
                            null);
                }
            }
        }

        switch (turn) {
            case BriscolaController.PLAYERLEFT:
                drawSelected(tablePlayerLeft, TURN_COLOR, SELECTED_STROKE);
                break;
            case BriscolaController.PLAYERRIGHT:
                drawSelected(tablePlayerRight, TURN_COLOR, SELECTED_STROKE);
                break;
            default:
                break;
        }

        g2d.rotate(Math.toRadians(-90));
        //-------------------END ORIZZONTAL CARDS-------------------

        //-------------------DECK-------------------
        if (deckVisible)
            drawImageOrColor(backCard, CARD_DEFAULT_COLOR, deck.getX(), deck.getY(), deck.getWidth(), deck.getHeight(), null);
        //-------------------TEAMMATES CARDS-------------------
        if (teammateCards != null && teammateCards.size() == 3) { //Visualizza carte avversario solo all'ultima pescata.
            int augmentedCardHeight = (int) (handCardsHeight * 1.4);
            int augmentedCardWidth = (int) (handCardsWidth * 1.4);
            int border = augmentedCardHeight / 5;
            int teammateZoneHeight = augmentedCardHeight + border;
            int teammateZoneWidth = augmentedCardWidth * 3 + spaceBetweenCards * 2 + border; //calcola la distanza orizzontale necessaria per centrare il pannello rispetto alla larghezza della schermata e la divido per 2

            int teammateZoneX = (width - teammateZoneWidth) / 2;
            int teammateZoneY = (height - teammateZoneHeight) / 2;
            int teammateCardsX = teammateZoneX + teammateZoneWidth / 2 - ((int) (augmentedCardWidth * 1.5) + spaceBetweenCards);
            int teammateCardsY = teammateZoneY + teammateZoneHeight / 2 - augmentedCardHeight / 2;
            ViewElement teammateCardsZone = new ViewElement(teammateZoneX, teammateZoneY, teammateZoneWidth, teammateZoneHeight);
            closeTeamWindowButton = new ViewElement(teammateZoneX, teammateZoneY, buttonSide, buttonSide);
            g2d.setColor(TEAMMATECARDS_BACKGROUND_COLOR);
            g2d.fillRect(teammateCardsZone.getX(), teammateCardsZone.getY(), teammateCardsZone.getWidth(), teammateCardsZone.getHeight());
            for (int i = 0; i < teammateCards.size(); i++) {
                if (teammateCards.get(i) != null) {
                    int cardImageOffset = getCardIndex(teammateCards.get(i));
                    BufferedImage cardImage = images.get(cardImageOffset);
                    ViewElement teammateCard = new ViewElement(teammateCardsX + (augmentedCardWidth + spaceBetweenCards) * i, teammateCardsY, augmentedCardWidth, augmentedCardHeight);
                    drawImageOrColor(cardImage, CARD_DEFAULT_COLOR, teammateCard.getX(), teammateCard.getY(), teammateCard.getWidth(), teammateCard.getHeight(),
                            teammateCards.get(i).getNumber() + teammateCards.get(i).getSuit().toString());
                }
            }
            g2d.setColor(closeTeamWindowButtonColor);
            g2d.setStroke(new BasicStroke(5));
            int margin = buttonSide / 4; //distanza tra bordo e croce;
            g2d.drawLine(closeTeamWindowButton.getX() + margin, closeTeamWindowButton.getY() + margin, closeTeamWindowButton.getX() + 3 * margin, closeTeamWindowButton.getY() + 3 * margin);
            g2d.drawLine(closeTeamWindowButton.getX() + 3 * margin, closeTeamWindowButton.getY() + margin, closeTeamWindowButton.getX() + margin, closeTeamWindowButton.getY() + 3 * margin);
            g2d.setColor(DEFAULT_COLOR);
        }
        //-------------------END GAME-------------------
        if (isWinner != -1) {
            BufferedImage image = images.get(IMG_ENDGAME_OFFSET + isWinner);
            String string = null;
            if (image == null) {
                switch (isWinner) {
                    case BriscolaController.WINNER:
                        string = WINNER_STRING;
                        break;
                    case BriscolaController.LOSER:
                        string = LOSER_STRING;
                        break;
                    case BriscolaController.DRAW:
                        string = DRAW_STRING;
                        break;
                    default:
                        break;
                }
            }
            drawImageOrColor(image, ENDGAME_BACKGROUND_COLOR, endgame.getX(), endgame.getY(), endgame.getWidth(), endgame.getHeight(), string);
        }
    }

    /**
     * Disegna un elemento selezionato con il colore e il tratto specificato.
     *
     * @param element L'elemento da disegnare.
     * @param color Colore del bordo.
     * @param stroke Tipo di tratto da applicare.
     */
    private void drawSelected(ViewElement element, Color color, Stroke stroke) {
        g2d.setColor(color);
        g2d.setStroke(stroke);
        int elHeight = element.getHeight();
        int elY = element.getY();
        if (elHeight < 0) {
            elHeight = -elHeight;
            elY = elY - elHeight;
        }
        g2d.drawRect(element.getX(), elY, element.getWidth(), elHeight);
        g2d.setColor(DEFAULT_COLOR);
    }

    /**
     * Riempie la zona selezionata disegnando un rettangolo con i parametri dati.
     *
     * @param x Posizione orizzontale.
     * @param y Posizione verticale.
     * @param width Larghezza del rettangolo.
     * @param height Altezza del rettangolo.
     * @param color Colore di riempimento.
     * @param string Testo visualizzato all'interno del rettangolo.
     */
    private void fillSelected(int x, int y, int width, int height, Color color, String string) {
        g2d.setColor(color);
        int elHeight = height;
        int elY = y;
        if (elHeight < 0) {
            elHeight = -elHeight;
            elY = elY - elHeight;
        }
        g2d.fillRect(x, elY, width, elHeight);
        if (string != null) {
            if (color == Color.BLACK) g2d.setColor(Color.WHITE);
            else g2d.setColor(Color.BLACK);
            g2d.drawString(string, x, elY + elHeight / 2);
        }
        g2d.setColor(DEFAULT_COLOR);
    }

    /**
     * Disegna un'immagine alla posizione stabilita. Se non è presente, disegna un rettangolo sostitutivo con un'eventuale stringa.
     *
     * @param image Immagine da disegnare.
     * @param color Colore di sfondo del rettangolo.
     * @param x Posizione orizzontale dell'immagine/rettangolo.
     * @param y Posizione verticale dell'immagine/rettangolo.
     * @param width Larghezza dell'immagine/rettangolo.
     * @param height Altezza dell'immagine/rettangolo.
     * @param string Testo visualizzato nel rettangolo.
     */
    private void drawImageOrColor(BufferedImage image, Color color, int x, int y, int width, int height, String string) {
        if (image != null) {
            g2d.drawImage(image, x, y, width, height, null);
        } else {
            fillSelected(x, y, width, height, color, string);
        }
    }

    /*
     *
     *-------------------END PAINT-------------------
     *
     *
     */

    /**
     * Aggiunge un listener per le azioni a questo oggetto.
     *
     * @param listener Il listener da aggiungere.
     */
    public void addActionListener(BriscolaView listener) {
        this.listeners.add(listener);
    }

    /**
     * Invia un evento a tutti i listener registrati.
     *
     * @param viewEvent L'evento da inviare.
     */
    public void fireAction(ViewEvent viewEvent) {
        if (listeners.size() != 0) {
            for (BriscolaView listener : listeners)
                new Thread(() -> {
                    listener.actionPerformed(viewEvent);
                }).start();
        }
    }

    /**
     * Restituisce l'indice dell'immagine nell'array delle carte.
     *
     * @param card La carta per cui trovare l'indice.
     * @return L'indice dell'immagine della carta.
     */
    private int getCardIndex(Card card) {
        return card.getSuit().getValue() * 10 + card.getNumber() - 1; //perche' l'array parte da 0
    }

    //-------------------SETTERS-------------------

    /**
     * Imposta la briscola e ricalcola la visualizzazione.
     *
     * @param briscola La carta di briscola.
     */
    public void setBriscola(Card briscola) {
        this.briscola = briscola;
        repaint();
    }

    /**
     * Imposta le carte in mano e ricalcola la visualizzazione.
     *
     * @param handCards L'elenco delle carte in mano.
     */
    public void setHandCards(ArrayList<Card> handCards) {
        if (handCards.size() == 3) {
            this.handCards = handCards;
            repaint();
        }
    }

    /**
     * Imposta le carte sul tavolo e ricalcola la visualizzazione.
     *
     * @param tableCards L'elenco delle carte sul tavolo.
     */
    public void setTableCards(ArrayList<Card> tableCards) {
        if (tableCards.size() == 4) {
            this.tableCards = tableCards;
            repaint();
        }
    }

    /**
     * Imposta i giocatori e ricalcola la visualizzazione.
     *
     * @param players L'elenco dei giocatori.
     */
    public void setPlayers(ArrayList<ViewPlayer> players) {
        if (players.size() == 4) {
            this.players = players;
            repaint();
        }
    }

    /**
     * Imposta la quantità di carte in mano per ciascun giocatore e ricalcola la visualizzazione.
     *
     * @param handCardsAmount L'elenco delle quantità di carte per ciascun giocatore.
     */
    public void setHandCardsAmount(ArrayList<Integer> handCardsAmount) {
        if (handCardsAmount.size() == 4) {
            this.handCardsAmount = handCardsAmount;
            repaint();
        }
    }

    /**
     * Imposta le carte ottenute dai giocatori e ricalcola la visualizzazione.
     *
     * @param obtainedCards L'elenco delle carte ottenute.
     */
    public void setObtainedCards(ArrayList<Boolean> obtainedCards) {
        this.obtainedCards = obtainedCards;
        repaint();
    }

    /**
     * Mostra le carte del compagno nella mano e ricalcola la visualizzazione.
     *
     * @param teammateCards L'elenco delle carte del compagno.
     */
    public void showTeammateCards(ArrayList<Card> teammateCards) {
        this.teammateCards = teammateCards;
        repaint();
    }

    /**
     * Mostra un messaggio e ricalcola la visualizzazione.
     *
     * @param message Il messaggio da visualizzare.
     */
    public void showMessage(String message) {
        this.message = message;
        repaint();
    }

    /**
     * Imposta la visibilità del mazzo e ricalcola la visualizzazione.
     *
     * @param visibility Indica se il mazzo deve essere visibile o meno.
     */
    public void setDeckVisible(boolean visibility) {
        this.deckVisible = visibility;
        repaint();
    }

    /**
     * Imposta il turno attuale e ricalcola la visualizzazione.
     *
     * @param turn Il turno attuale.
     */
    public void setTurn(int turn) {
        this.turn = turn;
        repaint();
    }

    /**
     * Imposta il vincitore e ricalcola la visualizzazione.
     *
     * @param isWinner Indica se il giocatore è il vincitore (1) o meno (0).
     */
    public void setWinner(int isWinner) {
        this.isWinner = isWinner;
        repaint();
    }

    /**
     * Seleziona un elemento e ricalcola la visualizzazione.
     *
     * @param selected L'elemento selezionato.
     * @param color Il colore da usare per la selezione.
     */
    private void setSelected(ViewElement selected, Color color) {
        this.selected = selected;
        this.selectedColor = color;
        repaint();
    }

    //-------------------MOUSE LISTENER-------------------

    /**
     * Gestisce il clic del mouse su un elemento.
     *
     * @param e Evento di clic del mouse.
     */
    @Override
    public void mouseClicked(MouseEvent e) {
    }

    /**
     * Gestisce l'ingresso del mouse su un elemento.
     *
     * @param e Evento di ingresso del mouse.
     */
    @Override
    public void mouseEntered(MouseEvent e) {
    }

    /**
     * Gestisce l'uscita del mouse da un elemento.
     *
     * @param e Evento di uscita del mouse.
     */
    @Override
    public void mouseExited(MouseEvent e) {
        setSelected(null, null);
    }

    /**
     * Gestisce la pressione del mouse su un elemento.
     *
     * @param e Evento di pressione del mouse.
     */
    @Override
    public void mousePressed(MouseEvent e) {
        select(e.getX(), e.getY(), PRESSED_CARD_COLOR);
    }

    /**
     * Gestisce il movimento del mouse su un elemento.
     *
     * @param e Evento di movimento del mouse.
     */
    @Override
    public void mouseMoved(MouseEvent e) {
        select(e.getX(), e.getY(), OVER_CARD_COLOR);
    }

    /**
     * Gestisce il trascinamento del mouse su un elemento.
     *
     * @param e Evento di trascinamento del mouse.
     */
    @Override
    public void mouseDragged(MouseEvent e) {
        select(e.getX(), e.getY(), PRESSED_CARD_COLOR);
    }

    /**
     * Gestisce il rilascio del mouse su un elemento.
     *
     * @param e Evento di rilascio del mouse.
     */
    @Override
    public void mouseReleased(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        if (teammateCards != null) { //Selezionata chiusura finestra di visualizzazione carte compagno
            if (closeTeamWindowButton.contains(x, y)) {
                teammateCards = null;
                repaint();
            }
        } else if (handCards != null && turn == BriscolaController.PLAYERDOWN) {
            if (handCards.get(BriscolaController.LEFT_CARD) != null && handLeftCard != null && handLeftCard.contains(x, y)) {
                fireAction(new ViewEvent(BriscolaController.CARD_SELECTED_PROPERTY, String.valueOf(BriscolaController.LEFT_CARD)));
            } else if (handCards.get(BriscolaController.MIDDLE_CARD) != null && handMiddleCard != null && handMiddleCard.contains(x, y)) {
                fireAction(new ViewEvent(BriscolaController.CARD_SELECTED_PROPERTY, String.valueOf(BriscolaController.MIDDLE_CARD)));
            } else if (handCards.get(BriscolaController.RIGHT_CARD) != null && handRightCard != null && handRightCard.contains(x, y)) {
                fireAction(new ViewEvent(BriscolaController.CARD_SELECTED_PROPERTY, String.valueOf(BriscolaController.RIGHT_CARD)));
            }
        }
        setSelected(null, null);
    }

    /**
     * Se è presente un elemento selezionabile nelle coordinate indicate, lo seleziona con il colore dato.
     *
     * @param x Posizione orizzontale del mouse.
     * @param y Posizione verticale del mouse.
     * @param color Colore di selezione.
     */
    private void select(int x, int y, Color color) {
        if (teammateCards != null) {
            if (closeTeamWindowButton.contains(x, y)) {
                closeTeamWindowButtonColor = CROSS_SELECTED_COLOR;
                repaint();
            } else {
                closeTeamWindowButtonColor = CROSS_DEFAULT_COLOR;
                repaint();
            }
        } else if (handCards != null && turn == BriscolaController.PLAYERDOWN) {
            if (handCards.size() < 3) {
                System.out.println("HAND CARD SIZE: " + handCards.size());
                return;
            }
            if (handCards.get(BriscolaController.LEFT_CARD) != null && handLeftCard != null && handLeftCard.contains(x, y)) {
                setSelected(handLeftCard, color);
            } else if (handCards.get(BriscolaController.MIDDLE_CARD) != null && handMiddleCard != null && handMiddleCard.contains(x, y)) {
                setSelected(handMiddleCard, color);
            } else if (handCards.get(BriscolaController.RIGHT_CARD) != null && handRightCard != null && handRightCard.contains(x, y)) {
                setSelected(handRightCard, color);
            }
        } else {
            setSelected(null, null);
            closeTeamWindowButtonColor = CROSS_DEFAULT_COLOR;
            repaint();
        }
    }

}
