package net.novaplay.skywarsReloaded.maps;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;
import net.novaplay.api.minigames.IArenaData;
import net.novaplay.skywarsReloaded.arena.object.Team;

public class ArenaData implements IArenaData{
	
	private String id;
	private String author;
	private GameType type;
	private ArrayList<Team> teams = new ArrayList<Team>();
	public int maxPlayers;
	
	public ArenaData(String id, int maxPlayers) {
		this.id = id;
		this.maxPlayers = maxPlayers;
	}
	
	public void setGameType(GameType type) {
		this.type = type;
	}
	
	public GameType getGameType() {
		return this.type;
	}
	
	public void setAuthor(String author) {
		this.author = author;
	}
	
	public String getAuthor() {
		return this.author;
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