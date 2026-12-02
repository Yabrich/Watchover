package fr.yabrich.watchover.listeners;

import fr.yabrich.watchover.Main;
import fr.yabrich.watchover.utils.PlayerVanish;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import static fr.yabrich.watchover.utils.PlayerVanish.hideStaffVanishedPlayers;
import static fr.yabrich.watchover.utils.PlayerVanish.hideVanishedPlayers;

public class VanishListener implements Listener {

    private static final long HIDE_DELAY_TICKS = 2L;

    // LOWEST : la metadata doit être posée avant que les autres plugins (TAB) ne traitent la connexion.
    @EventHandler(priority = EventPriority.LOWEST)
    public void applyVanishMetadataOnJoin(PlayerJoinEvent e){
        Player player = e.getPlayer();
        if(PlayerVanish.isPlayerVanished(player) || PlayerVanish.isPlayerStaffVanished(player)){
            PlayerVanish.setVanishMetadata(player);
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e){
        Player player = e.getPlayer();
        // Pendant le PlayerJoinEvent, le joueur n'est pas encore entièrement initialisé :
        // un hidePlayer immédiat ne le retire pas correctement du TAB.
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            if(player.isOnline()){
                updateVisibilityOnJoin(player);
            }
        }, HIDE_DELAY_TICKS);
    }

    private void updateVisibilityOnJoin(Player player){
        if(!player.hasPermission("wo.staffvanish.seeothers")){
            hideStaffVanishedPlayers(player);
        }
        if(!player.hasPermission("wo.vanish.seeothers")){
            hideVanishedPlayers(player);
        }

        if(PlayerVanish.isPlayerVanished(player)){
            for(Player p : Bukkit.getOnlinePlayers()){
                if(!p.hasPermission("wo.vanish.seeothers")){
                    hideVanishedPlayers(p);
                }
            }
        }

        if(PlayerVanish.isPlayerStaffVanished(player)){
            for(Player p : Bukkit.getOnlinePlayers()){
                if(!p.hasPermission("wo.staffvanish.seeothers")){
                    hideStaffVanishedPlayers(p);
                }
            }
        }
    }
}
