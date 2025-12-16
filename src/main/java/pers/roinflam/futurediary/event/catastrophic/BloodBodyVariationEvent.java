// 文件：BloodBodyVariationEvent.java
// 路径：src/main/java/pers/roinflam/futurediary/event/catastrophic/BloodBodyVariationEvent.java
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

/**
 * 血肉畸变事件（重构版）
 * <p>
 * 效果：降低50%挖掘速度，以及其他严重惩罚
 * <p>
 * 重构改进：
 * 1. 挖掘速度使用统一管理器
 * 2. 自动同步客户端
 */
public class BloodBodyVariationEvent extends FutureEvent {

    /**
     * 事件名称常量
     */
    private static final String EVENT_NAME = "blood_body_variation";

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
     * 应用其他惩罚效果
     */
    @SubscribeEvent
    public void onLivingUpdate(@Nonnull LivingEvent.LivingUpdateEvent evt) {
        if (!evt.getEntityLiving().world.isRemote) {
            World world = evt.getEntityLiving().getEntityWorld();
            if (!this.isEnableEvent(world)) {
                return;
            }

            EntityLivingBase entityLivingBase = evt.getEntityLiving();
            if (entityLivingBase instanceof EntityPlayer && world.getTotalWorldTime() % 20 == 0) {
                entityLivingBase.addPotionEffect(new PotionEffect(MobEffectBloodBodyVariation.BLOOD_BODY_VARIATION, 30, 0));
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
     * 血肉畸变药水效果
     * 严重降低各项属性
     */
    static class MobEffectBloodBodyVariation extends PrivateHideBase {
        public static final MobEffectBloodBodyVariation BLOOD_BODY_VARIATION =
                new MobEffectBloodBodyVariation(true, 0, "blood_body_variation_MobEffectBloodBodyVariation");

        protected MobEffectBloodBodyVariation(boolean isBadEffectIn, int liquidColorIn, @Nonnull String name) {
            super(isBadEffectIn, liquidColorIn, name);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.MOVEMENT_SPEED, "3b9c60b7-0b6a-0058-7a6e-3b4c7e9c5fc0", 0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.MAX_HEALTH, "597613b5-26ce-d05f-56b3-2e7c70abea97", -0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.ATTACK_DAMAGE, "28957f32-806e-1a71-5091-96adcb595fe3", -0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR, "4098f3c7-cfea-1686-c4b5-0dc3648b59a1", -0.5, 2);
            this.registerPotionAttributeModifier(SharedMonsterAttributes.ARMOR_TOUGHNESS, "aedfa849-b179-3497-e7a7-7ff4e21bd4f0", -0.5, 2);
        }
    }
}