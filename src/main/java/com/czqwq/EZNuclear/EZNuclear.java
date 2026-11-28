package com.czqwq.EZNuclear;

import net.minecraftforge.common.MinecraftForge;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.czqwq.EZNuclear.data.PendingMeltdown;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;

@Mod(
    modid = EZNuclear.MODID,
    // 刻意不写 version：FML 的 FMLModContainer 在 @Mod.version 为空时才会读取
    // jar 根目录的 version.properties（键为 <modid>.version），而握手报文里用的正是
    // 这一份 internalVersion（getVersion()），显示用的版本号则来自 mcmod.info。
    // 这样构建版本号可以继续随 git tag 递增，握手版本号固定为旧版客户端要求的字符串。
    name = "EZNuclear",
    acceptedMinecraftVersions = "[1.7.10]",
    // 本模组没有任何客户端内容（无渲染、无 GUI、无按键、无网络包），
    // 因此允许客户端不安装：FML 对 "*" 使用 IgnoredChecker，握手阶段不再检查本模组的版本。
    acceptableRemoteVersions = "*",
    dependencies = "required-after:IC2;" + "required-after:structurelib;"
        + "required-after:gregtech;"
        + "required-after:DraconicEvolution;")

public class EZNuclear {

    public static final String MODID = "EZNuclear";
    public static final Logger LOG = LogManager.getLogger(MODID);

    @SidedProxy(clientSide = "com.czqwq.EZNuclear.ClientProxy", serverSide = "com.czqwq.EZNuclear.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    // preInit "Run before anything else. Read your config, create blocks, items, etc, and register them with the
    // GameRegistry." (Remove if not needed)
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    // load "Do your mod setup. Build whatever data structures you care about. Register recipes." (Remove if not needed)
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
        // register PendingMeltdown to listen for chat and server tick events
        try {
            PendingMeltdown handler = new PendingMeltdown();
            MinecraftForge.EVENT_BUS.register(handler);
            FMLCommonHandler.instance()
                .bus()
                .register(handler);
            // FMLCommonHandler.instance().bus() may be used for other events if needed
            // LOG.info("PendingMeltdown registered to event bus");
        } catch (Throwable t) {
            // LOG.warn("Failed to register PendingMeltdown: " + t.getMessage());
        }
    }

    @Mod.EventHandler
    // postInit "Handle interaction with other mods, complete your setup based on this." (Remove if not needed)
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    // register server commands in this event handler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

}
