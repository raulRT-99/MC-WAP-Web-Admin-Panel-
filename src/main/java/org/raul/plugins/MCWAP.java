package org.raul.plugins;

import org.bukkit.plugin.java.JavaPlugin;
import org.raul.plugins.web.WebServer;

public final class MCWAP extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        try {
            new WebServer(8080, this);  // Inicia web en puerto 8080
            getLogger().info("Web Panel iniciado en http://localhost:8080");
        } catch (Exception e) {
            getLogger().severe("Error web server: " + e.getMessage());
        }
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
