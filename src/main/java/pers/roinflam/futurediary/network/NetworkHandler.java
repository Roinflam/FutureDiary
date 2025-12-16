// 文件：NetworkHandler.java
// 路径：src/main/java/pers/roinflam/futurediary/network/NetworkHandler.java
package pers.roinflam.futurediary.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import pers.roinflam.futurediary.network.message.MessageSyncDigSpeed;
import pers.roinflam.futurediary.utils.Reference;

/**
 * 网络通信处理器
 * 管理所有网络消息的注册
 */
public class NetworkHandler {

    /**
     * 网络通道实例
     */
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Reference.MOD_ID);

    /**
     * 消息ID计数器
     */
    private static int messageId = 0;

    /**
     * 注册所有网络消息
     */
    public static void register() {
        // 注册挖掘速度同步消息（服务端->客户端）
        INSTANCE.registerMessage(
                MessageSyncDigSpeed.Handler.class,
                MessageSyncDigSpeed.class,
                messageId++,
                Side.CLIENT
        );

        // 注册其他原有的网络消息
        NetworkRegistryHandler.register();
    }
}