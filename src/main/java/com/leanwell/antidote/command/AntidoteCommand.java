package com.leanwell.antidote.command;

import com.leanwell.antidote.config.AntidoteConfig;
import com.leanwell.antidote.config.AntidoteConfigManager;
import com.leanwell.antidote.network.ModNetworking;
import com.leanwell.antidote.store.VendingCatalog;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public class AntidoteCommand {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("antidote")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("reload")
                    .executes(context -> {
                        AntidoteConfigManager.reload();
                        ModNetworking.broadcastConfig(context.getSource().getServer());
                        context.getSource().sendSuccess(() -> Component.literal("Antidote configuration reloaded and synchronized successfully."), true);
                        return 1;
                    })
                )
                .then(Commands.literal("price")
                    .then(Commands.literal("antidotes")
                        .then(Commands.argument("emeraldCost", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                int cost = IntegerArgumentType.getInteger(context, "emeraldCost");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.antidotes.baseEmeraldCost = cost;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set standard antidotes base cost to " + cost + " Emeralds."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("ingredients")
                        .then(Commands.argument("emeraldCost", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                int cost = IntegerArgumentType.getInteger(context, "emeraldCost");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.ingredients.baseEmeraldCost = cost;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set ingredients base cost to " + cost + " Emeralds."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("god_antidote")
                        .then(Commands.argument("emeraldCost", IntegerArgumentType.integer(1))
                            .executes(context -> {
                                int cost = IntegerArgumentType.getInteger(context, "emeraldCost");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.godAntidote.baseEmeraldCost = cost;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set God Antidote base cost to " + cost + " Emeralds (Diamonds: " + cfg.godAntidote.baseDiamondCost + "D)."), true);
                                return 1;
                            })
                            .then(Commands.argument("diamondCost", IntegerArgumentType.integer(0))
                                .executes(context -> {
                                    int emeralds = IntegerArgumentType.getInteger(context, "emeraldCost");
                                    int diamonds = IntegerArgumentType.getInteger(context, "diamondCost");
                                    AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                    cfg.godAntidote.baseEmeraldCost = emeralds;
                                    cfg.godAntidote.baseDiamondCost = diamonds;
                                    saveAndSync(context.getSource().getServer());
                                    context.getSource().sendSuccess(() -> Component.literal("Set God Antidote base cost to " + emeralds + " Emeralds and " + diamonds + " Diamonds."), true);
                                    return 1;
                                })
                            )
                        )
                    )
                )
                .then(Commands.literal("multiplier")
                    .then(Commands.literal("antidotes")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.01))
                            .executes(context -> {
                                double val = DoubleArgumentType.getDouble(context, "value");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.antidotes.priceMultiplier = val;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set standard antidotes price multiplier to " + val + " (" + Math.round(val * 100) + "%)."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("ingredients")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.01))
                            .executes(context -> {
                                double val = DoubleArgumentType.getDouble(context, "value");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.ingredients.priceMultiplier = val;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set ingredients price multiplier to " + val + " (" + Math.round(val * 100) + "%)."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("god_antidote")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.01))
                            .executes(context -> {
                                double val = DoubleArgumentType.getDouble(context, "value");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.godAntidote.priceMultiplier = val;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set God Antidote price multiplier to " + val + " (" + Math.round(val * 100) + "%)."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("god_tier")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.01))
                            .executes(context -> {
                                double val = DoubleArgumentType.getDouble(context, "value");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.godTierItems.priceMultiplier = val;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set other God Tier items price multiplier to " + val + " (" + Math.round(val * 100) + "%)."), true);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("all")
                        .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.01))
                            .executes(context -> {
                                double val = DoubleArgumentType.getDouble(context, "value");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                cfg.antidotes.priceMultiplier = val;
                                cfg.godAntidote.priceMultiplier = val;
                                cfg.ingredients.priceMultiplier = val;
                                cfg.godTierItems.priceMultiplier = val;
                                saveAndSync(context.getSource().getServer());
                                context.getSource().sendSuccess(() -> Component.literal("Set all store price multipliers to " + val + " (" + Math.round(val * 100) + "%)."), true);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("monk")
                    .then(Commands.literal("spawn")
                        .executes(context -> {
                            if (context.getSource().getPlayer() != null) {
                                boolean spawned = com.leanwell.antidote.world.WanderingMonkSpawner.spawnMonkNear(context.getSource().getPlayer(), true);
                                if (spawned) {
                                    context.getSource().sendSuccess(() -> Component.literal("Wandering Monk summoned nearby!"), true);
                                    return 1;
                                } else {
                                    context.getSource().sendFailure(Component.literal("Could not find a suitable surface ground position nearby."));
                                    return 0;
                                }
                            }
                            context.getSource().sendFailure(Component.literal("This command must be run by a player."));
                            return 0;
                        })
                    )
                    .then(Commands.literal("status")
                        .executes(context -> {
                            sendMonkDimStatus(context.getSource(), "Overworld", net.minecraft.world.level.Level.OVERWORLD);
                            sendMonkDimStatus(context.getSource(), "Nether", net.minecraft.world.level.Level.NETHER);
                            sendMonkDimStatus(context.getSource(), "End", net.minecraft.world.level.Level.END);
                            return 1;
                        })
                    )
                    .then(Commands.literal("dimension")
                        .then(Commands.literal("overworld")
                            .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> setMonkDimEnabled(context.getSource(), "overworld", BoolArgumentType.getBool(context, "enabled")))
                            )
                        )
                        .then(Commands.literal("nether")
                            .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> setMonkDimEnabled(context.getSource(), "nether", BoolArgumentType.getBool(context, "enabled")))
                            )
                        )
                        .then(Commands.literal("end")
                            .then(Commands.argument("enabled", BoolArgumentType.bool())
                                .executes(context -> setMonkDimEnabled(context.getSource(), "end", BoolArgumentType.getBool(context, "enabled")))
                            )
                        )
                    )
                    .then(Commands.literal("rate")
                        .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.0, 100.0))
                            .executes(context -> {
                                double rate = DoubleArgumentType.getDouble(context, "multiplier");
                                AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                                if (cfg.wanderingMonk == null) {
                                    cfg.wanderingMonk = new AntidoteConfig.WanderingMonkConfig();
                                }
                                cfg.wanderingMonk.spawnRateMultiplier = rate;
                                saveAndSync(context.getSource().getServer());
                                String msg = rate <= 0.0
                                    ? "Wandering Monk natural spawning disabled (global rate = 0.00x)."
                                    : String.format("Wandering Monk global spawn rate set to %.2fx.", rate);
                                context.getSource().sendSuccess(() -> Component.literal(msg), true);
                                return 1;
                            })
                        )
                        .then(Commands.literal("nether")
                            .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.0, 100.0))
                                .executes(context -> setMonkDimRate(context.getSource(), "nether", DoubleArgumentType.getDouble(context, "multiplier")))
                            )
                        )
                        .then(Commands.literal("end")
                            .then(Commands.argument("multiplier", DoubleArgumentType.doubleArg(0.0, 100.0))
                                .executes(context -> setMonkDimRate(context.getSource(), "end", DoubleArgumentType.getDouble(context, "multiplier")))
                            )
                        )
                    )
                    .then(Commands.literal("reset")
                        .executes(context -> {
                            com.leanwell.antidote.world.WanderingMonkSpawner.resetCycle(null);
                            context.getSource().sendSuccess(() -> Component.literal("Wandering Monk spawn cycle reset to 0 minutes."), true);
                            return 1;
                        })
                    )
                )
                .then(Commands.literal("atm")
                    .executes(context -> {
                        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
                        AntidoteConfig.ExchangeConfig ex = cfg.exchange != null ? cfg.exchange : new AntidoteConfig.ExchangeConfig();
                        context.getSource().sendSuccess(() -> Component.literal(String.format(
                            "ATM Exchange Rates (per 1 Emerald): Copper = %d | Iron = %d | Gold = %d",
                            ex.copperPerEmerald, ex.ironPerEmerald, ex.goldPerEmerald
                        )), false);
                        return 1;
                    })
                    .then(Commands.literal("copper")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 64))
                            .executes(context -> setAtmRate(context.getSource(), "copper", IntegerArgumentType.getInteger(context, "amount")))
                        )
                    )
                    .then(Commands.literal("iron")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 64))
                            .executes(context -> setAtmRate(context.getSource(), "iron", IntegerArgumentType.getInteger(context, "amount")))
                        )
                    )
                    .then(Commands.literal("gold")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 64))
                            .executes(context -> setAtmRate(context.getSource(), "gold", IntegerArgumentType.getInteger(context, "amount")))
                        )
                    )
                )
            );
        });
    }

    private static int setAtmRate(net.minecraft.commands.CommandSourceStack source, String ingotType, int amount) {
        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
        if (cfg.exchange == null) {
            cfg.exchange = new AntidoteConfig.ExchangeConfig();
        }
        switch (ingotType) {
            case "copper" -> cfg.exchange.copperPerEmerald = amount;
            case "iron" -> cfg.exchange.ironPerEmerald = amount;
            case "gold" -> cfg.exchange.goldPerEmerald = amount;
        }
        saveAndSync(source.getServer());
        source.sendSuccess(() -> Component.literal(
            "Set ATM exchange rate: " + amount + " " + ingotType.substring(0, 1).toUpperCase() + ingotType.substring(1) + " Ingot(s) -> 1 Emerald."
        ), true);
        return 1;
    }

    private static void sendMonkDimStatus(net.minecraft.commands.CommandSourceStack source, String label, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) {
        boolean enabled = com.leanwell.antidote.world.WanderingMonkSpawner.isDimensionEnabled(dim);
        int ticks = com.leanwell.antidote.world.WanderingMonkSpawner.getElapsedCycleTicks(dim);
        double rate = com.leanwell.antidote.world.WanderingMonkSpawner.getSpawnRateMultiplier(dim);
        float chance = com.leanwell.antidote.world.WanderingMonkSpawner.getEffectiveCumulativeChance(dim);
        float threshold = com.leanwell.antidote.world.WanderingMonkSpawner.getCycleThreshold(dim);
        int totalSecs = ticks / 20;
        source.sendSuccess(() -> Component.literal(String.format(
            "[%s] %s | %dm %02ds | Rate: %.2fx | Chance: %.1f%% | Target: %.1f%%",
            label, enabled ? "ON" : "OFF", totalSecs / 60, totalSecs % 60, rate, chance * 100.0F, threshold * 100.0F
        )), false);
    }

    private static int setMonkDimEnabled(net.minecraft.commands.CommandSourceStack source, String dimName, boolean enabled) {
        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
        if (cfg.wanderingMonk == null) {
            cfg.wanderingMonk = new AntidoteConfig.WanderingMonkConfig();
        }
        switch (dimName) {
            case "overworld" -> cfg.wanderingMonk.spawnInOverworld = enabled;
            case "nether" -> cfg.wanderingMonk.spawnInNether = enabled;
            case "end" -> cfg.wanderingMonk.spawnInEnd = enabled;
        }
        saveAndSync(source.getServer());
        source.sendSuccess(() -> Component.literal(
            "Wandering Monk spawning in " + dimName + " set to " + enabled + "."
        ), true);
        return 1;
    }

    private static int setMonkDimRate(net.minecraft.commands.CommandSourceStack source, String dimName, double rate) {
        AntidoteConfig cfg = AntidoteConfigManager.getConfig();
        if (cfg.wanderingMonk == null) {
            cfg.wanderingMonk = new AntidoteConfig.WanderingMonkConfig();
        }
        switch (dimName) {
            case "nether" -> cfg.wanderingMonk.netherRateMultiplier = rate;
            case "end" -> cfg.wanderingMonk.endRateMultiplier = rate;
        }
        saveAndSync(source.getServer());
        source.sendSuccess(() -> Component.literal(
            String.format("Wandering Monk %s rate multiplier set to %.2fx.", dimName, rate)
        ), true);
        return 1;
    }

    private static void saveAndSync(MinecraftServer server) {
        AntidoteConfigManager.save();
        VendingCatalog.applyConfig(AntidoteConfigManager.getConfig());
        ModNetworking.broadcastConfig(server);
    }
}
