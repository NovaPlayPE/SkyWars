package net.novaplay.skywarsReloaded.util;

import cn.nukkit.item.Item;

import lombok.Getter;

public class ChestItem {
	
	@Getter
	private Item item;
	@Getter
	private double chance = 0.0D;
	
	public ChestItem(Item item, double chance) {
		this.item = item;
		this.chance = chance;
	}
	
}