// 文件:FutureEvent.java(重构版本)
// 路径:src/main/java/pers/roinflam/futurediary/event/FutureEvent.java
package pers.roinflam.futurediary.event;

import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.registries.IForgeRegistryEntry;
import pers.roinflam.futurediary.config.ConfigLoader;
import pers.roinflam.futurediary.data.FutureData;
import pers.roinflam.futurediary.registry.FutureEventRegistry;
import pers.roinflam.futurediary.utils.Reference;
import pers.roinflam.futurediary.utils.java.random.RandomUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 未来事件基类
 * 所有未来事件都应该继承此类
 * 使用Forge Registry系统管理
 */
@Mod.EventBusSubscriber
public abstract class FutureEvent extends IForgeRegistryEntry.Impl<FutureEvent> {

    /**
     * 提醒冷却管理(线程安全)
     */
    @Nonnull
    private static final ConcurrentHashMap<UUID, ConcurrentHashMap<String, Integer>> REMINDER_COOLDOWN = new ConcurrentHashMap<>();

    /**
     * 当前世界的未来数据
     */
    @Nullable
    private static FutureData futureData = null;

    /**
     * 当前存档名称
     */
    @Nullable
    private static String saveName = null;

    /**
     * 总运行秒数
     */
    private static int totalSecond = 0;

    /**
     * 是否已初始化
     */
    private boolean initialized = false;

    /**
     * 构造函数
     * 子类必须提供事件名称来初始化注册名
     */
    protected FutureEvent() {
        // 设置注册名
        this.setRegistryName(new ResourceLocation(Reference.MOD_ID, getEventName()));
    }

    /**
     * 初始化系统
     * 清空所有数据
     */
    public static void init() {
        futureData = null;
        saveName = null;
        totalSecond = 0;
        REMINDER_COOLDOWN.clear();
    }

    /**
     * 获取当前未来数据
     */
    @Nullable
    public static FutureData getFutureData() {
        return futureData;
    }

    /**
     * 世界加载事件处理
     */
    @SubscribeEvent
    public static void onWorldLoad(@Nonnull WorldEvent.Load event) {
        if (!event.getWorld().isRemote) {
            World world = event.getWorld();
            if (futureData == null || saveName == null) {
                futureData = new FutureData(world);
                saveName = world.getSaveHandler().getWorldDirectory().getName();
                totalSecond = futureData.getTotalSecond();
                futureData.saveFutureData();

                // 初始化所有注册的事件
                System.out.println("Initializing Future Events:");
                for (FutureEvent futureEvent : FutureEventRegistry.getRegistry().getValues()) {
                    futureEvent.initialize();
                    System.out.println(" - " + futureEvent.getEventName());
                }
            }
        }
    }

    /**
     * 世界Tick事件处理
     */
    @SubscribeEvent
    public static void onWorldTick(@Nonnull TickEvent.WorldTickEvent event) {
        if (!event.world.isRemote && event.phase == TickEvent.Phase.START) {
            World world = event.world;

            // 每秒更新一次
            if (world.getTotalWorldTime() % 20 == 0) {
                if (futureData.isFirst()) {
                    futureData.setFirst(false);
                    updateEvent(false);
                }
                futureData.setTotalSecond(++totalSecond);

                // 更新冷却
                updateCooldowns();
            }

            // 自动更新事件
            if (world.getTotalWorldTime() % (ConfigLoader.updateSecond * 20L) == 0) {
                updateEvent(false);
            }
            // 定期保存数据
            else if (world.getTotalWorldTime() % 6000 == 0) {
                futureData.saveFutureData();
            }
        }
    }

    /**
     * 更新所有玩家的冷却时间
     */
    private static void updateCooldowns() {
        Iterator<Map.Entry<UUID, ConcurrentHashMap<String, Integer>>> playerIter = REMINDER_COOLDOWN.entrySet().iterator();
        while (playerIter.hasNext()) {
            Map.Entry<UUID, ConcurrentHashMap<String, Integer>> playerEntry = playerIter.next();
            ConcurrentHashMap<String, Integer> cooldowns = playerEntry.getValue();

            Iterator<Map.Entry<String, Integer>> cooldownIter = cooldowns.entrySet().iterator();
            while (cooldownIter.hasNext()) {
                Map.Entry<String, Integer> cooldownEntry = cooldownIter.next();
                int newValue = cooldownEntry.getValue() - 1;
                if (newValue <= 0) {
                    cooldownIter.remove();
                } else {
                    cooldownEntry.setValue(newValue);
                }
            }

            if (cooldowns.isEmpty()) {
                playerIter.remove();
            }
        }
    }

