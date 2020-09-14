package net.novaplay.skywarsReloaded.manager;

import java.util.*;

import cn.nukkit.math.Vector3;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.arena.object.TeamSettings;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.maps.GameType;

public class SkyWarsManager {

	public ArrayList<Arena> arenas = new ArrayList<Arena>();
	public HashMap<GameType, HashMap<String, ArenaData>> maps = new HashMap<GameType, HashMap<String,ArenaData>>();
	
	public SkyWarsManager() {
		registerArenas();
		registerListener();
		registerMapsData();
	}
	
	public void registerArenas() {
		registerArena("normal_1", GameType.NORMAL, new String[] {"arena1"});
		registerArena("normal_2", GameType.NORMAL, new String[] {"arena1"});
		registerArena("normal_3", GameType.NORMAL, new String[] {"arena1"});
		registerArena("normal_4", GameType.NORMAL, new String[] {"arena1"});
		registerArena("normal_5", GameType.NORMAL, new String[] {"arena1"});
		
		registerArena("insane_1", GameType.INSANE, new String[] {"arena1"});
		registerArena("insane_2", GameType.INSANE, new String[] {"arena1"});
		registerArena("insane_3", GameType.INSANE, new String[] {"arena1"});
		registerArena("insane_4", GameType.INSANE, new String[] {"arena1"});
		registerArena("insane_5", GameType.INSANE, new String[] {"arena1"});
		
		registerArena("ranked_1", GameType.NORMAL_RANKED, new String[] {"arena1"});
		registerArena("ranked_2", GameType.NORMAL_RANKED, new String[] {"arena1"});
		registerArena("ranked_3", GameType.NORMAL_RANKED, new String[] {"arena1"});
		registerArena("ranked_4", GameType.NORMAL_RANKED, new String[] {"arena1"});
		registerArena("ranked_5", GameType.NORMAL_RANKED, new String[] {"arena1"});
		
		registerArena("iranked_1", GameType.INSANE_RANKED, new String[] {"arena1"});
		registerArena("iranked_2", GameType.INSANE_RANKED, new String[] {"arena1"});
		registerArena("iranked_3", GameType.INSANE_RANKED, new String[] {"arena1"});
		registerArena("iranked_4", GameType.INSANE_RANKED, new String[] {"arena1"});
		registerArena("iranked_5", GameType.INSANE_RANKED, new String[] {"arena1"});
	}
	
	public void registerListener() {
		
	}
	
	public void registerMapsData() {
		ArenaData arena1_normal = new ArenaData("arena1",8){{
			isSolo = true;
			addTeam(new Team(TeamSettings.WHITE, new Vector3(0,0,0),1));
		}};
		
		HashMap<String,ArenaData> NORMAL_MAPS = new HashMap<String,ArenaData>();
		NORMAL_MAPS.put("arena1", arena1_normal);
		
		this.maps.put(GameType.NORMAL, NORMAL_MAPS);
	}
	
	public void registerArena(String id, GameType gameType, String[] maps) {
		this.arenas.add(new Arena(this,id,gameType,maps));
	}
}
