// 文件：DigSpeedManager.java
// 路径：src/main/java/pers/roinflam/futurediary/manager/DigSpeedManager.java
package pers.roinflam.futurediary.manager;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import pers.roinflam.futurediary.network.NetworkHandler;
import pers.roinflam.futurediary.network.message.MessageSyncDigSpeed;
import pers.roinflam.futurediary.utils.LogUtil;

import javax.annotation.Nonnull;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 挖掘速度统一管理器
 * <p>
 * 功能：
 * 1. 管理所有事件对挖掘速度的影响
 * 2. 计算多个事件叠加后的最终速度倍率
 * 3. 自动同步服务端和客户端的速度
 * 4. 处理玩家下线时的数据清理
 * <p>
 * 速度倍率说明：
 * - 1.0 = 正常速度（100%）
 * - 0.75 = 降低25%速度
 * - 0.5 = 降低50%速度
 * - 3.5 = 提升250%速度（350%总速度）
 * <p>
 * 多个事件叠加规则：
 * - 使用乘法叠加
 * - 例如：气压失序(0.75) × 劳累过度(0.5) = 0.375（最终37.5%速度）
 * - 例如：勤劳(3.5) × 气压失序(0.75) = 2.625（最终262.5%速度）
 */
@Mod.EventBusSubscriber
public class DigSpeedManager {

    /**
     * 玩家速度修改器存储
     * 外层Map：玩家UUID -> 该玩家的所有速度修改
     * 内层Map：事件名称 -> 速度倍率
     * <p>
     * 例如：
     * {
     * "player-uuid-123": {
     * "overwork": 0.5,        // 劳累过度降低50%
     * "disorder_air_pressure": 0.75,  // 气压失序降低25%
     * "industrious": 3.5      // 勤劳提升250%
     * }
     * }
     */
    private static final Map<UUID, Map<String, Float>> playerSpeedModifiers = new ConcurrentHashMap<>();

    /**
     * 应用速度修改
     *
     * @param player     玩家
     * @param eventName  事件名称（用于标识是哪个事件）
     * @param multiplier 速度倍率
     *                   - 1.0 = 无影响
     *                   - 小于1.0 = 降低速度（例如0.75表示降低25%）
     *                   - 大于1.0 = 提升速度（例如3.5表示提升250%）
     */
    public static void applySpeedModifier(@Nonnull EntityPlayer player, @Nonnull String eventName, float multiplier) {
        if (player.world.isRemote) {
            return; // 只在服务端处理
        }

        UUID uuid = player.getUniqueID();

        // 获取或创建玩家的速度修改器映射
        Map<String, Float> modifiers = playerSpeedModifiers.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>());

        // 更新或添加速度修改
        modifiers.put(eventName, multiplier);

        // 记录详细日志
        LogUtil.logSpeedModifier(player.getName(), eventName, multiplier);

