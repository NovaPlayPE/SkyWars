package net.novaplay.skywarsReloaded.arena.object;

import net.novaplay.api.kits.Kit;
import net.novaplay.api.player.IGameData;
import net.novaplay.core.lang.Lang;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SkyWars;
import lombok.Getter;

public class GameData implements IGameData{

	@Getter
	public SWPlayer player = null;
	@Getter
	public Kit kit = null;
	
	@Getter
	public int kills;
	@Getter
	public int experience;
	@Getter
	public int death;
	
	public GameData(SWPlayer player) {
		this.player = player;
	}
	
	public void addKills(int kill) {
		this.kills += kill;
	}
	
	public void addExperience(int exp) {
		this.experience += exp;
	}
	
	public void addDeath() {
		this.death = 1;
	}
	
	public boolean hasKit() {
		return getKit() != null;
	}

	@Override
	public void equipKit(String id, boolean v) {
		if(v) {
			kit = getPlayer().kitMgr.getKit(id);
			getPlayer().getPlayer().sendMessage(Lang.send(getPlayer().getPlayer(), new String[] {
					SkyWars.get().getPrefix("a")+"You chose kit &b" + id,
					SkyWars.get().getPrefix("a")+"Ты выюрал класс &b" + id
				}));
		} else {
			getPlayer().getPlayer().sendMessage(Lang.send(getPlayer().getPlayer(), new String[] {
					SkyWars.get().getPrefix("a")+"Sorry, but you don't have bought this kit",
					SkyWars.get().getPrefix("a")+"Извините, но у вас не куплен данный класс"
				}));
		}
	}

	@Override
	public void save() {
		getPlayer().addDeaths(getDeath());
		getPlayer().addKills(getKills());
		if(getPlayer().getTopKills() < getKills()) {
			getPlayer().setTopKills(getKills());
		}
		getPlayer().addExperience(getExperience());
	}

	@Override
	public boolean isDead() {
		// TODO Auto-generated method stub
		return false;
	}
	
	
	
}
