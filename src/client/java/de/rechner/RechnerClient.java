package de.rechner;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public class RechnerClient implements ClientModInitializer {
    // bleibt erhalten, wenn das Inventar geschlossen wird
    private final CalculatorPanel panel = new CalculatorPanel();

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof InventoryScreen) && !(screen instanceof CreativeModeInventoryScreen)) return;

            panel.layout(width, height);

            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, delta) ->
                    panel.render(graphics, client.font, mouseX, mouseY));

            // false = Inventar bekommt den Klick nicht (sonst faellt das Item in der Hand raus)
            ScreenMouseEvents.allowMouseClick(screen).register((s, event) ->
                    !panel.click(event.x(), event.y(), event.button()));
            ScreenMouseEvents.allowMouseRelease(screen).register((s, event) ->
                    !panel.contains(event.x(), event.y()));

            ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) ->
                    !panel.key(event.key()));
        });
    }
}
