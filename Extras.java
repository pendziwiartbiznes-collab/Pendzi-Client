package pl.pendzi.client;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import java.util.HashMap;
import java.util.Map;

/** Ostrzeżenie o HP, podgląd shulkera, licznik TNT i czat. */
public class Extras {
    private static final Map<String, Long> seen = new HashMap<>();
    private static String lastMessage = "";

    static void registerChat() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || fresh(message.getString()));
        ClientReceiveMessageEvents.ALLOW_CHAT.register((message, signed, sender, params, time) ->
                fresh(message.getString()));
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            if (overlay || !PendziClient.config.chatCopy) return message;
            return message.copy().append(Component.literal(" [kopiuj]").withStyle(style ->
                    style.withColor(0x8B5CF6).withClickEvent(new ClickEvent.CopyToClipboard(message.getString()))));
        });
    }

    /** false = powtórka z ostatnich 5 sekund, którą filtr ma ukryć. */
    private static boolean fresh(String text) {
        lastMessage = text;
        if (!PendziClient.config.chatFilter || text.isBlank()) return true;
        long now = System.currentTimeMillis();
        seen.values().removeIf(time -> now - time > 5000);
        return seen.put(text, now) == null;
    }

    static void copyLast(Minecraft mc) {
        if (lastMessage.isEmpty() || mc.player == null) return;
        mc.keyboardHandler.setClipboard(lastMessage);
        mc.player.displayClientMessage(Component.literal("Skopiowano ostatnią wiadomość"), true);
    }

    private static int totems = -1, arrows = -1;

    static void popups(Minecraft mc) {
        if (mc.player == null) {
            totems = arrows = -1;
            return;
        }
        var inv = mc.player.getInventory();
        int t = 0, a = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) t += s.getCount();
            if (s.getItem() instanceof net.minecraft.world.item.ArrowItem) a += s.getCount();
        }
        if (PendziClient.config.popups && mc.screen == null) {
            // efekt po użyciu totemu odróżnia zużycie od wyrzucenia
            if (totems > 0 && t < totems && mc.player.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION))
                mc.player.displayClientMessage(Component.literal("Poszedł totem! Zostało: " + t), true);
            else if (arrows > 8 && a <= 8 && a > 0)
                mc.player.displayClientMessage(Component.literal("Kończą się strzały: " + a), true);
        }
        totems = t;
        arrows = a;
    }

    static void lowHealth(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Config c = PendziClient.config;
        if (!c.hpWarning || mc.player == null || mc.player.isCreative() || mc.player.isSpectator()
                || mc.player.getHealth() > c.hpHearts * 2) return;
        int w = g.guiWidth(), h = g.guiHeight();
        int pulse = (int) (6 + 3 * Math.sin(System.currentTimeMillis() / 150.0));
        for (int i = 0; i < 16; i++) {
            int color = (16 - i) * pulse << 24 | 0xFF2020;
            g.fill(i, i, w - i, i + 1, color);
            g.fill(i, h - i - 1, w - i, h - i, color);
            g.fill(i, i + 1, i + 1, h - i - 1, color);
            g.fill(w - i - 1, i + 1, w - i, h - i - 1, color);
        }
    }

    private static final java.util.Set<PrimedTnt> named = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    static void tnt(Minecraft mc) {
        if (mc.level == null) return;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof PrimedTnt tnt)) continue;
            boolean on = PendziClient.config.tntTimer;
            if (on && (!tnt.hasCustomName() || named.contains(tnt))) {
                named.add(tnt);
                tnt.setCustomName(Component.literal(String.format("%.1f s", tnt.getFuse() / 20.0)));
                tnt.setCustomNameVisible(true);
            } else if (!on && named.remove(tnt)) {
                tnt.setCustomName(null);
                tnt.setCustomNameVisible(false);
            }
        }
    }

    public static void shulker(GuiGraphics g, ItemStack stack, int mouseX, int mouseY) {
        if (!PendziClient.config.shulkerPreview
                || net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("shulkerboxtooltip")) return;
        ItemContainerContents contents = stack.get(DataComponents.CONTAINER);
        if (contents == null || !stack.getItem().getDescriptionId().contains("shulker_box")) return;
        NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        contents.copyInto(items);
        int used = 0;
        for (ItemStack item : items) if (!item.isEmpty()) used++;
        var font = Minecraft.getInstance().font;
        int w = 170, h = 74;
        int x = (g.guiWidth() - w) / 2, y = 4;
        if (PendziClient.config.shulkerAtCursor) {
            // po lewej od kursora, bo opis przedmiotu jest po prawej
            x = mouseX - w - 8;
            if (x < 4) x = Math.min(g.guiWidth() - w - 4, mouseX + 8);
            y = Math.clamp(mouseY - h / 2, 4, Math.max(4, g.guiHeight() - h - 4));
        }
        g.nextStratum();
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF8B5CF6);
        g.fill(x, y, x + w, y + h, 0xFA0B0B0E);
        g.fill(x, y, x + w, y + 15, 0xFF17171C);
        g.drawString(font, font.plainSubstrByWidth(stack.getHoverName().getString(), 125), x + 5, y + 4, 0xFFFFFFFF, false);
        String count = used + "/27";
        g.drawString(font, count, x + w - 5 - font.width(count), y + 4, 0xFF8B5CF6, false);
        for (int i = 0; i < 27; i++) {
            int sx = x + 4 + i % 9 * 18, sy = y + 18 + i / 9 * 18;
            g.fill(sx - 1, sy - 1, sx + 16, sy + 16, items.get(i).isEmpty() ? 0xFF15151A : 0xFF24242C);
            g.renderItem(items.get(i), sx, sy);
            g.renderItemDecorations(font, items.get(i), sx, sy);
        }
    }
}
