package net.ddns.mindustry.syncHoneyPot;

import arc.util.CommandHandler;
import arc.util.Log;
import arc.util.Time;
import mindustry.gen.Call;
import mindustry.gen.Player;
import mindustry.mod.Plugin;
import mindustry.net.Administration;
import mindustry.net.Packets;

import static mindustry.Vars.netServer;

public class Main extends Plugin {
    Administration.Config syncTimeLimit;

    @Override
    public void init() {
        this.syncTimeLimit = new Administration.Config("sync-interval", "How long the player has to wait until they" +
                " can chat again. In seconds.", 5);
    }

    @Override
    public void registerClientCommands(CommandHandler handler) {
        handler.<Player>register("sync", "Re-synchronize world state.", (args, player) -> {
            if (player.isLocal()) {
                player.sendMessage("[scarlet]Re-synchronizing as the host is pointless.");
                return;
            }

            if (Time.timeSinceMillis(player.getInfo().lastSyncTime) < 1000L * this.syncTimeLimit.num()) {
//                player.sendMessage(String.format("[scarlet]You may only /sync every %d seconds.",
//                        this.syncTimeLimit.num()));
                Log.info("Potential sync attack detected. Banning player.");
                netServer.admins.dosBlacklist.add(player.ip());
                player.kick(Packets.KickReason.serverClose);
                return;
            }

            player.getInfo().lastSyncTime = Time.millis();
            Call.worldDataBegin(player.con);
            netServer.sendWorldData(player);
        });
    }
}
