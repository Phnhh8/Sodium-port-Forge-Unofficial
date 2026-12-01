package net.caffeinemc.mods.sodium.neoforge;

import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.caffeinemc.mods.sodium.client.services.FRAPIRegistrar;
import net.caffeinemc.mods.sodium.client.util.FlawlessFrames;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.gui.IConfigScreenFactory;
import net.minecraftforgespi.language.IModInfo;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.function.Function;

@Mod(value = "sodium", dist = Dist.CLIENT)
public class SodiumForgeMod {
    public SodiumForgeMod(IEventBus bus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, (minecraft, screen) -> VideoSettingsScreen.createScreen(screen));

        MethodHandles.Lookup lookup = MethodHandles.lookup();

        for (IModInfo mod : ModList.get().getMods()) {
            String handler = (String) mod.getModProperties().getOrDefault("frex:flawless_frames_handler", null);

            if (handler == null) {
                continue;
            }

            try {
                lookup.findStatic(Class.forName(handler), "acceptController", MethodType.methodType(void.class, Function.class)).invoke(FlawlessFrames.getProvider());
            } catch (Throwable e) {
                throw new RuntimeException("Failed to execute Flawless Frames handler for mod " + mod.getModId() + "!", e);
            }
        }

        FRAPIRegistrar.getInstance().register();
    }
}