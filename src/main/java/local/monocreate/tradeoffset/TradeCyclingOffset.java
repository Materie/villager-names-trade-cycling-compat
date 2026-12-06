package local.monocreate.tradeoffset;

import de.maxhenkel.tradecycling.gui.CycleTradesButton;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "monocreate_trade_offset", dist = Dist.CLIENT)
public final class TradeCyclingOffset {
    private final OffsetConfig config = new OffsetConfig(
            FMLPaths.CONFIGDIR.get().resolve("monocreate-trade-offset.properties"));

    public TradeCyclingOffset() {
        config.reload();
        // Trade Cycling adds its button at NORMAL priority; move it afterwards.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, this::onScreenInit);
    }

    private void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof MerchantScreen)) {
            return;
        }
        config.reload();
        for (var listener : event.getListenersList()) {
            if (listener instanceof CycleTradesButton button) {
                // Move the actual widget, including its click target and tooltip.
                button.setY(button.getY() + config.yOffset());
            }
        }
    }
}
