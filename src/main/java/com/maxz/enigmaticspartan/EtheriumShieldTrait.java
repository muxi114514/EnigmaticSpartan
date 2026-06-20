package com.maxz.enigmaticspartan;

import com.google.common.collect.ImmutableMultimap;
import com.oblivioussp.spartanweaponry.api.WeaponMaterial;
import krelox.spartantoolkit.BetterWeaponTrait;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import org.joml.Vector3f;

import java.util.UUID;

/**
 * 以太护盾：把生命注入护盾的高风险高回报循环。
 * - 血量高于阈值时，每次攻击抽取自身生命（夹在阈值，绝不自杀），把你推向低血强护盾区；可配置关闭。
 * - 血量越低，身上的渐变以太护盾越强（近战减伤趋近满值、弹射物趋近免疫、击退攻击者），≤阈值时达到满护盾。
 * - 持握时 +攻击距离。
 * - 持握且护盾生效时撒以太粒子（按强度缩放、节流），作为护盾观感。
 * 护盾的数值（阈值/满减伤）默认与神秘遗物以太护盾一致，可在配置中调整。
 */
public class EtheriumShieldTrait extends BetterWeaponTrait {
    private static final UUID REACH_UUID = UUID.fromString("2f6c1a90-6f3e-4f2a-9d4e-1c1a3b5e7c01");
    // 精确的以太青色尘埃粒子
    private static final DustParticleOptions ETHER_DUST = new DustParticleOptions(new Vector3f(0.28F, 0.95F, 0.86F), 1.0F);

    public EtheriumShieldTrait() {
        super("etherium_shield", EnigmaticSpartan.MODID, TraitQuality.POSITIVE);
        setUniversal();
    }

    @Override
    public String getDescription() {
        return "Channels your life into an Etherium shield that grows stronger as your health drops";
    }

    /**
     * 护盾强度 S：仅在 40-100% 之间生效，越接近 40% 越强；满血(100%)与 ≤40% 均为 0。
     * ≤40% 的防护专属于神秘遗物以太护甲套装，武器不抢戏（避免单武器就拥有全部低血特效）。
     */
    private static float shieldStrength(LivingEntity e) {
        float hp = e.getHealth() / e.getMaxHealth();
        float thr = (float) EtheriumConfig.shieldThreshold;
        if (hp >= 1.0F || hp <= thr) return 0F;
        return Mth.clamp((1F - hp) / (1F - thr), 0F, 1F);
    }

    /** 抽血：高于阈值时每击扣血，夹在阈值不自杀 */
    @Override
    public void onHitEntity(WeaponMaterial material, ItemStack stack, LivingEntity target, LivingEntity attacker, Entity projectile) {
        if (attacker.level().isClientSide() || !EtheriumConfig.drainEnabled) return;
        float maxHp = attacker.getMaxHealth();
        float floor = maxHp * (float) EtheriumConfig.shieldThreshold;
        if (attacker.getHealth() > floor) {
            float drained = maxHp * (float) EtheriumConfig.drainPercent;
            attacker.setHealth(Math.max(attacker.getHealth() - drained, floor));
        }
    }

    /** 渐变护盾：减伤随血量降低而增强，弹射物趋近免疫，击退攻击者 */
    @Override
    public float modifyDamageTaken(WeaponMaterial material, float baseDamage, DamageSource source, LivingEntity attacker, LivingEntity victim) {
        float s = shieldStrength(victim);
        if (s <= 0F) return baseDamage;

        float remaining;
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            remaining = 1F - s;                                              // s=1 时免疫
        } else {
            float fullRemain = (float) (1.0 - EtheriumConfig.shieldMaxReduction); // 满护盾残留(默认0.5)
            remaining = 1F - (1F - fullRemain) * s;                         // 线性逼近满减伤
        }

        if (!victim.level().isClientSide() && attacker != null && s > 0.05F) {
            Vec3 dir = victim.position().subtract(attacker.position()).normalize();
            attacker.knockback(0.75F * s, dir.x, dir.z);
            victim.level().playSound(null, victim.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                    SoundSource.PLAYERS, 0.5F, 0.9F + s * 0.2F);
        }
        return Math.max(0F, baseDamage * remaining);
    }

    /** 持握 +攻击距离（固定 UUID → 主副手不叠加） */
    @Override
    public void onModifyAttributesMelee(ImmutableMultimap.Builder<Attribute, AttributeModifier> builder) {
        if (EtheriumConfig.reachBonus > 0) {
            builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(
                    REACH_UUID, "Etherium Reach", EtheriumConfig.reachBonus, AttributeModifier.Operation.ADDITION));
        }
    }

    /** 以太粒子：持握且护盾生效时，按强度缩放、每 3 tick 一波 */
    @Override
    public void onItemUpdate(WeaponMaterial material, ItemStack stack, Level level, LivingEntity entity, int itemSlot, boolean isSelected) {
        if (!isSelected || level.isClientSide()) return;
        float s = shieldStrength(entity);
        if (s <= 0F || entity.tickCount % 3 != 0) return;
        if (level instanceof ServerLevel server) {
            double x = entity.getX(), y = entity.getY() + entity.getBbHeight() * 0.5, z = entity.getZ();
            server.sendParticles(ParticleTypes.PORTAL, x, y, z, 1 + Math.round(s * 3), 0.4, 0.5, 0.4, 0.0);
            if (s > 0.5F) server.sendParticles(ETHER_DUST, x, y, z, 1, 0.35, 0.45, 0.35, 0.0);
        }
    }
}
