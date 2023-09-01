package net.novaplay.skywarsReloaded;

import cn.nukkit.utils.TextFormat;
import lombok.Getter;

public enum SWType {
	
	NORMAL("normal", TextFormat.YELLOW + "CLASSIC", new String[] {
			"&eSOLO: &f%0 &bplayers\n&eDOUBLES: &f%1 &bplayers\n&eSQUADS: &f%2 &bplayers",
			
			"&eSOLO: &f%0 &bигроков\n&eDOUBLES: &f%1 &bигроков\n &eSQUADS: &f%2 &bигроков"
	}),
	RANKED("ranked", TextFormat.AQUA + "RANKED", new String[] {
			"&eSOLO: &f%0 &bplayers\n&eDOUBLES: &f%1 &bplayers\n&eSQUADS: &f%2 &bplayers",
			
			"&eSOLO: &f%0 &bигроков\n&eDOUBLES: &f%1 &bигроков\n &eSQUADS: &f%2 &bигроков"
	}),
	LUCKY("lucky", TextFormat.GOLD + "LUCKY", new String[] {
			"&eSOLO: &f%0 &bplayers\n&eDOUBLES: &f%1 &bplayers\n&eSQUADS: &f%2 &bplayers",
			
			"&eSOLO: &f%0 &bигроков\n&eDOUBLES: &f%1 &bигроков\n &eSQUADS: &f%2 &bигроков"
	}),
	BIGY("bigy", "", new String[0]),
	UNDEFINED("undefined", "", new String[0]);
	
	@Getter
	private String formTitle;
	@Getter
	private String id;
	@Getter
	private String[] translations;

	SWType(String id, String formTitle, String[] translations){
		this.id = id;
		this.formTitle = formTitle;
		this.translations = translations;
	}
	
	public static SWType searchType(String id) {
		if(id.contains("normal")) {
			return SWType.NORMAL;
		} else if(id.contains("ranked")) {
			return SWType.RANKED;
		} else if(id.contains("lucky")){
			return SWType.LUCKY;
		} else if(id.contains("bigy")){
			return SWType.BIGY;
		}
		return SWType.NORMAL;
	}
	
	public static String bwTypeToRegime(SWType type) {
		if(type == SWType.NORMAL) {
			return "normal";
		} else if (type == SWType.LUCKY) {
			return "lucky";
		} else if(type == SWType.RANKED){
			return "ranked";
		} else {
			return "bigy";
		}
	}
	
}