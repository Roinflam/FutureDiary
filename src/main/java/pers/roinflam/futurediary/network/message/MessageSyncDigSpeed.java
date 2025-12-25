// 文件：MessageSyncDigSpeed.java
// 路径：src/main/java/pers/roinflam/futurediary/network/message/MessageSyncDigSpeed.java
package pers.roinflam.futurediary.network.message;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import pers.roinflam.futurediary.client.ClientDigSpeedHandler;
import pers.roinflam.futurediary.utils.LogUtil;

import javax.annotation.Nullable;

/**
 * 同步挖掘速度的网络消息
 * <p>
 * 从服务端发送到客户端，同步最终的挖掘速度倍率
 * 解决客户端-服务端速度不一致导致的方块回弹问题
 */
public class MessageSyncDigSpeed implements IMessage {

    /**
     * 最终速度倍率
     * - 1.0 = 正常速度
     * - 0.5 = 50%速度
     * - 3.5 = 350%速度
     */
    private float speedMultiplier;

    /**
     * 无参构造函数（网络系统需要）
     */
    public MessageSyncDigSpeed() {
    }

    /**
     * 构造函数
     *
     * @param speedMultiplier 速度倍率
     */
    public MessageSyncDigSpeed(float speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.speedMultiplier = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(this.speedMultiplier);
    }

    /**
     * 消息处理器
     */
    public static class Handler implements IMessageHandler<MessageSyncDigSpeed, IMessage> {

        @Nullable
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(MessageSyncDigSpeed message, MessageContext ctx) {
            // 在主线程中处理
            Minecraft.getMinecraft().addScheduledTask(() -> {
                handleMessage(message);
            });
            return null;
        }

        /**
         * 处理消息
         * 更新客户端的速度倍率
         */
        @SideOnly(Side.CLIENT)
        private void handleMessage(MessageSyncDigSpeed message) {
            EntityPlayer player = Minecraft.getMinecraft().player;
            if (player != null) {
                // 记录网络接收日志
                LogUtil.logNetworkReceive(message.speedMultiplier);

                // 应用速度倍率
                ClientDigSpeedHandler.setSpeedMultiplier(message.speedMultiplier);

                // 记录详细日志
                LogUtil.debugNetwork(
                        "处理",
                        "本地客户端",
                        String.format("收到速度同步消息，应用倍率: %.3f", message.speedMultiplier)
                );
            }
        }
    }
}