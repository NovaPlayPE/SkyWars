package net.novaplay.skywarsReloaded;

import net.novaplay.core.NovaCore;
import net.novaplay.core.player.*;
import net.novaplay.api.player.GamePlayer;
import net.novaplay.callback.MySQLCallback;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.object.GameData;
import net.novaplay.skywarsReloaded.kit.KitManager;
import ru.ragnok123.gtscoreboard.scoreboard.Scoreboard;
import lombok.Getter;
import lombok.Setter;
import java.util.*;


import cn.nukkit.Player;
import cn.nukkit.utils.TextFormat;

public class SWPlayer implements GamePlayer{

	@Getter
	@Setter
	public Arena arena = null;
	
	@Getter
	@Setter
	public GameData gameData = null;
	
	public static String UNRANKED = "unranked";
	public static String YOUNGLING = "youngling";
	public static String PADAWAN = "padawan";
	public static String APPRENTICE = "apprentice";
	public static String MASTER = "master";
	public static String VETERAN = "veteran";
	public static String LEGEND = "legend";
	public static String GRANDMASTER = "grandmaster";
	
	private String rank = UNRANKED;
	private int exp = 0;
	private int games = 0;
	private int wins = 0;
	private int kills = 0;
	private int deaths = 0;
	private int topKills = 0;
	
	public KitManager kitMgr = null;
	
	@Getter
	private Player player = null;
	@Setter
	private NPlayer baseData = null; 
	
	@Getter
	@Setter
	public Scoreboard mainBoard = null;
	
	@Getter
	@Setter
	public Scoreboard gameBoard = null;
	
	
	private boolean isRegistered = true;
	
	public NPlayer getBaseData() {
		return NovaCore.getPlayer(this.getPlayer().getName());
	}
	
	public SWPlayer(Player player) {
		this.player = player;
		this.kitMgr = new KitManager(this.player);
		NovaCore.getInstance().mysql.fetchData(new MySQLCallback<HashMap<String,Object>>(){
			@Override
			public void accept(HashMap<String, Object> map) {
				if(!map.isEmpty()) {
					isRegistered = true;
					rank = (String)map.get("rank");
					exp = (int)map.get("exp");
					games = (int)map.get("games");
					wins = (int)map.get("wins");
					kills = (int)map.get("kills");
					deaths = (int)map.get("deaths");
					topKills = (int)map.get("topKills");
				} else {
					isRegistered = false;
				}
			}

			@Override
			public void fail(Throwable cause) {}
			
		}, player.getName().toLowerCase(), "sw_stats");
		
	}
	
	
	public String getGameNick() {
		DisplayName display = getBaseData().getDisplayManager();
		return display.getSuffix()+display.getColor()+display.getName();
	}
	
	@Override
	public void setupLobbyDisplayName() {
		DisplayName display = getBaseData().getDisplayManager();
		display.setSuffix(getPrefix());
		display.setLevelVisible(true);
		display.setRankVisible(getBaseData().hasRankWhileFake());
		display.setColorVisible(false);
		display.setName(getBaseData().getPlayerName());
		getPlayer().setDisplayName(display.getFinalFormat());
		getPlayer().setNameTag(getPlayer().getDisplayName());
	}

	@Override
	public void setupTeamDisplayName(TextFormat color) {
		String stringColor = ""+color;
		DisplayName display = getBaseData().getDisplayManager();
		display.setSuffix(getPrefix());
		display.setLevelVisible(false);
		display.setRankVisible(getBaseData().hasRankWhileFake());
		display.setColorVisible(true);
		display.setColor(stringColor);
		display.setName(getBaseData().getPlayerName());
		getPlayer().setDisplayName(display.getFinalFormat());
		getPlayer().setNameTag(getPlayer().getDisplayName());
	}
	
	public String getPrefix() {
		String prefix = "";
		switch(this.getRank()) {
		case "unranked":
			prefix = TextFormat.GRAY + "[UNRANKED] ";
			break;
		case "youngling":
			prefix = TextFormat.GRAY + "[" + TextFormat.AQUA + "YOUNGLING" + TextFormat.GRAY + "] ";
			break;
		case "padawan":
			prefix = TextFormat.GRAY + "[" + TextFormat.DARK_RED + "PADAWAN" + TextFormat.GRAY + "] ";
			break;
		case "apprentice":
			prefix = TextFormat.GRAY + "[" + TextFormat.GOLD + "APPRENTICE" + TextFormat.GRAY + "] ";
			break;
		case "master":
			prefix = TextFormat.GRAY + "[" + TextFormat.BLUE + "MASTER" + TextFormat.GRAY + "] ";
			break;
		case "veteran":
			prefix = TextFormat.GRAY + "[" + TextFormat.YELLOW + "VETERAN" + TextFormat.GRAY + "] ";
			break;
		case "legend":
			prefix = TextFormat.GRAY + "[" + TextFormat.GREEN + "LEGEND" + TextFormat.GRAY + "] ";
			break;
		case "grandmaster":
			prefix = TextFormat.GRAY + "[" + TextFormat.DARK_PURPLE + "GRANDMASTER" + TextFormat.GRAY + "] ";
			break;
		}
		return prefix;
	}
	
	
	
