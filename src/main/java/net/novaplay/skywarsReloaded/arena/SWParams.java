package net.novaplay.skywarsReloaded.arena;

import lombok.Getter;
import net.novaplay.api.minigames.arena.ArenaParameters;
import net.novaplay.api.minigames.arena.MapType;
import net.novaplay.skywarsReloaded.SWType;

public class SWParams extends ArenaParameters {

	@Getter
	private SWType skyWarsMode;
	@Getter
	private MapType mapType;
	
	public SWParams(SWType skyWarsMode, MapType mapType) {
		this.skyWarsMode = skyWarsMode;
		this.mapType = mapType;
	}
	
	@Override
	public String paramsToString() {
		String type = "";
		switch(skyWarsMode) {
		case NORMAL:
			type = "normal";
			break;
		case RANKED:
			type = "ranked";
			break;
		case LUCKY:
			type = "lucky";
			break;
		case ISLANDS:
			type = "islands";
			break;
		}
		return type+"AND"+mapType.getStringMode();
	}
	
	public String getMode() {
		String type = "";
		switch(skyWarsMode) {
		case NORMAL:
			type = "normal";
			break;
		case RANKED:
			type = "ranked";
			break;
		case LUCKY:
			type = "lucky";
			break;
		case ISLANDS:
			type = "islands";
			break;
		}
		return type.toUpperCase() + " " + mapType.getStringMode();
	}

}
