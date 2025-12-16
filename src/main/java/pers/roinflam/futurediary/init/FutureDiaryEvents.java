// 文件:FutureDiaryEvents.java(重构版本)
// 路径:src/main/java/pers/roinflam/futurediary/init/FutureDiaryEvents.java
package pers.roinflam.futurediary.init;

import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.event.bad.*;
import pers.roinflam.futurediary.event.catastrophic.*;
import pers.roinflam.futurediary.event.good.*;
import pers.roinflam.futurediary.utils.Reference;

import javax.annotation.Nonnull;

/**
 * 未来日记事件注册类
 * 使用Forge Registry系统注册所有事件
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public class FutureDiaryEvents {

    /**
     * 注册所有未来事件
     * 在Registry事件阶段调用
     */
    @SubscribeEvent
    public static void registerEvents(@Nonnull RegistryEvent.Register<FutureEvent> event) {
        // 注册坏事件
        event.getRegistry().registerAll(
                new OverworkEvent(),              // 劳累过度
                new DequantizationEvent(),        // 去量化
                new LightEvent(),                 // 光啊
                new BadLuckEvent(),               // 霉运
                new EmotionalEntityEvent(),       // 情绪实体
                new AbnormalAirPressureEvent(),   // 气压异常
                new DisorderAirPressureEvent(),   // 气压失序
                new DefileEvent(),                // 玷污
                new BurnEvent(),                  // 焚化
                new AcidRainEvent(),              // 酸雨
                new ThunderstormEvent(),          // 暴雷
                new HatredEvent(),                // 仇恨
                new SpawnEvent(),                 // 产卵
                new ThornEvent(),                 // 棘刺
                new SelfExplosionEvent(),         // 后备隐藏能源
                new CriticalStrikeEvent(),        // 暴击
                new TriggeringInjuryEvent(),      // 触发性损伤
                new TriggeringCrisisEvent(),      // 触发性危殆
                new ConvergentConsumptionEvent(), // 趋同性消耗
                new LackConvergenceEvent(),       // 趋同性缺失
                new AngryEvent(),                 // 恼怒
                new InertiaEvent(),               // 不思进取
                new VampireEvent(),               // 血族
                new PainSharingEvent(),           // 痛苦平摊
                new EndlessHungerEvent(),         // 无尽饥饿
                new ProhibitionMagicEvent(),      // 禁魔
                new PollutionEvent(),             // 污染
                new EpidemicsEvent(),             // 瘟疫
                new RemodelingEvent(),            // 血肉重塑
                new MingdaoEvent(),               // 名刀
                new DetailEvent(),                // 旁敲侧击
                new ManiaEvent(),                 // 狂躁
                new ArrogantEvent()               // 傲慢(作为坏事件)
        );

        // 注册灾难事件
        event.getRegistry().registerAll(
                new BlewUpEvent(),                    // 自爆
                new SlipperyHandEvent(),              // 手软
                new LostSleepEvent(),                 // 夜不能寐
                new VertigoEvent(),                   // 眩晕症
                new PerceivedLapseEvent(),            // 感知流逝
                new BottomBreakthroughEvent(),        // 底层突破
                new HematopoieticDisordersEvent(),    // 造血障碍
                new FocusOffsetEvent(),               // 专注失调
                new BloodBodyVariationEvent(),        // 血肉畸变
                new CollapseFearEvent(),              // 坍缩恐惧
                new DeliverySchaleEvent(),            // 发配到沙勒
                new DeadEndEvent(),                   // DEAD END
                new TerroristEntityEvent(),           // 恐怖实体
                new DepthDequantizationEvent(),       // 去量深化
                new CancerIntensifiesEvent()          // 畸变加剧
        );

        // 注册好事件
        event.getRegistry().registerAll(
                new AccelerateGrowthEvent(),              // 加速生长
                new AdrenalineEvent(),                    // 肾上腺素飙升
                new EnhancedMedicalEffectivenessEvent(),  // 妙手回春
                new HappyEndEvent(),                      // HAPPY END
                new HardenedArmorEvent(),                 // 骸骨镀层
                new IndustriousEvent(),                   // 勤劳
                new InitiativeEvent(),                    // 先攻
                new LearnedEvent(),                       // 博学
                new LightPowerEvent(),                    // 圣光赐予我力量
                new LonelyWarriorEvent(),                 // 登舰小组
                new LuckyDayEvent(),                      // 幸运日
                new MuteTeamEvent(),                      // 静音小队
                new PantEvent(),                          // 呼吸回血
                new PhotosynthesisEvent(),                // 光合作用
                new RaidEvent(),                          // 出其不意
                new SpeedThoughtEvent()                   // 思绪加速
        );
    }
}