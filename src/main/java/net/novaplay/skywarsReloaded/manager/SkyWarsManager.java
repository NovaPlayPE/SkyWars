package net.novaplay.skywarsReloaded.manager;

import java.io.File;
import java.util.*;

import cn.nukkit.math.Vector3;
import cn.nukkit.utils.Config;
import net.novaplay.api.minigames.Minigame;
import net.novaplay.api.minigames.arena.ArenaManager;
import net.novaplay.common.social.Party;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.arena.object.TeamSettings;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.maps.ArenaLoader;
import net.novaplay.skywarsReloaded.maps.GameType;
import net.novaplay.skywarsReloaded.maps.PlayerType;

public class SkyWarsManager extends ArenaManager{

	public SkyWarsManager(Minigame plugin) {
		super(plugin);
		// TODO Auto-generated constructor stub
	}

	@Override
	public void registerListener() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void loadMaps() {
		File file = new File(SkyWars.get().getDataFolder() + "/arenas.yml");
		Config cfg = new Config(file, Config.YAML);
		
		if(!file.exists()) {
			ArrayList<String> a = new ArrayList<String>();
			a.add("swTest1"); a.add("swTest2");
			cfg.set("arenas",a);
			cfg.save();
		}
		
		ArrayList<String> mapy = (ArrayList<String>)cfg.getStringList("arenas");
		for(String mapa : mapy) {
			ArenaData data = ArenaLoader.loadArenaData(mapa);
			maps.put(mapa, data);
		}
		
	}
	
	public Arena generateArena(GameType type) {
		return null;
	}
	
	public Arena getAvailableArena(GameType type) {
		return null;
	}
	
	public Arena getAvailableArena(GameType type, Party party) {
		return null;
	}
	
	public ArrayList<String> getRandomMaps(GameType type){
		return null;
	}

	
}
