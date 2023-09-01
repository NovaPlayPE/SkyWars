package net.novaplay.skywarsReloaded;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import java.util.UUID;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.blockentity.BlockEntity;
import cn.nukkit.command.Command;
import cn.nukkit.command.CommandSender;
import cn.nukkit.entity.Entity;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.entity.EntityDamageByEntityEvent;
import cn.nukkit.event.entity.EntityDamageEvent;
import cn.nukkit.event.level.ThunderChangeEvent;
import cn.nukkit.event.level.WeatherChangeEvent;
import cn.nukkit.event.player.PlayerInteractEvent;
import cn.nukkit.event.player.PlayerJoinEvent;
import cn.nukkit.event.player.PlayerLoginEvent;
import cn.nukkit.event.player.PlayerQuitEvent;
import cn.nukkit.event.server.DataPacketReceiveEvent;
import cn.nukkit.item.Item;
import cn.nukkit.math.Vector3;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.nbt.tag.DoubleTag;
import cn.nukkit.nbt.tag.FloatTag;
import cn.nukkit.nbt.tag.ListTag;
import cn.nukkit.network.protocol.LevelEventPacket;
import cn.nukkit.network.protocol.SetLocalPlayerAsInitializedPacket;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.scheduler.NukkitRunnable;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.TextFormat;
import net.novaplay.api.minigames.Minigame;
import net.novaplay.api.minigames.arena.MapType;
import net.novaplay.api.utils.ActivableItem;
import net.novaplay.common.social.Party;
import net.novaplay.core.NovaCore;
import net.novaplay.core.Settings;
import net.novaplay.core.bossbar.BossBar;
import net.novaplay.core.entity.BasicNPC;
import net.novaplay.core.event.NPCClickEvent;
import net.novaplay.core.lang.Lang;
import net.novaplay.core.player.NPlayer;
import net.novaplay.core.social.PartyManager;
import net.novaplay.skywarsReloaded.arena.Arena;
import net.novaplay.skywarsReloaded.arena.SWParams;
import net.novaplay.skywarsReloaded.manager.SkyWarsManager;
import net.novaplay.skywarsReloaded.manager.world.ArenaWorldManager;
import ru.ragnok123.gtscoreboard.GTScoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.Criteria;
import ru.ragnok123.gtscoreboard.scoreboard.DisplaySlot;
import ru.ragnok123.gtscoreboard.scoreboard.Scoreboard;
import ru.ragnok123.gtscoreboard.scoreboard.ScoreboardObjective;
import ru.ragnok123.menuAPI.form.impl.SimpleFormMenu;
import ru.ragnok123.menuAPI.form.impl.elements.Button;
import ru.ragnok123.menuAPI.form.impl.response.ButtonResponse;

public class SkyWars extends Minigame{
	
	public static SkyWars instance;
	public String prefix = "§f[§bSky§fWars] ";
	public static String boardDisplay = "§l§bSKY§fWARS";
	public static BossBar mainBar;
	public ArenaWorldManager worldMgr;
	
	public static HashMap<String, SWPlayer> sw_players = new HashMap<String, SWPlayer>();
	
	public void onEnable() {
		instance = this;
		mainBar = new BossBar();
		new File(getServer().getDataPath() + "arenas/").mkdirs();
		getServer().getPluginManager().registerEvents(this,this);
		
		worldMgr = new ArenaWorldManager();
		worldMgr.cleanDirectory(new File(getServer().getDataPath()+"worlds/"));
		arenaManager = new SkyWarsManager(this);
	}
	
	public String getPrefix(String s) {
		return prefix + " §" +s;
	}
	
	public static SWPlayer getPlayer(Player player) {
		return getPlayer(player.getName());
	}
	
	public static SWPlayer getPlayer(String nickname) {
		return sw_players.get(nickname.toLowerCase());
	}
	
	public void addPlayer(Player p, SWPlayer d) {
		addPlayer(p.getName(),d);
	}
	
	public void addPlayer(String nick, SWPlayer d) {
		sw_players.put(nick.toLowerCase(),d);
	}
	
	public static BossBar getBossBar() {
		return mainBar;
	}
	
	public static SkyWars get() {
		return instance;
	}
	
