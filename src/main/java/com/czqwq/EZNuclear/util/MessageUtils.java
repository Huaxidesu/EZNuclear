package com.czqwq.EZNuclear.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

import com.czqwq.EZNuclear.EZNuclear;

public class MessageUtils {

    /**
     * 认定「爆炸附近」的半径（格）。只有该半径内的玩家才会被写进消息前缀，
     * 避免把几百格外的无关玩家当成事故责任人。
     */
    private static final double PLAYER_PREFIX_RADIUS = 128.0D;

    /**
     * 向所有在线玩家广播一条翻译键消息。
     * 使用 ChatComponentTranslation 让客户端按自身语言显示；只有服务端调用才有意义，
     * 专用客户端上 MinecraftServer.getServer() 为 null，直接忽略即可。
     */
    public static void broadcast(String translationKey) {
        broadcast(translationKey, new Object[0]);
    }

    /**
     * 带参数的广播，参数按 {@code %s} 顺序填充翻译模板。
     */
    public static void broadcast(String translationKey, Object... args) {
        send(translationKey, args, null);
    }

    /**
     * 广播一条带玩家名前缀的消息，形如 {@code 玩家名：正文}。
     * 玩家名取爆炸坐标附近最近的在线玩家；附近没有人时退化为不带前缀的普通广播。
     */
    public static void broadcastFromNearestPlayer(World world, int x, int y, int z, String translationKey,
        Object... args) {
        send(translationKey, args, nearestPlayerName(world, x, y, z));
    }

    private static String nearestPlayerName(World world, int x, int y, int z) {
        if (world == null) {
            return null;
        }
        try {
            EntityPlayer player = world.getClosestPlayer(x + 0.5D, y + 0.5D, z + 0.5D, PLAYER_PREFIX_RADIUS);
            return player == null ? null : player.getCommandSenderName();
        } catch (Throwable t) {
            return null;
        }
    }

    private static void send(String translationKey, Object[] args, String prefix) {
        try {
            MinecraftServer server = MinecraftServer.getServer();
            if (server == null || server.getConfigurationManager() == null) {
                return;
            }
            IChatComponent message = new ChatComponentTranslation(translationKey, args);
            if (prefix != null && !prefix.isEmpty()) {
                // 审计用：记录这次播报把责任归到了谁身上，便于事后核对
                EZNuclear.LOG.info("[EZNuclear] 播报 {} 附带玩家名 {}", translationKey, prefix);
                message = new ChatComponentText(prefix + "：").appendSibling(message);
            }
            server.getConfigurationManager()
                .sendChatMsg(message);
        } catch (Throwable t) {
            EZNuclear.LOG.warn("[EZNuclear] Failed to broadcast message " + translationKey + ": " + t.getMessage());
        }
    }
}
