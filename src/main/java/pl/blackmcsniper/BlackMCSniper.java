package pl.blackmcsniper;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;

import java.util.Locale;

public class BlackMCSniper implements ClientModInitializer {
    private static final String TARGET = "kilof wartownika";
    private static final long MAX_PRICE = 15_000L;

    private int tickCounter = 0;
    private String lastAlertKey = "";

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (++tickCounter < 10) return; // sprawdzaj co ok. pół sekundy
            tickCounter = 0;
            scanOpenMarket(client);
        });
    }

    private void scanOpenMarket(MinecraftClient client) {
        if (client.player == null || !(client.currentScreen instanceof HandledScreen<?> screen)) {
            lastAlertKey = "";
            return;
        }

        // Mod analizuje wyłącznie widoczne menu otwarte przez gracza.
        // Nie otwiera AH, nie wysyła kliknięć i nie kupuje przedmiotów.
        for (Slot slot : screen.getScreenHandler().slots) {
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) continue;

            String name = stack.getName().getString().toLowerCase(Locale.ROOT);
            if (!name.contains(TARGET)) continue;

            String tooltip = stack.getTooltip(
                    net.minecraft.item.tooltip.TooltipContext.DEFAULT,
                    client.player,
                    net.minecraft.item.tooltip.TooltipType.BASIC
            ).stream().map(Text::getString).reduce("", (a, b) -> a + " " + b);

            Long price = parsePrice(tooltip);
            if (price == null || price > MAX_PRICE) continue;

            String key = slot.id + ":" + price;
            if (key.equals(lastAlertKey)) return;
            lastAlertKey = key;

            client.player.sendMessage(
                    Text.literal("§a[BlackMC Sniper] §fKilof Wartownika za §e" +
                            String.format("%,d", price).replace(',', ' ') + "$§f! Sprawdź ofertę na AH."),
                    false
            );
            client.player.playSound(
                    net.minecraft.sound.SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(),
                    net.minecraft.sound.SoundCategory.PLAYERS,
                    1.0f, 1.4f
            );
            return;
        }
    }

    private Long parsePrice(String text) {
        String normalized = text.replace("\u00a0", " ")
                .replaceAll("(?i)\\u00a7[0-9A-FK-OR]", " ")
                .toLowerCase(Locale.ROOT);
        // Szuka kwoty z symbolem $, np. 15 000$, 15000$ lub 15,000$.
        java.util.regex.Matcher matcher = java.util.regex.Pattern
                .compile("([0-9][0-9 ,.]*[0-9]|[0-9]+)\\s*\\$")
                .matcher(normalized);
        while (matcher.find()) {
            String digits = matcher.group(1).replaceAll("[^0-9]", "");
            try { return Long.parseLong(digits); }
            catch (NumberFormatException ignored) { }
        }
        return null;
    }
}
