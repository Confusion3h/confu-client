package me.eldodebug.confu.special;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Session;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

public final class Carpyy {

    public static final UUID UUID_CARPYY = UUID.fromString("d5bd7203-10e9-4ca6-98c1-31113a710f6e");

    // Local testing only. A valid confu.carpyy.testUuid replaces the crown and login target.
    // Set confu.carpyy.skipVerify=true as well to bypass HTTPS after the UUID and token checks.
    private static final UUID TEST_UUID = parseTestUuid();
    private static final UUID TARGET_UUID = TEST_UUID == null ? UUID_CARPYY : TEST_UUID;
    private static final String PROFILE_ID = TARGET_UUID.toString().replace("-", "");
    private static volatile Verification verification;

    private Carpyy() {}

    public static boolean isUuid(UUID uuid) {
        return TARGET_UUID.equals(uuid);
    }

    public static boolean verifiedLocal() {
        Verification current = verification;
        return current != null && current.session == MinecraftClient.getInstance().getSession() && current.verified;
    }

    /** Called on the client thread. Each Session instance gets at most one attempt. */
    public static void startVerify() {
        Session session = MinecraftClient.getInstance().getSession();
        if (session == null || (verification != null && verification.session == session)) {
            return;
        }

        Verification attempt = new Verification(session);
        verification = attempt;
        if (!isUuid(session.getUuidOrNull())) {
            return;
        }

        String token = session.getAccessToken();
        if (token == null || token.trim().isEmpty() || "0".equals(token.trim())) {
            return;
        }
        if (TEST_UUID != null && Boolean.getBoolean("confu.carpyy.skipVerify")) {
            attempt.verified = true;
            return;
        }

        Thread worker = new Thread(() -> attempt.verified = checkProfile(token), "Confu profile verification");
        worker.setDaemon(true);
        worker.start();
    }

    private static boolean checkProfile(String token) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL("https://api.minecraftservices.com/minecraft/profile").openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("Authorization", "Bearer " + token);
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                return false;
            }
            try (InputStreamReader reader = new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8)) {
                JsonElement id = JsonParser.parseReader(reader).getAsJsonObject().get("id");
                return id != null && id.isJsonPrimitive() && id.getAsJsonPrimitive().isString()
                        && PROFILE_ID.equalsIgnoreCase(id.getAsString());
            }
        } catch (IOException | RuntimeException ignored) {
            return false;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static UUID parseTestUuid() {
        String value = System.getProperty("confu.carpyy.testUuid", "");
        try {
            UUID uuid = UUID.fromString(value);
            return uuid.toString().equalsIgnoreCase(value) ? uuid : null;
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static final class Verification {
        private final Session session;
        private volatile boolean verified;

        private Verification(Session session) {
            this.session = session;
        }
    }
}
