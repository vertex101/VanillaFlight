package com.vanillaflight.test;

import com.mojang.authlib.GameProfile;
import com.vanillaflight.Config;
import com.vanillaflight.FlightEvents;
import com.vanillaflight.VanillaFlight;
import com.vanillaflight.item.CharmTier;
import com.vanillaflight.item.FlightCharmItem;
import com.vanillaflight.registry.ModItems;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.registries.RegisterEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

@EventBusSubscriber(modid = VanillaFlight.MOD_ID)
public final class CharmTests {
    private static final Map<String, Consumer<GameTestHelper>> TESTS = new LinkedHashMap<>();

    static {
        TESTS.put("recipes_craft", CharmTests::recipesCraft);
        TESTS.put("slot_only_takes_charms", CharmTests::slotOnlyTakesCharms);
        for (CharmTier tier : CharmTier.values()) {
            TESTS.put(tier.id() + "_flies", helper -> flies(helper, tier));
        }
        TESTS.put("creative_keeps_its_speed", CharmTests::creativeKeepsItsSpeed);
        TESTS.put("other_speeds_are_left_alone", CharmTests::otherSpeedsAreLeftAlone);
        TESTS.put("config_changes_speed", CharmTests::configChangesSpeed);
        TESTS.put("config_grounds_dimensions", CharmTests::configGroundsDimensions);
    }

    private CharmTests() {}

