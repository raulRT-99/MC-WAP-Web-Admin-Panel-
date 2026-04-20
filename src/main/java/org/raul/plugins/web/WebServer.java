package org.raul.plugins.web;

import fi.iki.elonen.NanoHTTPD;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class WebServer extends NanoHTTPD {

    private final JavaPlugin plugin;

    public WebServer(int port, JavaPlugin plugin) throws IOException {
        super(port);
        this.plugin = plugin;
        start();
    }

    @Override
    public Response serve(IHTTPSession session) {
        String uri = session.getUri();
        System.out.println("Request: " + uri);

        if (uri.equals("/") || uri.equals("/index.html")) {
            return newFixedLengthResponse(Response.Status.OK, "text/html", loadResource("/static/index.html"));
        }

        if (uri.equals("/api/players")) {
            return newFixedLengthResponse(Response.Status.OK, "application/json", getPlayersJson());
        }

        if (uri.startsWith("/api/command")) {
            Map<String, List<String>> params = session.getParameters();
            String cmd = params.get("cmd").get(0);

            // ASYNC → SYNC con Bukkit Scheduler
            Bukkit.getScheduler().runTask(plugin, () -> {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            });

            return newFixedLengthResponse(Response.Status.OK, "text/plain", "Comando en cola: " + cmd);
        }

        return newFixedLengthResponse(Response.Status.NOT_FOUND, "text/plain", "404");
    }

    private String loadResource(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) return "No encontrado";
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String getPlayersJson() {
        // Bukkit.getOnlinePlayers() ES thread-safe
        JSONArray arr = new JSONArray();
        Bukkit.getOnlinePlayers().forEach(p -> {
            JSONObject obj = new JSONObject();
            obj.put("name", p.getName());
            arr.put(obj);
        });
        return arr.toString();
    }

}
