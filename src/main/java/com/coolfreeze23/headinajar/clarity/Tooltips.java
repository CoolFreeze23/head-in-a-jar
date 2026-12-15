package com.coolfreeze23.headinajar.clarity;

import com.coolfreeze23.headinajar.Config;
import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.block.SeparationChairBlockEntity;
import com.coolfreeze23.headinajar.client.AdvancementGuideScreen;
import com.coolfreeze23.headinajar.client.ChargeHud;
import com.coolfreeze23.headinajar.item.Handbook;
import com.coolfreeze23.headinajar.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** First steps and supplies. Only the player inspecting the item can supply personal jar data. */
@EventBusSubscriber(modid = HeadInAJar.MOD_ID, value = Dist.CLIENT)
public final class Tooltips {
    private Tooltips() {
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        ChargeHud.tick();
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.has(DataComponents.HIDE_ADDITIONAL_TOOLTIP)) return;
        if (stack.is(Items.IRON_INGOT)) {
            // Never label vanilla search results, recipe indexes or creative inventory entries.
            if (event.getEntity() == null || event.getContext().level() == null
                    || event.getFlags().isCreative() || event.getFlags().shouldDisplayAllInformation()) return;
            Minecraft mc = Minecraft.getInstance();
            if (event.getEntity() == mc.player && mc.gameMode != null && mc.gameMode.getPlayerMode() == GameType.SURVIVAL
                    && AdvancementGuideScreen.offerBlend()) {
                event.getToolTip().add(Math.min(1, event.getToolTip().size()),
                        Component.translatable("tooltip.headinajar.clarity.iron").withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        // Keep 27-B alongside each component's role even without Shift. Vanilla indexes with no
        // player, JEI can index with one. The chair itself already carries 27-B in BlockTooltips.
        TooltipHelp tip = new TooltipHelp(event);
        if (Handbook.isHandbook(stack)) {
            tip.line("tooltip.headinajar.clarity.start");
        } else if (stack.is(ModRegistry.SURGICAL_STEEL_BLEND.get())) {
            tip.line("tooltip.headinajar.clarity.blend", Component.keybind("key.advancements"));
        } else if (stack.is(ModRegistry.SURGICAL_STEEL_INGOT.get())) {
            tip.line("tooltip.headinajar.clarity.steel.table");
            tip.line("tooltip.headinajar.clarity.steel");
        } else if (stack.is(ModRegistry.EXCISION_HEAD.get())) {
            tip.line("tooltip.headinajar.assembly.excision_head");
        } else if (stack.is(ModRegistry.BOOTH_CONSOLE.get())) {
            tip.line("tooltip.headinajar.assembly.booth_console");
        } else if (stack.is(ModRegistry.SERVO.get())) {
            tip.line("tooltip.headinajar.assembly.servo");
            tip.line("tooltip.headinajar.assembly.extra_servo");
        } else if (stack.is(ModRegistry.SURGICAL_STEEL_BLOCK_ITEM.get())) {
            tip.line("tooltip.headinajar.assembly.surgical_steel_block");
        } else if (stack.is(ModRegistry.NEURO_COPPER_WIRE.get())) {
            tip.line("tooltip.headinajar.assembly.neuro_copper_wire");
        } else if (stack.is(ModRegistry.LENS.get())) {
            tip.line("tooltip.headinajar.assembly.lens");
            tip.line("tooltip.headinajar.clarity.optics");
        } else if (stack.is(ModRegistry.SALINE_BOTTLE.get())) {
            tip.line("tooltip.headinajar.help.saline.chair", SeparationChairBlockEntity.SALINE_NEEDED);
            if (tip.details()) {
                tip.line("tooltip.headinajar.clarity.saline", 250);
                if (Config.SPEC.isLoaded() && event.getEntity() != null && event.getEntity().hasData(ModRegistry.JAR_STATE)) {
                    int max = event.getEntity().getData(ModRegistry.JAR_STATE).maxSaline();
                    long minutes = (long) max * Config.SALINE_DRAIN_SECONDS.get() / 60;
                    tip.line("tooltip.headinajar.clarity.saline.lasts", max, minutes / 60, minutes % 60);
                }
            }
        } else if (stack.is(ModRegistry.REDUCED_JAR.get())) {
            tip.line("item.headinajar.reduced_jar.desc");
        } else if (stack.getItem() instanceof com.coolfreeze23.headinajar.item.LifeSupportJarItem
                && event.getFlags().hasShiftDown()) {
            tip.line("tooltip.headinajar.clarity.fitting", Component.keybind("key.sneak"), Component.keybind("key.use"));
        } else if (stack.is(ModRegistry.GLASS_PATCH.get())) {
            tip.line("tooltip.headinajar.clarity.patch", 5);
        } else if (stack.is(ModRegistry.REPLACEMENT_BLADE.get())) {
            tip.line("tooltip.headinajar.clarity.blade", Component.translatable("block.headinajar.separation_chair"));
        }
    }
}