	public void createData() {
		NovaCore.getInstance().mysql.updateData("INSERT INTO `sw_stats` (`nickname`,`rank`,`wins`,`kills`,`deaths`,`games`,`exp`,`topKills`) VALUES ('"+getPlayer().getName().toLowerCase()+"','"+UNRANKED+"','0','0','0','0','0','0')");
		NovaCore.getInstance().mysql.updateData("INSERT INTO `sw_kits`(`nickname`, `builder`, `archer`, `jumper`, `knight`, `enderman`, `blower`) VALUES ('" + getPlayer().getName().toLowerCase() + "', 'false','false','false','false','false','false')");
	}
	
	public void save() {
		String nick = getPlayer().getName().toLowerCase();
		HashMap<String,Integer> stats = new HashMap<String,Integer>();
		stats.put("exp",exp);
		stats.put("games",games);
		stats.put("wins", wins);
		stats.put("kills", kills);
		stats.put("deaths",deaths);
		stats.put("topKills",topKills);
		
		NovaCore.getInstance().mysql.updateData("UPDATE `sw_stats` SET `rank`='"+rank+"' WHERE `nickname`='"+nick+"'");
		for(Map.Entry<String,Integer> entry : stats.entrySet()) {
			String key = entry.getKey();
			Integer value = entry.getValue();
			NovaCore.getInstance().mysql.updateData("UPDATE `sw_stats` set `"+key+"`='"+value+"' WHERE `nickname`='"+nick+"'");
		}
		
		kitMgr.save();
		
	}
	
	public String getRank() {
		return this.rank;
	}
	
	public void setRank(String rank) {
		this.rank = rank;
	}
	
	public void addExperience(int exp) {
		this.exp +=exp;
		if(this.exp >= getRequiredExp(getRank())) {
			rankUp(getRank());
		}
	}
	
	public void reduceExperience(int exp) {
		this.exp -= exp;
		if(this.exp < 0) {
			rankDown(getRank());
		}
	}
	
	public int getExperience() {
		return this.exp;
	}
	
	public String getProgress(){
		float percent = (float) getExperience() / (float) getRequiredExp(getRank());
		int progress = (int) ((int) 20 * percent);
		int leftOver = (20 - progress);
		StringBuilder b = new StringBuilder();
		b.append("§a");
		for(int i = 0; i < progress;i++) {
			b.append("|");
		}
		b.append("§7");
		for(int i = 0; i < leftOver; i++) {
			b.append("|");
		}
		return b.toString();
	}
	
	public int getRequiredExp(String rank) {
		int xp = 0;
		switch(rank) {
		case "unranked":
			xp = 10;
			break;
		case "youngling":
			xp = 20;
			break;
		case "padawan":
			xp = 40;
			break;
		case "apprentice":
			xp = 80;
			break;
		case "master":
			xp = 160;
			break;
		case "veteran":
			xp = 320;
			break;
		case "legend":
			xp = 640;
			break;
		}
		return xp;
	}
	
	public void rankUp(String rank) {
		this.exp = 0;
		switch(rank) {
		case "unranked":
			setRank(YOUNGLING);
			break;
		case "youngling":
			setRank(PADAWAN);
			break;
		case "padawan":
			setRank(APPRENTICE);
			break;
		case "apprentice":
			setRank(MASTER);
			break;
		case "master":
			setRank(VETERAN);
			break;
		case "veteran":
			setRank(LEGEND);
			break;
		case "legend":
			setRank(GRANDMASTER);
			break;
		}
	}
	
	public void rankDown(String rank) {
		switch(rank) {
		case "unranked":
			this.exp = 0;
			break;
		case "youngling":
			setRank(UNRANKED);
			this.exp = getRequiredExp(getRank()) - 3;
			break;
		case "padawan":
			setRank(YOUNGLING);
			this.exp = getRequiredExp(getRank()) - 4;
			break;
		case "apprentice":
			setRank(PADAWAN);
			this.exp = getRequiredExp(getRank()) - 5;
			break;
		case "master":
			setRank(APPRENTICE);
			this.exp = getRequiredExp(getRank()) - 6;
			break;
		case "veteran":
			setRank(MASTER);
			this.exp = getRequiredExp(getRank()) - 7;
			break;
		case "legend":
			setRank(VETERAN);
			this.exp = getRequiredExp(getRank()) - 8;
			break;
		case "grandmaster":
			setRank(LEGEND);
			this.exp = getRequiredExp(getRank()) - 10;
			break;
		}
	}
	
	
	
	
	
	
	public void addGames(int games) {
		this.games +=games;
	}
	
	public int getGames() {
		return this.games;
	}
	
	public void addWins(int wins) {
		this.wins +=wins;
	}
	
	public int getWins() {
		return this.wins;
	}
	
	public void addKills(int kills) {
		this.kills +=kills;
	}
	
	public int getKills() {
		return this.kills;
	}
	
	public void setTopKills(int kills) {
		this.topKills = kills;
	}
	
	public int getTopKills() {
		return this.topKills;
	}
	
	public void addDeaths(int deaths) {
		this.deaths += deaths;
	}
	
	public int getDeaths() {
		return this.deaths;
	}
	
	public boolean isRegistered() {
		return this.isRegistered;
	}

}