    /**
     * 更新未来事件
     *
     * @param clear 是否清空所有事件
     */
    public static void updateEvent(boolean clear) {
        List<FutureEvent> eventList = new ArrayList<>(FutureEventRegistry.getRegistry().getValues());
        Collections.shuffle(eventList);

        NBTTagList badEvents = new NBTTagList();
        NBTTagList catastrophicEvents = new NBTTagList();
        NBTTagList goodEvents = new NBTTagList();

        if (!clear) {
            generateEvents(eventList, badEvents, catastrophicEvents, goodEvents);
        }

        futureData.setBadEvents(badEvents);
        futureData.setCatastrophicEvents(catastrophicEvents);
        futureData.setGoodEvents(goodEvents);
        futureData.saveFutureData();

        // 通知所有玩家
        notifyPlayers();
    }

    /**
     * 生成事件列表
     */
    private static void generateEvents(@Nonnull List<FutureEvent> eventList,
                                       @Nonnull NBTTagList badEvents,
                                       @Nonnull NBTTagList catastrophicEvents,
                                       @Nonnull NBTTagList goodEvents) {
        int badCount = 0;
        int catastrophicCount = 0;
        int goodCount = 0;

        for (FutureEvent event : eventList) {
            if (event.isBadEvent() && badCount < ConfigLoader.badEventLimit) {
                double probability = ConfigLoader.badEventBaseProbability -
                        ConfigLoader.badEventMultipleProbability * badCount;
                if (RandomUtil.percentageChance(probability * 100)) {
                    badEvents.appendTag(new NBTTagString(event.getEventName()));
                    badCount++;
                } else {
                    badCount = ConfigLoader.badEventLimit;
                }
            }

            if (event.isCatastrophicEvent() && catastrophicCount < ConfigLoader.catastrophicEventLimit) {
                double probability = ConfigLoader.catastrophicEventBaseProbability -
                        ConfigLoader.catastrophicEventMultipleProbability * catastrophicCount;
                if (RandomUtil.percentageChance(probability * 100)) {
                    catastrophicEvents.appendTag(new NBTTagString(event.getEventName()));
                    catastrophicCount++;
                } else {
                    catastrophicCount = ConfigLoader.catastrophicEventLimit;
                }
            }

            if (event.isGoodEvent() && goodCount < ConfigLoader.goodEventLimit) {
                double probability = ConfigLoader.goodEventBaseProbability -
                        ConfigLoader.goodEventMultipleProbability * goodCount;
                if (RandomUtil.percentageChance(probability * 100)) {
                    goodEvents.appendTag(new NBTTagString(event.getEventName()));
                    goodCount++;
                } else {
                    goodCount = ConfigLoader.goodEventLimit;
                }
            }
        }
    }

