package io.github.arhangel31337yurabit.reincarnationmagic;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class MagicCircle {
    private MagicCircle() {}

    static void show(ServerLevel level, ServerPlayer player, School school, long remaining) {
        Vec3 facing = player.getLookAngle();
        Vec3 right = new Vec3(0, 1, 0).cross(facing).normalize();
        if (right.lengthSqr() < 0.1) {
            right = new Vec3(1, 0, 0);
        }
        Vec3 up = facing.cross(right).normalize();
        Vec3 center = player.getEyePosition().add(facing.scale(1.05)).add(0, -0.18, 0);
        float radius = 0.40F + (30 - remaining) * 0.011F;
        var dust = new DustParticleOptions(new Vector3f((school.color >> 16 & 255) / 255F,
                (school.color >> 8 & 255) / 255F, (school.color & 255) / 255F), 0.85F);
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 8;
            particle(level, center, right, up, dust, angle, radius);
            if (i % 2 == 0) {
                particle(level, center, right, up, dust, angle + remaining * 0.055, radius * 0.7);
            }
        }
    }

    private static void particle(ServerLevel level, Vec3 center, Vec3 right, Vec3 up, DustParticleOptions dust,
                                 double angle, double radius) {
        Vec3 point = center.add(right.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius));
        level.sendParticles(dust, point.x, point.y, point.z, 1, 0, 0, 0, 0);
    }
}
