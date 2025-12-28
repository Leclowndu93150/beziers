package com.leclowndu93150.shenanigans;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import com.leclowndu93150.shenanigans.client.BezierClientEvents;

@Mod(Shenanigans.MODID)
public class Shenanigans {
    public static final String MODID = "shenanigans";

    public Shenanigans(IEventBus modEventBus, ModContainer modContainer) {
        BezierClientEvents.init(modEventBus);
    }
}
