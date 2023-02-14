package net.novaplay.skywarsReloaded.arena.object;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.Player;
import cn.nukkit.math.Vector3;
import lombok.Getter;
import lombok.Setter;
import net.novaplay.api.minigames.team.TeamSettings;

public class Team extends net.novaplay.api.minigames.team.Team{

	public Team(TeamSettings settings, Vector3 pos, int maxPlayers) {
		super(settings, pos, maxPlayers);
	}

	@Override
	public String getName() {
		return getSettings().getName();
	}
	
}
