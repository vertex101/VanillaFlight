package com.vanillaflight.item;

import com.vanillaflight.Config;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

/** Lets the player fly while worn, see {@link com.vanillaflight.FlightEvents}. */
public class FlightCharmItem extends Item implements ICurioItem {
    /** Must match the file names in data/vanillaflight/curios/slots and data/curios/tags/item. */
    public static final String SLOT = "flight_charm";

    private final CharmTier tier;

    public FlightCharmItem(CharmTier tier, Properties properties) {
        super(properties.stacksTo(1));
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

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.vanillaflight.flight_charm.flight").withStyle(ChatFormatting.BLUE));
        lines.accept(Component.translatable("item.vanillaflight.flight_charm.speed", Config.percent(tier)).withStyle(ChatFormatting.BLUE));
    }
}
