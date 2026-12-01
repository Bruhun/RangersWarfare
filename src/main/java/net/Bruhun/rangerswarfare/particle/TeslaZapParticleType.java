package net.Bruhun.rangerswarfare.particle;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class TeslaZapParticleType extends ParticleType<TeslaZapParticleOption> {

    public TeslaZapParticleType() {
        super(false);
    }

    @Override
    public MapCodec<TeslaZapParticleOption> codec() {
        return MapCodec.unit(new TeslaZapParticleOption(0.0D, 0.0D, 0.0D));
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, TeslaZapParticleOption> streamCodec() {
        return TeslaZapParticleOption.STREAM_CODEC;
    }
}
