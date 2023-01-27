package net.novaplay.skywarsReloaded.util;

import java.util.Random;

import cn.nukkit.item.Item;
import cn.nukkit.level.Level;
import cn.nukkit.math.Vector3;

public class Chest {
	
	private Vector3 vector;
	
	public Chest(Vector3 v) {
		this.vector = v;
		this.vector.add(0,1.5,0);
	}
	
	public void dropChest() {
		
	}
	
	public int mt_rand(int min, int max) {
 		return (int) (Math.random()*(max-min))+min;
 	}
	
	private Item generate(ChestItem[] items) {
		int tries = 0;
		ChestItem item = null;
		while(tries < 100 && item == null) {
			tries++;
			ChestItem it = items[new Random().nextInt(items.length)];
			if((double)mt_rand(1,99) <= it.getChance()) {
				item = it;
			}
		}
		return item.getItem();
	}
	
	public void generateRandomHelmet(Level level, ChestItem[] item) {
		level.dropItem(this.vector, generate(item));
	}
	
	public void generateRandomChestplate(Level level, ChestItem[] item) {
		level.dropItem(this.vector, generate(item));
	}
	
	public void generateRandomLeggings(Level level, ChestItem[] item) {
		level.dropItem(this.vector, generate(item));
	}
	
	public void generateRandomBoots(Level level, ChestItem[] item) {
		level.dropItem(this.vector, generate(item));
	}
	
	public void generateRandomWeapon(Level level, ChestItem[] item) {
		level.dropItem(this.vector, generate(item));
	}
	
	public void generateItems(Level level, ChestItem[] item) {
		if(item.length <= 3) {
			level.dropItem(this.vector, generate(item));
		} else {
			for(int i = 0; i < 5; i++) {
				level.dropItem(this.vector, generate(item));
			}
		}
	}
	
	public void generateBlocks(Level level, ChestItem[] item) {
		if(item.length <= 3) {
			level.dropItem(this.vector, generate(item));
		} else {
			for(int i = 0; i < 5; i++) {
				level.dropItem(this.vector, generate(item));
			}
		}
	}
	
}