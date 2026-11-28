package com.czqwq.EZNuclear.command;

import net.minecraft.block.Block;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import gregtech.api.enums.ItemList;
import ic2.core.ExplosionIC2;
import ic2.core.Ic2Items;
import ic2.core.block.reactor.tileentity.TileEntityNuclearReactorElectric;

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
        return "/eznuclear nuke <x> <y> <z> [power] | /eznuclear reactor <x> <y> <z>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length < 4) {
            throw new WrongUsageException(getCommandUsage(sender));
        }

        boolean reactorTest = "reactor".equalsIgnoreCase(args[0]);
        if (!reactorTest && !"nuke".equalsIgnoreCase(args[0])) {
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

        if (reactorTest) {
            runReactorTest(sender, world, x, y, z);
            return;
        }

        sender.addChatMessage(new ChatComponentTranslation("info.ezunclear.manualnuke", x, y, z, power));

        new ExplosionIC2(world, null, x + 0.5D, y + 0.5D, z + 0.5D, power, 0.01F, ExplosionIC2.Type.Nuclear)
            .doExplosion();
    }

    /**
     * 搭建一台满载超能硅岩四联燃料棒的反应堆并让它熔毁。
     *
     * <p>
     * 依次放下反应堆本体（{@link Ic2Items#nuclearReactor}，meta 5）与六面腔室，
     * 使 {@code getReactorSize()} 达到上限 9 列 × 6 行 = 54 格，然后逐格放入四联燃料棒、
     * 把热量抬到上限并调用 IC2 自己的熔毁判定。这样得到的威力完全由 IC2 计算
     * （每根四联棒 {@code influenceExplosion} 为 8），可与手算的 {@code 10 + 54 × 8 = 442}
     * 对照，再被 {@code protection/reactorExplosionPowerLimit} 截断。
     */
    private void runReactorTest(ICommandSender sender, World world, int x, int y, int z) {
        world.setBlock(x, y, z, Blocks.air);
        world.setBlock(x, y, z, Block.getBlockFromItem(Ic2Items.nuclearReactor.getItem()), 5, 3);
        // 六面腔室：反应堆列数 = 3 + 腔室数，上限 9 列
        int[][] offsets = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
        for (int[] o : offsets) {
            world.setBlock(
                x + o[0],
                y + o[1],
                z + o[2],
                Block.getBlockFromItem(Ic2Items.reactorChamber.getItem()),
                0,
                3);
        }

        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityNuclearReactorElectric)) {
            sender.addChatMessage(new ChatComponentTranslation("info.ezunclear.reactortestfailed"));
            return;
        }
        TileEntityNuclearReactorElectric reactor = (TileEntityNuclearReactorElectric) te;
        reactor.refreshChambers();

        ItemStack rod = ItemList.RodNaquadria4.get(1L);
        int filled = 0;
        int slots = reactor.reactorSlot.size();
        for (int i = 0; i < slots; ++i) {
            reactor.reactorSlot.put(i, rod.copy());
            ++filled;
        }

        reactor.setHeat(reactor.getMaxHeat());
        sender.addChatMessage(
            new ChatComponentTranslation("info.ezunclear.reactortest", x, y, z, filled, reactor.getMaxHeat()));
        reactor.calculateHeatEffects();
    }
}
