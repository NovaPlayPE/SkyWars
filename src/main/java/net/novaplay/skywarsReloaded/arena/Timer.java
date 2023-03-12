package net.novaplay.skywarsReloaded.arena;

import cn.nukkit.block.Block;
import cn.nukkit.block.BlockID;
import cn.nukkit.entity.Entity;
import cn.nukkit.entity.data.EntityMetadata;
import cn.nukkit.math.Vector3;
import cn.nukkit.network.protocol.AddEntityPacket;
import net.novaplay.api.minigames.arena.ArenaTimer;
import net.novaplay.core.lang.Lang;
import net.novaplay.skywarsReloaded.SkyWars;

public class Timer extends ArenaTimer<Arena> {

	public Timer(Arena arena) {
		super(arena);
	}

	@Override
	public void tickCountdown(int second) {
		switch(second) {
		
		case 30:
			arena.selectLevel();
			arena.players.forEach((s, p) -> {
				p.sendMessage(Lang.send(p, new String[] {
						SkyWars.get().getPrefix("a") + "Selected map &e"+arena.map,
						SkyWars.get().getPrefix("a") + "Выбрана карта &e"+arena.map
				}));
			});
			break;
		}
	}

	@Override
	public void tickGame(int second) {
		this.arena.SW_TIME--;
		if(this.arena.SW_PHASE == Arena.GAME_PHASE_FIRST) {
			if(this.arena.SW_TIME == 0) {
				this.arena.SW_PHASE = Arena.GAME_PHASE_SECOND;
				this.arena.SW_TIME = 120;
				for(Vector3 chests : this.arena.getData().loot) {
					this.arena.level.setBlock(chests, Block.get(BlockID.CHEST));
					this.arena.level.getPlayers().forEach((id, player) -> {
						AddEntityPacket pk = new AddEntityPacket();
						pk.type = 93;
						pk.entityRuntimeId = Entity.entityCount++;
						pk.x = (float) chests.x;
						pk.y = (float) chests.y;
						pk.z = (float) chests.z;
						pk.metadata = new EntityMetadata();
						pk.speedX = 0;
						pk.speedY = 0;
						pk.speedZ = 0;
						pk.yaw = 0;
						pk.pitch = 0;
						player.dataPacket(pk);
					});
				}
			}
		} else if(this.arena.SW_PHASE == Arena.GAME_PHASE_SECOND) {
			if(this.arena.SW_TIME == 0) {
				this.arena.SW_PHASE = Arena.GAME_PHASE_THIRD;
				this.arena.SW_TIME = 120;
				for(Vector3 chests : this.arena.getData().loot) {
					this.arena.level.setBlock(chests, Block.get(BlockID.CHEST));
					this.arena.level.getPlayers().forEach((id, player) -> {
						AddEntityPacket pk = new AddEntityPacket();
						pk.type = 93;
						pk.entityRuntimeId = Entity.entityCount++;
						pk.x = (float) chests.x;
						pk.y = (float) chests.y;
						pk.z = (float) chests.z;
						pk.metadata = new EntityMetadata();
						pk.speedX = 0;
						pk.speedY = 0;
						pk.speedZ = 0;
						pk.yaw = 0;
						pk.pitch = 0;
						player.dataPacket(pk);
					});
				}
			}
		}  else if(this.arena.SW_PHASE == Arena.GAME_PHASE_THIRD) {
			if(this.arena.SW_TIME == 0) {
				this.arena.SW_PHASE = Arena.GAME_PHASE_CLEAN;
				this.arena.SW_TIME = 300;
				for(Vector3 chests : this.arena.getData().loot) {
					this.arena.level.setBlock(chests, Block.get(BlockID.CHEST));
					this.arena.level.getPlayers().forEach((id, player) -> {
						AddEntityPacket pk = new AddEntityPacket();
						pk.type = 93;
						pk.entityRuntimeId = Entity.entityCount++;
						pk.x = (float) chests.x;
						pk.y = (float) chests.y;
						pk.z = (float) chests.z;
						pk.metadata = new EntityMetadata();
						pk.speedX = 0;
						pk.speedY = 0;
						pk.speedZ = 0;
						pk.yaw = 0;
						pk.pitch = 0;
						player.dataPacket(pk);
					});
				}
			}
		} else if(this.arena.SW_PHASE == Arena.GAME_PHASE_CLEAN) {
			switch(this.arena.SW_TIME) {
			case 0:
				break;
			case 1:
			case 2:
			case 3:
			case 4:
			case 5:
			case 10:
			case 15:
			case 30:
			case 60:
			case 120:
				this.arena.players.forEach((s, p) -> {
					p.sendMessage(SkyWars.get().getPrefix("a") + Lang.send(p, new String[] {
							"Deathmatch in &b%0 &aseconds.",
							""
					}));
				});
				break;
			}
		}
	}

	@Override
	public int getGameTime() {
		return 15*60;
		/*
		 * 10 minutes - total game
		 * 
		 * 1 minute - first refill
		 * 2 minutes - second refill
		 * 2 minutes - third (last refill)
		 * 5 minutes - clean game
		 * 5 minutes - deatchmatch
		 */
	}

	@Override
	public int getWaitTime() {
		return 60;
	}

	@Override
	public void tickEnd(int second) {
		
	}

}
