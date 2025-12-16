// �ļ���ClientDigSpeedHandler.java
// ·����src/main/java/pers/roinflam/futurediary/client/ClientDigSpeedHandler.java
package pers.roinflam.futurediary.client;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nonnull;

/**
 * �ͻ����ھ��ٶȴ�����
 * <p>
 * ���ܣ�
 * 1. ���շ����ͬ�����ٶȱ���
 * 2. �ڿͻ���Ӧ���ٶ��޸�
 * 3. ȷ���ͻ��˺ͷ���˵��ھ��ٶ�һ��
 * <p>
 * ��Ҫ�ԣ�
 * ����ͻ��˺ͷ�����ٶȲ�һ�£��ᵼ�£�
 * - �ͻ�����ʾ���鱻�ڵ�
 * - �������Ϊ��û����
 * - ����"�ص�"����
 * - ������鼫��
 */
@SideOnly(Side.CLIENT)
@Mod.EventBusSubscriber(Side.CLIENT)
public class ClientDigSpeedHandler {

    /**
     * ��ǰ���ٶȱ���
     * - 1.0 = �����ٶȣ����޸ģ�
     * - С��1.0 = �ٶȽ���
     * - ����1.0 = �ٶ�����
     */
    private static float currentSpeedMultiplier = 1.0f;

    /**
     * ��ȡ��ǰ�ٶȱ���
     *
     * @return ��ǰ�ٶȱ���
     */
    public static float getSpeedMultiplier() {
        return currentSpeedMultiplier;
    }

    /**
     * �����ٶȱ���
     * ��������Ϣ����
     *
     * @param multiplier �µ��ٶȱ���
     */
    public static void setSpeedMultiplier(float multiplier) {
        currentSpeedMultiplier = multiplier;
    }

    /**
     * �����ͻ��˵��ھ��ٶ��¼�
     * <p>
     * ���ȼ�����ΪLOWEST��ȷ�������������޸�֮��Ӧ��
     * �������Ա�֤���ǵ��޸�������ֵ
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreakSpeed(@Nonnull PlayerEvent.BreakSpeed evt) {
        EntityPlayer player = evt.getEntityPlayer();

        if (player != null && currentSpeedMultiplier != 1.0f) {
            // Ӧ���ٶȱ���
            float newSpeed = evt.getNewSpeed() * currentSpeedMultiplier;
            evt.setNewSpeed(newSpeed);
        }
    }

    /**
     * �����ٶȱ���
     * ������������л�����ʱ����
     */
    public static void reset() {
        currentSpeedMultiplier = 1.0f;
    }
}