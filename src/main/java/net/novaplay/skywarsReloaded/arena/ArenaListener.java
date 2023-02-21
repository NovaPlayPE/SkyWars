package net.novaplay.skywarsReloaded.arena;

import cn.nukkit.Player;
import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.entity.Entity;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityDamageByEntityEvent;
import cn.nukkit.event.entity.EntityDamageEvent;
import cn.nukkit.event.player.PlayerInteractEvent;
import cn.nukkit.item.Item;
import cn.nukkit.math.Vector3;
import net.novaplay.api.minigames.SmartDeathManager;
import net.novaplay.api.minigames.death.impl.EngDeathMessages;
import net.novaplay.api.minigames.death.impl.RuDeathMessages;
import net.novaplay.api.minigames.event.SmartDeathEvent;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SWType;
import net.novaplay.skywarsReloaded.SkyWars;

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
						e.getBlock().getLevel().setBlock(e.getBlock(), Block.get(BlockID.AIR));
						a.dropItem(e.getBlock());
					}
				}
			}
		}catch(NullPointerException ex) {}
	}
	
	@EventHandler
	public void onDamage(EntityDamageEvent ev) {
		Entity entity = ev.getEntity();
		if(entity instanceof Player) {
			Player hrac = (Player)entity;
			SWPlayer data = SkyWars.getPlayer(hrac);
			if(SkyWars.get().getArenaManager().inArena(data)) {
				Arena arena = (Arena) SkyWars.get().getArenaManager().getArenaByPlayer(hrac);
				if(arena.PHASE != Arena.GAME) {
					ev.setCancelled();
				} else {
					SmartDeathManager.onEntityDamage(ev);
					if(ev instanceof EntityDamageByEntityEvent) {
						EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)ev;
						Player target = hrac;
						Player damager = (Player) e.getDamager();
						SWPlayer damageData = SkyWars.getPlayer(damager);
						if(data.getGameData().hasKit()) {
							data.getGameData().getKit().useDanage(e);
						}
						if(data.getGameData().hasKit()) {
							data.getGameData().getKit().useDanage(e);
						}
					}
				}
			}
		}
	}
	
	@EventHandler
	public void onDeath(SmartDeathEvent ev){
		Player p = ev.getPlayer();
		SWPlayer data = SkyWars.getPlayer(p);
		if(SkyWars.get().getArenaManager().inArena(data)) {
			Arena a = (Arena) SkyWars.get().getArenaManager().getArenaByPlayer(p);
			data.getGameData().addDeath();
			if(ev.getDamager()!=null) {
				Player damager = (Player)ev.getDamager();
				SWPlayer targeter = SkyWars.getPlayer(damager);
				a.players.forEach((s, pla) -> {
					pla.sendMessage(SkyWars.get().getPrefix("7") +Lang.send(pla, new String[] {
							new EngDeathMessages().getKillMessage(ev.getCause(), true),
							new RuDeathMessages().getKillMessage(ev.getCause(),true)
					}, new String[] {data.getGameNick(),targeter.getGameNick()}));
				});
				if(targeter.getGameData().hasKit()){
					targeter.getGameData().getKit().kill(damager, p);
				}
				targeter.getGameData().addKills(1);
			} else {
				a.players.forEach((s, pla) -> {
					pla.sendMessage(SkyWars.get().getPrefix("7") +Lang.send(pla, new String[] {
							new EngDeathMessages().getKillMessage(ev.getCause(), false),
							new RuDeathMessages().getKillMessage(ev.getCause(),false)
					}, new String[] {data.getGameNick()}));
				});
			}
			Vector3 v = a.getTeam(p).getTeamSpawn();
			data.getPlayer().teleport(v);
			data.getPlayer().setMaxHealth(20);
			data.getPlayer().setHealth(20);
			data.getPlayer().removeAllEffects();
			a.getTeam(p).removePlayer(p);
			p.getFoodData().setLevel(20);
			p.getInventory().clearAll();
			a.addSpectator(p);
		}
	}
	
	
}