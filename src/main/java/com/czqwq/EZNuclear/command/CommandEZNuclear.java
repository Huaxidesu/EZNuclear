package com.czqwq.EZNuclear.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import ic2.core.ExplosionIC2;

/**
 * 调试命令：在指定坐标人为制造一次 IC2 核爆。
 *
 * <p>
 * 这里创建的爆炸与反应堆熔毁完全同源（{@link ExplosionIC2} + {@link ExplosionIC2.Type#Nuclear}），
 * 因此会走与真实熔毁相同的拦截、倍率与延时流程，用于验证威力倍数是否生效。
 */
public class CommandEZNuclear extends CommandBase {

    @Override
    public String getCommandName() {
        return "eznuclear";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/eznuclear nuke <x> <y> <z> [power]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 4 || !"nuke".equalsIgnoreCase(args[0])) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        int x;
        int y;
        int z;
        float power = 5.0F;
        try {
            x = Integer.parseInt(args[1]);
            y = Integer.parseInt(args[2]);
            z = Integer.parseInt(args[3]);
            if (args.length >= 5) {
                power = Float.parseFloat(args[4]);
            }
        } catch (NumberFormatException e) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        World world;
        if (sender instanceof EntityPlayerMP) {
            world = ((EntityPlayerMP) sender).worldObj;
        } else {
            world = MinecraftServer.getServer()
                .worldServerForDimension(0);
        }

        sender.addChatMessage(new ChatComponentTranslation("info.ezunclear.manualnuke", x, y, z, power));

        new ExplosionIC2(
            world,
            null,
            x + 0.5D,
            y + 0.5D,
            z + 0.5D,
            power,
            0.01F,
            ExplosionIC2.Type.Nuclear).doExplosion();
    }
}