    /**
     * 通知所有玩家事件已更新
     */
    private static void notifyPlayers() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server != null) {
            PlayerList playerList = server.getPlayerList();
            ITextComponent message = new TextComponentTranslation("message.futurediary.updateEvent");
            message.getStyle().setColor(TextFormatting.DARK_RED);

            for (EntityPlayerMP player : playerList.getPlayers()) {
                player.sendMessage(message);
            }
        }
    }

    /**
     * 显示当前激活的事件
     */
    public static void show(@Nonnull ICommandSender sender) {
        boolean hasEvent = false;

        // 显示坏事件
        hasEvent |= showEventList(sender, futureData.getBadEvents(), TextFormatting.RED, "message.futurediary.nameBad");

        // 显示灾难事件
        hasEvent |= showEventList(sender, futureData.getCatastrophicEvents(), TextFormatting.DARK_RED, "message.futurediary.nameCatastrophic");

        // 显示好事件
        hasEvent |= showEventList(sender, futureData.getGoodEvents(), TextFormatting.GREEN, "message.futurediary.nameGood");

        if (!hasEvent) {
            TextComponentTranslation message = new TextComponentTranslation("message.futurediary.notEvent");
            message.getStyle().setColor(TextFormatting.DARK_RED).setBold(true);
            sender.sendMessage(message);
        }
    }

    /**
     * 显示事件列表
     */
    private static boolean showEventList(@Nonnull ICommandSender sender,
                                         @Nonnull NBTTagList eventList,
                                         @Nonnull TextFormatting color,
                                         @Nonnull String nameKey) {
        if (eventList.tagCount() == 0) {
            return false;
        }

        for (int i = 0; i < eventList.tagCount(); i++) {
            String eventName = eventList.getStringTagAt(i);
            FutureEvent event = FutureEventRegistry.getEventByName(eventName);

            if (event != null) {
                if (i == 0) {
                    TextComponentTranslation header = new TextComponentTranslation("message.futurediary.nowEvent");
                    header.getStyle().setColor(TextFormatting.RED).setBold(true);
                    sender.sendMessage(header);
                }

                TextComponentTranslation name = new TextComponentTranslation("event.futurediary." + eventName);
                name.getStyle().setColor(color);

                TextComponentTranslation nameMessage = new TextComponentTranslation(nameKey, name);
                nameMessage.getStyle().setColor(TextFormatting.GRAY);
                sender.sendMessage(nameMessage);

                TextComponentTranslation intro = new TextComponentTranslation(event.getEventIntroductionKey());
                intro.getStyle().setColor(color);
                sender.sendMessage(intro);
            }
        }

        return true;
    }

    /**
     * 初始化事件
     * 注册到事件总线
     */
    public final void initialize() {
        if (!initialized && !Arrays.asList(ConfigLoader.disableEvent).contains(getEventName())) {
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
            initialized = true;
        }
    }

    /**
     * 是否为坏事件
     */
    public abstract boolean isBadEvent();

    // ========== 静态方法 ==========

    /**
     * 是否为好事件
     */
    public abstract boolean isGoodEvent();

    /**
     * 是否为灾难事件
     */
    public abstract boolean isCatastrophicEvent();

    /**
     * 获取事件名称
     * 用于国际化和配置
     */
    @Nonnull
    public abstract String getEventName();

    /**
     * 获取事件介绍的本地化键
     */
    @Nonnull
    public String getEventIntroductionKey() {
        return "event.futurediary." + getEventName() + ".introducetion";
    }

    /**
     * 获取事件消息的本地化键
     */
    @Nonnull
    public String getEventMessageKey() {
        return "event.futurediary." + getEventName() + ".message";
    }

    /**
     * 发送事件提醒消息
     *
     * @param entityLivingBase 接收消息的实体
     */
    public final void sendReminder(@Nonnull EntityLivingBase entityLivingBase) {
        sendReminder(entityLivingBase, 1.0);
    }

    /**
     * 发送事件提醒消息(带冷却倍率)
     *
     * @param entityLivingBase   接收消息的实体
     * @param cooldownMultiplier 冷却时间倍率
     */
    public final void sendReminder(@Nonnull EntityLivingBase entityLivingBase, double cooldownMultiplier) {
        if (!(entityLivingBase instanceof EntityPlayer)) {
            return;
        }

        UUID uuid = entityLivingBase.getUniqueID();
        ConcurrentHashMap<String, Integer> cooldowns = REMINDER_COOLDOWN.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>());

        if (!cooldowns.containsKey(getEventName())) {
            // 发送消息
            TextComponentTranslation message = new TextComponentTranslation(getEventMessageKey());
            message.getStyle().setColor(TextFormatting.DARK_RED);
            entityLivingBase.sendMessage(message);

            // 设置冷却
            int cooldownSeconds = (int) (ConfigLoader.sendReminderSecond * cooldownMultiplier);
            cooldowns.put(getEventName(), cooldownSeconds);
        }
    }

    /**
     * 检查世界是否启用此事件
     *
     * @param world 要检查的世界
     * @return 是否启用
     */
    public final boolean isEnableWorld(@Nonnull World world) {
        String dimensionId = String.valueOf(world.provider.getDimension());
        return !Arrays.asList(ConfigLoader.disableWorld).contains(dimensionId);
    }

    /**
     * 检查事件是否在当前世界启用
     *
     * @param world 要检查的世界
     * @return 是否启用
     */
    public final boolean isEnableEvent(@Nonnull World world) {
        // 检查是否被禁用
        if (Arrays.asList(ConfigLoader.disableEvent).contains(getEventName())) {
            return false;
        }

        // 检查世界是否启用
        if (!isEnableWorld(world)) {
            return false;
        }

        // 检查是否强制启用所有事件
        if (this.isBadEvent() && ConfigLoader.enableAllBadEvents) {
            return true;
        }
        if (this.isCatastrophicEvent() && ConfigLoader.enableAllCatastrophicEvents) {
            return true;
        }
        if (this.isGoodEvent() && ConfigLoader.enableAllGoodEvents) {
            return true;
        }

        // 检查是否在当前激活的事件列表中
        if (futureData == null) {
            return false;
        }

        NBTTagList eventList = getEventList();
        for (int i = 0; i < eventList.tagCount(); i++) {
            if (eventList.getStringTagAt(i).equals(getEventName())) {
                return true;
            }
        }

        return false;
    }

    /**
     * 获取对应类型的事件列表
     */
    @Nonnull
    private NBTTagList getEventList() {
        if (isBadEvent()) {
            return futureData.getBadEvents();
        } else if (isCatastrophicEvent()) {
            return futureData.getCatastrophicEvents();
        } else if (isGoodEvent()) {
            return futureData.getGoodEvents();
        }
        return new NBTTagList();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getEventName());
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof FutureEvent)) {
            return false;
        }
        if (obj == this) {
            return true;
        }
        return this.getEventName().equals(((FutureEvent) obj).getEventName());
    }
}