    @SubscribeEvent
    static void registerFunctions(RegisterEvent event) {
        TESTS.forEach((name, test) -> event.register(Registries.TEST_FUNCTION, id(name), () -> test));
    }

    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(id("default"));
        TESTS.keySet().forEach(name -> event.registerTest(id(name), new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id(name)),
                new TestData<>(environment, id("test_area"), 200, 1, true))));
    }

    private static void recipesCraft(GameTestHelper helper) {
        Item f = Items.FEATHER;
        Item c = Items.COPPER_INGOT;
        crafts(helper, CharmTier.COPPER, f, Items.STRING, f, c, c, c, f, c, f);
        upgrades(helper, CharmTier.GOLD, Items.GOLD_INGOT, CharmTier.COPPER);
        upgrades(helper, CharmTier.DIAMOND, Items.DIAMOND, CharmTier.GOLD);
        var input = new SmithingRecipeInput(new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), charm(CharmTier.DIAMOND), new ItemStack(Items.NETHERITE_INGOT));
        var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.SMITHING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input).is(charm(CharmTier.NETHERITE).getItem()), "netherite charm is not made in a smithing table");
        helper.succeed();
    }

    private static void upgrades(GameTestHelper helper, CharmTier tier, Item material, CharmTier from) {
        crafts(helper, tier, Items.AIR, material, Items.AIR, material, charm(from).getItem(), material, Items.AIR, material, Items.AIR);
    }

    private static void crafts(GameTestHelper helper, CharmTier tier, Item... grid) {
        CraftingInput input = CraftingInput.of(3, 3, List.of(grid).stream().map(item -> item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item)).toList());
        var recipe = helper.getLevel().recipeAccess().getRecipeFor(RecipeType.CRAFTING, input, helper.getLevel());
        helper.assertTrue(recipe.isPresent() && recipe.get().value().assemble(input).is(charm(tier).getItem()), tier.id() + " charm is not crafted");
    }

    private static void slotOnlyTakesCharms(GameTestHelper helper) {
        ServerPlayer player = join(helper, GameType.SURVIVAL);
        var curios = CuriosApi.getCuriosInventory(player).orElseThrow();
        helper.assertValueEqual(curios.getStacksHandler(FlightCharmItem.SLOT).orElseThrow().getSlots(), 1, "flight charm slots");
        SlotContext slot = new SlotContext(FlightCharmItem.SLOT, player, 0, false, true);
        for (CharmTier tier : CharmTier.values()) {
            helper.assertTrue(CuriosApi.isStackValid(slot, charm(tier)), tier.id() + " charm does not fit");
        }
        helper.assertFalse(CuriosApi.isStackValid(slot, new ItemStack(Items.FEATHER)), "a feather fits");
        leave(helper, player);
        helper.succeed();
    }

    private static void flies(GameTestHelper helper, CharmTier tier) {
        ServerPlayer player = join(helper, GameType.SURVIVAL);
        helper.assertFalse(player.mayFly(), "flies without a charm");
        wear(player, charm(tier));
        helper.runAfterDelay(5, () -> {
            player.doTick();
            helper.assertTrue(player.mayFly(), "can not fly");
            helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), FlightEvents.speed(tier), "speed");
            player.getAbilities().flying = true;
            player.doTick();
            helper.assertTrue(player.getAbilities().flying, "stopped flying");
            wear(player, ItemStack.EMPTY);
        });
        helper.runAfterDelay(10, () -> {
            player.doTick();
            helper.assertFalse(player.mayFly() || player.getAbilities().flying, "still flies without the charm");
            helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), FlightEvents.CREATIVE_SPEED, "speed without the charm");
            leave(helper, player);
            helper.succeed();
        });
    }

    private static void creativeKeepsItsSpeed(GameTestHelper helper) {
        ServerPlayer player = join(helper, GameType.CREATIVE);
        wear(player, charm(CharmTier.COPPER));
        helper.runAfterDelay(5, () -> {
            player.doTick();
            helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), FlightEvents.CREATIVE_SPEED, "creative speed");
            leave(helper, player);
            helper.succeed();
        });
    }

    private static void otherSpeedsAreLeftAlone(GameTestHelper helper) {
        ServerPlayer player = join(helper, GameType.SURVIVAL);
        player.getAbilities().setFlyingSpeed(0.2F);
        player.doTick();
        helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), 0.2F, "speed set by another mod");
        leave(helper, player);
        helper.succeed();
    }

    private static void configChangesSpeed(GameTestHelper helper) {
        ServerPlayer player = join(helper, GameType.SURVIVAL);
        wear(player, charm(CharmTier.GOLD));
        player.doTick();
        int before = Config.SPEED.get(CharmTier.GOLD).get();
        try {
            Config.SPEED.get(CharmTier.GOLD).set(200);
            player.doTick();
            helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), FlightEvents.CREATIVE_SPEED * 2, "speed after changing the config");
        } finally {
            Config.SPEED.get(CharmTier.GOLD).set(before);
        }
        wear(player, ItemStack.EMPTY);
        player.doTick();
        helper.assertValueEqual(player.getAbilities().getFlyingSpeed(), FlightEvents.CREATIVE_SPEED, "speed without the charm");
        leave(helper, player);
        helper.succeed();
    }

    private static void configGroundsDimensions(GameTestHelper helper) {
        ServerPlayer player = join(helper, GameType.SURVIVAL);
        wear(player, charm(CharmTier.NETHERITE));
        player.setServerLevel(helper.getLevel().getServer().getLevel(Level.NETHER));
        player.doTick();
        helper.assertTrue(player.mayFly(), "can not fly in the Nether by default");
        try {
            Config.FLY_IN_NETHER.set(false);
            player.getAbilities().flying = true;
            player.doTick();
            helper.assertFalse(player.mayFly() || player.getAbilities().flying, "flies in the Nether although that is turned off");
            helper.assertTrue(Config.canFlyIn(Level.END), "the End was turned off too");
            player.setServerLevel(helper.getLevel());
            player.doTick();
            helper.assertTrue(player.mayFly(), "can not fly after leaving the Nether");
        } finally {
            Config.FLY_IN_NETHER.set(true);
        }
        leave(helper, player);
        helper.succeed();
    }

    private static ItemStack charm(CharmTier tier) {
        return new ItemStack(ModItems.CHARMS.get(tier).get());
    }

    private static void wear(ServerPlayer player, ItemStack stack) {
        CuriosApi.getCuriosInventory(player).orElseThrow().setEquippedCurio(FlightCharmItem.SLOT, 0, stack);
    }

    private static ServerPlayer join(GameTestHelper helper, GameType gameType) {
        var server = helper.getLevel().getServer();
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(new GameProfile(UUID.randomUUID(), "test-player"), false);
        // A subclass, because NeoForge treats a plain ServerPlayer as somebody who went through a real login.
        ServerPlayer player = new ServerPlayer(server, helper.getLevel(), cookie.gameProfile(), cookie.clientInformation()) {};
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        // Lets the server send packets of mods, such as Curios, to this player.
        NetworkRegistry.configureMockConnection(connection);
        server.getPlayerList().placeNewPlayer(connection, player, cookie);
        player.setGameMode(gameType);
        // Into the test area, which is loaded.
        Vec3 pos = helper.absoluteVec(new Vec3(1.5, 2, 1.5));
        player.teleportTo(pos.x, pos.y, pos.z);
        return player;
    }

    private static void leave(GameTestHelper helper, ServerPlayer player) {
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(VanillaFlight.MOD_ID, path);
    }
}
