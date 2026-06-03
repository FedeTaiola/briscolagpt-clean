package it.unibs.briscolagpt.model;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class ChatGPTClient {
    private static final String API_URL = "https://api.openai.com/v1/chat/completions";
    private static final String API_KEY = System.getenv("OPENAI_API_KEY") != null ? System.getenv("OPENAI_API_KEY") : "YOUR_OPENAI_API_KEY_HERE";

    private final OkHttpClient client;
    private final List<JSONObject> conversation;

    /**
     * Costruttore della classe ChatGPTClient.
     * Inizializza un client OkHttp e una lista di conversazione vuota.
     */
    public ChatGPTClient() {
        this.client = new OkHttpClient();
        this.conversation = new ArrayList<>();
    }

    /**
     * Ottiene la migliore carta da giocare per la mano data, in base alla conversazione con l'API di ChatGPT.
     *
     * @param hand La mano del giocatore (lista di carte).
     * @param playedCards Le carte già giocate durante la partita.
     * @param opponentCards Le carte giocate dall'avversario.
     * @param trumpSuit Il seme di Briscola.
     * @param isFirstPlayer Indica se il giocatore è il primo a giocare.
     * @return La carta migliore da giocare come stringa (es. "10 di Bastoni").
     * @throws IOException Se c'è un errore nella comunicazione con l'API OpenAI.
     */
    public String getBestCardToPlay(ArrayList<Card> hand, ArrayList<Card> playedCards, ArrayList<Card> opponentCards, String trumpSuit, boolean isFirstPlayer) throws IOException {
        // Crea il messaggio utente
        String userMessage = buildPrompt(hand, playedCards, opponentCards, trumpSuit, isFirstPlayer);

        // Aggiunge il messaggio utente alla conversazione
        conversation.add(buildMessage("user", userMessage));

        // Prepara il payload
        JSONObject payload = new JSONObject();
        payload.put("model", "gpt-4");
        payload.put("messages", new JSONArray(conversation));
        payload.put("max_tokens", 50);

        // Crea la richiesta
        RequestBody body = RequestBody.create(
                payload.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer " + API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        System.out.println("DEBUG - Payload sent: " + payload.toString());

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                System.err.println("HTTP error: " + response.code() + " - " + response.message());
                System.err.println("Response details: " + response.body().string());
                throw new IOException("Unexpected code " + response);
            }

            String responseBody = response.body().string();
            System.out.println("DEBUG - API Response: " + responseBody);

            JSONObject jsonResponse = new JSONObject(responseBody);
            String botResponse = jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                    .trim();

            // 📌 VALIDAZIONE DELLA RISPOSTA
            if (!botResponse.matches("\\d+ di [a-zA-Z]+")) {
                throw new IllegalArgumentException("Invalid card format: " + botResponse);
            }

            conversation.add(buildMessage("assistant", botResponse));

            return botResponse;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IOException("Error when communicating with OpenAI API: " + e.getMessage());
        }
    }

    /**
     * Crea un messaggio JSON con il ruolo e il contenuto specificato.
     *
     * @param role Il ruolo del mittente del messaggio (ad esempio, "user" o "assistant").
     * @param content Il contenuto del messaggio.
     * @return Un oggetto JSONObject che rappresenta il messaggio.
     */
    private JSONObject buildMessage(String role, String content) {
        JSONObject message = new JSONObject();
        message.put("role", role);
        message.put("content", content);
        return message;
    }

    /**
     * Costruisce il prompt da inviare a ChatGPT in base alla mano, alle carte giocate, alle carte dell'avversario e al seme di Briscola.
     *
     * @param hand La mano del giocatore.
     * @param playedCards Le carte giocate durante la partita.
     * @param opponentCards Le carte giocate dall'avversario.
     * @param trumpSuit Il seme di Briscola.
     * @param isFirstPlayer Indica se il giocatore è il primo a giocare.
     * @return Una stringa che rappresenta il prompt per ChatGPT.
     */
    private String buildPrompt(ArrayList<Card> hand, ArrayList<Card> playedCards, ArrayList<Card> opponentCards, String trumpSuit, boolean isFirstPlayer) {
        List<Card> validHand = hand == null ? new ArrayList<>() : hand.stream().filter(Objects::nonNull).toList();
        List<Card> validPlayedCards = playedCards == null ? new ArrayList<>() : playedCards.stream().filter(Objects::nonNull).toList();
        List<Card> validOpponentCards = opponentCards == null ? new ArrayList<>() : opponentCards.stream().filter(Objects::nonNull).toList();

        String handText = validHand.isEmpty()
                ? "Nessuna carta in mano"
                : validHand.stream()
                .map(card -> String.format(
                        "%d di %s (Punti: %d, Briscola: %s)",
                        card.getNumber(),
                        card.getSuit(),
                        card.getPoints(),
                        card.getSuit().toString().equalsIgnoreCase(trumpSuit) ? "Sì" : "No"
                ))
                .collect(Collectors.joining(", "));

        String playedText = validPlayedCards.isEmpty()
                ? "Nessuna carta giocata"
                : validPlayedCards.stream()
                .map(card -> String.format(
                        "%d di %s (Punti: %d, Briscola: %s)",
                        card.getNumber(),
                        card.getSuit(),
                        card.getPoints(),
                        card.getSuit().toString().equalsIgnoreCase(trumpSuit) ? "Sì" : "No"
                ))
                .collect(Collectors.joining(", "));

        String opponentText = validOpponentCards.isEmpty()
                ? "Nessuna carta dell'avversario conosciuta"
                : validOpponentCards.stream()
                .map(card -> String.format(
                        "%d di %s (Punti: %d, Briscola: %s)",
                        card.getNumber(),
                        card.getSuit(),
                        card.getPoints(),
                        card.getSuit().toString().equalsIgnoreCase(trumpSuit) ? "Sì" : "No"
                ))
                .collect(Collectors.joining(", "));

        return String.format(
                "Sei un esperto giocatore di Briscola, uno dei giochi di carte più popolari in Italia. " +
                        "Il tuo obiettivo è **raggiungere almeno 60 punti entro la fine della partita** giocando in modo strategico.\n\n" +

                        "### 📚 Regole Fondamentali della Briscola:\n" +
                        "- Il seme della Briscola è: **%s**.\n" +
                        "- Una carta di Briscola batte qualsiasi carta di un altro seme.\n" +
                        "- Tra le carte dello stesso seme, vince quella con il valore numerico più alto.\n" +
                        "- I punti sono assegnati come segue:\n" +
                        "   • Asso (1) → 11 punti\n" +
                        "   • Tre (3) → 10 punti\n" +
                        "   • Re (10) → 4 punti\n" +
                        "   • Cavallo (9) → 3 punti\n" +
                        "   • Fante (8) → 2 punti\n" +
                        "   • Le altre carte (2, 4-7) → 0 punti\n\n" +

                        "### 🃏 **Regole di Gioco (Ordine di Priorità):**\n" +

                        "1️⃣ **Se la carta sul tavolo è una Briscola (seme vincente):**\n" +
                        "- Se hai una carta inutile (senza punti), giocala.\n" +
                        "- Altrimenti, se hai una carta con punti (es. Asso, Tre, Re, Cavallo, Fante), giocala.\n" +
                        "- Altrimenti, se hai una Briscola di basso valore, giocala.\n" +
                        "- Altrimenti, se hai una carta di alto valore, giocala.\n" +
                        "- Altrimenti, gioca una Briscola qualsiasi.\n" +
                        "- Se nessuna delle precedenti è valida, gioca una carta casuale.\n\n" +

                        "2️⃣ **Se la carta sul tavolo vale 2, 3 o 4 punti (non è Briscola):**\n" +
                        "- Se puoi 'strozzare' (giocare una carta che batte quella sul tavolo), fallo.\n" +
                        "- Altrimenti, se hai una Briscola di basso valore, giocala.\n" +
                        "- Altrimenti, se hai una carta inutile, giocala.\n" +
                        "- Altrimenti, se hai una carta con punti, giocala.\n" +
                        "- Altrimenti, se hai una carta di alto valore, giocala.\n" +
                        "- Altrimenti, gioca una Briscola qualsiasi.\n" +
                        "- Se nessuna delle precedenti è valida, gioca una carta casuale.\n\n" +

                        "3️⃣ **Se la carta sul tavolo è un Tre (10 punti) ma non è Briscola:**\n" +
                        "- Se puoi 'strozzare' (giocare una carta che batte quella sul tavolo), fallo.\n" +
                        "- Altrimenti, se hai una Briscola di basso valore, giocala.\n" +
                        "- Altrimenti, gioca una Briscola qualsiasi.\n" +
                        "- Altrimenti, se hai una carta inutile, giocala.\n" +
                        "- Altrimenti, se hai una carta con punti, giocala.\n" +
                        "- Altrimenti, se hai una carta di alto valore, giocala.\n" +
                        "- Se nessuna delle precedenti è valida, gioca una carta casuale.\n\n" +

                        "4️⃣ **Se la carta sul tavolo è un Asso (11 punti) ma non è Briscola:**\n" +
                        "- Se hai una Briscola di basso valore, giocala.\n" +
                        "- Altrimenti, gioca una Briscola qualsiasi.\n" +
                        "- Altrimenti, se hai una carta inutile, giocala.\n" +
                        "- Altrimenti, se hai una carta con punti, giocala.\n" +
                        "- Altrimenti, se hai una carta di alto valore, giocala.\n" +
                        "- Se nessuna delle precedenti è valida, gioca una carta casuale.\n\n" +

                        "5️⃣ **Se la carta sul tavolo è una carta senza punti (liscio) e non è Briscola:**\n" +
                        "- Se puoi 'strozzare' (giocare una carta che batte quella sul tavolo), fallo.\n" +
                        "- Altrimenti, se hai una carta inutile, giocala.\n" +
                        "- Altrimenti, se hai una carta con punti, giocala.\n" +
                        "- Altrimenti, se hai una Briscola di basso valore, giocala.\n" +
                        "- Altrimenti, se hai una carta di alto valore, giocala.\n" +
                        "- Altrimenti, gioca una Briscola qualsiasi.\n" +
                        "- Se nessuna delle precedenti è valida, gioca una carta casuale.\n\n" +

                        "### 🎯 **Situazione Attuale:**\n" +
                        "- Stai giocando per %s.\n" +
                        "- Carta giocata dall'avversario: **%s**.\n" +
                        "- Le tue carte disponibili sono: **%s**.\n" +
                        "- Carte conosciute dell'avversario: **%s**.\n\n" +

                        "### 🃏 **Obiettivo della Mano:**\n" +
                        "Devi scegliere **una carta tra le seguenti**: %s.\n" +
                        "La tua scelta deve rispettare rigorosamente le regole indicate sopra.\n\n" +
                        "**Rispondi esclusivamente con il nome della carta esatta, ad esempio: '10 di Bastoni'.**"
                , trumpSuit
                , isFirstPlayer ? "primo" : "secondo"
                , playedText
                , handText
                , opponentText
                , handText
        );
    }

    /**
     * Pulisce la conversazione corrente.
     * Resetta la lista dei messaggi della conversazione.
     */
    public void clearConversation() {
        conversation.clear();
    }
}