	public String getBarText() {
		return "§a"+Settings.SERVER_ID + "§7| §fPlayers: §b"+String.valueOf(getServer().getOnlinePlayers().size());
	}
	
	
	@SuppressWarnings("deprecation")
	@EventHandler
	public void join(PlayerJoinEvent e) {
		Player p = e.getPlayer();
		SWPlayer d = getPlayer(p);
		p.getFoodData().setLevel(20);
		
		getServer().getScheduler().scheduleDelayedTask(new Runnable() {
			public void run() {
				getBossBar().addPlayer(p);
				getBossBar().setText(getBarText());
				
				Scoreboard board = new Scoreboard();
				ScoreboardObjective obj = board.registerNewObjective("skywars_hub", Criteria.DUMMY);
				obj.setDisplaySlot(DisplaySlot.SIDEBAR);
				
				obj.setDisplayName("§2> §bSky§fWars §2<");
				obj.registerScore("skywars_rank", Lang.send(p, new String[] {
						"&7>> Rank: "+d.getPrefix(),
						"&7>> Ранк: "+d.getPrefix()
				}),5);
				obj.registerScore("scoreboard_wins", Lang.send(p, new String[] {
						"&7>> Wins: &f"+String.valueOf(d.getWins()),
						"&7>> Побед: &f"+String.valueOf(d.getWins())
				}),4);
				obj.registerScore("scoreboard_games",Lang.send(p, new String[] {
						"&7>> Games: &f"+String.valueOf(d.getGames()),
						"&7>> Игр сыграно: &f"+String.valueOf(d.getGames())
				}),3);
				obj.registerScore("scoreboard_progress", Lang.send(p, new String[] {
						"&7>> Progress: " +d.getProgress(),
						"&7>> Прогресс: " + d.getProgress()
				}),2);
				obj.registerScore("scoreboard_line", " ",1);
				obj.registerScore("scoreboard_web", "§e  www.nova-play-eu",0);
				board.addUpdater(b -> {
					obj.setScoreText("skywars_rank", Lang.send(p, new String[] {
							"&7>> Rank: "+d.getPrefix(),
							"&7>> Ранк: "+d.getPrefix()
					}));
					obj.setScoreText("scoreboard_wins", Lang.send(p, new String[] {
							"&7>> Wins: &f"+String.valueOf(d.getWins()),
							"&7>> Побед: &f"+String.valueOf(d.getWins())
					}));
					obj.setScoreText("scoreboard_games",Lang.send(p, new String[] {
							"&7>> Games: &f"+String.valueOf(d.getGames()),
							"&7>> Игр сыграно: &f"+String.valueOf(d.getGames())
					}));
					obj.setScoreText("scoreboard_progress", Lang.send(p, new String[] {
							"&7>> Progress: " +d.getProgress(),
							"&7>> Прогресс: " + d.getProgress()
					}));
					obj.setScoreText("scoreboard_line", " ");
					obj.setScoreText("scoreboard_web", "§e  www.nova-play-eu");
				});
				GTScoreboard.sendScoreboard(p, board);
				d.setMainBoard(board);
				p.getInventory().clearAll();
				giveItems(p);
			}
		},20);
	}
	
