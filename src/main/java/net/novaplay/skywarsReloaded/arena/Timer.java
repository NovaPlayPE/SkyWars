package net.novaplay.skywarsReloaded.arena;

import net.novaplay.api.minigames.arena.ArenaTimer;

public class Timer extends ArenaTimer<Arena> {

	public Timer(Arena arena) {
		super(arena);
	}

	@Override
	public void tickCountdown(int second) {
		
	}

	@Override
	public void tickGame(int second) {
		
	}

	@Override
	public int getGameTime() {
		return 300;
	}

	@Override
	public int getWaitTime() {
		return 60;
	}

	@Override
	public void tickEnd(int second) {
		// TODO Auto-generated method stub
		
	}

}
