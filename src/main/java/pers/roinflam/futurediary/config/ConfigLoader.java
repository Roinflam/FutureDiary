package pers.roinflam.futurediary.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import pers.roinflam.futurediary.utils.Reference;

import javax.annotation.Nonnull;

/**
 * 未来日记配置类 - Future Diary Configuration Class
 * <p>
 * 包含所有未来日记事件系统的配置选项
 * Contains all configuration options for the Future Diary event system
 * <p>
 * 配置文件位置 - Config file location:
 * config/futurediary.cfg
 */
@Mod.EventBusSubscriber
@Config(modid = Reference.MOD_ID)
@Config.LangKey("config." + Reference.MOD_ID)
public final class ConfigLoader {

    // ═══════════════════════════════════════════════════════════════
    // 基础设置 - Basic Settings
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Event Update Interval (in seconds)",
            "     Controls how often future events are refreshed",
            "     Time reference in Minecraft:",
            "     • 1 Minecraft day = 1200 seconds (20 minutes real time)",
            "     • 1 Minecraft week = 8400 seconds (2.33 hours real time)",
            "     Common settings:",
            "     • 1200 = Update every 1 MC day (fast-paced gameplay)",
            "     • 8400 = Update every 1 MC week (balanced)",
            "     • 16800 = Update every 2 MC weeks / 14 MC days (default, slower)",
            "     • 25200 = Update every 3 MC weeks / 21 MC days (very slow)",
            "     Lower values = more frequent event changes (more chaotic)",
            "     Higher values = more stable gameplay (less chaotic)",
            "",
            "[中文] 事件更新间隔(秒)",
            "     控制未来事件的刷新频率",
            "     Minecraft时间参考:",
            "     • 1个MC日 = 1200秒(现实20分钟)",
            "     • 1个MC周 = 8400秒(现实2.33小时)",
            "     常用设置:",
            "     • 1200 = 每1个MC日更新一次(快节奏玩法)",
            "     • 8400 = 每1个MC周更新一次(平衡)",
            "     • 16800 = 每2个MC周/14个MC日更新一次(默认，较慢)",
            "     • 25200 = 每3个MC周/21个MC日更新一次(非常慢)",
            "     较低的值 = 更频繁的事件变化(更混乱)",
            "     较高的值 = 更稳定的游戏体验(较少混乱)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".updateSecond")
    @Config.RangeInt(min = 60)
    public static int updateSecond = 16800;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Event Reminder Cooldown (in seconds)",
            "     Cooldown time before showing the same event reminder again",
            "     Prevents message spam when multiple events trigger effects",
            "     Examples:",
            "     • 60 = 1 minute cooldown (frequent reminders)",
            "     • 300 = 5 minutes cooldown (balanced)",
            "     • 600 = 10 minutes cooldown (default, less spam)",
            "     • 1200 = 20 minutes cooldown (minimal reminders)",
            "     Lower values = see event messages more often",
            "     Higher values = cleaner chat log",
            "",
            "[中文] 事件提醒冷却时间(秒)",
            "     再次显示相同事件提醒前的冷却时间",
            "     防止多个事件触发效果时消息刷屏",
            "     示例:",
            "     • 60 = 1分钟冷却(频繁提醒)",
            "     • 300 = 5分钟冷却(平衡)",
            "     • 600 = 10分钟冷却(默认，减少刷屏)",
            "     • 1200 = 20分钟冷却(最少提醒)",
            "     较低的值 = 更频繁看到事件消息",
            "     较高的值 = 更清爽的聊天记录",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".sendReminderSecond")
    @Config.RangeInt(min = 1)
    public static int sendReminderSecond = 600;

    // ═══════════════════════════════════════════════════════════════
    // 坏事件配置 - Bad Event Configuration
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Bad Event Base Generation Probability",
            "     Probability of generating at least one bad event",
            "     This is the starting probability before any events are added:",
            "     • 0.0 = 0% chance (no bad events at all)",
            "     • 0.5 = 50% chance for first bad event",
            "     • 1.0 = 100% chance (guaranteed at least one) [DEFAULT]",
            "     How it works:",
            "     - Roll 1: Check if first event spawns using this probability",
            "     - Roll 2: Check if second event spawns using (this - multiple probability)",
            "     - Roll 3+: Continue reducing probability until roll fails or limit reached",
            "     Example with 1.0 base and 0.19 multiple:",
            "     • 1st event: 100% chance (guaranteed)",
            "     • 2nd event: 81% chance (1.0 - 0.19)",
            "     • 3rd event: 62% chance (0.81 - 0.19)",
            "     • 4th event: 43% chance (0.62 - 0.19)",
            "",
            "[中文] 坏事件基础生成概率",
            "     生成至少一个坏事件的概率",
            "     这是添加任何事件前的起始概率:",
            "     • 0.0 = 0%几率(完全没有坏事件)",
            "     • 0.5 = 第一个坏事件有50%几率",
            "     • 1.0 = 100%几率(保证至少一个) [默认]",
            "     工作原理:",
            "     - 投掷1: 使用此概率检查第一个事件是否生成",
            "     - 投掷2: 使用(此值 - 递减概率)检查第二个事件",
            "     - 投掷3+: 持续降低概率直到失败或达到上限",
            "     示例：基础1.0，递减0.19:",
            "     • 第1个事件: 100%几率(保证)",
            "     • 第2个事件: 81%几率(1.0 - 0.19)",
            "     • 第3个事件: 62%几率(0.81 - 0.19)",
            "     • 第4个事件: 43%几率(0.62 - 0.19)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".badEventBaseProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float badEventBaseProbability = 1;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Bad Event Multiple Probability Decay",
            "     Amount by which probability decreases for each additional event",
            "     This controls how quickly the chance of getting more events drops:",
            "     • 0.0 = No decay (every event has same probability as first)",
            "     • 0.1 = Slow decay (10% reduction per event)",
            "     • 0.19 = Moderate decay (19% reduction per event) [DEFAULT]",
            "     • 0.3 = Fast decay (30% reduction per event)",
            "     • 0.5 = Very fast decay (50% reduction per event)",
            "     Lower values = more likely to get multiple events (harder game)",
            "     Higher values = less likely to get multiple events (easier game)",
            "     Formula: Next Chance = Previous Chance - This Value",
            "     Example with base 1.0 and decay 0.19:",
            "     • Event 1: 100% → Event 2: 81% → Event 3: 62% → Event 4: 43%",
            "",
            "[中文] 坏事件递减概率",
            "     每增加一个事件，概率降低的值",
            "     这控制获得更多事件的几率下降速度:",
            "     • 0.0 = 无衰减(每个事件几率与第一个相同)",
            "     • 0.1 = 缓慢衰减(每个事件减少10%)",
            "     • 0.19 = 中等衰减(每个事件减少19%) [默认]",
            "     • 0.3 = 快速衰减(每个事件减少30%)",
            "     • 0.5 = 极快衰减(每个事件减少50%)",
            "     较低的值 = 更可能获得多个事件(更难的游戏)",
            "     较高的值 = 更不可能获得多个事件(更简单的游戏)",
            "     公式: 下一次几率 = 前一次几率 - 此值",
            "     示例：基础1.0，衰减0.19:",
            "     • 事件1: 100% → 事件2: 81% → 事件3: 62% → 事件4: 43%",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".badEventMultipleProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float badEventMultipleProbability = 0.19f;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Maximum Number of Bad Events",
            "     Hard cap on how many bad events can be active at once",
            "     Even if probability rolls succeed, cannot exceed this limit:",
            "     • 1 = Only one bad event at a time (easiest)",
            "     • 3 = Up to three bad events (moderate)",
            "     • 6 = Up to six bad events (default, challenging)",
            "     • 10 = Up to ten bad events (very hard)",
            "     Higher values increase difficulty significantly",
            "     This limit prevents overwhelming difficulty spikes",
            "     Works together with probability settings to control game difficulty",
            "     Use /fd list command in-game to see all available bad events",
            "",
            "[中文] 坏事件数量上限",
            "     同时激活的坏事件数量硬性上限",
            "     即使概率投掷成功，也不能超过此限制:",
            "     • 1 = 同时只有一个坏事件(最简单)",
            "     • 3 = 最多三个坏事件(中等)",
            "     • 6 = 最多六个坏事件(默认，有挑战性)",
            "     • 10 = 最多十个坏事件(非常困难)",
            "     较高的值会显著增加难度",
            "     此限制防止难度激增过度",
            "     与概率设置配合控制游戏难度",
            "     使用游戏内 /fd list 命令查看所有可用坏事件",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".badEventLimit")
    @Config.RangeInt(min = 0)
    public static int badEventLimit = 6;

    // ═══════════════════════════════════════════════════════════════
    // 灾难事件配置 - Catastrophic Event Configuration
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Catastrophic Event Base Generation Probability",
            "     Probability of generating at least one catastrophic event",
            "     Catastrophic events are more severe than bad events:",
            "     • 0.0 = 0% chance (no catastrophic events)",
            "     • 0.1 = 10% chance for first event (rare)",
            "     • 0.25 = 25% chance for first event (default, occasional)",
            "     • 0.5 = 50% chance for first event (common)",
            "     • 1.0 = 100% chance (always at least one, very hard)",
            "     Catastrophic events include:",
            "     - DEAD END: 1% chance of instant death when damaged",
            "     - Collapse Fear: Kick from game in darkness",
            "     - Cancer Intensifies: Monsters become much stronger",
            "     Recommended: Keep this lower than badEventBaseProbability",
            "",
            "[中文] 灾难事件基础生成概率",
            "     生成至少一个灾难事件的概率",
            "     灾难事件比坏事件更严重:",
            "     • 0.0 = 0%几率(无灾难事件)",
            "     • 0.1 = 第一个事件10%几率(罕见)",
            "     • 0.25 = 第一个事件25%几率(默认，偶尔)",
            "     • 0.5 = 第一个事件50%几率(常见)",
            "     • 1.0 = 100%几率(总是至少一个，非常困难)",
            "     灾难事件包括:",
            "     - DEAD END: 受伤时1%几率直接死亡",
            "     - 坍缩恐惧: 黑暗中受伤被踢出游戏",
            "     - 畸变加剧: 怪物变得更强",
            "     建议: 保持此值低于badEventBaseProbability",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".catastrophicEventBaseProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float catastrophicEventBaseProbability = 0.25f;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Catastrophic Event Multiple Probability Decay",
            "     Amount by which probability decreases for each additional event",
            "     Works the same as bad event decay but for catastrophic events:",
            "     • 0.0 = No decay (can easily get multiple catastrophic events)",
            "     • 0.05 = Very slow decay (5% reduction per event)",
            "     • 0.1 = Slow decay (10% reduction per event) [DEFAULT]",
            "     • 0.2 = Moderate decay (20% reduction per event)",
            "     • 0.3 = Fast decay (30% reduction per event)",
            "     Example with base 0.25 and decay 0.1:",
            "     • Event 1: 25% → Event 2: 15% → Event 3: 5% → Event 4: 0%",
            "     Recommended: Use higher decay than bad events to limit stacking",
            "     Multiple catastrophic events can make the game nearly impossible",
            "",
            "[中文] 灾难事件递减概率",
            "     每增加一个事件，概率降低的值",
            "     工作原理与坏事件衰减相同，但针对灾难事件:",
            "     • 0.0 = 无衰减(容易获得多个灾难事件)",
            "     • 0.05 = 极慢衰减(每个事件减少5%)",
            "     • 0.1 = 缓慢衰减(每个事件减少10%) [默认]",
            "     • 0.2 = 中等衰减(每个事件减少20%)",
            "     • 0.3 = 快速衰减(每个事件减少30%)",
            "     示例：基础0.25，衰减0.1:",
            "     • 事件1: 25% → 事件2: 15% → 事件3: 5% → 事件4: 0%",
            "     建议: 使用比坏事件更高的衰减以限制叠加",
            "     多个灾难事件会让游戏几乎无法进行",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".catastrophicEventMultipleProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float catastrophicEventMultipleProbability = 0.1f;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Maximum Number of Catastrophic Events",
            "     Hard cap on how many catastrophic events can be active at once",
            "     Catastrophic events are extremely punishing:",
            "     • 0 = No catastrophic events (safest)",
            "     • 1 = Only one at a time (still challenging)",
            "     • 2 = Up to two at once (very challenging)",
            "     • 3 = Up to three at once (default, extremely hard)",
            "     • 5 = Up to five at once (nearly impossible)",
            "     WARNING: Even one catastrophic event can end your run!",
            "     Multiple catastrophic events active = prepare to die often",
            "     Use /fd list command in-game to see all available catastrophic events",
            "",
            "[中文] 灾难事件数量上限",
            "     同时激活的灾难事件数量硬性上限",
            "     灾难事件惩罚极其严厉:",
            "     • 0 = 无灾难事件(最安全)",
            "     • 1 = 同时只有一个(仍有挑战性)",
            "     • 2 = 最多同时两个(非常有挑战性)",
            "     • 3 = 最多同时三个(默认，极其困难)",
            "     • 5 = 最多同时五个(几乎不可能)",
            "     警告: 即使一个灾难事件也可能结束你的游戏!",
            "     多个灾难事件激活 = 准备经常死亡",
            "     使用游戏内 /fd list 命令查看所有可用灾难事件",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".catastrophicEventLimit")
    @Config.RangeInt(min = 0)
    public static int catastrophicEventLimit = 3;

    // ═══════════════════════════════════════════════════════════════
    // 好事件配置 - Good Event Configuration
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Good Event Base Generation Probability",
            "     Probability of generating at least one good event",
            "     Good events provide beneficial effects to counter bad/catastrophic events:",
            "     • 0.0 = 0% chance (no good events, hardcore mode)",
            "     • 0.3 = 30% chance for first event (minimal help)",
            "     • 0.5 = 50% chance for first event (default, balanced)",
            "     • 0.7 = 70% chance for first event (generous)",
            "     • 1.0 = 100% chance (always at least one, easy mode)",
            "     Good events include:",
            "     - HAPPY END: 50% chance to revive on death",
            "     - Industrious: 250% digging speed increase",
            "     - Photosynthesis: Regenerate health in sunlight",
            "     Higher values make the game more forgiving",
            "",
            "[中文] 好事件基础生成概率",
            "     生成至少一个好事件的概率",
            "     好事件提供有益效果以对抗坏/灾难事件:",
            "     • 0.0 = 0%几率(无好事件，硬核模式)",
            "     • 0.3 = 第一个事件30%几率(最小帮助)",
            "     • 0.5 = 第一个事件50%几率(默认，平衡)",
            "     • 0.7 = 第一个事件70%几率(慷慨)",
            "     • 1.0 = 100%几率(总是至少一个，简单模式)",
            "     好事件包括:",
            "     - HAPPY END: 死亡时50%几率复活",
            "     - 勤劳: 挖掘速度提升250%",
            "     - 光合作用: 在阳光下恢复生命值",
            "     较高的值使游戏更宽容",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".goodEventBaseProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float goodEventBaseProbability = 0.5f;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Good Event Multiple Probability Decay",
            "     Amount by which probability decreases for each additional event",
            "     Works the same as other event decay but for good events:",
            "     • 0.0 = No decay (can easily get many good events)",
            "     • 0.1 = Slow decay (10% reduction per event)",
            "     • 0.2 = Moderate decay (20% reduction per event) [DEFAULT]",
            "     • 0.3 = Fast decay (30% reduction per event)",
            "     • 0.5 = Very fast decay (50% reduction per event)",
            "     Example with base 0.5 and decay 0.2:",
            "     • Event 1: 50% → Event 2: 30% → Event 3: 10% → Event 4: 0%",
            "     Lower decay = more good events (easier game)",
            "     Higher decay = fewer good events (harder game)",
            "",
            "[中文] 好事件递减概率",
            "     每增加一个事件，概率降低的值",
            "     工作原理与其他事件衰减相同，但针对好事件:",
            "     • 0.0 = 无衰减(容易获得多个好事件)",
            "     • 0.1 = 缓慢衰减(每个事件减少10%)",
            "     • 0.2 = 中等衰减(每个事件减少20%) [默认]",
            "     • 0.3 = 快速衰减(每个事件减少30%)",
            "     • 0.5 = 极快衰减(每个事件减少50%)",
            "     示例：基础0.5，衰减0.2:",
            "     • 事件1: 50% → 事件2: 30% → 事件3: 10% → 事件4: 0%",
            "     较低衰减 = 更多好事件(更简单的游戏)",
            "     较高衰减 = 更少好事件(更困难的游戏)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".goodEventMultipleProbability")
    @Config.RangeDouble(min = 0, max = 1)
    public static float goodEventMultipleProbability = 0.2f;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Maximum Number of Good Events",
            "     Hard cap on how many good events can be active at once",
            "     Good events help you survive the bad and catastrophic events:",
            "     • 0 = No good events (hardcore challenge)",
            "     • 1 = Only one at a time (minimal help)",
            "     • 3 = Up to three at once (default, balanced)",
            "     • 5 = Up to five at once (generous help)",
            "     • 8 = Up to eight at once (significant advantages)",
            "     Balance this against bad/catastrophic event limits",
            "     More good events = easier to survive harsh conditions",
            "     Use /fd list command in-game to see all available good events",
            "",
            "[中文] 好事件数量上限",
            "     同时激活的好事件数量硬性上限",
            "     好事件帮助你在坏/灾难事件中生存:",
            "     • 0 = 无好事件(硬核挑战)",
            "     • 1 = 同时只有一个(最小帮助)",
            "     • 3 = 最多同时三个(默认，平衡)",
            "     • 5 = 最多同时五个(慷慨帮助)",
            "     • 8 = 最多同时八个(显著优势)",
            "     需要与坏/灾难事件上限平衡",
            "     更多好事件 = 更容易在恶劣条件下生存",
            "     使用游戏内 /fd list 命令查看所有可用好事件",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".goodEventLimit")
    @Config.RangeInt(min = 0)
    public static int goodEventLimit = 3;

    // ═══════════════════════════════════════════════════════════════
    // 调试/测试选项 - Debug/Testing Options
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Enable All Bad Events (Debug Mode)",
            "     ⚠️ WARNING: EXTREMELY DIFFICULT! ⚠️",
            "     Forces ALL bad events to be active simultaneously",
            "     Ignores all probability and limit settings for bad events",
            "     Use only for:",
            "     • Testing event interactions",
            "     • Showcasing all bad events at once",
            "     • Extreme challenge runs (not recommended for normal gameplay)",
            "     Effects when enabled:",
            "     - badEventBaseProbability: IGNORED",
            "     - badEventMultipleProbability: IGNORED",
            "     - badEventLimit: IGNORED",
            "     - All bad events: FORCED ACTIVE",
            "     • false = Normal gameplay (default)",
            "     • true = All bad events active (testing/masochist mode)",
            "",
            "[中文] 启用所有坏事件(调试模式)",
            "     ⚠️ 警告: 极其困难! ⚠️",
            "     强制所有坏事件同时激活",
            "     忽略所有坏事件的概率和上限设置",
            "     仅用于:",
            "     • 测试事件交互",
            "     • 展示所有坏事件",
            "     • 极限挑战(不推荐正常游戏)",
            "     启用时的效果:",
            "     - badEventBaseProbability: 被忽略",
            "     - badEventMultipleProbability: 被忽略",
            "     - badEventLimit: 被忽略",
            "     - 所有坏事件: 强制激活",
            "     • false = 正常游戏(默认)",
            "     • true = 所有坏事件激活(测试/受虐模式)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".enableAllBadEvents")
    public static boolean enableAllBadEvents = false;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Enable All Catastrophic Events (Debug Mode)",
            "     ⚠️ WARNING: NEARLY IMPOSSIBLE! ⚠️",
            "     Forces ALL catastrophic events to be active simultaneously",
            "     Ignores all probability and limit settings for catastrophic events",
            "     This will make the game virtually unplayable:",
            "     • DEAD END: 1% instant death on ANY damage",
            "     • Collapse Fear: Get kicked if damaged in darkness",
            "     • Multiple other lethal mechanics active at once",
            "     Use only for:",
            "     • Developer testing",
            "     • Showcasing catastrophic events",
            "     • Proving it's possible to survive (good luck!)",
            "     • false = Normal gameplay (default)",
            "     • true = All catastrophic events active (developer/masochist mode)",
            "",
            "[中文] 启用所有灾难事件(调试模式)",
            "     ⚠️ 警告: 几乎不可能! ⚠️",
            "     强制所有灾难事件同时激活",
            "     忽略所有灾难事件的概率和上限设置",
            "     这将使游戏几乎无法进行:",
            "     • DEAD END: 任何伤害都有1%几率直接死亡",
            "     • 坍缩恐惧: 黑暗中受伤被踢出游戏",
            "     • 多个其他致命机制同时激活",
            "     仅用于:",
            "     • 开发者测试",
            "     • 展示灾难事件",
            "     • 证明可以生存(祝你好运!)",
            "     • false = 正常游戏(默认)",
            "     • true = 所有灾难事件激活(开发者/受虐模式)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".enableAllCatastrophicEvents")
    public static boolean enableAllCatastrophicEvents = false;

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Enable All Good Events (Debug Mode)",
            "     Forces ALL good events to be active simultaneously",
            "     Ignores all probability and limit settings for good events",
            "     Makes the game significantly easier:",
            "     • HAPPY END: 50% death immunity",
            "     • Industrious: 250% faster mining",
            "     • Multiple powerful buffs active at once",
            "     Use for:",
            "     • Testing good event interactions",
            "     • Easy/creative mode gameplay",
            "     • Showcasing all good events",
            "     • Countering enableAllBadEvents/enableAllCatastrophicEvents",
            "     Effects when enabled:",
            "     - goodEventBaseProbability: IGNORED",
            "     - goodEventMultipleProbability: IGNORED",
            "     - goodEventLimit: IGNORED",
            "     - All good events: FORCED ACTIVE",
            "     • false = Normal gameplay (default)",
            "     • true = All good events active (easy/testing mode)",
            "",
            "[中文] 启用所有好事件(调试模式)",
            "     强制所有好事件同时激活",
            "     忽略所有好事件的概率和上限设置",
            "     使游戏显著变简单:",
            "     • HAPPY END: 50%死亡免疫",
            "     • 勤劳: 挖掘速度提升250%",
            "     • 多个强力增益同时激活",
            "     用于:",
            "     • 测试好事件交互",
            "     • 简单/创造模式游戏",
            "     • 展示所有好事件",
            "     • 对抗enableAllBadEvents/enableAllCatastrophicEvents",
            "     启用时的效果:",
            "     - goodEventBaseProbability: 被忽略",
            "     - goodEventMultipleProbability: 被忽略",
            "     - goodEventLimit: 被忽略",
            "     - 所有好事件: 强制激活",
            "     • false = 正常游戏(默认)",
            "     • true = 所有好事件激活(简单/测试模式)",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".enableAllGoodEvents")
    public static boolean enableAllGoodEvents = false;

    // ═══════════════════════════════════════════════════════════════
    // 禁用选项 - Disable Options
    // ═══════════════════════════════════════════════════════════════

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Disabled Dimensions (by Dimension ID)",
            "     List of dimension IDs where Future Diary events will NOT activate",
            "     Useful for protecting specific dimensions from events",
            "     Common dimension IDs:",
            "     • \"0\" = Overworld (main world)",
            "     • \"-1\" = Nether",
            "     • \"1\" = The End",
            "     • Other mods may add custom dimensions with their own IDs",
            "     Format: String array of dimension IDs",
            "     Examples:",
            "     • [] = No dimensions disabled (default, events work everywhere)",
            "     • [\"0\"] = Disable in Overworld only",
            "     • [\"-1\", \"1\"] = Disable in Nether and End",
            "     • [\"0\", \"-1\", \"1\"] = Disable in all vanilla dimensions",
            "     Events will still update on the server but won't affect players in disabled dimensions",
            "",
            "[中文] 禁用的维度(按维度ID)",
            "     未来日记事件不会激活的维度ID列表",
            "     用于保护特定维度免受事件影响",
            "     常见维度ID:",
            "     • \"0\" = 主世界",
            "     • \"-1\" = 下界",
            "     • \"1\" = 末地",
            "     • 其他模组可能添加自定义维度和ID",
            "     格式: 维度ID字符串数组",
            "     示例:",
            "     • [] = 不禁用任何维度(默认，事件在所有地方生效)",
            "     • [\"0\"] = 仅在主世界禁用",
            "     • [\"-1\", \"1\"] = 在下界和末地禁用",
            "     • [\"0\", \"-1\", \"1\"] = 在所有原版维度禁用",
            "     事件仍会在服务器上更新，但不会影响禁用维度中的玩家",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".disableWorld")
    public static String[] disableWorld = new String[0];

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Disabled Events (by Event Name)",
            "     List of specific event names that will never be activated",
            "     Useful for disabling problematic or unwanted events",
            "     Event names are case-sensitive!",
            "     Format: String array of event names",
            "     Examples of event names:",
            "     • \"overwork\" = Overwork event (mining speed penalty)",
            "     • \"dead_end\" = DEAD END event (1% instant death)",
            "     • \"epidemics\" = Epidemics event (plague mechanic)",
            "     • \"industrious\" = Industrious event (mining speed bonus)",
            "     Full list available via /fd list command in-game",
            "     Examples:",
            "     • [] = No events disabled (default)",
            "     • [\"dead_end\"] = Disable only DEAD END",
            "     • [\"dead_end\", \"collapse_fear\"] = Disable multiple events",
            "     • [\"overwork\", \"epidemics\", \"vampire\"] = Disable specific challenging events",
            "     Disabled events will never appear in event generation",
            "",
            "[中文] 禁用的事件(按事件名称)",
            "     永远不会被激活的特定事件名称列表",
            "     用于禁用有问题或不想要的事件",
            "     事件名称区分大小写!",
            "     格式: 事件名称字符串数组",
            "     事件名称示例:",
            "     • \"overwork\" = 劳累过度事件(挖掘速度惩罚)",
            "     • \"dead_end\" = DEAD END事件(1%直接死亡)",
            "     • \"epidemics\" = 瘟疫事件(瘟疫机制)",
            "     • \"industrious\" = 勤劳事件(挖掘速度加成)",
            "     完整列表可通过游戏内 /fd list 命令查看",
            "     示例:",
            "     • [] = 不禁用任何事件(默认)",
            "     • [\"dead_end\"] = 仅禁用DEAD END",
            "     • [\"dead_end\", \"collapse_fear\"] = 禁用多个事件",
            "     • [\"overwork\", \"epidemics\", \"vampire\"] = 禁用特定的有挑战性的事件",
            "     禁用的事件永远不会在事件生成中出现",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".disableEvent")
    public static String[] disableEvent = new String[0];

    @Config.Comment({
            "═══════════════════════════════════════════════════════════════",
            "[EN] Enable Detailed Debug Logging",
            "     Enables comprehensive logging of all mod operations",
            "     When enabled, logs include:",
            "     • Event generation and removal",
            "     • Dig speed modifications and synchronization",
            "     • Configuration loading",
            "     • Data persistence operations",
            "     • Network message handling",
            "     • Command executions",
            "     WARNING: This generates EXTENSIVE log output!",
            "     Only enable this for debugging or troubleshooting issues",
            "",
            "[中文] 启用详细调试日志",
            "     启用模组所有操作的详细日志记录",
            "     启用时，日志包括:",
            "     • 事件生成和移除",
            "     • 挖掘速度修改和同步",
            "     • 配置加载",
            "     • 数据持久化操作",
            "     • 网络消息处理",
            "     • 命令执行",
            "     警告: 这会产生大量日志输出!",
            "     仅在调试或排查问题时启用",
            "═══════════════════════════════════════════════════════════════"
    })
    @Config.LangKey("config." + Reference.MOD_ID + ".enableDetailedLogging")
    public static boolean enableDetailedLogging = false;

    /**
     * 配置更改事件监听器
     * Configuration change event listener
     *
     * @param evt 配置更改事件 - Configuration change event
     */
    @SubscribeEvent
    public static void onConfigChanged(@Nonnull ConfigChangedEvent.OnConfigChangedEvent evt) {
        if (evt.getModID().equals(Reference.MOD_ID)) {
            ConfigManager.sync(Reference.MOD_ID, Config.Type.INSTANCE);
        }
    }
}