package net.novaplay.skywarsReloaded;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.level.format.FullChunk;
import cn.nukkit.nbt.tag.CompoundTag;
import cn.nukkit.network.protocol.AddPlayerPacket;
import cn.nukkit.network.protocol.DataPacket;
import net.novaplay.core.entity.BasicNPC;

public class NPC extends BasicNPC {

	public NPC(FullChunk chunk, CompoundTag nbt) {
		super(chunk, nbt);
	}
	
    public void spawnTo(Player p) {
        if (!this.hasSpawned.containsKey(p.getLoaderId())) {
            this.hasSpawned.put(p.getLoaderId(), p);
            this.getServer().updatePlayerListData(this.getUniqueId(), this.getId(), this.getName(), this.getSkin(), new Player[]{p});
            AddPlayerPacket pk = new AddPlayerPacket();
            pk.uuid = this.getUniqueId();//getUuid();
            pk.username = this.getName();
            pk.entityRuntimeId = this.getId();
            pk.entityUniqueId = this.getId();
            pk.x = (float)this.x;
            pk.y = (float)this.y;
            pk.z = (float)this.z;
            pk.speedX = (float)this.motionX;
            pk.speedY = (float)this.motionY;
            pk.speedZ = (float)this.motionZ;
            pk.yaw = (float)this.yaw;
            pk.pitch = (float)this.pitch;
            this.inventory.setItemInHand(Item.fromString(this.namedTag.getString("Item")));
            pk.item = this.getInventory().getItemInHand();
            pk.metadata = this.dataProperties;
            p.dataPacket((DataPacket)pk);
            this.inventory.sendArmorContents(p);
            super.spawnTo(p);
        }
    }
    
    public String getGamemodeId() {
    	String s = "";
    	if(this.namedTag.contains("GamemodeId")) {
    		 s=this.namedTag.getString("GamemodeId");
    	}
    	return s;
    }

}