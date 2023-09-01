package net.novaplay.skywarsReloaded.arena;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBucket;
import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;
import cn.nukkit.scheduler.Task;
import cn.nukkit.utils.TextFormat;
import net.novaplay.api.minigames.arena.IArena;
import net.novaplay.api.minigames.arena.ITeamArena;
import net.novaplay.api.minigames.arena.MapType;
import net.novaplay.api.minigames.voting.VotingManager;
import net.novaplay.api.minigames.voting.VotingMap;
import net.novaplay.api.player.GamePlayer;
import net.novaplay.api.utils.ActivableItem;
import net.novaplay.api.utils.Chance;
import net.novaplay.api.utils.ChanceAPI;
import net.novaplay.api.utils.Utils;
import net.novaplay.core.NovaCore;
import net.novaplay.core.bossbar.BossBar;
import net.novaplay.core.item.ItemCrossbow;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SWType;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.object.GameData;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.manager.SkyWarsManager;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.util.Chest;
import net.novaplay.skywarsReloaded.util.ChestItem;
import ru.ragnok123.gtscoreboard.GTScoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.Criteria;
import ru.ragnok123.gtscoreboard.scoreboard.DisplaySlot;
import ru.ragnok123.gtscoreboard.scoreboard.Scoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.ScoreboardObjective;

public class Arena extends ITeamArena<Team> {
	
	public int SW_TIME = 60;
	public int SW_PHASE;
	
	public static final int GAME_PHASE_FIRST = 1;
	public static final int GAME_PHASE_SECOND = 2;
	public static final int GAME_PHASE_THIRD = 3;
	public static final int GAME_PHASE_CLEAN = 4;
	public static final int GAME_PHASE_DEATHMATCH = 5;

	public static String MODE_SOLO = "solo";
	public static String MODE_DOUBLES = "doubles";
	public static String MODE_SQUADS = "squads";
	public static String MODE_MEGA = "mega";

	public int maxPlayers = 16;
	public String map = "Voting";
	public Level level;
	public String waitLobby = "wait_lobby";
	public BossBar bossBar;

	public ArrayList<String> maps;

	public ArenaData data;
	public Task timer = null;

	public VotingManager voting;

	public Arena(SkyWarsManager skywars, SWParams params, int id, ArrayList<String> maps) {
		super(skywars, params, id);
		this.maps = maps;
		this.bossBar = new BossBar();
		this.timer = new Timer(this);
		this.voting = new VotingManager(this);
		this.voting.addMaps(this.maps);
		this.voting.run();
		try {
			SkyWars.get().worldMgr.restartArena(this.waitLobby, this.id);
			Server.getInstance().loadLevel(this.waitLobby + "_" + id);
		} catch (IOException e) {
		}
	}

	public void selectLevel() {
		VotingMap winner = this.voting.getWinner();
		String mapName = winner.getName();
		this.map = mapName;
		
		ArenaData data = (ArenaData) this.getGameManager().maps.get(this.map);
		loadArenaLevel();
		try {
			loadArenaData((ArenaData) data.clone());
		} catch (CloneNotSupportedException e) {
			e.printStackTrace();
		}

		this.voting.end();
		this.voting = null;

	}

	protected void loadArenaLevel() {
		try {
			SkyWars.get().worldMgr.restartArena(this.map, this.id);
			Server.getInstance().loadLevel(this.map + "_" + this.id);
			this.level = Server.getInstance().getLevelByName(this.map + "_" + this.id);
		} catch (Exception ex) {
		}
	}

	protected void loadArenaData(ArenaData data) {
		this.data = data;
		this.aliveTeams = new ArrayList<Team>(data.teams);
		for(Vector3 loot : getData().getLoot()) {
			this.level.setBlock(loot, Block.get(BlockID.CHEST));
		}
	}

	public ArenaData getData() {
		return this.data;
	}

