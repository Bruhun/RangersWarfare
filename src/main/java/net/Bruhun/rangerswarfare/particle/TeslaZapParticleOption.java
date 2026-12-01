package net.Bruhun.rangerswarfare.particle;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

public class TeslaZapParticleOption implements ParticleOptions {

    public static final StreamCodec<RegistryFriendlyByteBuf, TeslaZapParticleOption> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, option -> option.target.x,
                    ByteBufCodecs.DOUBLE, option -> option.target.y,
                    ByteBufCodecs.DOUBLE, option -> option.target.z,
                    TeslaZapParticleOption::new);

    private final Vec3 target;

    public TeslaZapParticleOption(Vec3 target) {
        this.target = target;
    }

    public TeslaZapParticleOption(double targetX, double targetY, double targetZ) {
        this(new Vec3(targetX, targetY, targetZ));
    }

    public Vec3 getTarget() {
        return this.target;
    }

    @Override
    public ParticleType<?> getType() {
        return ModParticles.TESLA_ZAP.get();
    }
}