	public void giveItems(Player pl) {
		pl.getInventory().setItem(0, new ActivableItem(Item.BOOK, new String[] {"&bSTATS","&bТАТИСТИКИ"}, p -> {
			SWPlayer d = getPlayer(pl);
			
			String currentRank = d.getPrefix();
			String rankToUpdate = String.valueOf(d.getExperience()) + "/"+String.valueOf(d.getRequiredExp(d.getRank()));
			
			String wins = String.valueOf(d.getWins());
			String games = String.valueOf(d.getGames());
			
			String kills = String.valueOf(d.getKills());
			String deaths = String.valueOf(d.getDeaths());
			String kd = String.valueOf((double)d.getKills()/(double)d.getDeaths());
			String topKillsPerRound = String.valueOf(d.getTopKills());
			
			SimpleFormMenu menu = new SimpleFormMenu(Lang.send(p, new String[] {"&bSTATS","&bТАТИСТИКИ"}),
					Lang.send(p, new String[] {"&eYour game stats","&eВаши игровые статистики"}) + "\n\n" +
							Lang.send(p, new String[] {"&cCurrent rank: "+currentRank, "&cНынешний ранк: "+currentRank}) + "\n" +
							Lang.send(p, new String[] {"&cProgress: &a"+rankToUpdate+" &eexp","&cПрогресс: &a"+rankToUpdate+ " &eexp"}) + "\n\n" +
							Lang.send(p, new String[] {"&aGames played: &b"+games, "&aИгр сыграно: &b"+games}) + "\n"+
							Lang.send(p, new String[] {"&aGames won: &b"+wins, "&aИгр выиграно: &b"+wins}) + "\n\n" +
							Lang.send(p, new String[] {"&fKills: &b" + kills, "&fУбийств: &b"+kills}) + "\n" +
							Lang.send(p, new String[] {"&fDeaths: &b"+deaths,"&fСмертей: &b"+deaths}) + "\n" +
							"§fK/D: §b" + kd + "\n" +
							Lang.send(p, new String[] {"&fTop kills per round: &b"+topKillsPerRound, "&fТоп убийств за игру: &b"+topKillsPerRound})
					);
			menu.show(pl);
		}));
		pl.getInventory().setItem(8, new ActivableItem(Item.COMPASS, new String[] {"&eBACK TO HUB","&bНАЗАД В ХАБ"}, p ->{
			NPlayer d = NovaCore.getPlayer(pl.getName());
			d.transferToLobby();
		}));
	}
	
/*	@EventHandler
	public void joinToArena(EntityDamageEvent ev) {
		if(ev instanceof EntityDamageByEntityEvent) {
			EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)ev;
			if(e.getEntity() instanceof BasicNPC) {
				e.setCancelled();
				BasicNPC lobbyNpc = (BasicNPC)e.getEntity();
				Player p = (Player)e.getDamager();
				SWPlayer d = getPlayer(p);
				if(lobbyNpc.getNpcId().equals("kit")) {
					d.kitMgr.showBuyMainMenu(d);
				}
			}if(e.getEntity() instanceof NPC) {
				e.setCancelled();
				NPC npc = (NPC)e.getEntity();
				Player p = (Player)e.getDamager();
				SimpleFormMenu menu = new SimpleFormMenu(getNpcMode(npc.getGamemodeId()), "");
				for(Arena a : this.swManager.arenas) {
					if(a.gameType == getTypeByString(npc.getGamemodeId())) {
						menu.addButton("§l§aArena: "+getArenaStatus(a)+a.id+" §b"+String.valueOf(a.players.size()) + "§7/§b" + String.valueOf(a.maxPlayers) + "\n§l§eMap: "+a.map, new ButtonResponse() {
							@Override
							public void onResponse(Player arg0, Button arg1) {
								if(!a.addPlayer(p)) {
									p.sendMessage(Lang.send(p, new String[] {
											SkyWars.getPrefix("c")+"Sorry, but this arena is not joinable",
											SkyWars.getPrefix("c")+"Извините, но эта арена недоступна"
									}));
								}
							}
						});
					}
				}
				menu.show(p);
			}
		}
	}*/
	
