package com.example.joinannounce;

import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.inventory.*;
import org.bukkit.event.player.*;

/** 未同意前禁止操作；不更改坐标、权限、背包或其他业务数据。 */
final class AgreementListener implements Listener {
    private final AgreementService agreements;
    AgreementListener(AgreementService agreements){this.agreements=agreements;}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void move(PlayerMoveEvent e){if(agreements.pending(e.getPlayer())&&e.hasChangedPosition())e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void command(PlayerCommandPreprocessEvent e){
        if(agreements.pending(e.getPlayer())){
            e.setCancelled(true);
            // 不执行玩家输入的任何业务命令，只恢复协议，不延长期限。
            agreements.reopen(e.getPlayer());
        }
    }
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void chat(io.papermc.paper.event.player.AsyncChatEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void interact(PlayerInteractEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void entity(PlayerInteractEntityEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void atEntity(PlayerInteractAtEntityEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void drop(PlayerDropItemEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void pickup(EntityPickupItemEvent e){if(e.getEntity() instanceof Player p&&agreements.pending(p))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void click(InventoryClickEvent e){if(e.getWhoClicked() instanceof Player p&&agreements.pending(p))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void drag(InventoryDragEvent e){if(e.getWhoClicked() instanceof Player p&&agreements.pending(p))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void swap(PlayerSwapHandItemsEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void breakBlock(BlockBreakEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void place(BlockPlaceEvent e){if(agreements.pending(e.getPlayer()))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void damage(EntityDamageEvent e){if(e.getEntity() instanceof Player p&&agreements.pending(p))e.setCancelled(true);}
    @EventHandler(priority=EventPriority.HIGHEST,ignoreCancelled=true)
    public void attack(EntityDamageByEntityEvent e){
        if(e.getDamager() instanceof Player p&&agreements.pending(p))e.setCancelled(true);
        if(e.getDamager() instanceof org.bukkit.entity.Projectile projectile && projectile.getShooter() instanceof Player p&&agreements.pending(p))e.setCancelled(true);
    }
}
