package net.novaplay.skywarsReloaded.arena.object;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.Player;
import cn.nukkit.math.Vector3;
import lombok.Getter;
import lombok.Setter;

public class Team {
	
	public Vector3 spawnPos;
	
	public int maxMembers;
	public HashMap<String, Player> players = new HashMap<String, Player>();
	
	public int invPos = 0;
	
	@Getter
	@Setter
	public TeamSettings settings = null;
	
	public Team(TeamSettings settings, Vector3 pos, int maxMembers) {
		this.settings = settings;
		this.spawnPos = pos;
		this.maxMembers = maxMembers;
	}
	
	
	
	public Vector3 getTeamSpawn() {
		return spawnPos;
	}
	
	
	public void addPlayer(Player player) {
		if(!players.containsKey(player.getName())) {
			if(players.size() < maxMembers) {
				players.put(player.getName(), player);
			} else {
				//team full
			}
			
		}
	}
	
	public void removePlayer(Player player) {
		if(players.containsKey(player.getName())) {
			players.remove(player.getName());
		}
	}
	
	
}
