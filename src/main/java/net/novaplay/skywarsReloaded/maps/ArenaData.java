package net.novaplay.skywarsReloaded.maps;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;
import net.novaplay.api.minigames.IArenaData;
import net.novaplay.api.minigames.arena.MapType;
import net.novaplay.skywarsReloaded.SWType;
import net.novaplay.skywarsReloaded.arena.object.Team;

public class ArenaData implements IArenaData{
	
	private String id;
	private String author;
	private SWType type;
	private MapType mapType;
	public ArrayList<Team> teams = new ArrayList<Team>();
	public ArrayList<Vector3> loot = new ArrayList<Vector3>();
	public ArrayList<Vector3> luckyloot = new ArrayList<Vector3>();
	public int maxPlayers;
	
	public ArenaData(String id, int maxPlayers) {
		this.id = id;
		this.maxPlayers = maxPlayers;
	}
	
	public void setGameType(SWType type) {
		this.type = type;
	}
	
	public SWType getGameType() {
		return this.type;
	}
	
	public MapType getMapType(){
		return this.mapType;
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
	
	public void addLoot(Vector3 pos) {
		loot.add(pos);
	}
	
	public void addLuckyLoot(Vector3 pos) {
		luckyloot.add(pos);
	}
	
	public ArrayList<Vector3> getLoot() {
		return this.loot;
	}
	
	public ArrayList<Vector3> getLuckyLoot() {
		return this.luckyloot;
	}
	
	public Object clone() throws CloneNotSupportedException
    {
        return super.clone();
    }

}