	public void waitScoreboard(Player p) {
		GTScoreboard.removeScoreboard(p);
		Scoreboard board = new Scoreboard();
		ScoreboardObjective obj = board.registerNewObjective("sw_" + this.id, Criteria.DUMMY);
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		obj.setDisplayName(SkyWars.boardDisplay);
		obj.registerScore("8", Lang.send(p, new String[] { "&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1" },
				new String[] { String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) }), 8);
		obj.registerScore("7", "    ", 7);
		obj.registerScore("6", Lang.send(p, new String[] { "&fMode: &a%0", "&fРежим: &a%0" },
				new String[] { ((SWParams) getParameters()).getSkyWarsMode().toString() }), 6);
		obj.registerScore("5", "   ", 5);
		obj.registerScore("4", Lang.send(p, new String[] { "&fStarting in &a60s", "&fНачало через &a60с" }), 4);
		obj.registerScore("3", "  ", 3);
		obj.registerScore("2", Lang.send(p, new String[] { "&fKit: &cNONE", "&fКласс: &cОТСУТСТВУЕТ" }), 2);
		obj.registerScore("1", " ", 1);
		obj.registerScore("0", NovaCore.webScore, 0);
		board.addUpdater(b -> {
			String kitName = SkyWars.getPlayer(p).getGameData().getKit() != null
					? TextFormat.GREEN + SkyWars.getPlayer(p).getGameData().getKit().getName()
					: Lang.send(p, new String[] { "&cNONE", "&cОТСУТСТВУЕТ" });

			obj.setScoreText("8", Lang.send(p, new String[] { "&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1" },
					new String[] { String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) }));
			obj.setScoreText("4", Lang.send(p, new String[] { "&fStarting in &a%0s", "&fНачало через &a%0с" },
					new String[] { String.valueOf(this.time) }));
			obj.setScoreText("2", Lang.send(p, new String[] { "&fKit: %0", "&fКласс: %0" }, new String[] { kitName }));
		});
		GTScoreboard.sendScoreboard(p, board);
	}
	/*
	 * SkyWars 
	 * Players: 1/16
	 * 
	 * Mode: INSANE
	 * 
	 * Starting in: 30s
	 * 
	 * Kit: NONE
	 * 
	 * www.nova-play.eu
	 */

	public void gameScoreboard(Player p) {
		GTScoreboard.removeScoreboard(p);
		String kitName = SkyWars.getPlayer(p).getGameData().getKit() != null
				? TextFormat.GREEN + SkyWars.getPlayer(p).getGameData().getKit().getName()
				: Lang.send(p, new String[] { "&cNONE", "&cОТСУТСТВУЕТ" });

		Scoreboard board = new Scoreboard();
		ScoreboardObjective obj = board.registerNewObjective("sw_" + this.id, Criteria.DUMMY);
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		obj.setDisplayName(SkyWars.boardDisplay);
		obj.registerScore("6", Lang.send(p, new String[] { "&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1" },
				new String[] { String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) }), 6);
		obj.registerScore("5", Lang.send(p, new String[] {"&fKills: &c0", "&fУбийств: &c0"}),5);
		obj.registerScore("4", "  ",4);
		obj.registerScore("3", Lang.send(p,new String[] {"&fRefill in 60s", "&fСундуки через 60с"}), 3);
		obj.registerScore("2",Lang.send(p, new String[] { "&fKit: &b%0", "&fКласс: &b%0" }, new String[] { kitName }), 2);
		obj.registerScore("1", " ", 1);
		obj.registerScore("0", "  §ewww.nova-play.eu", 0);
		board.addUpdater(b -> {
			obj.setScoreText("6", Lang.send(p, new String[] { "&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1" },
					new String[] { String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) }));
			if(SW_PHASE <= GAME_PHASE_THIRD) {
				obj.setScoreText("3", Lang.send(p,new String[] {"&fRefill in %0s", "&fСундуки через %0с"}, new String[] {String.valueOf(SW_TIME)}));
			} else {
				obj.setScoreText("3", "        ");
			}
			obj.setScoreText("2",Lang.send(p, new String[] { "&fKit: &b%0", "&fКласс: &b%0" }, new String[] { kitName }));
		});
		GTScoreboard.sendScoreboard(p, board);
	}

	/*
	 * SKYWARS
	 * Players left: 2/16
	 * Kills: 3
	 * 
	 * Mode: INSANE
	 * 
	 * Refill in: 60s
	 * Kit: NONE
	 * 
	 * www.nova-play.eu
	 */


	public void dropItem(Block chest) {
		Chest c = new Chest(chest.asVector3f().asVector3());
		Level l = chest.getLevel();
		if (((SWParams) getParameters()).getSkyWarsMode() == SWType.NORMAL
				|| ((SWParams) getParameters()).getSkyWarsMode() == SWType.RANKED) {
			ChanceAPI helmets = new ChanceAPI();
			helmets.add(new Chance[] { new Chance(Item.get(Item.AIR), 90), new Chance(Item.get(Item.AIR), 85),
					new Chance(Item.get(Item.AIR), 80), new Chance(Item.get(Item.LEATHER_CAP), 75),
					new Chance(Item.get(Item.CHAIN_HELMET), 59), new Chance(Item.get(Item.IRON_HELMET), 46),
					new Chance(Item.get(Item.GOLD_HELMET), 34), new Chance(Item.get(Item.IRON_HELMET), 29),
					new Chance(Item.get(Item.DIAMOND_HELMET), 24), new Chance(Item.get(Item.NETHERITE_HELMET), 20) });
			ChanceAPI chestplates = new ChanceAPI();
			chestplates.add(new Chance[] {new Chance(Item.get(Item.AIR), 70), new Chance(Item.get(Item.LEATHER_TUNIC), 75),
					new Chance(Item.get(Item.CHAIN_CHESTPLATE), 59), new Chance(Item.get(Item.IRON_CHESTPLATE), 46),
					new Chance(Item.get(Item.GOLD_CHESTPLATE), 34), new Chance(Item.get(Item.DIAMOND_CHESTPLATE), 19),
					new Chance(Item.get(Item.NETHERITE_CHESTPLATE), 11)});
			ChanceAPI pants = new ChanceAPI();
			pants.add(new Chance[] {new Chance(Item.get(Item.AIR), 80), new Chance(Item.get(Item.LEATHER_PANTS), 75),
					new Chance(Item.get(Item.CHAIN_LEGGINGS), 59), new Chance(Item.get(Item.IRON_LEGGINGS), 46),
					new Chance(Item.get(Item.GOLD_LEGGINGS), 34), new Chance(Item.get(Item.DIAMOND_LEGGINGS), 19),
					new Chance(Item.get(Item.NETHERITE_LEGGINGS), 11)});
			ChanceAPI boots = new ChanceAPI();
			boots.add(new Chance[] {new Chance(Item.get(Item.AIR), 80), new Chance(Item.get(Item.LEATHER_BOOTS), 75),
					new Chance(Item.get(Item.CHAIN_BOOTS), 59), new Chance(Item.get(Item.IRON_BOOTS), 46),
					new Chance(Item.get(Item.GOLD_BOOTS), 34), new Chance(Item.get(Item.DIAMOND_BOOTS), 19),
					new Chance(Item.get(Item.NETHERITE_BOOTS), 11)});
			ChanceAPI tool = new ChanceAPI();
			
			
			l.dropItem(chest, (Item) helmets.generateRandom());
			l.dropItem(chest, (Item) chestplates.generateRandom());
			l.dropItem(chest, (Item) pants.generateRandom());
			l.dropItem(chest, (Item) boots.generateRandom());
			l.dropItem(chest, getRandomItem());
			l.dropItem(chest, getRandomBlock());
			l.dropItem(chest, getRandomBlock());
		}
	}

	@Override
	public int getMinPlayers() {
		return 2;
	}

	@Override
	public int getMaxPlayers() {
		int i = 2;
		switch (((SWParams) getParameters()).getMapType()) {
		case SOLO:
			i = 12;
			break;
		case DOUBLES:
			i = 24;
			break;
		case SQUADS:
			i = 16;
			break;
		}
		return i;
	}


	@Override
	public void leave(Player p, String cause) {
	}

	@Override
	public void destroyCompletely() {
		// TODO Auto-generated method stub

	}

	@Override
	protected void initGameData(GamePlayer p) {
		SWPlayer player = (SWPlayer)p;
		GameData data = new GameData(player);
		player.setGameData(data);
	}

	@Override
	protected void processSpawn(Player p, GamePlayer pla) {
		SWPlayer pl = (SWPlayer)pla;
		SkyWars.getBossBar().removePlayer(p);
		p.removeAllEffects();
		p.teleport(Server.getInstance().getLevelByName(waitLobby + "_" + id).getSafeSpawn());
		bossBar.addPlayer(p);
		bossBar.setText(p,"Arena: " + TextFormat.AQUA + "sw_"+id);
		p.setGamemode(0);
		p.getInventory().clearAll();
		waitScoreboard(p);
		ActivableItem leaveItem = new ActivableItem(Item.CLOCK, new String[] { "&l&eLEAVE", "&l&eВЫЙТИ" }, plaa -> {
			leave(p, "lobby");
		});
		ActivableItem kitItem = new ActivableItem(Item.IRON_SWORD, new String[] { "&l&dKITS", "&l&dКЛАССЫ" }, player -> {
			pl.kitMgr.showAllKits(pl);
		});
		if(PHASE == 0 || PHASE == 1 && time > 30) {
			p.getInventory().setItem(0, VotingManager.giveVoteItem(p, this.voting));
			p.getInventory().setItem(4,kitItem);
			p.getInventory().setItem(8,leaveItem);
		} else if(PHASE == 1 && time <= 30 && time > 0) {
			p.getInventory().setItem(4,kitItem);
			p.getInventory().setItem(8,leaveItem);
		}
	}

	@Override
	protected void proccessSpectator(Player p, GamePlayer pl) {
		// TODO Auto-generated method stub

	}

	public short[] armor1 = { 298, 298, 314, 298, 298, 314, 298, 298, 314, 302, 302, 302, 302, 302, 302, 306, 306,
			310 };
	public short[] armor2 = { 299, 299, 315, 299, 299, 315, 299, 299, 315, 303, 303, 303, 307, 307, 311, 307, 307,
			311 };
	public short[] armor3 = { 300, 300, 316, 300, 300, 316, 300, 300, 316, 304, 304, 304, 308, 308, 312, 308, 308,
			312 };
	public short[] armor4 = { 301, 301, 317, 301, 301, 317, 301, 301, 317, 305, 305, 305, 309, 309, 313, 309, 309,
			313 };
	public short[] sword1 = { 268, 268, 283, 268, 268, 283, 268, 268, 283, 272, 272, 267, 267, 267, 276, 267, 267,
			276 };
	public String[] itemarray = { "258", "259", "261", "262", "264", "265", "266", "267", "272", "273", "274", "275",
			"277", "278", "279", "280", "287", "318", "297", "320", "322", "332", "344", "350", "364", "366", "357" };
	public short[] blockarray = { 1, 2, 3, 4, 5 };
	
	public int[] toolArray = {Item.TNT, Item.ENDER_PEARL, Item.FLINT_AND_STEEL, Item.BREAD, Item.CARROT, Item.GOLDEN_APPLE,};

	public Item getHelmetItem() {
		return Item.get(armor1[Utils.mt_rand(0, armor1.length)], 0, 1);
	}

	public Item getChestplaceItem() {
		return Item.get(armor2[Utils.mt_rand(0, armor2.length)], 0, 1);
	}

	public Item getLeggingsItem() {
		return Item.get(armor3[Utils.mt_rand(0, armor3.length)], 0, 1);
	}

	public Item getBootsItem() {
		return Item.get(armor4[Utils.mt_rand(0, armor4.length)], 0, 1);
	}

	public Item getSwordItem() {
		return Item.get(sword1[Utils.mt_rand(0, sword1.length)], 0, 1);
	}

	public Item getRandomItem() {
		return Item.get(Short.valueOf(itemarray[Utils.mt_rand(0, itemarray.length)]), 0, Utils.mt_rand(1, 12));
	}

	public Item getRandomBlock() {
		return Item.get(blockarray[Utils.mt_rand(0, blockarray.length)], 0, Utils.mt_rand(12, 64));
	}

}
