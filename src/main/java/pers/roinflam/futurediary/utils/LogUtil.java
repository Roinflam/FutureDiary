// 文件：LogUtil.java
// 路径：src/main/java/pers/roinflam/futurediary/utils/LogUtil.java
package pers.roinflam.futurediary.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import pers.roinflam.futurediary.config.ConfigLoader;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * 日志工具类 - 未来日记模组
 * 提供统一的日志输出接口，支持详细日志开关
 * <p>
 * 日志分类：
 * - 常规日志（info/warn/error）：始终输出，用于重要信息
 * - 详细日志（debug）：仅在配置启用时输出，用于调试
 * <p>
 * 详细日志类别：
 * - 事件日志：事件生成、激活、移除、触发
 * - 速度日志：挖掘速度修改、计算、同步
 * - 配置日志：配置加载和验证
 * - 数据日志：NBT数据保存和加载
 * - 网络日志：网络消息发送和接收
 * - 命令日志：命令执行记录
 */
public class LogUtil {

    /**
     * Log4j日志记录器
     */
    private static final Logger LOGGER = LogManager.getLogger("FutureDiary");

    /**
     * 构造函数私有化，防止实例化
     */
    private LogUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ═══════════════════════════════════════════════════════════════
    // 常规日志（始终输出）
    // ═══════════════════════════════════════════════════════════════

    /**
     * 输出信息级别日志
     * 用于记录模组的重要操作和状态
     *
     * @param message 日志消息
     */
    public static void info(@Nonnull String message) {
        LOGGER.info(message);
    }

    /**
     * 输出警告级别日志
     * 用于记录潜在问题或异常情况
     *
     * @param message 日志消息
     */
    public static void warn(@Nonnull String message) {
        LOGGER.warn(message);
    }

    /**
     * 输出错误级别日志
     * 用于记录错误和失败操作
     *
     * @param message 日志消息
     */
    public static void error(@Nonnull String message) {
        LOGGER.error(message);
    }

    /**
     * 输出错误级别日志，包含异常堆栈信息
     * 用于记录捕获的异常
     *
     * @param message   日志消息
     * @param throwable 异常对象
     */
    public static void error(@Nonnull String message, @Nonnull Throwable throwable) {
        LOGGER.error(message, throwable);
    }

    // ═══════════════════════════════════════════════════════════════
    // 详细日志（仅在启用时输出）
    // ═══════════════════════════════════════════════════════════════

