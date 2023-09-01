package net.novaplay.skywarsReloaded.manager.world;

import java.io.File;
import java.io.IOException;

import org.apache.commons.io.FileUtils;

import cn.nukkit.Server;

public class ArenaWorldManager {

	public ArenaWorldManager() {
	}
	
	public void cleanDirectory(File dir) {
		for (File file : dir.listFiles()) {
			if (file.getName().equals("skywars_lobby")) {
			} else {
				file.delete();
			}
		}
	}
	
	public void restartArena(String worldname, int id) throws IOException {
		deleteWorld(worldname,id);
		copyWorld(worldname, id);
	}

	public void copyWorld(String worldname, String from, String to) {
		try {
			File worldInArenaFile = new File(Server.getInstance().getDataPath() + from + worldname);
			File worldToWorldsFile = new File(Server.getInstance().getDataPath() + to + worldname);
			FileUtils.copyDirectory(worldInArenaFile, worldToWorldsFile);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void copyWorld(String worldname, int id) {
    	try {
    		Server server = Server.getInstance();
    		File from = new File(server.getDataPath() + "/arenas/" + worldname);
    		File to = new File(server.getDataPath() + "/worlds/" + worldname + "_" + id);
    		FileUtils.copyDirectory(from, to);
    	} catch (IOException e) {
			e.printStackTrace();
		}
    }

	public void deleteWorld(String worldname, int id) {
		try {
			File dir = new File(Server.getInstance().getDataPath() + "/worlds/" + worldname + "_" + id);
			FileUtils.deleteDirectory(dir);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

}