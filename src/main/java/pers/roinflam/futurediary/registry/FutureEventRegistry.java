// 文件:FutureEventRegistry.java
// 路径:src/main/java/pers/roinflam/futurediary/registry/FutureEventRegistry.java
package pers.roinflam.futurediary.registry;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.utils.Reference;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * 未来事件注册表管理器
 * 使用Forge的Registry系统管理所有未来事件
 * 支持模组附属注册自定义事件
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public class FutureEventRegistry {

    /**
     * 事件注册表实例
     */
    @Nullable
    private static IForgeRegistry<FutureEvent> REGISTRY = null;

    /**
     * 创建未来事件注册表
     * 在注册表创建阶段调用
     */
    @SubscribeEvent
    public static void onRegistryCreate(@Nonnull RegistryEvent.NewRegistry event) {
        REGISTRY = new RegistryBuilder<FutureEvent>()
                .setName(new ResourceLocation(Reference.MOD_ID, "future_events"))
                .setType(FutureEvent.class)
                .setIDRange(0, 1000) // 预留1000个ID用于事件
                .create();
    }

    /**
     * 获取事件注册表
     *
     * @return 事件注册表实例
     * @throws IllegalStateException 如果注册表未初始化
     */
    @Nonnull
    public static IForgeRegistry<FutureEvent> getRegistry() {
        if (REGISTRY == null) {
            throw new IllegalStateException("Future Event Registry has not been initialized!");
        }
        return REGISTRY;
    }

    /**
     * 根据注册名获取事件
     *
     * @param registryName 注册名
     * @return 对应的事件, 如果不存在返回null
     */
    @Nullable
    public static FutureEvent getEvent(@Nonnull ResourceLocation registryName) {
        return getRegistry().getValue(registryName);
    }

    /**
     * 根据事件名称获取事件
     *
     * @param eventName 事件名称
     * @return 对应的事件, 如果不存在返回null
     */
    @Nullable
    public static FutureEvent getEventByName(@Nonnull String eventName) {
        for (FutureEvent event : getRegistry().getValues()) {
            if (event.getEventName().equals(eventName)) {
                return event;
            }
        }
        return null;
    }
}