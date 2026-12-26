package com.grim.guardffpatch;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = GuardFFPatch.MODID)
public final class GuardFriendlyFire {
    private static final ResourceLocation GUARD =
            ResourceLocation.fromNamespaceAndPath("guardvillagers", "guard");

    private GuardFriendlyFire() {}

    /**
     * Stray guard projectiles pass through players instead of hitting them.
     * Cancelling only the damage would make vanilla deflect the arrow off the
     * player, so the shot never reaches the mob it was aimed at.
     */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof Player player)) return;
        if (isStrayGuardAttack(event.getProjectile().getOwner(), player)) {
            event.setCanceled(true);
        }
    }

    /**
     * Covers melee (Better Mob Combat gives guards sweeping attacks that can catch
     * bystanders) and projectile damage that isn't a direct impact (e.g. firework splash).
     */
    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        DamageSource source = event.getSource();
        // Thorns is the player's own hit coming back, not a stray attack.
        if (source.is(DamageTypes.THORNS)) return;

        if (isStrayGuardAttack(source.getEntity(), player)) {
            event.setCanceled(true);
        }
    }

    private static boolean isStrayGuardAttack(@Nullable Entity attacker, Player player) {
        if (attacker == null || !GUARD.equals(BuiltInRegistries.ENTITY_TYPE.getKey(attacker.getType()))) return false;
        // Let intentional attacks through (e.g. reputation-based aggro)
        return !(attacker instanceof Mob mob && mob.getTarget() == player);
    }
}
