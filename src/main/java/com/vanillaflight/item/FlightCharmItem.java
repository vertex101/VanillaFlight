package com.vanillaflight.item;

import com.vanillaflight.VanillaFlight;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.neoforge.common.NeoForgeMod;
import top.theillusivec4.curios.api.CurioAttributeModifiers;
import top.theillusivec4.curios.api.CuriosDataComponents;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Lets the player fly while worn. The speed is handled by {@link com.vanillaflight.FlightEvents}. */
public class FlightCharmItem extends Item implements ICurioItem {
    /** Must match the file names in data/vanillaflight/curios/slots and data/curios/tags/item. */
    public static final String SLOT = "flight_charm";

    private final CharmTier tier;

    public FlightCharmItem(CharmTier tier, Properties properties) {
        super(properties
                .stacksTo(1)
                .component(CuriosDataComponents.ATTRIBUTE_MODIFIERS, CurioAttributeModifiers.builder()
                        .addModifier(NeoForgeMod.CREATIVE_FLIGHT, new AttributeModifier(
                                Identifier.fromNamespaceAndPath(VanillaFlight.MOD_ID, "flight"), 1, AttributeModifier.Operation.ADD_VALUE), SLOT)
                        .build())
                .component(DataComponents.LORE, new ItemLore(List.of(
                        Component.translatable("item.vanillaflight.flight_charm.speed", tier.percent())
                                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false))))));
        this.tier = tier;
    }

    public CharmTier tier() {
        return tier;
    }

    /** Right-click to wear, like armor. */
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        return true;
    }
}