    /**
     * 输出通用调试日志
     * 仅在配置文件中启用详细日志时输出
     *
     * @param message 日志消息
     */
    public static void debug(@Nonnull String message) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(message);
        }
    }

    /**
     * 输出事件相关调试日志
     *
     * @param operation 操作类型（生成/激活/移除/触发）
     * @param eventName 事件名称
     * @param details   详细信息
     */
    public static void debugEvent(@Nonnull String operation, @Nonnull String eventName,
                                  @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(String.format("[事件][%s] %s - %s", operation, eventName, details));
        }
    }

    /**
     * 输出挖掘速度相关调试日志
     *
     * @param operation  操作类型（应用/移除/计算/同步）
     * @param playerName 玩家名称
     * @param details    详细信息
     */
    public static void debugSpeed(@Nonnull String operation, @Nonnull String playerName,
                                  @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(String.format("[速度][%s] 玩家: %s - %s", operation, playerName, details));
        }
    }

    /**
     * 输出配置相关调试日志
     *
     * @param category 配置类别
     * @param details  详细信息
     */
    public static void debugConfig(@Nonnull String category, @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(String.format("[配置][%s] %s", category, details));
        }
    }

    /**
     * 输出数据持久化相关调试日志
     *
     * @param operation 操作类型（保存/加载）
     * @param details   详细信息
     */
    public static void debugData(@Nonnull String operation, @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(String.format("[数据][%s] %s", operation, details));
        }
    }

    /**
     * 输出网络通信相关调试日志
     *
     * @param operation 操作类型（发送/接收/处理）
     * @param target    目标（玩家名/客户端）
     * @param details   详细信息
     */
    public static void debugNetwork(@Nonnull String operation, @Nonnull String target,
                                    @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            LOGGER.debug(String.format("[网络][%s] 目标: %s - %s", operation, target, details));
        }
    }

    /**
     * 输出命令执行相关调试日志
     *
     * @param command    命令名称
     * @param playerName 执行者（可为null表示控制台）
     * @param details    详细信息
     */
    public static void debugCommand(@Nonnull String command, @Nullable String playerName,
                                    @Nonnull String details) {
        if (ConfigLoader.enableDetailedLogging) {
            String executor = playerName != null ? playerName : "控制台";
            LOGGER.debug(String.format("[命令][%s] 执行者: %s - %s", command, executor, details));
        }
    }

    // ═══════════════════════════════════════════════════════════════
    // 便捷方法（格式化常见日志）
    // ═══════════════════════════════════════════════════════════════

    /**
     * 记录事件生成日志
     *
     * @param eventType    事件类型（坏事件/灾难事件/好事件）
     * @param eventName    事件名称
     * @param probability  生成概率
     * @param currentCount 当前数量
     * @param limit        数量限制
     */
    public static void logEventGeneration(@Nonnull String eventType, @Nonnull String eventName,
                                          double probability, int currentCount, int limit) {
        if (ConfigLoader.enableDetailedLogging) {
            debugEvent("生成", eventName,
                    String.format("类型: %s, 概率: %.2f, 当前数量: %d/%d",
                            eventType, probability, currentCount, limit));
        }
    }

    /**
     * 记录事件激活日志
     *
     * @param eventName  事件名称
     * @param playerName 玩家名称
     */
    public static void logEventActivation(@Nonnull String eventName, @Nonnull String playerName) {
        if (ConfigLoader.enableDetailedLogging) {
            debugEvent("激活", eventName, String.format("玩家: %s", playerName));
        }
    }

    /**
     * 记录事件移除日志
     *
     * @param eventName 事件名称
     * @param reason    移除原因
     */
    public static void logEventRemoval(@Nonnull String eventName, @Nonnull String reason) {
        if (ConfigLoader.enableDetailedLogging) {
            debugEvent("移除", eventName, String.format("原因: %s", reason));
        }
    }

    /**
     * 记录事件触发日志
     *
     * @param eventName  事件名称
     * @param playerName 玩家名称
     * @param effect     效果描述
     */
    public static void logEventTrigger(@Nonnull String eventName, @Nonnull String playerName,
                                       @Nonnull String effect) {
        if (ConfigLoader.enableDetailedLogging) {
            debugEvent("触发", eventName, String.format("玩家: %s, 效果: %s", playerName, effect));
        }
    }

    /**
     * 记录速度修改应用日志
     *
     * @param playerName 玩家名称
     * @param eventName  事件名称
     * @param multiplier 速度倍率
     */
    public static void logSpeedModifier(@Nonnull String playerName, @Nonnull String eventName,
                                        float multiplier) {
        if (ConfigLoader.enableDetailedLogging) {
            debugSpeed("应用", playerName,
                    String.format("事件: %s, 倍率: %.3f", eventName, multiplier));
        }
    }

    /**
     * 记录速度修改移除日志
     *
     * @param playerName 玩家名称
     * @param eventName  事件名称
     */
    public static void logSpeedRemoval(@Nonnull String playerName, @Nonnull String eventName) {
        if (ConfigLoader.enableDetailedLogging) {
            debugSpeed("移除", playerName, String.format("事件: %s", eventName));
        }
    }

    /**
     * 记录最终速度计算日志
     *
     * @param playerName 玩家名称
     * @param finalSpeed 最终速度
     */
    public static void logFinalSpeed(@Nonnull String playerName, float finalSpeed) {
        if (ConfigLoader.enableDetailedLogging) {
            debugSpeed("计算", playerName, String.format("最终速度: %.3f", finalSpeed));
        }
    }

    /**
     * 记录速度修改器详情日志
     *
     * @param playerName 玩家名称
     * @param modifiers  修改器详情字符串
     */
    public static void logSpeedModifiers(@Nonnull String playerName, @Nonnull String modifiers) {
        if (ConfigLoader.enableDetailedLogging) {
            debugSpeed("详情", playerName, modifiers);
        }
    }

    /**
     * 记录网络消息发送日志
     *
     * @param playerName 目标玩家名称
     * @param speed      同步的速度值
     */
    public static void logNetworkSend(@Nonnull String playerName, float speed) {
        if (ConfigLoader.enableDetailedLogging) {
            debugNetwork("发送", playerName,
                    String.format("速度同步消息, 速度: %.3f", speed));
        }
    }

    /**
     * 记录网络消息接收日志
     *
     * @param speed 接收到的速度值
     */
    public static void logNetworkReceive(float speed) {
        if (ConfigLoader.enableDetailedLogging) {
            debugNetwork("接收", "本地客户端",
                    String.format("速度同步消息, 速度: %.3f", speed));
        }
    }

    /**
     * 记录客户端速度应用日志
     *
     * @param speed 应用的速度值
     */
    public static void logClientSpeedApply(float speed) {
        if (ConfigLoader.enableDetailedLogging) {
            debugNetwork("应用", "本地客户端",
                    String.format("应用速度修改, 速度: %.3f", speed));
        }
    }

    /**
     * 记录数据保存日志
     *
     * @param badEvents          坏事件数量
     * @param catastrophicEvents 灾难事件数量
     * @param goodEvents         好事件数量
     * @param totalSeconds       总秒数
     */
    public static void logDataSave(int badEvents, int catastrophicEvents, int goodEvents,
                                   int totalSeconds) {
        if (ConfigLoader.enableDetailedLogging) {
            debugData("保存",
                    String.format("坏事件: %d, 灾难事件: %d, 好事件: %d, 总秒数: %d",
                            badEvents, catastrophicEvents, goodEvents, totalSeconds));
        }
    }

    /**
     * 记录数据加载日志
     *
     * @param badEvents          坏事件数量
     * @param catastrophicEvents 灾难事件数量
     * @param goodEvents         好事件数量
     * @param totalSeconds       总秒数
     */
    public static void logDataLoad(int badEvents, int catastrophicEvents, int goodEvents,
                                   int totalSeconds) {
        if (ConfigLoader.enableDetailedLogging) {
            debugData("加载",
                    String.format("坏事件: %d, 灾难事件: %d, 好事件: %d, 总秒数: %d",
                            badEvents, catastrophicEvents, goodEvents, totalSeconds));
        }
    }

    /**
     * 记录数据文件操作日志
     *
     * @param operation 操作类型（创建/读取/写入）
     * @param filename  文件名
     * @param success   是否成功
     */
    public static void logDataFile(@Nonnull String operation, @Nonnull String filename,
                                   boolean success) {
        if (ConfigLoader.enableDetailedLogging) {
            String status = success ? "成功" : "失败";
            debugData(operation, String.format("文件: %s, 状态: %s", filename, status));
        }
    }

    /**
     * 记录配置加载日志
     *
     * @param configName 配置项名称
     * @param value      配置值
     */
    public static void logConfigLoad(@Nonnull String configName, @Nonnull String value) {
        if (ConfigLoader.enableDetailedLogging) {
            debugConfig("加载", String.format("%s = %s", configName, value));
        }
    }

    /**
     * 记录配置验证日志
     *
     * @param configName 配置项名称
     * @param isValid    是否有效
     * @param message    验证消息
     */
    public static void logConfigValidation(@Nonnull String configName, boolean isValid,
                                           @Nonnull String message) {
        if (ConfigLoader.enableDetailedLogging) {
            String status = isValid ? "有效" : "无效";
            debugConfig("验证", String.format("%s: %s - %s", configName, status, message));
        }
    }
}