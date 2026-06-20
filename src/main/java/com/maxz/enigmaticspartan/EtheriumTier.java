package com.maxz.enigmaticspartan;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 以太材质 Tier，数值取自 {@link EtheriumConfig}（参考斯巴达冰与火龙钢系列）。
 * 武器不参与挖掘，故无需注册挖掘等级标签。修复由 SpartanMaterial 的修复标签处理，
 * 此处 getRepairIngredient 返回空即可。
 */
public class EtheriumTier implements Tier {
    public static final EtheriumTier INSTANCE = new EtheriumTier();

    @Override
    public int getUses() { return EtheriumConfig.durability; }

    @Override
    public float getSpeed() { return EtheriumConfig.speed; }

    @Override
    public float getAttackDamageBonus() { return EtheriumConfig.attackDamage; }

    @Override
    public int getLevel() { return EtheriumConfig.harvestLevel; }

    @Override
    public int getEnchantmentValue() { return EtheriumConfig.enchantability; }

    @Override
    public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
}
