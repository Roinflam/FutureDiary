// 文件：DepthDequantizationEvent.java
// 路径：src/main/java/pers/roinflam/futurediary/event/catastrophic/DepthDequantizationEvent.java
package pers.roinflam.futurediary.event.catastrophic;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import pers.roinflam.futurediary.base.potion.hide.PrivateHideBase;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.manager.DigSpeedManager;

import javax.annotation.Nonnull;

import static pers.roinflam.futurediary.event.catastrophic.DepthDequantizationEvent.MobEffectDepthDequantization.DEPTH_DEQUANTIZATION;

/**
 * 去量深化事件（重构版）
 * <p>
 * 效果：降低50%挖掘速度，降低50%移动/飞行/攻击速度，提升攻击伤害
 * <p>
 * 重构改进：
 * 1. 挖掘速度使用统一管理器
 * 2. 自动同步客户端
 */
public class DepthDequantizationEvent extends FutureEvent {

    /**
     * 事件名称常量
     */
    private static final String EVENT_NAME = "depth_dequantization";

    /**
     * 挖掘速度倍率（降低50%）
     */
    private static final float DIG_SPEED_MULTIPLIER = 0.5f;

    /**
     * 监听挖掘速度事件
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakSpeed(@Nonnull PlayerEvent.BreakSpeed evt) {
        if (evt.getEntity().world.isRemote) {
            return;
        }

        World world = evt.getEntity().world;
        EntityPlayer player = evt.getEntityPlayer();

        if (this.isEnableEvent(world)) {
            DigSpeedManager.applySpeedModifier(player, EVENT_NAME, DIG_SPEED_MULTIPLIER);
        } else {
            if (DigSpeedManager.hasSpeedModifier(player, EVENT_NAME)) {
                DigSpeedManager.removeSpeedModifier(player, EVENT_NAME);
            }
        }
    }

    /**
     * 监听生物更新事件
     * 应用其他效果
     */
    @SubscribeEvent
    public void onLivingUpdate(@Nonnull LivingEvent.LivingUpdateEvent evt) {
        if (!evt.getEntityLiving().world.isRemote) {
            World world = evt.getEntityLiving().getEntityWorld();
            if (!this.isEnableEvent(world)) {
                return;
            }

            EntityLivingBase entityLivingBase = evt.getEntityLiving();
            if (world.getTotalWorldTime() % 20 == 0) {
                entityLivingBase.addPotionEffect(new PotionEffect(DEPTH_DEQUANTIZATION, 30, 0));
                this.sendReminder(entityLivingBase);
            }
        }
    }

    @Override
    public boolean isBadEvent() {
        return false;
    }

    @Override
    public boolean isGoodEvent() {
        return false;
    }

    @Override
    public boolean isCatastrophicEvent() {
        return true;
    }

    @Nonnull
    @Override
    public String getEventName() {
        return EVENT_NAME;
    }

    /**
     * 去量深化药水效果
     */
    static class MobEffectDepthDequantization extends PrivateHideBase {
        public static final MobEffectDepthDequantization DEPTH_DEQUANTIZATION =
                new MobEffectDepthDequantization(true, 0, "depth_dequantization_MobEffectDepthDequantization");

        protected MobEffectDepthDequantization(boolean isBadEffectIn, int liquidColorIn, @Nonnull String name) {
            super(isBadEffectIn, liquidColorIn, name);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE, "0b105dea-61fa-089d-0053-f07cdb963783", 5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.MOVEMENT_SPEED, "4858cb84-bd80-f038-9fdb-92611627212a", -0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.FLYING_SPEED, "270e2b9f-69b6-d8ba-a9d9-74b0972f36a8", -0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.ATTACK_SPEED, "d9be1d14-dabd-44c8-42ca-4ecf276449c9", -0.5, 2);
        }
    }
}