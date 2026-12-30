package com.vanillaflight.test;

import com.mojang.logging.LogUtils;
import com.vanillaflight.VanillaFlight;
import com.vanillaflight.item.CharmTier;
import com.vanillaflight.item.FlightCharmItem;
import com.vanillaflight.registry.ModItems;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.common.network.client.CPacketOpenCurios;

/** Drives the visualCheck run: wears a charm, flies, leaves in mid-air and comes back. Does nothing in other runs. */
@EventBusSubscriber(modid = VanillaFlight.MOD_ID, value = Dist.CLIENT)
public final class VisualCheck {
    private static final boolean ENABLED = Boolean.getBoolean("vanillaflight.visualCheck");
    private static final String WORLD = "visual_check_" + System.currentTimeMillis();
    private static int visit;
    private static boolean opening;
    private static int ticks;
    private static double height;

    private VisualCheck() {}

    @SubscribeEvent
    static void tick(ClientTickEvent.Post event) {
        if (!ENABLED) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.pauseOnLostFocus = false;
        if (minecraft.player == null) {
            if (!opening && minecraft.gui.screen() != null && ++ticks > 20) {
                opening = true;
                ticks = 0;
                if (visit == 0) {
                    createWorld(minecraft);
                } else {
                    minecraft.createWorldOpenFlows().openWorld(WORLD, minecraft::stop);
                }
            }
            return;
        }
        if (opening) {
            opening = false;
            visit++;
            ticks = 0;
        }
        ticks++;
        if (visit == 1) {
            firstVisit(minecraft);
        } else {
            secondVisit(minecraft);
        }
    }

    private static void firstVisit(Minecraft minecraft) {
        switch (ticks) {
            case 60 -> onServer(minecraft, player -> {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CHARMS.get(CharmTier.COPPER).get()));
                for (CharmTier tier : CharmTier.values()) {
                    player.getInventory().add(new ItemStack(ModItems.CHARMS.get(tier).get()));
                }
            });
            case 80 -> minecraft.gameMode.useItem(minecraft.player, InteractionHand.MAIN_HAND);
            case 100 -> {
                report("right-click wears the charm", CuriosApi.getCuriosInventory(minecraft.player).orElseThrow().isEquipped(ModItems.CHARMS.get(CharmTier.COPPER).get()));
                report("client may fly", minecraft.player.mayFly());
                report("client has the copper speed", minecraft.player.getAbilities().getFlyingSpeed() == CharmTier.COPPER.speed());
                onServer(minecraft, player -> {
                    CuriosApi.getCuriosInventory(player).orElseThrow().setEquippedCurio(FlightCharmItem.SLOT, 0, new ItemStack(ModItems.CHARMS.get(CharmTier.GOLD).get()));
                    player.teleportTo(player.getX(), player.getY() + 30, player.getZ());
                });
                minecraft.player.getAbilities().flying = true;
                minecraft.player.onUpdateAbilities();
            }
            case 105 -> {
                minecraft.player.getAbilities().flying = true;
                minecraft.player.onUpdateAbilities();
            }
            case 120 -> height = minecraft.player.getY();
            case 160 -> {
                report("stays in the air", minecraft.player.getAbilities().flying && Math.abs(minecraft.player.getY() - height) < 0.01);
                ClientPacketDistributor.sendToServer(new CPacketOpenCurios(ItemStack.EMPTY));
            }
            case 200 -> shoot(minecraft, "1_slot");
            case 220 -> minecraft.player.closeContainer();
            case 230 -> {
                height = minecraft.player.getY();
                ticks = 0;
                minecraft.disconnectWithSavingScreen();
            }
            default -> {}
        }
    }

    private static void secondVisit(Minecraft minecraft) {
        switch (ticks) {
            case 100 -> {
                LogUtils.getLogger().info("VISUAL CHECK height before {} and after {}", height, minecraft.player.getY());
                report("still flying after coming back", minecraft.player.getAbilities().flying && Math.abs(minecraft.player.getY() - height) < 0.5);
                report("still has the gold speed", minecraft.player.getAbilities().getFlyingSpeed() == CharmTier.GOLD.speed());
                shoot(minecraft, "2_back_in_the_air");
            }
            case 120 -> minecraft.stop();
            default -> {}
        }
    }

    private static void createWorld(Minecraft minecraft) {
        minecraft.createWorldOpenFlows().createFreshLevel(WORLD,
                new LevelSettings("Visual check", GameType.SURVIVAL,
                        new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT),
                new WorldOptions(1L, true, false),
                registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(),
                minecraft.gui.screen());
    }

    private static void report(String what, boolean passed) {
        LogUtils.getLogger().info("VISUAL CHECK {}: {}", what, passed ? "PASSED" : "FAILED");
    }

    private static void shoot(Minecraft minecraft, String name) {
        Screenshot.grab(minecraft.gameDirectory, name + ".png", minecraft.gameRenderer.mainRenderTarget(), 1, message -> {});
    }

    private static void onServer(Minecraft minecraft, Consumer<ServerPlayer> action) {
        var server = minecraft.getSingleplayerServer();
        server.execute(() -> action.accept(server.getPlayerList().getPlayer(minecraft.player.getUUID())));
    }
}