	@EventHandler
	public void handleNPC(NPCClickEvent ev) {
		Player p = ev.getPlayer();
		SWPlayer d = (SWPlayer) getPlayer(p.getName());
		net.novaplay.core.entity.NPC npc = ev.getNPC();
		if(npc.getNpcId().equals("kit")) {
			d.kitMgr.showBuyMainMenu(d);
		} else if(npc.getNpcId().contains("sw_type")) {
			String type = npc.getNpcId();
			if(PartyManager.isInParty(p)) {
				Party party = PartyManager.getPartyByPlayer(p);
				if(!party.isOwner(p.getName())) {
					p.sendMessage(SkyWars.get().getPrefix("c") + Lang.send(p, new String[] {
							"Sorry, but only party leader can decide to join the game",
							"Увы, но только владелец парти может присоединить к игре"
					}));
				} else {
					SWType typ = SWType.searchType(type);
					SimpleFormMenu switcher = new SimpleFormMenu(typ.getFormTitle(), Lang.send(
							p,
							typ.getTranslations(),
							new String[] {
									String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.SOLO))),
									String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.DOUBLES))),
									String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.SQUADS)))
									}
							));
					addButtons(p,switcher,typ,party);
					switcher.show(p);
				}
			} else {
				SWType typ = SWType.searchType(type);
				SimpleFormMenu switcher = new SimpleFormMenu(typ.getFormTitle(), Lang.send(
						p,
						typ.getTranslations(),
						new String[] {
								String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.SOLO))),
								String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.DOUBLES))),
								String.valueOf(((SkyWarsManager) arenaManager).getAllPlayers(new SWParams(typ, MapType.SQUADS)))
								}));
				addButtons(p,switcher,typ,null);
				switcher.show(p);
			}
		}
	}
	
	public void addButtons(Player player, SimpleFormMenu menu, SWType type, Party party) {
		menu.addButton(TextFormat.BOLD + "" + TextFormat.LIGHT_PURPLE + "SOLO", new ButtonResponse() {
			@Override
			public void onResponse(Player player, Button button) {
					SWParams params = new SWParams(type, MapType.SOLO);
					if(party != null) {
						getArenaManager().getAvailableArena(params,party).addParty(party);
					} else {
						getArenaManager().getAvailableArena(params).addPlayer(player);
					}
			}
		});
	}
	
	@EventHandler
	public void antiRain(WeatherChangeEvent e) {
		if(e.toWeatherState()) {
			e.setCancelled();
		}
	}
	
	@EventHandler
	public void antiThunder(ThunderChangeEvent e) {
		if(e.toThunderState()) {
			e.setCancelled();
		}
	}
	
	public String getArenaStatus(Arena a) {
		String status = "";
		if(a.PHASE == 0 || a.PHASE == 1 && a.time > 30) {
			status = "§2";
		} else if(a.PHASE == 1 && a.time <= 30) {
			status = "§6";
		} else if(a.PHASE >= 2) {
			status = "§4";
		}
		return status;
	}

	
	public String getNpcMode(String mode) {
		String regime = "";
		switch(mode) {
		case "normal":
			regime = "§l§bNORMAL\n§7TAP TO JOIN";
			break;
		case "insane":
			regime = "§l§cINSANE\n§7TAP TO JOIN";
			break;
		case "normal_r":
			regime = "§l§bNORMAL RANKED\n§7TAP TO JOIN";
			break;
		case "insane_r":
			regime = "§l§cINSANE RANKED\n§7TAP TO JOIN";
			break;
		case "lucky":
			regime = "§l§eLUCKY\n§7TAP TO JOIN";
			break;
		}
		return regime;
	}
	
	public CompoundTag getPlayerNBT(Player pos, Vector3 vector, String id, String gamemode) {
		CompoundTag nbt = new CompoundTag()
				.putList(new ListTag<DoubleTag>("Pos")
						.add(new DoubleTag("", pos.getX()))
						.add(new DoubleTag("", pos.getY())) //maybe work?
						.add(new DoubleTag("", pos.getZ())))
		        .putList(new ListTag<DoubleTag>("Motion")
		        		.add(new DoubleTag("", vector.x))
		        		.add(new DoubleTag("", vector.y))
		        		.add(new DoubleTag("", vector.z)))
		        .putList(new ListTag<FloatTag>("Rotation")
		        		.add(new FloatTag("", (float) pos.getYaw()))
		        		.add(new FloatTag("", (float) pos.getPitch())))
		        .putString("NpcId", id)
		        .putString("GamemodeId",gamemode)
		        .putCompound("Skin", new CompoundTag()
						.putByteArray("Data", pos.getSkin().getSkinData().data)
						.putString("ModelId",UUID.randomUUID().toString())
						.putString("GeometryName", "geometry.humanoid.custom")
						.putByteArray("GeometryData",pos.getSkin().getGeometryData().getBytes(StandardCharsets.UTF_8)))
				.putBoolean("Sneak", pos.isSneaking());
		return nbt;
	}

	@Override
	public String getPrefix() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void handleSpawn(Player p, SpawnReason join) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void loadMinigame() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void loadModes() {
		// TODO Auto-generated method stub
		
	}

	@Override
	public String getMinigameCommand() {
		// TODO Auto-generated method stub
		return null;
	}
	
}