// 文件：Commands.java
// 路径：src/main/java/pers/roinflam/futurediary/command/Commands.java
package pers.roinflam.futurediary.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import pers.roinflam.futurediary.data.FutureData;
import pers.roinflam.futurediary.event.FutureEvent;
import pers.roinflam.futurediary.manager.DigSpeedManager;
import pers.roinflam.futurediary.registry.FutureEventRegistry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 未来日记命令类
 * <p>
 * 命令格式：/FutureDiary <参数> 或 /fd <参数>
 * <p>
 * 可用命令：
 * - show: 显示当前激活的事件
 * - update: 强制更新事件
 * - clear: 清空所有事件
 * - list: 显示所有可用事件
 * - add <事件名>: 手动添加指定事件
 * - debug: 显示挖掘速度调试信息（可选）
 */
public class Commands extends CommandBase {

    /**
     * 命令名称列表
     */
    private static final List<String> ALIASES = new ArrayList<>();

    static {
        ALIASES.add("FutureDiary");
        ALIASES.add("fd");
    }

    @Nonnull
    @Override
    public String getName() {
        return "FutureDiary";
    }

    @Nonnull
    @Override
    public String getUsage(@Nonnull ICommandSender sender) {
        return "/FutureDiary <show|update|clear|list|add|debug> [参数]";
    }

    @Override
    public void execute(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender, @Nonnull String[] args) throws CommandException {
        if (args.length == 0) {
            // 无参数时显示帮助信息
            sendHelp(sender);
            return;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "show":
                executeShow(sender);
                break;

            case "update":
                executeUpdate(sender);
                break;

            case "clear":
                executeClear(sender);
                break;

            case "list":
                executeList(sender);
                break;

            case "add":
                executeAdd(sender, args);
                break;

            case "debug":
                executeDebug(sender);
                break;

            default:
                sendHelp(sender);
                break;
        }
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2; // 需要管理员权限
    }

    @Nonnull
    @Override
    public List<String> getAliases() {
        return ALIASES;
    }

