package net.novaplay.skywarsReloaded.arena;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.Block;
import cn.nukkit.item.Item;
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
import net.novaplay.api.utils.Chance;
import net.novaplay.api.utils.ChanceAPI;
import net.novaplay.core.NovaCore;
import net.novaplay.core.bossbar.BossBar;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SWType;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.manager.SkyWarsManager;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.util.Chest;
import net.novaplay.skywarsReloaded.util.ChestItem;
import ru.ragnok123.gtscoreboard.scoreboard.Criteria;
import ru.ragnok123.gtscoreboard.scoreboard.DisplaySlot;
import ru.ragnok123.gtscoreboard.scoreboard.Scoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.ScoreboardObjective;

public class Arena extends ITeamArena{
	
	public static String MODE_SOLO = "solo";
	public static String MODE_DOUBLES = "doubles";
	public static String MODE_SQUADS = "squads";
	
	public int maxPlayers = 16;
	public String map = "Voting";
	public Level level;
	public String waitLobby = "wait_lobby";
	public BossBar bossBar;
	
	public ArrayList<String> maps;
	
	public ArenaData data;
	public ArrayList<Team> aliveTeams = new ArrayList<Team>();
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
		
		loadArenaLevel();
		loadArenaData((ArenaData)this.getGameManager().maps.get(this.map));
		
