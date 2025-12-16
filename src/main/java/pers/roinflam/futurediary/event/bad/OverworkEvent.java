// �ļ���OverworkEvent.java
// ·����src/main/java/pers/roinflam/futurediary/event/bad/OverworkEvent.java
package pers.roinflam.futurediary.event.bad;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.manager.DigSpeedManager;

import javax.annotation.Nonnull;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ���۹����¼����ع��棩
 * <p>
 * Ч������ʮ�����ڣ�ÿ�ھ�һ�����飬�ھ��ٶȾͽ���1%����ཱུ��75%
 * ��ʾ����ô�о����е����ˣ�
 * <p>
 * �ع��Ľ���
 * 1. ʹ��ͳһ��DigSpeedManager�����ٶ�
 * 2. �Զ�ͬ���ͻ��ˣ��޿���
 * 3. �Ż��ڴ�ʹ�ú�����
 */
public class OverworkEvent extends FutureEvent {

    /**
     * �¼����Ƴ���
     */
    private static final String EVENT_NAME = "overwork";

    /**
     * ����ھ�����ͷ�
     */
    private static final int MAX_PENALTY_COUNT = 75;

    /**
     * ��ʼ���ѵ��ھ����
     */
    private static final int REMINDER_THRESHOLD = 25;

    /**
     * ˥��ʱ�������룩
     */
    private static final long DECAY_INTERVAL_SECONDS = 600; // 10����

    /**
     * �ھ������¼
     */
    private final ConcurrentHashMap<UUID, DigProgress> breakCountMap = new ConcurrentHashMap<>();

    /**
     * �����ھ��ٶ��¼�������ˣ�
     * <p>
     * ע�⣺ʹ��EventPriority.HIGHȷ��������mod֮ǰ����
     * ʹ��ͳһ��������ʵ���ٶ�Ӧ���ɹ���������
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onBreakSpeed(@Nonnull PlayerEvent.BreakSpeed evt) {
        if (evt.getEntity().world.isRemote) {
            return; // �ͻ����ٶ���ClientDigSpeedHandler����
        }

        World world = evt.getEntity().world;
        if (!this.isEnableEvent(world)) {
            // �¼�δ���ã�����ٶ��޸�
            EntityPlayer player = evt.getEntityPlayer();
            if (DigSpeedManager.hasSpeedModifier(player, EVENT_NAME)) {
                DigSpeedManager.removeSpeedModifier(player, EVENT_NAME);
            }
            return;
        }

        EntityPlayer player = evt.getEntityPlayer();
        UUID uuid = player.getUniqueID();
        DigProgress progress = breakCountMap.get(uuid);

        if (progress != null && progress.count > 0) {
            // �����ٶȱ��ʣ���ཱུ��75%�������25%�ٶȣ�
            float penalty = Math.min(progress.count, MAX_PENALTY_COUNT) * 0.01f;
            float multiplier = 1.0f - penalty; // 0.25 ~ 1.0

            // ʹ��ͳһ������Ӧ���ٶ��޸�
            DigSpeedManager.applySpeedModifier(player, EVENT_NAME, multiplier);
        } else {
            // û���ھ��¼���Ƴ��ٶ��޸�
            if (DigSpeedManager.hasSpeedModifier(player, EVENT_NAME)) {
                DigSpeedManager.removeSpeedModifier(player, EVENT_NAME);
            }
        }
    }

    /**
     * ���������ƻ��¼�
     * �����ھ����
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
        UUID uuid = player.getUniqueID();

        // �����ھ����
        DigProgress progress = breakCountMap.compute(uuid, (key, old) -> {
            if (old == null) {
                return new DigProgress(1);
            } else {
                old.count++;
                old.lastUpdateTime = System.currentTimeMillis();
                return old;
            }
        });

        // �ﵽ��ֵʱ��������
        if (progress.count >= REMINDER_THRESHOLD) {
            this.sendReminder(player);
        }

        // ���������ٶȣ�����onBreakSpeed�¼���
        // ����Ҫ�ֶ����ã�Forge���Զ�����
    }

    /**
     * ��ʱ˥���ھ����
     * ÿ10���Ӽ���1���ھ����
     */
    @SubscribeEvent
    public void onPlayerTick(@Nonnull TickEvent.PlayerTickEvent evt) {
        if (evt.player.world.isRemote || evt.phase != TickEvent.Phase.END) {
            return;
        }

        // ÿ����һ�Σ��Ż���ֻ������ʱ��飩
        if (evt.player.world.getTotalWorldTime() % 20 != 0) {
            return;
        }

        World world = evt.player.world;
        if (!this.isEnableEvent(world)) {
            return;
        }

        UUID uuid = evt.player.getUniqueID();
        long currentTime = System.currentTimeMillis();

        // ����Ƿ���Ҫ˥��
        breakCountMap.computeIfPresent(uuid, (key, progress) -> {
            long elapsedSeconds = (currentTime - progress.lastUpdateTime) / 1000;

            if (elapsedSeconds >= DECAY_INTERVAL_SECONDS) {
                progress.count = Math.max(0, progress.count - 1);
                progress.lastUpdateTime = currentTime;

                // �����ٶ�
                if (progress.count > 0) {
                    float penalty = Math.min(progress.count, MAX_PENALTY_COUNT) * 0.01f;
                    float multiplier = 1.0f - penalty;
                    DigSpeedManager.applySpeedModifier(evt.player, EVENT_NAME, multiplier);
                } else {
                    // �������㣬�Ƴ��ٶ��޸�
                    DigSpeedManager.removeSpeedModifier(evt.player, EVENT_NAME);
                    return null; // �Ƴ���Ŀ
                }
            }

            return progress;
        });
    }

    @Nonnull
    @Override
    public String getEventName() {
        return EVENT_NAME;
    }

    @Override
    public boolean isBadEvent() {
        return true;
    }

    @Override
    public boolean isGoodEvent() {
        return false;
    }

    @Override
    public boolean isCatastrophicEvent() {
        return false;
    }

    /**
     * �ھ��������
     */
    private static class DigProgress {
        int count;              // �ھ����
        long lastUpdateTime;    // �ϴθ���ʱ�䣨���룩

        DigProgress(int count) {
            this.count = count;
            this.lastUpdateTime = System.currentTimeMillis();
        }
    }
}