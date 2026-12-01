package net.Bruhun.rangerswarfare.client.particle;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.Bruhun.rangerswarfare.particle.TeslaZapParticleOption;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

import javax.annotation.Nullable;

/**
 * Client-side tesla zap: a crackling bolt drawn as a chain of additive bolt sprites
 * from the zap origin (trap head) to the target entity's body.
 */
public class TeslaZapParticle extends TextureSheetParticle {

    private static final int LIFETIME = 3;
    private static final int SEGMENTS = 8;

    private final Vec3 startPos;
    private final Vec3 targetPos;

    private static final ParticleRenderType TESLA_ZAP_SHEET = new ParticleRenderType() {
        @Override
        @SuppressWarnings("deprecation") // LOCATION_PARTICLES is deprecated in 1.21.1 but still the canonical particles atlas
        @Nullable
        public BufferBuilder begin(Tesselator tesselator, TextureManager textureManager) {
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            RenderSystem.depthMask(false);
            RenderSystem.setShader(GameRenderer::getParticleShader);
            RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
            return tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        }

        @Override
        public String toString() {
            return "TESLA_ZAP_SHEET";
        }
    };

    protected TeslaZapParticle(ClientLevel level, SpriteSet spriteSet, double x, double y, double z, Vec3 targetPos) {
        super(level, x, y, z);
        this.startPos = new Vec3(x, y, z);
        this.targetPos = targetPos;
        this.lifetime = LIFETIME;
        this.gravity = 0.0F;
        this.quadSize = 0.3F;
        this.setColor(0.35F, 0.8F, 1.0F); // cyan-blue bolt
        this.alpha = 1.0F;
        this.pickSprite(spriteSet);
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTick) {
        this.alpha = 1.0F - (this.age + partialTick) / (float) this.lifetime;

        Quaternionf quaternion = new Quaternionf();
        this.getFacingCameraMode().setRotation(quaternion, camera, partialTick);

        Vec3 camPos = camera.getPosition();
        for (int i = 1; i <= SEGMENTS; i++) {
            double t = i / (double) SEGMENTS;
            // Jitter re-randomized every frame -> crackling, flickering bolt.
            Vec3 point = this.startPos.lerp(this.targetPos, t).add(
                    (this.random.nextDouble() - 0.5D) * 0.2D,
                    (this.random.nextDouble() - 0.5D) * 0.2D,
                    (this.random.nextDouble() - 0.5D) * 0.2D);
            float x = (float) (point.x - camPos.x);
            float y = (float) (point.y - camPos.y);
            float z = (float) (point.z - camPos.z);
            this.renderRotatedQuad(buffer, quaternion, x, y, z, partialTick);
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return TESLA_ZAP_SHEET;
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0; // fullbright bolt
    }

    @Override
    public AABB getRenderBoundingBox(float partialTick) {
        // Cover the whole beam so it isn't frustum-culled when only one end is on screen.
        return new AABB(
                Math.min(this.startPos.x, this.targetPos.x) - 0.5D,
                Math.min(this.startPos.y, this.targetPos.y) - 0.5D,
                Math.min(this.startPos.z, this.targetPos.z) - 0.5D,
                Math.max(this.startPos.x, this.targetPos.x) + 0.5D,
                Math.max(this.startPos.y, this.targetPos.y) + 0.5D,
                Math.max(this.startPos.z, this.targetPos.z) + 0.5D);
    }

    public static class Provider implements ParticleProvider<TeslaZapParticleOption> {

        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(TeslaZapParticleOption option, ClientLevel level, double x, double y, double z,
                double xSpeed, double ySpeed, double zSpeed) {
            return new TeslaZapParticle(level, this.sprites, x, y, z, option.getTarget());
        }
    }
}
