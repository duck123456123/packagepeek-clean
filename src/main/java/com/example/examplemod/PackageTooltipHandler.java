package com.example.examplemod;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.logistics.box.PackageItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@EventBusSubscriber(value = Dist.CLIENT)
public class PackageTooltipHandler {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        // Проверяем, является ли предмет коробкой из Create
        if (!(stack.getItem() instanceof PackageItem)) {
            return;
        }

        List<Component> tooltip = event.getToolTip();

        // Если Shift не зажат — показываем подсказку
        if (!Screen.hasShiftDown()) {
            tooltip.add(Component.literal("Зажмите [Shift] для просмотра содержимого")
                    .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            return;
        }

        // Получаем содержимое коробки
        ItemContainerContents contents = stack.get(AllDataComponents.PACKAGE_CONTENTS);
        if (contents == null) {
            contents = stack.get(DataComponents.CONTAINER);
        }

        if (contents == null) {
            tooltip.add(Component.literal("Коробка пуста").withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.literal("Содержимое:").withStyle(ChatFormatting.GOLD));

        boolean isEmpty = true;
        for (ItemStack innerStack : contents.nonEmptyItems()) {
            isEmpty = false;
            Component itemLine = Component.literal(" • ")
                    .withStyle(ChatFormatting.GRAY)
                    .append(innerStack.getHoverName().copy().withStyle(ChatFormatting.WHITE))
                    .append(Component.literal(" x" + innerStack.getCount()).withStyle(ChatFormatting.AQUA));

            tooltip.add(itemLine);
        }

        if (isEmpty) {
            tooltip.add(Component.literal(" (Пусто)").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}