        // 同步到客户端
        syncToClient(player);
    }

    /**
     * 移除速度修改
     *
     * @param player    玩家
     * @param eventName 事件名称
     */
    public static void removeSpeedModifier(@Nonnull EntityPlayer player, @Nonnull String eventName) {
        if (player.world.isRemote) {
            return; // 只在服务端处理
        }

        UUID uuid = player.getUniqueID();
        Map<String, Float> modifiers = playerSpeedModifiers.get(uuid);

        if (modifiers != null) {
            modifiers.remove(eventName);

            // 记录详细日志
            LogUtil.logSpeedRemoval(player.getName(), eventName);

            // 如果该玩家没有任何速度修改了，清理整个条目
            if (modifiers.isEmpty()) {
                playerSpeedModifiers.remove(uuid);
            }

            // 同步到客户端
            syncToClient(player);
        }
    }

    /**
     * 计算玩家的最终速度倍率
     * <p>
     * 计算方式：将所有激活的速度修改器相乘
     * <p>
     * 例如：
     * - 只有劳累过度(0.5): 最终 = 0.5
     * - 劳累过度(0.5) + 气压失序(0.75): 最终 = 0.5 × 0.75 = 0.375
     * - 劳累过度(0.5) + 勤劳(3.5): 最终 = 0.5 × 3.5 = 1.75
     *
     * @param player 玩家
     * @return 最终速度倍率（1.0表示正常速度）
     */
    public static float calculateTotalMultiplier(@Nonnull EntityPlayer player) {
        UUID uuid = player.getUniqueID();
        Map<String, Float> modifiers = playerSpeedModifiers.get(uuid);

        if (modifiers == null || modifiers.isEmpty()) {
            return 1.0f; // 无修改，返回正常速度
        }

        // 将所有速度修改器相乘
        float totalMultiplier = 1.0f;
        for (Float multiplier : modifiers.values()) {
            totalMultiplier *= multiplier;
        }

        // 记录最终速度计算日志
        LogUtil.logFinalSpeed(player.getName(), totalMultiplier);

        // 记录所有修改器详情
        if (modifiers.size() > 0) {
            StringBuilder details = new StringBuilder("激活的修改器: ");
            for (Map.Entry<String, Float> entry : modifiers.entrySet()) {
                details.append(String.format("%s(%.3f) ", entry.getKey(), entry.getValue()));
            }
            LogUtil.logSpeedModifiers(player.getName(), details.toString());
        }

        return totalMultiplier;
    }

    /**
     * 获取玩家某个事件的速度修改
     *
     * @param player    玩家
     * @param eventName 事件名称
     * @return 速度倍率，如果不存在返回1.0
     */
    public static float getSpeedModifier(@Nonnull EntityPlayer player, @Nonnull String eventName) {
        UUID uuid = player.getUniqueID();
        Map<String, Float> modifiers = playerSpeedModifiers.get(uuid);

        if (modifiers != null) {
            return modifiers.getOrDefault(eventName, 1.0f);
        }

        return 1.0f;
    }

    /**
     * 检查玩家是否有某个事件的速度修改
     *
     * @param player    玩家
     * @param eventName 事件名称
     * @return 是否存在该修改
     */
    public static boolean hasSpeedModifier(@Nonnull EntityPlayer player, @Nonnull String eventName) {
        UUID uuid = player.getUniqueID();
        Map<String, Float> modifiers = playerSpeedModifiers.get(uuid);

        return modifiers != null && modifiers.containsKey(eventName);
    }

    /**
     * 清除玩家的所有速度修改
     *
     * @param player 玩家
     */
    public static void clearAllModifiers(@Nonnull EntityPlayer player) {
        UUID uuid = player.getUniqueID();
        playerSpeedModifiers.remove(uuid);

        // 记录详细日志
        LogUtil.debugSpeed("清除", player.getName(), "清除所有速度修改");

        // 同步到客户端
        syncToClient(player);
    }

    /**
     * 同步速度到客户端
     *
     * @param player 玩家
     */
    private static void syncToClient(@Nonnull EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            float totalMultiplier = calculateTotalMultiplier(player);

            // 记录网络发送日志
            LogUtil.logNetworkSend(player.getName(), totalMultiplier);

            NetworkHandler.INSTANCE.sendTo(
                    new MessageSyncDigSpeed(totalMultiplier),
                    (EntityPlayerMP) player
            );
        }
    }

    /**
     * 玩家下线时清理数据
     */
    @SubscribeEvent
    public static void onPlayerLogout(@Nonnull PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.player.getUniqueID();
        playerSpeedModifiers.remove(uuid);

        // 记录详细日志
        LogUtil.debugSpeed("清理", event.player.getName(), "玩家下线，清理速度数据");
    }

    /**
     * 获取所有玩家的速度修改数据（调试用）
     *
     * @return 只读的速度修改数据
     */
    @Nonnull
    public static Map<UUID, Map<String, Float>> getAllModifiers() {
        return new ConcurrentHashMap<>(playerSpeedModifiers);
    }
}