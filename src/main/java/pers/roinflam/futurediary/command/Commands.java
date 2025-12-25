package pers.roinflam.futurediary.command;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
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
 * - debug: 显示挖掘速度调试信息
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
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.title"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.show"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.update"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.clear"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.list"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.add"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.help.debug"));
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

        sender.sendMessage(new TextComponentTranslation("command.futurediary.clear.success"));
    }

    /**
     * 执行list命令
     * 显示所有可用事件
     */
    private void executeList(@Nonnull ICommandSender sender) {
        sender.sendMessage(new TextComponentTranslation("command.futurediary.list.title"));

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
            sender.sendMessage(new TextComponentTranslation("command.futurediary.list.bad"));
            for (FutureEvent event : badEvents) {
                TextComponentTranslation item = new TextComponentTranslation(
                        "command.futurediary.list.item",
                        "§c",
                        event.getEventName()
                );
                sender.sendMessage(item);
            }
        }

        // 显示灾难事件
        if (!catastrophicEvents.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.list.catastrophic"));
            for (FutureEvent event : catastrophicEvents) {
                TextComponentTranslation item = new TextComponentTranslation(
                        "command.futurediary.list.item",
                        "§4",
                        event.getEventName()
                );
                sender.sendMessage(item);
            }
        }

        // 显示好事件
        if (!goodEvents.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.list.good"));
            for (FutureEvent event : goodEvents) {
                TextComponentTranslation item = new TextComponentTranslation(
                        "command.futurediary.list.item",
                        "§a",
                        event.getEventName()
                );
                sender.sendMessage(item);
            }
        }

        int totalCount = badEvents.size() + catastrophicEvents.size() + goodEvents.size();
        TextComponentTranslation total = new TextComponentTranslation(
                "command.futurediary.list.total",
                String.valueOf(totalCount)
        );
        sender.sendMessage(total);
    }

    /**
     * 执行add命令
     * 手动添加指定事件
     */
    private void executeAdd(@Nonnull ICommandSender sender, @Nonnull String[] args) {
        if (args.length < 2) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.add.usage"));
            return;
        }

        String eventName = args[1];
        FutureEvent event = FutureEventRegistry.getEventByName(eventName);

        if (event == null) {
            TextComponentTranslation notFound = new TextComponentTranslation("command.futurediary.add.notfound", eventName);
            sender.sendMessage(notFound);
            sender.sendMessage(new TextComponentTranslation("command.futurediary.add.listhelp"));
            return;
        }

        FutureData futureData = FutureEvent.getFutureData();
        if (futureData == null) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.add.nodata"));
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
            sender.sendMessage(new TextComponentTranslation("command.futurediary.add.unknowntype"));
            return;
        }

        // 检查是否已存在
        for (int i = 0; i < targetList.tagCount(); i++) {
            if (targetList.getStringTagAt(i).equals(eventName)) {
                TextComponentTranslation exists = new TextComponentTranslation("command.futurediary.add.exists", eventName);
                sender.sendMessage(exists);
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

        TextComponentTranslation success = new TextComponentTranslation(
                "command.futurediary.add.success",
                eventType,
                eventName
        );
        sender.sendMessage(success);
    }

    /**
     * 执行debug命令
     * 显示挖掘速度调试信息
     */
    private void executeDebug(@Nonnull ICommandSender sender) {
        if (!(sender instanceof EntityPlayer)) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.playeronly"));
            return;
        }

        EntityPlayer player = (EntityPlayer) sender;

        sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.title"));

        // 显示当前总速度倍率
        float totalMultiplier = DigSpeedManager.calculateTotalMultiplier(player);
        String speedPercent = String.format("%.2f%%", totalMultiplier * 100);
        String multiplierStr = String.format("%.3f", totalMultiplier);

        TextComponentTranslation currentSpeed = new TextComponentTranslation(
                "command.futurediary.debug.currentspeed",
                speedPercent,
                multiplierStr
        );
        sender.sendMessage(currentSpeed);

        // 显示所有激活的速度修改
        Map<String, Float> modifiers = DigSpeedManager.getAllModifiers().get(player.getUniqueID());

        if (modifiers == null || modifiers.isEmpty()) {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.nomodifiers"));
        } else {
            sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.modifiers"));
            for (Map.Entry<String, Float> entry : modifiers.entrySet()) {
                String eventName = entry.getKey();
                float multiplier = entry.getValue();
                String color = multiplier < 1.0f ? "§c" : "§a";
                String percent = String.format("%.2f%%", multiplier * 100);
                String multStr = String.format("%.3f", multiplier);

                TextComponentTranslation modifier = new TextComponentTranslation(
                        "command.futurediary.debug.modifier",
                        eventName,
                        color,
                        percent,
                        multStr
                );
                sender.sendMessage(modifier);
            }
        }

        // 显示速度影响说明
        sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.legend"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.legend.normal"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.legend.slow"));
        sender.sendMessage(new TextComponentTranslation("command.futurediary.debug.legend.fast"));
    }
}