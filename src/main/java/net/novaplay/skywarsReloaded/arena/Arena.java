package net.novaplay.skywarsReloaded.arena;

import java.util.ArrayList;
import java.util.HashMap;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.block.Block;
import cn.nukkit.item.Item;
import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;
import cn.nukkit.scheduler.Task;
import net.novaplay.api.minigames.arena.IArena;
import net.novaplay.core.bossbar.BossBar;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.skywarsReloaded.SWPlayer;
import net.novaplay.skywarsReloaded.SkyWars;
import net.novaplay.skywarsReloaded.arena.object.Team;
import net.novaplay.skywarsReloaded.arena.voting.VotingManager;
import net.novaplay.skywarsReloaded.arena.voting.VotingMap;
import net.novaplay.skywarsReloaded.manager.SkyWarsManager;
import net.novaplay.skywarsReloaded.maps.ArenaData;
import net.novaplay.skywarsReloaded.maps.GameType;
import net.novaplay.skywarsReloaded.maps.PlayerType;
import net.novaplay.skywarsReloaded.util.Chest;
import net.novaplay.skywarsReloaded.util.ChestItem;
import ru.ragnok123.gtscoreboard.scoreboard.Criteria;
import ru.ragnok123.gtscoreboard.scoreboard.DisplaySlot;
import ru.ragnok123.gtscoreboard.scoreboard.Scoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.ScoreboardObjective;

public class Arena extends IArena{

	public static int WAITING_FOR_PLAYERS = 0;
	public static int COUNTDOWN = 1;
	public static int ANTI_DAMAGE = 2;
	public static int GAME = 3;
	public static int FINAL = 4;
	public static int POST_GAME = 5;
	
	public int PHASE = 0;
	public int time;
	
	public String id;
	public HashMap<String, Player> players = new HashMap<String, Player>();
	public HashMap<String,Player> spectators = new HashMap<String,Player>();
	public int maxPlayers = 16;
	public String map = "Voting";
	public Level level;
	public String waitLobby = "wait_lobby";
	public BossBar bossBar;
	
	public SkyWarsManager skywars;
	public GameType gameType;
	public PlayerType playerType;
	public String[] maps;
	
	public ArenaData data;
	public ArrayList<Team> aliveTeams = new ArrayList<Team>();
	public Task timer; 
	
	public VotingManager voting;
	
	public ArrayList<Vector3> openedChests = new ArrayList<Vector3>();
	
	public Arena(SkyWarsManager skywars, String id, GameType gameType, PlayerType playerType, String[] maps) {
		this.skywars = skywars;
		this.id = id;
		this.gameType = gameType;
		this.playerType = playerType;
		this.maps = maps;
		this.bossBar = new BossBar();
		this.timer = new Timer(this);
		this.voting = new VotingManager(this);
		this.voting.addMaps(this.maps);
		this.voting.run();
	}
	
	public void selectLevel() {
		VotingMap winner = this.voting.getWinner();
		String mapName = winner.getName();
		this.map = mapName;
		
		loadArenaLevel();
		loadArenaData(this.skywars.maps.get(this.gameType).get(this.map));
		
		this.voting.end();
		
	}
	
	public void reload() {
		aliveTeams = new ArrayList<Team>();
		level.unload();
		
		map = "Voting";
		level = null;
		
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
		
	}
	/*
	 * 	    SkyWars
	 * 	>> GameType
	 *  >> INSANE
	 *  
	 *  >> Kit: NONE
	 *  
	 *    www.nova-play.eu
	 */
	
