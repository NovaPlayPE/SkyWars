package net.novaplay.skywarsReloaded.maps;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;
import net.novaplay.skywarsReloaded.arena.object.Team;

public class ArenaData {
	
	public String id;
	public ArrayList<Team> teams = new ArrayList<Team>();
	public Level level;
	public int maxPlayers;
	public boolean isSolo = true;
	
	public ArenaData(String id, int masPlayers) {
		this.id = id;
	}
	
	public void setMaxPlayers(int players) {
		maxPlayers = players;
	}
	
	public void addTeam(Team team) {
		teams.add(team);
	}
	
	public ArrayList<Team> getTeams(){
		return this.teams;
	}

}