package site.frii.ctih1.timedborder;

import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;
import site.frii.ctih1.timedborder.Listeners.PlayerListener;

import java.util.HashMap;
import java.util.UUID;

public final class Timedborder extends JavaPlugin {
    public Logger log = Bukkit.getLogger();

    static Timedborder instance;
    private HashSet<UUID> sleepSet = new HashSet<>();
    private boolean everyoneSleeping = false;
    private boolean taskRunning = false;

    private final BukkitRunnable dayRunnable = new BukkitRunnable() {
        long lastTime = 0;

        @Override
        public void run() {
            long currentTime = Bukkit.getServer().getWorld("world").getTime();

            if(taskRunning && lastTime != 0 && Math.abs(currentTime - lastTime) > 200) {
                dayDoneEvent(); 
            }

            lastTime = currentTime;
        }
    };

    public static Timedborder getInstance() {
        if(instance == null) {
            instance = new Timedborder();
        }
        return instance;
    }


    @Override
    public void onEnable() {
        instance = this;
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        generateConfig();
        dayRunnable.runTaskTimer(this, 0L, 20L);
    }


    public void addSleepingPlayer(UUID uuid) {
        log.info(String.format("Putting %s to sleep", uuid.toString()));
        sleepSet.add(uuid);

        if(sleepSet.size() >= Bukkit.getServer().getOnlinePlayers().size()) {
            log.info("Everyone is sleeping! Starting monitoring for new day");
            everyoneSleeping = true;
            taskRunning = true;
        } else {
            everyoneSleeping = false;
        }
    }

    public void removePlayerSleeping(UUID uuid) {
        log.info(String.format("Setting %s to awoken", uuid.toString()));
        sleepSet.remove(uuid);

        if(sleepSet.size() < Bukkit.getServer().getOnlinePlayers().size()) {
            everyoneSleeping = false;
        }
    }

    public void resetSleepSet() {
        log.info("Clearing sleep set");
        sleepSet.clear();
    }

    public void dayDoneEvent() {
        log.info("Day done event triggered from Runnable!");
        everyoneSleeping = false;
        taskRunning = false;

        resetSleepSet();

        double growSize = getConfig().getDouble("settings.growSize");
        double calculatedSize = getConfig().getDouble("settings.currentSize") + growSize;

        try {
            World world = Bukkit.getWorld("world");
            world.getWorldBorder().setSize(calculatedSize);

            getConfig().set("settings.currentSize", calculatedSize);
            saveConfig();

            for (Player player : Bukkit.getOnlinePlayers())
            {
                if(getConfig().getBoolean("settings.sound")) {
                    player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BANJO, 1.0f, 1.0f);
                }

                String message;
                message = getConfig().getString("settings.message").replace("{SIZE}",""+calculatedSize);
                player.sendMessage(message);
            }

        } catch (NullPointerException npe) {
            Bukkit.broadcastMessage("Failed to set world border. Reason: NullPointerException. new size: " + calculatedSize);
        } catch(Exception exception) {
            Bukkit.broadcastMessage(String.format("Failed to set world border. Reason: Unhandled error (%s). new size: %s",exception.toString(), calculatedSize));
        }
    }

    private void generateConfig() {
        if(getConfig().getBoolean("created")) {
            return;
        }
        log.info("Creating default config...");

        getConfig().set("settings.message","World border expanded! {SIZE} blocks");
        getConfig().set("settings.sound",true);
        getConfig().set("settings.baseSize", 16.0);
        getConfig().set("settings.currentSize", 16.0);
        getConfig().set("settings.growSize", 1.0);

        getConfig().set("created",true);
    }


    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
