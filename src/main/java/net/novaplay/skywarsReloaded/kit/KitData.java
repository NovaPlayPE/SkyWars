package net.novaplay.skywarsReloaded.kit;

import cn.nukkit.Player;
import net.novaplay.skywarsReloaded.SWPlayer;

public interface KitData {
	String getName();
	void buy(Player p, SWPlayer d);
	
}