package com.rewritesmp.mod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class RodGameplay {
    private static final Map<UUID, UUID> PORTAL_LINKS = new ConcurrentHashMap<>();

    private RodGameplay() {}

    public static boolean onBlockHit(net.minecraft.world.entity.projectile.FishingHook hook,
                                  ItemStack rod, BlockHitResult hit) {
        if (rod == null || rod.isEmpty() || !(hook.level() instanceof ServerLevel level)) return false;
        Player owner = hook.getPlayerOwner();
        if (owner == null) return false;

        Vec3 target = hit.getLocation();
        if (RWItems.hasRodData(rod, "wind_charge") && rod.is(RWItems.WIND_CHARGE_ROD)) {
            triggerWindBurst(level, target, owner);
            return true;
        } else if (RWItems.hasRodData(rod, "mob_spawner") && rod.is(RWItems.MOB_SPAWNER_ROD)) {
            return spawnConfiguredMobs(level, target);
        } else if (RWItems.hasRodData(rod, "portal_link") && rod.is(RWItems.PORTAL_LINK_ROD)) {
            return createLinkedPortal(level, owner);
        }
        return false;
    }

    public static boolean onEntityHit(net.minecraft.world.entity.projectile.FishingHook hook,
                                   ItemStack rod, EntityHitResult hit) {
        if (rod == null || rod.isEmpty() || !(hook.level() instanceof ServerLevel level)) return false;
        Player owner = hook.getPlayerOwner();
        if (owner == null) return false;

        Vec3 target = hit.getLocation();
        Entity struck = hit.getEntity();

        if (RWItems.hasRodData(rod, "wind_charge") && rod.is(RWItems.WIND_CHARGE_ROD)) {
            triggerWindBurst(level, target, owner);
            return true;
        } else if (RWItems.hasRodData(rod, "mob_spawner") && rod.is(RWItems.MOB_SPAWNER_ROD)) {
            return spawnConfiguredMobs(level, target);
        } else if (RWItems.hasRodData(rod, "portal_link") && rod.is(RWItems.PORTAL_LINK_ROD)) {
            UUID linkedId = PORTAL_LINKS.get(owner.getUUID());
            if (linkedId == null && struck instanceof Player linked && linked != owner) {
                PORTAL_LINKS.put(owner.getUUID(), linked.getUUID());
                owner.sendSystemMessage(net.minecraft.network.chat.Component.literal("Portal link set to " + linked.getName().getString() + ". Cast again to create the portal."));
                return false;
            } else if (linkedId != null) {
                return createLinkedPortal(level, owner);
            }
        }
        return false;
    }

    private static void triggerWindBurst(ServerLevel level, Vec3 target, Player owner) {
        for (int i = 0; i < 100; i++) {
            EntityType<?> chickenType = BuiltInRegistries.ENTITY_TYPE
                    .get(Identifier.fromNamespaceAndPath("minecraft", "chicken"))
                    .map(reference -> reference.value()).orElse(null);
            if (chickenType == null) return;
            Entity chicken = chickenType.create(level, EntitySpawnReason.TRIGGERED);
            if (chicken == null) continue;
            double angle = i * 2.399963229728653;
            double radius = 1.0 + (i % 7) / 7.0;
            chicken.setPos(target.x + Math.cos(angle) * radius,
                    target.y + 1.0 + (i % 3) * 0.5,
                    target.z + Math.sin(angle) * radius);
            if (chicken instanceof Mob mob) mob.addEffect(new MobEffectInstance(MobEffects.INSTANT_DAMAGE, 1, 1));
            level.addFreshEntity(chicken);
        }

        for (Player player : level.players()) {
            double dx = player.getX() - target.x;
            double dz = player.getZ() - target.z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > 12.0) continue;
            if (distance < 0.01) {
                dx = owner.getLookAngle().x;
                dz = owner.getLookAngle().z;
                distance = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            }
            double strength = 3.0 + (12.0 - Math.min(distance, 12.0)) * 0.35;
            player.setDeltaMovement(dx / distance * strength, 4.5 + strength * 0.35, dz / distance * strength);
            player.hurtMarked = true;
        }
    }

    private static boolean spawnConfiguredMobs(ServerLevel level, Vec3 target) {
        List<EntityType<?>> selected = new ArrayList<>();
        addMob(selected, RodConfig.mobOne);
        addMob(selected, RodConfig.mobTwo);
        addMob(selected, RodConfig.mobThree);
        if (selected.isEmpty()) return false;

        int total = Math.max(1, Math.min(30, RodConfig.mobTotal));
        int each = total / selected.size();
        int remainder = total % selected.size();
        BlockPos spawnAt = BlockPos.containing(target.x, target.y + 1.0, target.z);
        int spawned = 0;

        for (int slot = 0; slot < selected.size(); slot++) {
            int count = each + (slot < remainder ? 1 : 0);
            for (int i = 0; i < count; i++) {
                Entity entity = selected.get(slot).create(level, EntitySpawnReason.TRIGGERED);
                if (entity == null) continue;
                double offsetX = (((i * 37 + slot * 13) % 19) / 19.0 - 0.5) * 2.0;
                double offsetZ = (((i * 23 + slot * 7) % 17) / 17.0 - 0.5) * 2.0;
                entity.setPos(spawnAt.getX() + 0.5 + offsetX,
                        spawnAt.getY(), spawnAt.getZ() + 0.5 + offsetZ);
                if (level.addFreshEntity(entity)) spawned++;
            }
        }
        return spawned > 0;
    }

    private static void addMob(List<EntityType<?>> selected, String id) {
        if (id == null || id.equals("none")) return;
        String path = id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(
                Identifier.fromNamespaceAndPath("minecraft", path))
                .map(reference -> reference.value()).orElse(null);
        if (type != null) selected.add(type);
    }

    private static boolean createLinkedPortal(ServerLevel level, Player owner) {
        UUID linkedId = PORTAL_LINKS.get(owner.getUUID());
        if (linkedId == null) return false;
        Player linked = level.getServer().getPlayerList().getPlayer(linkedId);
        if (linked == null || linked.level() != level) return false;

        Direction facing = linked.getDirection();
        int distance = Math.max(5, Math.min(10, RodConfig.portalDistance));
        BlockPos center = BlockPos.containing(
                linked.getX() + facing.getStepX() * distance,
                linked.getY(),
                linked.getZ() + facing.getStepZ() * distance);
        Direction.Axis portalAxis = facing.getAxis() == Direction.Axis.Z
                ? Direction.Axis.X : Direction.Axis.Z;

        BlockState portalState = Blocks.NETHER_PORTAL.defaultBlockState()
                .setValue(NetherPortalBlock.AXIS, portalAxis);

        for (int width = 0; width < 4; width++) {
            for (int height = 0; height < 5; height++) {
                int horizontal = width - 1;
                BlockPos pos = portalAxis == Direction.Axis.X
                        ? center.offset(horizontal, height - 2, 0)
                        : center.offset(0, height - 2, horizontal);
                boolean frame = width == 0 || width == 3 || height == 0 || height == 4;
                if (!frame && !level.getBlockState(pos).canBeReplaced()) return false;
            }
        }

        for (int width = 0; width < 4; width++) {
            for (int height = 0; height < 5; height++) {
                int horizontal = width - 1;
                BlockPos pos = portalAxis == Direction.Axis.X
                        ? center.offset(horizontal, height - 2, 0)
                        : center.offset(0, height - 2, horizontal);
                boolean frame = width == 0 || width == 3 || height == 0 || height == 4;
                level.setBlock(pos, frame ? Blocks.OBSIDIAN.defaultBlockState() : portalState, 3);
            }
        }

        owner.setPos(center.getX() + 0.5, center.getY() - 0.5, center.getZ() + 0.5);
        owner.setDeltaMovement(Vec3.ZERO);
        PORTAL_LINKS.remove(owner.getUUID());
        return true;
    }
}
