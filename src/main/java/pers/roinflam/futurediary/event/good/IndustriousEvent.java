// 文件：IndustriousEvent.java
// 路径：src/main/java/pers/roinflam/futurediary/event/good/IndustriousEvent.java
package pers.roinflam.futurediary.event.good;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.manager.DigSpeedManager;

import javax.annotation.Nonnull;

/**
 * 勤劳事件（重构版）
 * <p>
 * 效果：提升250%挖掘速度（350%总速度）
 * <p>
 * 重构改进：
 * 1. 挖掘速度使用统一管理器
 * 2. 自动同步客户端
 * 3. 可与其他事件正确叠加
 */
public class IndustriousEvent extends FutureEvent {

    /**
     * 事件名称常量
     */
    private static final String EVENT_NAME = "industrious";

    /**
     * 挖掘速度倍率（提升250%，即3.5倍速度）
     */
    private static final float DIG_SPEED_MULTIPLIER = 3.5f;

    /**
     * 监听挖掘速度事件
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakSpeed(@Nonnull PlayerEvent.BreakSpeed evt) {
        if (evt.getEntity().world.isRemote) {
            return; // 客户端由ClientDigSpeedHandler处理
        }

        World world = evt.getEntity().world;
        EntityPlayer player = evt.getEntityPlayer();

        if (this.isEnableEvent(world)) {
            // 事件启用，应用速度提升
            DigSpeedManager.applySpeedModifier(player, EVENT_NAME, DIG_SPEED_MULTIPLIER);
        } else {
            // 事件未启用，移除速度修改
            if (DigSpeedManager.hasSpeedModifier(player, EVENT_NAME)) {
                DigSpeedManager.removeSpeedModifier(player, EVENT_NAME);
            }
        }
    }

    /**
     * 监听方块破坏事件
     * 发送提醒消息
     */
    @SubscribeEvent
    public void onBlockBreak(@Nonnull BlockEvent.BreakEvent evt) {
        if (evt.getWorld().isRemote) {
            return;
        }

        World world = evt.getWorld();
        if (!this.isEnableEvent(world)) {
            return;
        }

        EntityPlayer player = evt.getPlayer();
        this.sendReminder(player);
    }

    @Override
    public boolean isBadEvent() {
        return false;
    }

    @Override
    public boolean isGoodEvent() {
        return true;
    }

    @Override
    public boolean isCatastrophicEvent() {
        return false;
    }

    @Nonnull
    @Override
    public String getEventName() {
        return EVENT_NAME;
    }
}