	public void gameScoreboard(Player p) {
		String kitName = SkyWars.getPlayer(p).getGameData().getKit() != null ? SkyWars.getPlayer(p).getGameData().getKit().getName() :
			Lang.send(p, new String[] {
				"NONE",
				"ОТСУТСТВУЕТ"
			});
	
		Scoreboard board = new Scoreboard();
		ScoreboardObjective obj = board.registerNewObjective(this.id, Criteria.DUMMY);
		obj.setDisplaySlot(DisplaySlot.SIDEBAR);
		obj.setDisplayName(Lang.send(p, new String[] {"&c---&2Map: &e%0&c---", "&c---&2Карта: &e%0&c---"}, new String[] {this.map}));
		if(this.playerType == PlayerType.SOLO) {
			
		} else {
			
		}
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
		if(gameType == GameType.NORMAL || gameType == GameType.NORMAL_RANKED) {
			ChestItem[] helmet = new ChestItem[] {
					new ChestItem(Item.get(Item.AIR),90),
					new ChestItem(Item.get(Item.AIR),85),
					new ChestItem(Item.get(Item.AIR),80),
					new ChestItem(Item.get(Item.LEATHER_CAP),75),
					new ChestItem(Item.get(Item.CHAIN_HELMET),59),
					new ChestItem(Item.get(Item.IRON_HELMET), 46),
					new ChestItem(Item.get(Item.GOLD_HELMET),34),
					new ChestItem(Item.get(Item.IRON_HELMET),19),
					new ChestItem(Item.get(Item.DIAMOND_HELMET),9)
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
			
			
			c.generateRandomHelmet(l,helmet);
			c.generateRandomChestplate(l,chestplate);
			c.generateRandomLeggings(l, pants);
			c.generateRandomBoots(l,boots);
			
			c.generateRandomWeapon(l, bow);
		} else if(gameType == GameType.INSANE || gameType == GameType.INSANE_RANKED) {
			
		}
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
						SkyWars.getPrefix("a")+"Player "+attacker.getGameNick() + " &asmashed player " + targeter.getGameNick() + " &ainto cocktail",	
						SkyWars.getPrefix("a")+"Игрок "+attacker.getGameNick() + " &aраздавил игрока " + targeter.getGameNick() + " &aв хороший коктейль"
					}));
				});
				if(attacker.getGameData().hasKit()) {
					attacker.getGameData().getKit().kill(damager,target);
				}
				NPlayer dat = attacker.getBaseData();
				dat.addMoney(5);
				dat.addExperience(5);
				attacker.getGameData().addKills(1);
				if(a.gameType == GameType.NORMAL_RANKED || a.gameType == GameType.INSANE_RANKED) {
					//here is ranked stuff...
					attacker.getGameData().addExperience(1);
				}
				//targeter.getGameData().damager = null;
				//attacker.getGameData().target = null;
			}
		}
		SWPlayer player = SkyWars.getPlayer(target.getName());
		//player.addDeaths(1);
		if(reason.equals("void")) {
			players.forEach((s,p) -> {
				p.sendMessage(Lang.send(p, new String[] {
						SkyWars.getPrefix("a") + "Player "+ player.getGameNick() + " &ajust died, continue fight",
						SkyWars.getPrefix("a") + "Игрок "+ player.getGameNick() + " &aчто-то приуныл, продолжайте сражаться"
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
		int num = 2;
		switch(this.playerType) {
		case SOLO:
			num = 2;
			break;
		case DUOS:
			num = 4;
			break;
		case TRIOS:
			num = 6;
			break;
		case SQUADS:
			num = 8;
			break;
		}
		return 2;
	}

	@Override
	public int getMaxPlayers() {
		int num = 0;
		switch(this.playerType) {
		case SOLO:
			num = 8;
			break;
		case DUOS:
			num = 16;
			break;
		case TRIOS: 
			num = 12;
			break;
		case SQUADS:
			num = 16;;
			break;
		}
		return num;
	}

	@Override
	public void leaveArena(Player p) {
	}

	@Override
	public void leave(Player p, String cause) {
	}

	@Override
	public void addSpectator(Player p) {
	}

	@Override
	public int getId() {
		// TODO Auto-generated method stub
		return 0;
	}

}
