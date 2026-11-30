package com.soulcontinent.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.soulcontinent.entity.SpiritBeastEntity;
import com.soulcontinent.item.SoulBoneItem;
import com.soulcontinent.soul.*;
import com.soulcontinent.world.ContinentMap;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;

import java.util.Arrays;

/** /soul — команды для тестирования и администрирования. */
public class SoulCommand {
    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("soul")
                .then(Commands.literal("info").executes(c -> info(c, c.getSource().getPlayerOrException())))
                .then(Commands.literal("where").executes(SoulCommand::where))
                .then(Commands.literal("floating").executes(c -> { c.getSource().sendSuccess(() -> com.soulcontinent.world.FloatingCity.status(c.getSource().getLevel()), false); return 1; }))
                .then(Commands.literal("refuse").executes(c -> { com.soulcontinent.soul.SoulManager.refuseSoul(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("awaken").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("soul", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(MartialSoul.values()).filter(s -> s != MartialSoul.NONE).map(s -> s.id), b))
                                .then(Commands.argument("innate", IntegerArgumentType.integer(0, 10))
                                        .executes(SoulCommand::awaken))))
                .then(Commands.literal("setlevel").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, 100)).executes(SoulCommand::setLevel)))
                .then(Commands.literal("addring").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("age", IntegerArgumentType.integer(10, 1000000)).executes(SoulCommand::addRing)))
                .then(Commands.literal("bone").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("type", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(SoulBoneType.values()).map(t -> t.id), b))
                                .then(Commands.argument("age", IntegerArgumentType.integer(10000, 1000000)).executes(SoulCommand::bone))))
                .then(Commands.literal("beast").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("species", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(com.soulcontinent.entity.BeastSpecies.values()).map(s -> s.id), b))
                                .then(Commands.argument("age", IntegerArgumentType.integer(10, 1000000)).executes(SoulCommand::beast))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("target", EntityArgument.player()).executes(SoulCommand::reset))));
    }

    private static int info(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SoulData d = SoulCapability.get(p);
        if (!d.awakened) {
            c.getSource().sendSuccess(() -> Component.translatable("msg.soulcontinent.orb_dark"), false);
            return 0;
        }
        c.getSource().sendSuccess(() -> Component.literal("")
                .append(d.soul.displayName()).append(" | ")
                .append(Component.translatable("msg.soulcontinent.orb_level", d.level, d.rank().name()))
                .append(" | rings: " + d.rings + " | bones: " + d.bones.keySet()), false);
        return 1;
    }

    private static int where(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        int r = ContinentMap.regionAt(p.getBlockX(), p.getBlockZ());
        var city = com.soulcontinent.world.ContinentLayout.cityAt(p.getBlockX(), p.getBlockZ(), 20);
        var forest = com.soulcontinent.world.ContinentLayout.forestAt(p.getBlockX(), p.getBlockZ());
        int age = (int) Math.round(Math.pow(10, com.soulcontinent.world.ContinentLayout.meanLogAge(p.getBlockX(), p.getBlockZ())));
        String key = city != null ? city.key() : forest != null ? forest.key() : ContinentMap.REGIONS[r];
        c.getSource().sendSuccess(() -> Component.translatable("region.soulcontinent." + key)
                .append(Component.translatable("msg.soulcontinent.typical_age", com.soulcontinent.soul.RingAge.format(age))), false);
        return 1;
    }

    private static int awaken(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        SoulData d = SoulCapability.get(p);
        d.reset();
        d.awakened = true;
        d.soul = MartialSoul.byId(StringArgumentType.getString(c, "soul"));
        if (d.soul == MartialSoul.NONE) d.soul = MartialSoul.MOON_WOLF;
        d.innate = IntegerArgumentType.getInteger(c, "innate");
        d.level = Math.max(1, d.innate);
        d.mana = d.maxMana();
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
        return 1;
    }

    private static int setLevel(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        SoulData d = SoulCapability.get(p);
        if (!d.awakened) return 0;
        d.level = IntegerArgumentType.getInteger(c, "level");
        d.xp = 0;
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
        return 1;
    }

    private static int addRing(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        SoulData d = SoulCapability.get(p);
        if (!d.awakened || d.rings.size() >= SoulData.MAX_RINGS) return 0;
        d.addRing(IntegerArgumentType.getInteger(c, "age"), com.soulcontinent.entity.BeastSpecies.values()[p.getRandom().nextInt(com.soulcontinent.entity.BeastSpecies.values().length)].id);
        d.level = Math.max(d.level, d.rings.size() * 10 + 1);
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
        return 1;
    }

    private static int bone(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        SoulBoneType t = SoulBoneType.byId(StringArgumentType.getString(c, "type"));
        if (t == null) return 0;
        p.getInventory().add(SoulBoneItem.create(t, IntegerArgumentType.getInteger(c, "age"), com.soulcontinent.entity.BeastSpecies.values()[p.getRandom().nextInt(com.soulcontinent.entity.BeastSpecies.values().length)]));
        return 1;
    }

    private static int beast(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String id = StringArgumentType.getString(c, "species");
        var type = EntityType.byString("soulcontinent:" + id).orElse(null);
        if (type == null) return 0;
        var e = type.create(p.serverLevel());
        if (!(e instanceof SpiritBeastEntity beast)) return 0;
        beast.moveTo(p.getX() + 3, p.getY(), p.getZ(), p.getYRot(), 0);
        beast.finalizeSpawn(p.serverLevel(), p.serverLevel().getCurrentDifficultyAt(p.blockPosition()), MobSpawnType.COMMAND, null, null);
        beast.setBeastAge(IntegerArgumentType.getInteger(c, "age"));
        p.serverLevel().addFreshEntity(beast);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "target");
        SoulData d = SoulCapability.get(p);
        d.reset();
        SoulManager.applyStats(p, d);
        SoulManager.sync(p);
        return 1;
    }
}
