package net.novaplay.skywarsReloaded.kit;

import java.util.*;

import cn.nukkit.Player;
import net.novaplay.api.kits.BaseKitManager;
import net.novaplay.callback.MySQLCallback;
import net.novaplay.core.NovaCore;
import net.novaplay.core.lang.Lang;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SkyWars;
import ru.ragnok123.menuAPI.form.impl.SimpleFormMenu;
import ru.ragnok123.menuAPI.form.impl.elements.Button;
import ru.ragnok123.menuAPI.form.impl.response.*;

public class KitManager extends BaseKitManager{

	public KitManager(Player p) {
		super(p);
	}
	
	public String[] kitList = new String[] {"builder", "archer", "jumper", "enderman", "knight", "blower"};
	
	@Override
	public String getMySqlTable() {
		return "sw_kits";
	}

	@Override
	public String getPrefix(String c) {
		return SkyWars.get().getPrefix(c);
	}

	@Override
	public void registerKits() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void registerKitsData() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String[] getKitNames() {
		return kitList;
	}
}