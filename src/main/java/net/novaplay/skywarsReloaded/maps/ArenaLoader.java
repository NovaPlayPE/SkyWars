package net.novaplay.skywarsReloaded.maps;

import java.util.List;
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
		String mapType = config.getString("type"); // solo, doubles, squads
		
		ArenaData data = new ArenaData(worldname, maxPlayers);
		data.setAuthor(author);
		data.setMaxPlayers(maxPlayers);
		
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
		
		List<String> loots = config.getList("loot");
		for(String s : loots) {
			String[] lootPos = s.split(";");
			Vector3 loot = new Vector3(Integer.valueOf(lootPos[0]), Integer.valueOf(lootPos[1]), Integer.valueOf(lootPos[2]));
			data.addLoot(loot);
		}
		
		List<String> lloots = config.getList("lloot");
		for(String s : lloots) {
			String[] llootPos = s.split(";");
			Vector3 lloot = new Vector3(Integer.valueOf(llootPos[0]), Integer.valueOf(llootPos[1]), Integer.valueOf(llootPos[2]));
			data.addLuckyLoot(lloot);
		}
		
		return data;
	}
	
}