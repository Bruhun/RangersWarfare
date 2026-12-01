package net.Bruhun.rangerswarfare.particle;

import net.Bruhun.rangerswarfare.RangersWarfare;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, RangersWarfare.MODID);

    public static final DeferredHolder<ParticleType<?>, TeslaZapParticleType> TESLA_ZAP =
            PARTICLES.register("tesla_zap", TeslaZapParticleType::new);

    public static void register(IEventBus eventBus) {
        PARTICLES.register(eventBus);
    }
}
