package me.liwk.karhu.antivpn;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Lookup against the IP2Location.io API (https://www.ip2location.io).
 * Without a key it allows 1,000 lookups a day, a free key allows 50,000 a month.
 * On the free plan is_proxy covers public proxies, web proxies and Tor exit nodes.
 * VPN, data center and residential proxy detection need a paid plan.
 */
public final class IP2LocationIO {

    private IP2LocationIO() {
    }

    /**
     * Blocking lookup, must never be called from the main thread.
     *
     * @param key an optional API key, empty for none
     * @return whether the address is flagged as a proxy, or null when the API gave no answer
     */
    public static Boolean isProxy(String address, String key) throws IOException {
        HttpURLConnection request = (HttpURLConnection) new URL("https://api.ip2location.io/?ip="
                + URLEncoder.encode(address, "UTF-8")).openConnection();
        request.setRequestProperty("User-Agent", "KarhuAC");
        if (key != null && !key.isEmpty()) {
            request.setRequestProperty("Authorization", "Bearer " + key);
        }
        request.setConnectTimeout(3000);
        request.setReadTimeout(4000);

        if (request.getResponseCode() != HttpURLConnection.HTTP_OK) {
            return null;
        }

        try (InputStreamReader reader = new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8)) {
            return parse(new JsonParser().parse(reader).getAsJsonObject());
        }
    }

    static Boolean parse(JsonObject data) {
        if (data.has("error")) {
            return null;
        }

        JsonElement value = data.get("is_proxy");
        if (value == null || !value.isJsonPrimitive()) {
            return null;
        }

        return value.getAsBoolean();
    }
}
