package net.novaplay.skywarsReloaded.manager;

import java.util.*;

import cn.nukkit.math.Vector3;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.arena.object.TeamSettings;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.maps.GameType;
import net.novaplay.skywarsReloaded.maps.PlayerType;

public class SkyWarsManager {

	public ArrayList<Arena> arenas = new ArrayList<Arena>();
	public HashMap<GameType, HashMap<String, ArenaData>> maps = new HashMap<GameType, HashMap<String,ArenaData>>();
	
	public SkyWarsManager() {
		registerArenas();
		registerListener();
		registerMapsData();
	}
	
	public void registerArenas() {
		registerArena("normal_1", GameType.NORMAL, PlayerType.SOLO, new String[] {"arena1"});
		registerArena("normal_2", GameType.NORMAL, PlayerType.SOLO,new String[] {"arena1"});
		registerArena("normal_3", GameType.NORMAL, PlayerType.SOLO,new String[] {"arena1"});
		registerArena("normal_4", GameType.NORMAL, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("normal_5", GameType.NORMAL, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("normal_6", GameType.NORMAL, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("normal_7", GameType.NORMAL, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("normal_8", GameType.NORMAL, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("normal_9", GameType.NORMAL, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("normal_10", GameType.NORMAL, PlayerType.SQUADS,new String[] {"arena1"});
		registerArena("normal_11", GameType.NORMAL, PlayerType.SQUADS,new String[] {"arena1"});
		registerArena("normal_12", GameType.NORMAL, PlayerType.SQUADS,new String[] {"arena1"});
		
		registerArena("insane_1", GameType.INSANE, PlayerType.SOLO,new String[] {"arena1"});
		registerArena("insane_2", GameType.INSANE, PlayerType.SOLO,new String[] {"arena1"});
		registerArena("insane_3", GameType.INSANE, PlayerType.SOLO,new String[] {"arena1"});
		registerArena("insane_4", GameType.INSANE, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("insane_5", GameType.INSANE, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("insane_6", GameType.INSANE, PlayerType.DUOS,new String[] {"arena1"});
		registerArena("insane_7", GameType.INSANE, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("insane_8", GameType.INSANE, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("insane_9", GameType.INSANE, PlayerType.TRIOS,new String[] {"arena1"});
		registerArena("insane_10", GameType.INSANE, PlayerType.SQUADS,new String[] {"arena1"});
		registerArena("insane_11", GameType.INSANE, PlayerType.SQUADS,new String[] {"arena1"});
		registerArena("insane_12", GameType.INSANE, PlayerType.SQUADS,new String[] {"arena1"});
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
	
	public void registerArena(String id, GameType gameType, PlayerType playerType, String[] maps) {
		this.arenas.add(new Arena(this,id,gameType,playerType,maps));
	}
}
