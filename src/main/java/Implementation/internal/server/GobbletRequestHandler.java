package implementation.internal.server;

import java.util.Arrays;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.Strictness;

import java.lang.reflect.Type;

import implementation.internal.server.internal.HttpRequest;
import implementation.internal.server.internal.RequestHandler;

public class GobbletRequestHandler implements RequestHandler {

    // All players share the same player list and waiting queue.
    private static final PlayerManager playerManager = new PlayerManager();
    private static final GameManager gameManager = new GameManager(playerManager);

    // We use Gson to read JSON requests and write JSON replies.
    // Strict catches mistakes like missing quotes around "registration".
    private static final Gson gson = new GsonBuilder()
        .setStrictness(Strictness.STRICT).create();

    // Each client has its own handler, so it keeps its own player ID.
    private final Lock lock = new ReentrantLock();
    private String playerId;

    @Override
    public String handleRequest(HttpRequest request) {
        String uri = request.getUri();
        HttpRequest.Method method = request.getMethod();

        // Let the client check if the server is running before signing up.
        if (method == HttpRequest.Method.GET && uri.equals("/ping")) {
            return "OK";
        }

        if (method == HttpRequest.Method.GET && uri.equals("/json-response-test")) {
            return "{\"error\":\"Register first.\"}";
        }

        // Check both the request method and the path.
        boolean register = method == HttpRequest.Method.POST && uri.equals("/register");
        boolean join = method == HttpRequest.Method.GET && uri.equals("/join");
        boolean check = method == HttpRequest.Method.GET && uri.equals("/pair");
        boolean quit = method == HttpRequest.Method.POST && uri.equals("/quit");

        boolean movement = method == HttpRequest.Method.POST && uri.equals("/session/piece-place");
        boolean update = method == HttpRequest.Method.GET && uri.equals("/session/update");
        // HttpWebServer sends a 404 if we return null.
        if (!register && !join && !check && !quit && !movement && !update) {
            return null;
        }

        // The client uses the same session ID for each request.
        String sessionId = request.getHeader("x-session-id");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            return "{\"error\":\"Missing x-session-id.\"}";
        }

        // Handle one request at a time from this client.
        lock.lock();

        try {
            if (register) {
                return registerPlayer(request);
            }

            if (playerId == null) {
                return "{\"error\":\"Register first.\"}";
            }

            // Clear the player ID so the client can register again after quitting.
            if (quit) {
                gameManager.disconnectPlayer(playerId);
                playerId = null;
                return "{\"connection\":false}";
            }

            // Only /join adds the player to the queue. /pair just checks their status.
            if (join) {
                gameManager.joinGame(playerId);
            }

            if(movement) {
                return placementSubmissionProcessing(request);
            }

            if(update) {
                return gameManager.getSession(playerId).getUpdate();
            }

            if (gameManager.isWaiting(playerId)) {
                return "{\"pair\":false,\"status\":\"WAITING\"}";
            }

            if (gameManager.isPaired(playerId)) {
                return "{\"pair\":true}";
            }

            // The player is registered but isn't waiting or playing.
            return "{\"pair\":false,\"status\":\"IDLE\"}";

        } finally {
            lock.unlock();
        }
    }

    private String placementSubmissionProcessing(HttpRequest request) {

        String type = request.getHeader("content-type");

        if (type == null ||
                !type.split(";", 2)[0].trim().equalsIgnoreCase("application/json")) {
            return registrationError("Send application/json.");
        }

        try {
            // Read the JSON so we can get the player's name from "registration".
            JsonObject data = gson.fromJson(request.getBody(), JsonObject.class);

            if (data == null) {
                return "{\"attempt\":false,\"reason\":\"No information was given.\"}";
            }

            String id = data.get("id").getAsString();
            String option = data.get("option").getAsString(); 

            String piece = data.get("piece").getAsString();

            String raw = data.get("coordinate").getAsString();
            int[] coordinate = new int[] {Integer.parseInt(raw.split(",")[0]), Integer.parseInt(raw.split(",")[1])};

            return gameManager.getSession(playerId).interaction(id, piece, coordinate, option); 

        } catch (JsonParseException error) {
            return registrationError("Invalid JSON.");

        } catch (IllegalArgumentException error) {
            return registrationError(error.getMessage());
        }
    }

    private String registerPlayer(HttpRequest request) {
        // Don't let the same client register twice.
        if (playerId != null) {
            return registrationError("Already registered.");
        }

        String type = request.getHeader("content-type");

        // Only check the part before the semicolon in "application/json; charset=UTF-8".
        if (type == null ||
                !type.split(";", 2)[0].trim().equalsIgnoreCase("application/json")) {
            return registrationError("Send application/json.");
        }

        try {
            // Read the JSON so we can get the player's name from "registration".
            JsonObject data = gson.fromJson(request.getBody(), JsonObject.class);

            if (data == null || !data.has("registration")) {
                return registrationError("Please enter a name.");
            }

            JsonElement name = data.get("registration");

            // A number like 123 is valid JSON, but we need a string for the name.
            // Without this check, getAsString() would turn 123 into "123".
            if (!name.isJsonPrimitive() || !name.getAsJsonPrimitive().isString()) {
                return registrationError("The name must be a string.");
            }

            // PlayerManager checks for blank names and duplicates.
            playerId = playerManager.registerPlayer(name.getAsString());

            // Send the new player ID back to the client.
            JsonObject response = new JsonObject();
            response.addProperty("registered", true);
            response.addProperty("assignment", playerId);

            return gson.toJson(response);

        } catch (JsonParseException error) {
            return registrationError("Invalid JSON.");

        } catch (IllegalArgumentException error) {
            return registrationError(error.getMessage());
        }
    }

    // Tell the client why registration failed.
    private String registrationError(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("registered", false);
        response.addProperty("error", message);

        // Gson handles any quotes or line breaks in the error message.
        return gson.toJson(response);
    }
    
    JsonDeserializer<int[]> deserializer = (JsonElement json, Type typeOfT, JsonDeserializationContext context) -> {
    if (json.isJsonArray()) {
        JsonArray jsonArray = json.getAsJsonArray();
        int[] result = new int[jsonArray.size()];
        for (int i = 0; i < jsonArray.size(); i++) {
            JsonElement elem = jsonArray.get(i);
            result[i] = elem.isJsonNull() ? 0 : elem.getAsInt();
        }
        return result;
    }
    return new int[0];
};
}