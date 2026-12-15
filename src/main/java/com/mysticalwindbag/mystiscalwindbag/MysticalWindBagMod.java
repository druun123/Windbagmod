package com.mysticalwindbag.mysticalwindbag;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(MysticalWindBagMod.MODID)
public class MysticalWindBagMod {
    public static final String MODID = "mysticalwindbag";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredItem<Item> EMPTY_BAG = ITEMS.register("empty_bag_of_winds",
            () -> new EmptyWindBagItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> FULL_BAG = ITEMS.register("bag_of_winds",
            () -> new FullWindBagItem(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WIND_TAB = TABS.register("wind_bag_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Mystical Wind Bag"))
                    .icon(() -> new ItemStack(FULL_BAG.get()))
                    .displayItems((params, output) -> {
                        output.accept(FULL_BAG.get());
                        output.accept(EMPTY_BAG.get());
                    })
                    .build());

    public MysticalWindBagMod(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}
