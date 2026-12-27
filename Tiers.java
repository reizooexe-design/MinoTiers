package com.minotiers;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Tiers implements ClientModInitializer {
    private static final String URL = "https://minotiers.apps.bot-hosting.cloud/api/rankings?mode=overall";
    private static final List<String> ORDER = List.of("HT1", "MT1", "LT1", "HT2", "MT2", "LT2", "HT3", "MT3", "LT3",
            "HT4", "MT4", "LT4", "HT5", "MT5", "LT5");
    private static volatile Map<String, String> best = Map.of();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    @Override
    public void onInitializeClient() {
        // يحدّث الرتب من الموقع كل دقيقة بدون ما يعلّق اللعبة
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "minotiers");
            t.setDaemon(true);
            return t;
        }).scheduleWithFixedDelay(this::refresh, 0, 60, TimeUnit.SECONDS);
    }

    private void refresh() {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(URL)).timeout(Duration.ofSeconds(15)).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) return;
            Map<String, String> next = new HashMap<>();
            for (JsonElement element : JsonParser.parseString(response.body()).getAsJsonObject().getAsJsonArray("players")) {
                JsonObject player = element.getAsJsonObject();
                int top = ORDER.size();
                for (Map.Entry<String, JsonElement> tier : player.getAsJsonObject("tiers").entrySet()) {
                    int at = ORDER.indexOf(tier.getValue().getAsString());
                    if (at >= 0 && !tier.getKey().equals("nethpot")) top = Math.min(top, at);
                }
                if (top < ORDER.size()) next.put(player.get("name").getAsString().toLowerCase(Locale.ROOT), ORDER.get(top));
            }
            best = next;
        } catch (Exception ignored) {
            // الموقع مو شغال: نخلي آخر رتب عندنا
        }
    }

    public static Component tag(String name, Component shown) {
        String tier = best.get(name.toLowerCase(Locale.ROOT));
        if (tier == null) return shown;
        ChatFormatting color = switch (tier.charAt(2)) {
            case '1' -> ChatFormatting.GOLD;
            case '2' -> ChatFormatting.YELLOW;
            case '3' -> ChatFormatting.LIGHT_PURPLE;
            case '4' -> ChatFormatting.AQUA;
            default -> ChatFormatting.GRAY;
        };
        return Component.empty()
                .append(Component.literal("[" + tier + "] ").withStyle(color))
                .append(shown);
    }
}
