package info.auradad.auracore.web;

import info.auradad.auracore.AuraCorePlugin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public final class WebhookNotifier {
    private final AuraCorePlugin plugin;
    private final HttpClient client = HttpClient.newHttpClient();

    public WebhookNotifier(AuraCorePlugin plugin) {
        this.plugin = plugin;
    }

    public void send(String title, String line) {
        if (!plugin.getConfig().getBoolean("discord-webhook.enabled", false)) return;
        String url = plugin.getConfig().getString("discord-webhook.url", "");
        if (url == null || url.isBlank()) return;
        String json = "{\"username\":\"AuraCore\",\"embeds\":[{\"title\":\"" + escape(title) + "\",\"description\":\"" + escape(line) + "\",\"color\":5996031}]}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        client.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .exceptionally(error -> {
                    plugin.getLogger().warning("Webhook delivery failed: " + error.getMessage());
                    return null;
                });
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
}
