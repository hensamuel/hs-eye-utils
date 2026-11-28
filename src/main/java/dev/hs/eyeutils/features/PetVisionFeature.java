package dev.hs.eyeutils.features;

import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.feline.Cat;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.animal.parrot.Parrot;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/** No entity is changed. Only the local outline query is overridden by a mixin. */
public final class PetVisionFeature {
    private static final Map<Entity, VisibilityCache> VISIBILITY_CACHE = new WeakHashMap<>();
    private static Object lastLevel;

    private record VisibilityCache(int tick, boolean blocked) { }
    private PetVisionFeature() { }

    public static boolean outline(Entity entity) {
        Minecraft mc = Minecraft.getInstance();
        EyeConfig.PetVision cfg = ConfigManager.get().petVision;
        if (!cfg.enabled || mc.player == null || mc.level == null || entity.level() != mc.level) return false;
        if (entity == mc.player || entity.isRemoved() || !isOwnedPet(entity, mc)) return false;
        if (cfg.selectedOnly && !cfg.selectedPets.containsKey(entity.getUUID().toString())) return false;
        if (entity.distanceToSqr(mc.player) > cfg.maxDistance * cfg.maxDistance) return false;

        return switch (cfg.mode) {
            case ALWAYS -> true;
            case OCCLUDED_ONLY -> isBlocked(entity, mc);
            case VISIBLE_ONLY -> !isBlocked(entity, mc);
        };
    }

    public static boolean isOwnedPet(Entity entity, Minecraft mc) {
        // OwnableEntity includes the Vex; restrict to actual tamable pets and mounts.
        if (!(entity instanceof OwnableEntity owned)) return false;
        boolean included;
        EyeConfig.PetVision cfg = ConfigManager.get().petVision;
        if (entity instanceof Wolf) included = cfg.wolves;
        else if (entity instanceof Cat) included = cfg.cats;
        else if (entity instanceof Parrot) included = cfg.parrots;
        else if (entity instanceof AbstractNautilus) included = cfg.nautiluses;
        else if (entity instanceof AbstractHorse) included = cfg.mounts;
        else included = false;
        if (!included) return false;

        if (entity instanceof TamableAnimal pet && !pet.isTame()) return false;
        if (entity instanceof AbstractHorse horse && !horse.isTamed()) return false;
        EntityReference<?> owner = owned.getOwnerReference();
        return owner != null && owner.getUUID().equals(mc.player.getUUID());
    }

    private static boolean isBlocked(Entity entity, Minecraft mc) {
        if (lastLevel != mc.level) {
            VISIBILITY_CACHE.clear();
            lastLevel = mc.level;
        }
        int tick = mc.player.tickCount;
        VisibilityCache cached = VISIBILITY_CACHE.get(entity);
        if (cached != null && tick >= cached.tick && tick - cached.tick < 3) return cached.blocked;

        Vec3 start = mc.player.getEyePosition();
        Vec3 center = entity.position().add(0, entity.getBbHeight() * 0.55, 0);
        // Raycast the top, middle and lower part of the entity to avoid false positives.
        boolean blocked = blockedRay(mc, start, center)
                && blockedRay(mc, start, center.add(0, entity.getBbHeight() * 0.3, 0))
                && blockedRay(mc, start, center.add(0, -entity.getBbHeight() * 0.3, 0));
        VISIBILITY_CACHE.put(entity, new VisibilityCache(tick, blocked));
        return blocked;
    }

    private static boolean blockedRay(Minecraft mc, Vec3 start, Vec3 target) {
        // Client-only ray trace: glass (including stained/tinted glass and panes) is ignored.
        // We inspect collision shapes, rather than solidRender, so walls and slabs still count.
        Vec3 path = target.subtract(start);
        double length = path.length();
        int steps = Math.min(900, Math.max(1, (int) Math.ceil(length / .18)));
        BlockPos previous = null;
        for (int i = 1; i < steps; ++i) {
            Vec3 at = start.add(path.scale((double) i / steps));
            BlockPos pos = BlockPos.containing(at);
            if (pos.equals(previous)) continue;
            previous = pos;
            BlockState state = mc.level.getBlockState(pos);
            if (state.isAir()) continue;
            if (ConfigManager.get().petVision.ignoreGlass && isGlass(state)) continue;
            VoxelShape collision = state.getCollisionShape(mc.level, pos);
            if (!collision.isEmpty() && collision.clip(start, target, pos) != null) return true;
        }
        return false;
    }
    private static boolean isGlass(BlockState state) {
        String name = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        return name.contains("glass") || name.equals("tinted_glass");
    }
}

