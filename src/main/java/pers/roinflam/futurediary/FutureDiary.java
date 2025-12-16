// 文件：FutureDiary.java
// 路径：src/main/java/pers/roinflam/futurediary/FutureDiary.java
package pers.roinflam.futurediary;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import pers.roinflam.futurediary.command.Commands;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.network.NetworkHandler;
import pers.roinflam.futurediary.proxy.CommonProxy;
import pers.roinflam.futurediary.utils.Reference;

import javax.annotation.Nonnull;

/**
 * 未来日记模组主类
 */
@Mod(
        modid = Reference.MOD_ID,
        name = Reference.NAME,
        version = Reference.VERSION,
        useMetadata = true,
        guiFactory = "pers.roinflam.futurediary.gui.ConfigGuiFactory"
)
public class FutureDiary {

    @Mod.Instance(Reference.MOD_ID)
    public static FutureDiary instance;

    @SidedProxy(
            clientSide = Reference.CLIENT_PROXY_CLASS,
            serverSide = Reference.COMMON_PROXY_CLASS
    )
    public static CommonProxy proxy;

    @Nonnull
    public static Commands commands = new Commands();

    /**
     * 预初始化阶段
     * 注册网络通信（必须在事件使用网络同步之前）
     */
    @Mod.EventHandler
    public void preInit(@Nonnull FMLPreInitializationEvent event) {
        // 注册网络消息
        NetworkHandler.register();
    }

    /**
     * 服务器启动时注册命令
     */
    @Mod.EventHandler
    public void serverStarting(@Nonnull FMLServerStartingEvent event) {
        event.registerServerCommand(commands);
    }

    /**
     * 服务器停止时保存数据并清理
     */
    @Mod.EventHandler
    public void onFMLServerStopped(@Nonnull FMLServerStoppedEvent event) {
        // 保存数据
        if (FutureEvent.getFutureData() != null) {
            FutureEvent.getFutureData().saveFutureData();
        }

        // 清理静态数据，避免内存泄漏
        FutureEvent.init();
    }
}