    /**
     * Tab补全
     */
    @Nonnull
    @Override
    public List<String> getTabCompletions(@Nonnull MinecraftServer server, @Nonnull ICommandSender sender,
                                          @Nonnull String[] args, @Nullable BlockPos targetPos) {
        // 第一个参数：子命令补全
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "show", "update", "clear", "list", "add", "debug");
        }

        // 第二个参数：如果是add命令，补全事件名
        if (args.length == 2 && args[0].equalsIgnoreCase("add")) {
            List<String> eventNames = new ArrayList<>();
            for (FutureEvent event : FutureEventRegistry.getRegistry().getValues()) {
                eventNames.add(event.getEventName());
            }
            return getListOfStringsMatchingLastWord(args, eventNames);
        }

        return Collections.emptyList();
    }

    /**
     * 显示帮助信息
     */
    private void sendHelp(@Nonnull ICommandSender sender) {
        sender.sendMessage(new TextComponentString("§6===== 未来日记命令帮助 ====="));
        sender.sendMessage(new TextComponentString("§e/fd show §7- 显示当前激活的事件"));
        sender.sendMessage(new TextComponentString("§e/fd update §7- 强制更新事件"));
        sender.sendMessage(new TextComponentString("§e/fd clear §7- 清空所有事件"));
        sender.sendMessage(new TextComponentString("§e/fd list §7- 显示所有可用事件"));
        sender.sendMessage(new TextComponentString("§e/fd add <事件名> §7- 手动添加指定事件"));
        sender.sendMessage(new TextComponentString("§e/fd debug §7- 显示挖掘速度调试信息"));
    }

    /**
     * 执行show命令
     * 显示当前激活的事件
     */
    private void executeShow(@Nonnull ICommandSender sender) {
        FutureEvent.show(sender);
    }

    /**
     * 执行update命令
     * 强制更新事件
     */
    private void executeUpdate(@Nonnull ICommandSender sender) {
        FutureEvent.updateEvent(false);

        TextComponentTranslation message = new TextComponentTranslation("message.futurediary.updateEvent");
        message.getStyle().setColor(TextFormatting.GREEN);
        sender.sendMessage(message);
    }

    /**
     * 执行clear命令
     * 清空所有事件
     */
    private void executeClear(@Nonnull ICommandSender sender) {
        FutureEvent.updateEvent(true);

        sender.sendMessage(new TextComponentString("§a已清空所有未来事件"));
    }

    /**
     * 执行list命令
     * 显示所有可用事件
     */
    private void executeList(@Nonnull ICommandSender sender) {
        sender.sendMessage(new TextComponentString("§6===== 所有可用事件 ====="));

        // 分类显示事件
        List<FutureEvent> badEvents = new ArrayList<>();
        List<FutureEvent> catastrophicEvents = new ArrayList<>();
        List<FutureEvent> goodEvents = new ArrayList<>();

        for (FutureEvent event : FutureEventRegistry.getRegistry().getValues()) {
            if (event.isBadEvent()) {
                badEvents.add(event);
            } else if (event.isCatastrophicEvent()) {
                catastrophicEvents.add(event);
            } else if (event.isGoodEvent()) {
                goodEvents.add(event);
            }
        }

        // 显示坏事件
        if (!badEvents.isEmpty()) {
            sender.sendMessage(new TextComponentString("§c【坏事件】"));
            for (FutureEvent event : badEvents) {
                sender.sendMessage(new TextComponentString("  §7- §c" + event.getEventName()));
            }
        }

        // 显示灾难事件
        if (!catastrophicEvents.isEmpty()) {
            sender.sendMessage(new TextComponentString("§4【灾难事件】"));
            for (FutureEvent event : catastrophicEvents) {
                sender.sendMessage(new TextComponentString("  §7- §4" + event.getEventName()));
            }
        }

        // 显示好事件
        if (!goodEvents.isEmpty()) {
            sender.sendMessage(new TextComponentString("§a【好事件】"));
            for (FutureEvent event : goodEvents) {
                sender.sendMessage(new TextComponentString("  §7- §a" + event.getEventName()));
            }
        }

        sender.sendMessage(new TextComponentString("§6总计: §e" +
                (badEvents.size() + catastrophicEvents.size() + goodEvents.size()) + " §6个事件"));
    }

    /**
     * 执行add命令
     * 手动添加指定事件
     */
    private void executeAdd(@Nonnull ICommandSender sender, @Nonnull String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentString("§c用法: /fd add <事件名>"));
            return;
        }

        String eventName = args[1];
        FutureEvent event = FutureEventRegistry.getEventByName(eventName);

        if (event == null) {
            sender.sendMessage(new TextComponentString("§c错误: 找不到事件 '" + eventName + "'"));
            sender.sendMessage(new TextComponentString("§e使用 /fd list 查看所有可用事件"));
            return;
        }

        FutureData futureData = FutureEvent.getFutureData();
        if (futureData == null) {
            sender.sendMessage(new TextComponentString("§c错误: 未来数据未初始化"));
            return;
        }

        // 根据事件类型添加到对应列表
        NBTTagList targetList;
        String eventType;

        if (event.isBadEvent()) {
            targetList = futureData.getBadEvents();
            eventType = "§c坏事件";
        } else if (event.isCatastrophicEvent()) {
            targetList = futureData.getCatastrophicEvents();
            eventType = "§4灾难事件";
        } else if (event.isGoodEvent()) {
            targetList = futureData.getGoodEvents();
            eventType = "§a好事件";
        } else {
            sender.sendMessage(new TextComponentString("§c错误: 未知的事件类型"));
            return;
        }

        // 检查是否已存在
        for (int i = 0; i < targetList.tagCount(); i++) {
            if (targetList.getStringTagAt(i).equals(eventName)) {
                sender.sendMessage(new TextComponentString("§e事件 '" + eventName + "' 已经激活"));
                return;
            }
        }

        // 添加事件
        targetList.appendTag(new NBTTagString(eventName));

        if (event.isBadEvent()) {
            futureData.setBadEvents(targetList);
        } else if (event.isCatastrophicEvent()) {
            futureData.setCatastrophicEvents(targetList);
        } else if (event.isGoodEvent()) {
            futureData.setGoodEvents(targetList);
        }

        futureData.saveFutureData();

        sender.sendMessage(new TextComponentString("§a成功添加事件: " + eventType + " §7- §e" + eventName));
    }

    /**
     * 执行debug命令
     * 显示挖掘速度调试信息
     */
    private void executeDebug(@Nonnull ICommandSender sender) {
        if (!(sender instanceof EntityPlayer)) {
            sender.sendMessage(new TextComponentString("§c此命令只能由玩家执行"));
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;

        sender.sendMessage(new TextComponentString("§6===== 挖掘速度调试信息 ====="));

        // 显示当前总速度倍率
        float totalMultiplier = DigSpeedManager.calculateTotalMultiplier(player);
        String speedPercent = String.format("%.2f%%", totalMultiplier * 100);
        sender.sendMessage(new TextComponentString("§e当前挖掘速度: §a" + speedPercent +
                " §7(倍率: " + String.format("%.3f", totalMultiplier) + ")"));

        // 显示所有激活的速度修改
        Map<String, Float> modifiers = DigSpeedManager.getAllModifiers().get(player.getUniqueID());

        if (modifiers == null || modifiers.isEmpty()) {
            sender.sendMessage(new TextComponentString("§7当前没有任何速度修改"));
        } else {
            sender.sendMessage(new TextComponentString("§6激活的速度修改:"));
            for (Map.Entry<String, Float> entry : modifiers.entrySet()) {
                String eventName = entry.getKey();
                float multiplier = entry.getValue();
                String color = multiplier < 1.0f ? "§c" : "§a";
                String percent = String.format("%.2f%%", multiplier * 100);

                sender.sendMessage(new TextComponentString(
                        "  §7- §e" + eventName + ": " + color + percent +
                                " §7(倍率: " + String.format("%.3f", multiplier) + ")"
                ));
            }
        }

        // 显示速度影响说明
        sender.sendMessage(new TextComponentString("§6速度说明:"));
        sender.sendMessage(new TextComponentString("  §7- §a100% §7= 正常速度"));
        sender.sendMessage(new TextComponentString("  §7- §c50% §7= 降低50%速度"));
        sender.sendMessage(new TextComponentString("  §7- §a350% §7= 提升250%速度"));
    }
}