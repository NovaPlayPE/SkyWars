package net.novaplay.skywarsReloaded.manager;

import java.io.File;
import java.util.*;

import cn.nukkit.Server;
import cn.nukkit.math.Vector3;
import cn.nukkit.utils.Config;
import net.novaplay.api.minigames.IArenaData;
import net.novaplay.api.minigames.Minigame;
import net.novaplay.api.minigames.arena.ArenaManager;
import net.novaplay.api.minigames.arena.ArenaParameters;
import net.novaplay.api.minigames.arena.IArena;
import net.novaplay.api.minigames.arena.MapType;
import net.novaplay.common.social.Party;
import net.novaplay.skywarsReloaded.SWType;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.ArenaListener;
import net.novaplay.skywarsReloaded.arena.SWParams;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.maps.ArenaLoader;

public class SkyWarsManager extends ArenaManager{

	public SkyWarsManager(Minigame plugin) {
		super(plugin);
	}

	@Override
	public void registerListener() {
		Server.getInstance().getPluginManager().registerEvents(new ArenaListener(),SkyWars.get());
	}
	
	public int getAllPlayers(SWParams params) {
		int pl = 0;
		for(IArena arenas : getArenas()) {
			if(arenas.getParameters().paramsToString().equals(params.paramsToString())) {
				pl += arenas.players.size();
			}
		}
		return pl;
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

	@Override
	public Arena generateNewArena(ArenaParameters params) {
		Arena arena = new Arena(this, (SWParams)params, arenasPlayed, getRandomMaps(params));
		arenasPlayed++;
		getArenas().add(arena);
		return arena;
	}
	
	public ArrayList<String> getRandomMaps(ArenaParameters type) {
		HashMap<String, IArenaData> mapy = new HashMap<String, IArenaData>(maps);
		ArrayList<String> mapicky = new ArrayList<String>();
		ArrayList<String> mapyyy = new ArrayList<String>();
		for(String map : mapy.keySet()) {
			ArenaData data = (ArenaData)maps.get(map);
			MapType mapType = ((SWParams)type).getMapType();
			if(mapType == MapType.DOUBLES) {
				mapType = MapType.SOLO;
			} else if(mapType == MapType.TRIOS) {
				mapType = MapType.SQUADS;
			}
			if(data.getMapType().getStringMode().equals(mapType.getStringMode())) {
				mapicky.add(map);
			}
		}
		if(mapicky.size() < 4) {
			return mapicky;
		}
		for(int i = 0; i < 3; i++) {
			int rand = new Random().nextInt(mapicky.size());
			mapyyy.add(mapicky.get(rand));
		}
		Collections.shuffle(mapyyy);
		
		return mapicky;
		
	}

	
}
