package net.novaplay.skywarsReloaded.maps;

import java.util.Map;

import cn.nukkit.math.Vector3;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import net.novaplay.api.minigames.team.TeamSettings;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.object.Team;

public class ArenaLoader {
	
	public static ArenaData loadArenaData(String worldname) {
		Config config = new Config(SkyWars.get().getDataFolder() + "/arenas/" + worldname + ".yml", Config.YAML);
		String author = config.getString("author");
		int maxPlayers = config.getInt("maxPlayers");
		String mapType = config.getString("type");
		
		ArenaData data = new ArenaData(worldname, maxPlayers);
		data.setAuthor(author);
		
		ConfigSection section = config.getSection("teams");
		for(Map.Entry<String, Object> entry : section.getAll().entrySet()) {
			String teamName = entry.getKey(); // as color...
			TeamSettings settings = TeamSettings.parseColor(teamName);
			
			ConfigSection teamData = (ConfigSection)entry.getValue();
			int teamMaximum = teamData.getInt("maxPlayers");
			Vector3 spawn = new Vector3(teamData.getInt("spawnX"), teamData.getInt("spawnY"), teamData.getInt("spawnZ"));
			
			Team team = new Team(settings, spawn, teamMaximum);
			data.addTeam(team);
		}
		
		return data;
	}
	
}