		this.voting.end();
		
	}
	
	public void loadArenaLevel() {
		try {
			SkyWars.get().worldMgr.restartArena(this.map, this.id);
			Server.getInstance().loadLevel(this.map + "_" + this.id);
		} catch (Exception ex) {}
	}
	
	public void loadArenaData(ArenaData data) {
		this.data = data;
		this.aliveTeams = new ArrayList<Team>(data.teams);
	}
	
	public ArenaData getData() {
		return this.data;
	}
	
	public ArrayList<Team> getTeams(){
		return this.aliveTeams;
	}
	
	
	public boolean addPlayer(Player player) {
		SWPlayer pl = null;
		if(PHASE >= 2) {
			return false;
		}
		if(players.size() >= maxPlayers) {
			return false;
		}
		
		if(PHASE == 0 || (PHASE == 1 && time > 15 && time <=30)) {
			
		}else if(PHASE == 1 && time <= 15) {
			getAvailableTeams().get(0).addPlayer(player);
		}
		
		return true;
	}
	
	public void voteScoreboard(Player p) {
		Scoreboard board = new Scoreboard();
		ScoreboardObjective obj = board.registerNewObjective("sw_" + this.id, Criteria.DUMMY);
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		obj.setDisplayName(SkyWars.boardDisplay);
		obj.registerScore("8", Lang.send(p, new String[] {"&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1"}, new String[] {
				String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) 
		}), 8);
		obj.registerScore("7", "    ", 7);
		obj.registerScore("6", Lang.send(p, new String[] {"&fMode: &a%0", "&fРежим: &a%0"}, new String[] {((SWParams)getParameters()).getMode()}),6);
		obj.registerScore("5", "   ", 5);
		obj.registerScore("4", Lang.send(p, new String[] { "&fStarting in &a60s", "&fНачало через &a60с" }),4);
		obj.registerScore("3", "  ", 3);
		obj.registerScore("2", Lang.send(p, new String[] {"&fKit: &cNONE", "&fКласс: &cОТСУТСТВУЕТ"}),2);
		obj.registerScore("1", " ", 1);
		obj.registerScore("0", NovaCore.webScore, 0);
		board.addUpdater(b -> {
			String kitName = SkyWars.getPlayer(p).getGameData().getKit() != null ? TextFormat.GREEN + SkyWars.getPlayer(p).getGameData().getKit().getName() :
				Lang.send(p, new String[] {
					"&cNONE",
					"&cОТСУТСТВУЕТ"
			});
			
			obj.setScoreText("8", Lang.send(p, new String[] {"&fPlayers: &a%0/%1", "&fИгроков: &a%0/%1"}, new String[] {
				String.valueOf(this.players.size()), String.valueOf(getMaxPlayers()) 
			}));
			obj.setScoreText("4", Lang.send(p, new String[] { "&fStarting in &a%0s", "&fНачало через &a%0с"}, new String[] {
					String.valueOf(this.time)
			}));
			obj.setScoreText("2", Lang.send(p, new String[] {"&fKit: %0", "&fКласс: %0"}, new String[] {kitName}));
		});
	}
	/*
	 * 	    SkyWars
	 * 	Players: 1/16
	 * 
	 * 	Mode: INSANE
	 *  
	 *  Starting in: 30s
	 *  
	 *  Kit: NONE
	 *  
	 *    www.nova-play.eu
	 */
	
	public void gameScoreboard(Player p) {
		String kitName = SkyWars.getPlayer(p).getGameData().getKit() != null ? TextFormat.GREEN + SkyWars.getPlayer(p).getGameData().getKit().getName() :
			Lang.send(p, new String[] {
				"&cNONE",
				"&cОТСУТСТВУЕТ"
		});
	
		Scoreboard board = new Scoreboard();
		ScoreboardObjective obj = board.registerNewObjective("sw_" + this.id, Criteria.DUMMY);
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		obj.setDisplayName(Lang.send(p, new String[] {"&c---&2Map: &e%0&c---", "&c---&2Карта: &e%0&c---"}, new String[] {this.map}));
		obj.registerScore("2", Lang.send(p, new String[] {"&7>> &fKit: &b%0", "&7>> &fКласс: &b%0"}, new String[] {kitName}),2);
		obj.registerScore("1", " ", 1);
		obj.registerScore("0", "  §ewww.nova-play.eu", 0);
		
	}
	/**
	 * 	   ---Map: mapicka--
	 *  >> Players(Teams) remains		10/9
	 *  >> 0							9/8
	 *  								8/7
	 *  >> Kills						7/6	
	 *  >> 0							6/5
	 *  								5/4
	 *  >> Team: YELLOW					4
	 *  >> Chest refill in: 00:05		3
	 *  >> Kit: NONE					2
	 *  								1
	 *    www.nova-play.eu				0
	 */
	
	
	public boolean game(Player player) {
		return this.players.containsKey(player.getName());
	}
	
	public ArrayList<Team> getAvailableTeams(){
		ArrayList<Team> teams = new ArrayList<Team>();
		for(Team availableTeams : aliveTeams) {
			if(availableTeams.players.size() < availableTeams.maxMembers) {
				teams.add(availableTeams);
			}
		}
		return teams;
	}
	
	public Team getTeam(Player player) {
		Team team = null;
		for(Team teams : getTeams()) {
			if(teams.players.containsKey(player.getName())) {
				team = teams;
			}
		}
		return team;
	}
	
	public void dropItem(Block chest) {
		Chest c = new Chest(chest.asVector3f().asVector3());
		Level l = chest.getLevel();
		if(((SWParams)getParameters()).getSkyWarsMode() == SWType.NORMAL || ((SWParams)getParameters()).getSkyWarsMode() == SWType.RANKED) {
			ChanceAPI api = new ChanceAPI();
			api.add(new Chance[] {
					new Chance(Item.get(Item.AIR),90),
					new Chance(Item.get(Item.AIR),85),
					new Chance(Item.get(Item.AIR),80),
					new Chance(Item.get(Item.LEATHER_CAP), 75),
					new Chance(Item.get(Item.CHAIN_HELMET), 59),
					new Chance(Item.get(Item.IRON_HELMET), 46),
					new Chance(Item.get(Item.GOLD_HELMET), 34),
					new Chance(Item.get(Item.IRON_HELMET), 29),
					new Chance(Item.get(Item.DIAMOND_HELMET), 24),
					new Chance(Item.get(Item.NETHERITE_HELMET), 20)
			});
			};
			ChestItem[] chestplate = new ChestItem[] {
					new ChestItem(Item.get(Item.AIR),90),
					new ChestItem(Item.get(Item.AIR),85),
					new ChestItem(Item.get(Item.AIR),80),
					new ChestItem(Item.get(Item.LEATHER_TUNIC),75),
					new ChestItem(Item.get(Item.CHAIN_CHESTPLATE),59),
					new ChestItem(Item.get(Item.IRON_CHESTPLATE), 46),
					new ChestItem(Item.get(Item.GOLD_CHESTPLATE),34),
					new ChestItem(Item.get(Item.IRON_CHESTPLATE),19),
					new ChestItem(Item.get(Item.DIAMOND_CHESTPLATE),9)
			};
			ChestItem[] pants = new ChestItem[] {
					new ChestItem(Item.get(Item.AIR),90),
					new ChestItem(Item.get(Item.AIR),85),
					new ChestItem(Item.get(Item.AIR),80),
					new ChestItem(Item.get(Item.LEATHER_PANTS),75),
					new ChestItem(Item.get(Item.CHAIN_LEGGINGS),59),
					new ChestItem(Item.get(Item.IRON_LEGGINGS), 46),
					new ChestItem(Item.get(Item.GOLD_LEGGINGS),34),
					new ChestItem(Item.get(Item.IRON_LEGGINGS),19),
					new ChestItem(Item.get(Item.DIAMOND_LEGGINGS),9)
			};
			ChestItem[] boots = new ChestItem[] {
					new ChestItem(Item.get(Item.AIR),90),
					new ChestItem(Item.get(Item.AIR),85),
					new ChestItem(Item.get(Item.AIR),80),
					new ChestItem(Item.get(Item.LEATHER_BOOTS),75),
					new ChestItem(Item.get(Item.CHAIN_BOOTS),59),
					new ChestItem(Item.get(Item.IRON_BOOTS), 46),
					new ChestItem(Item.get(Item.GOLD_BOOTS),34),
					new ChestItem(Item.get(Item.IRON_BOOTS),19),
					new ChestItem(Item.get(Item.DIAMOND_BOOTS),9)
			};
			
			ChestItem[] bow = new ChestItem[] {
					new ChestItem(Item.get(Item.BOW),50),
					new ChestItem(Item.get(Item.AIR),50)
			};
			
			
			//c.generateRandomHelmet(l,helmet);
			c.generateRandomChestplate(l,chestplate);
			c.generateRandomLeggings(l, pants);
			c.generateRandomBoots(l,boots);
			
			c.generateRandomWeapon(l, bow);
	}
	
	public void kill(Player target, Arena a, String reason) {
		kill(target,null,a,reason);
	}
	
	public void kill(Player target, Player damager, Arena a,String reason) {
		SWPlayer targeter = SkyWars.getPlayer(target.getName());
		if(damager != null) {
			SWPlayer attacker = SkyWars.getPlayer(damager.getName());	
			if(reason.equals("kill")) {
				players.forEach((s,p) -> {
					p.sendMessage(Lang.send(p, new String[] {
						//SkyWars.getPrefix("a")+"Player "+attacker.getGameNick() + " &asmashed player " + targeter.getGameNick() + " &ainto cocktail",	
						//SkyWars.getPrefix("a")+"Игрок "+attacker.getGameNick() + " &aраздавил игрока " + targeter.getGameNick() + " &aв хороший коктейль"
					}));
				});
				if(attacker.getGameData().hasKit()) {
					attacker.getGameData().getKit().kill(damager,target);
				}
				NPlayer dat = attacker.getBaseData();
				dat.addMoney(5);
				dat.addExperience(5);
				attacker.getGameData().addKills(1);
				//if(a.gameType == SWType.NORMAL_RANKED || a.gameType == SWType.INSANE_RANKED) {
					//here is ranked stuff...
				//	attacker.getGameData().addExperience(1);
				//}
				//targeter.getGameData().damager = null;
				//attacker.getGameData().target = null;
			}
		}
		SWPlayer player = SkyWars.getPlayer(target.getName());
		//player.addDeaths(1);
		if(reason.equals("void")) {
			players.forEach((s,p) -> {
				p.sendMessage(Lang.send(p, new String[] {
						//SkyWars.getPrefix("a") + "Player "+ player.getGameNick() + " &ajust died, continue fight",
						//SkyWars.getPrefix("a") + "Игрок "+ player.getGameNick() + " &aчто-то приуныл, продолжайте сражаться"
				}));
			});
		}
		player.getPlayer().setMaxHealth(20);
		player.getPlayer().setHealth(20);
		player.getPlayer().removeAllEffects();
		//player.getArena().getTeam(target).removePlayer(target);
		target.getFoodData().setFoodLevel(20);
		target.getInventory().clearAll();
		//a.leave(target,"lobby");
		//player.addLoses(1);
	}

	@Override
	public int getMinPlayers() {
		return 2;
	}

	@Override
	public int getMaxPlayers() {
		int i = 2;
		switch(((SWParams)getParameters()).getMapType()) {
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
	public void leaveArena(Player p) {
	}

	@Override
	public void leave(Player p, String cause) {
	}


	@Override
	public int getId() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void destroyCompletely() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void initGameData(GamePlayer p) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void processSpawn(Player p, GamePlayer pl) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void proccessSpectator(Player p, GamePlayer pl) {
		// TODO Auto-generated method stub
		
	}

}
