// 文件：ClientDigSpeedHandler.java
// 路径：src/main/java/pers/roinflam/futurediary/client/ClientDigSpeedHandler.java
package pers.roinflam.futurediary.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import pers.roinflam.futurediary.utils.LogUtil;

import javax.annotation.Nonnull;

/**
 * 客户端挖掘速度处理器
 * <p>
 * 功能：
 * 1. 接收服务端同步的速度倍率
 * 2. 在客户端应用速度修改
 * 3. 确保客户端和服务端的挖掘速度一致
 * <p>
 * 重要性：
 * 若客户端和服务端速度不一致，会导致：
 * - 客户端显示方块被挖掉
 * - 服务端认为还没挖完
 * - 出现"回弹"现象
 * - 方块瞬间恢复
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientDigSpeedHandler {

    /**
     * 当前速度倍率
     * - 1.0 = 正常速度（无修改）
     * - 小于1.0 = 速度降低
     * - 大于1.0 = 速度提升
     */
    private static float currentSpeedMultiplier = 1.0f;

    /**
     * 获取当前速度倍率
     *
     * @return 当前速度倍率
     */
    public static float getSpeedMultiplier() {
        return currentSpeedMultiplier;
    }

    /**
     * 设置速度倍率
     * 由网络消息调用
     *
     * @param multiplier 新的速度倍率
     */
    public static void setSpeedMultiplier(float multiplier) {
        currentSpeedMultiplier = multiplier;

        // 记录客户端速度应用日志
        LogUtil.logClientSpeedApply(multiplier);
    }

    /**
     * 监听客户端的挖掘速度事件
     * <p>
     * 优先级设为LOWEST，确保在所有其他修改之后应用
     * 这样可以保证我们的修改是最终值
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakSpeed(@Nonnull PlayerEvent.BreakSpeed evt) {
        EntityPlayer player = evt.getEntityPlayer();

        if (player != null && currentSpeedMultiplier != 1.0f) {
            // 应用速度倍率
            float newSpeed = evt.getNewSpeed() * currentSpeedMultiplier;
            evt.setNewSpeed(newSpeed);

            // 记录详细日志
            LogUtil.debugSpeed(
                    "应用",
                    player.getName(),
                    String.format("客户端应用速度: %.3f -> %.3f (倍率: %.3f)",
                            evt.getOriginalSpeed(), newSpeed, currentSpeedMultiplier)
            );
        }
    }

    /**
     * 重置速度倍率
     * 在断开连接或切换世界时调用
     */
    public static void reset() {
        currentSpeedMultiplier = 1.0f;

        // 记录详细日志
        LogUtil.debugSpeed("重置", "本地客户端", "重置速度倍率为1.0");
    }
}