package net.novaplay.skywarsReloaded.arena;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.scheduler.Task;
import net.novaplay.core.lang.Lang;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.object.GameData;

public class Timer extends Task {

	private Arena arena;
	
	public Timer(Arena arena) {
		this.arena = arena;
	}
	
	@Override
	public void onRun(int currentTick) {
		gameTimer();
		updateBossBar();
	}
	
	public void gameTimer() {
		if(this.arena.PHASE == 0) {
			if(this.arena.players.size() >= this.arena.getMinPlayers()) {
				this.arena.PHASE = 1;
				this.arena.time = 30;
			}
		} if(this.arena.PHASE == 1) {
			this.arena.time--;
			if(this.arena.players.size() < this.arena.getMinPlayers()) {
				this.arena.PHASE = 0;
				this.arena.time = 30;
			} else {
				switch(this.arena.time) {
				
				
				
				case 15:
					this.arena.selectLevel();
					this.arena.players.forEach((n,p) -> {
						arena.gameScoreboard(p);
						p.getInventory().setItem(0, Item.get(Item.AIR));
						p.sendMessage(Lang.send(p, new String[] {
								SkyWars.getPrefix("a") + "Selected map &e"+arena.map,
								SkyWars.getPrefix("a") + "Выбрана карта &e"+arena.map
						}));
					});
					break;
				case 16:
				case 17:
				case 18:
				case 19:
				case 20:
				case 21:
				case 22:
				case 23:
				case 24:
				case 25:
				case 26:
				case 27:
				case 28:
				case 29:
				case 30:
					try {
						for(Player p : this.arena.players.values()) {
							p.sendMessage(Lang.send(p, new String[] {
									"&aGame starts in &b" + String.valueOf(this.arena.time),
									"&aИгра начинается через &b" + String.valueOf(this.arena.time)
							}));
						}
					}catch(NullPointerException ex) {}
					break;
				}
			}
		} if(this.arena.PHASE > 2 && this.arena.PHASE < 4) {
			try {
				this.arena.players.forEach((k,v) -> {onMove(v);});
			} catch(NullPointerException ex) {}
		}
	}
	
	public void updateBossBar() {
		
	}
	
	public void onMove(Player player) {
		SWPlayer p = SkyWars.getPlayer(player);
		GameData d = p.getGameData();
		if(player.getY() < 10) {
			if(this.arena.PHASE == 2) {
			
			} else {
				this.arena.kill(player, this.arena, "void");
			}
		}
	}

}
