package com.yahoostee.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks the Wondayss release endpoints without blocking the Minecraft client.
 * Endpoint responses are plain text. A missing announcements endpoint (404)
 * is intentionally treated as "no announcement".
 */
public final class YahoosteeUpdateService {
    private static final int CURRENT_BUILD = YahoosteeVersion.BUILD;
    private static final URI LAST_BUILD = URI.create("https://wondayss.fun/yahoostee/lastbuild");
    private static final URI ANNOUNCEMENTS = URI.create("https://wondayss.fun/yahoostee/announcements");
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();
    private static final Pattern NUMBER = Pattern.compile("\\d+");
    private static volatile String lastAnnouncement = "";

    private YahoosteeUpdateService() {}

    public static void check(MinecraftClient client) {
        if (client == null) return;
        checkBuild(client);
        checkAnnouncements(client);
    }

    private static HttpRequest request(URI uri) {
        return HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(8))
                .header("User-Agent", "Yahoostee/1.2 (Minecraft client)")
                .header("Accept", "text/plain, text/*;q=0.9, */*;q=0.1")
                .GET()
                .build();
    }

    private static void checkBuild(MinecraftClient client) {
        HTTP.sendAsync(request(LAST_BUILD), HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200) return;
                    Matcher matcher = NUMBER.matcher(response.body());
                    if (!matcher.find()) return;

                    final int latest;
                    try {
                        latest = Integer.parseInt(matcher.group());
                    } catch (NumberFormatException ignored) {
                        return;
                    }

                    if (latest > CURRENT_BUILD) {
                        client.execute(() -> send(client,
                                "§e[Yahoostee] Доступна новая версия! §fBuild "
                                        + latest + " §7(у тебя " + CURRENT_BUILD + ")"
                                        + " — wondayss.fun/yahoostee"));
                    }
                })
                .exceptionally(error -> {
                    YahoosteeClient.LOGGER.debug("Не удалось проверить обновления Yahoostee", error);
                    return null;
                });
    }

    private static void checkAnnouncements(MinecraftClient client) {
        HTTP.sendAsync(request(ANNOUNCEMENTS), HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 404 || response.statusCode() != 200) return;
                    String body = response.body() == null ? "" : response.body().trim();
                    if (body.isEmpty() || body.equals(lastAnnouncement)) return;

                    lastAnnouncement = body;
                    client.execute(() -> {
                        if (client.player == null) return;
                        send(client, "§6[Yahoostee] §eОбъявление Wondayss:");
                        for (String line : body.split("\\R")) {
                            String trimmed = line.trim();
                            if (!trimmed.isEmpty()) {
                                send(client, "§7» §f" + (trimmed.length() > 250
                                        ? trimmed.substring(0, 247) + "..." : trimmed));
                            }
                        }
                    });
                })
                .exceptionally(error -> {
                    YahoosteeClient.LOGGER.debug("Не удалось получить объявления Yahoostee", error);
                    return null;
                });
    }

    private static void send(MinecraftClient client, String message) {
        if (client.player != null) {
            client.player.sendMessage(Text.literal(message), false);
        }
    }
}
