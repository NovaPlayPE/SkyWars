package net.novaplay.skywarsReloaded.arena;

import cn.nukkit.Player;
import cn.nukkit.block.Block;
import cn.nukkit.entity.Entity;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityDamageByEntityEvent;
import cn.nukkit.event.entity.EntityDamageEvent;
import cn.nukkit.event.player.PlayerInteractEvent;
import cn.nukkit.item.Item;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.maps.GameType;

public class ArenaListener implements Listener {
	
	@EventHandler
	public void onTap(PlayerInteractEvent e) {
		Player p = e.getPlayer();
		SWPlayer d = SkyWars.getPlayer(p);
		Item i = e.getItem();
		try {
			Arena a = d.getArena();
			if(a.game(p)) {
				if(a.PHASE >= 2) {
					if(e.getBlock().getId() == Block.CHEST) {
						e.setCancelled();
						a.dropItem(e.getBlock());
					}
				}
			}
		}catch(NullPointerException ex) {}
	}
	
	@EventHandler
	public void onEntityDamage(EntityDamageEvent ev) {
		Entity entity = ev.getEntity();
		if(entity instanceof Player) {
			Player hrac = (Player)entity;
			SWPlayer data = SkyWars.getPlayer(hrac);
			try {
				Arena arena = data.getArena();
				if(arena.PHASE < 2 && arena.players.containsKey(hrac.getName())) {
					ev.setCancelled();
				} else if(arena.PHASE > 2 && arena.game(hrac)) {
					if(ev.getCause() == EntityDamageEvent.DamageCause.FALL) {
						ev.setCancelled();
						// tady musi byt handler pro fall...
					}
				}
			} catch(NullPointerException ex) {}
		}
		if(ev instanceof EntityDamageByEntityEvent) {
			EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)ev;
			if(e.getEntity() instanceof Player && e.getDamager() instanceof Player) {
				Player target = (Player)e.getEntity();
				Player damager = (Player)e.getDamager();
				SWPlayer tData = SkyWars.getPlayer(target);
				SWPlayer dData = SkyWars.getPlayer(damager);
				try {
					Arena a = tData.getArena();
					if(a.game(target) && a.game(damager)) {
						if(a.getTeam(target) != a.getTeam(damager)) {
							if((target.getHealth() - e.getFinalDamage()) < 1) {
								a.kill(target,damager,a,"kill");
								e.setCancelled();
							}
						}
					}
				}catch(NullPointerException ex) {}
			}
		}
	}
	
	
}