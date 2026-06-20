package com.maxz.enigmaticspartan;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 配置：以太材质属性 + 以太护盾 trait。修改后需重启游戏生效。
 * 用普通静态字段缓存配置值，避免配置未加载时访问 ConfigValue.get() 抛异常。
 * 护盾阈值/满减伤默认取自神秘遗物以太护盾的默认值（40% / 50%），保持行为一致。
 */
public class EtheriumConfig {
    public static final ForgeConfigSpec SPEC;

    // --- 材质属性 ---
    public static final ForgeConfigSpec.IntValue HARVEST_LEVEL;
    public static final ForgeConfigSpec.IntValue DURABILITY;
    public static final ForgeConfigSpec.DoubleValue SPEED;
    public static final ForgeConfigSpec.DoubleValue ATTACK_DAMAGE;
    public static final ForgeConfigSpec.IntValue ENCHANTABILITY;
    // --- 以太护盾 trait ---
    public static final ForgeConfigSpec.DoubleValue SHIELD_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue SHIELD_MAX_REDUCTION;
    public static final ForgeConfigSpec.DoubleValue DRAIN_PERCENT;
    public static final ForgeConfigSpec.BooleanValue DRAIN_ENABLED;
    public static final ForgeConfigSpec.DoubleValue REACH_BONUS;

    // 缓存（默认即期望值）
    public static int harvestLevel = 5;
    public static int durability = 8888;
    public static float speed = 10.0F;
    public static float attackDamage = 8.0F;
    public static int enchantability = 35;
    public static double shieldThreshold = 0.40;     // 满护盾血量阈值（≤此值护盾满）
    public static double shieldMaxReduction = 0.50;  // 满护盾近战减伤（EL 默认 50%）
    public static double drainPercent = 0.05;        // 攻击时每击抽取最大生命比例
    public static boolean drainEnabled = true;
    public static double reachBonus = 1.0;           // 持握时攻击距离加成

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Etherium material stats (restart required to apply changes)").push("etherium");
        HARVEST_LEVEL  = b.comment("Harvest level").defineInRange("harvestLevel", 5, 0, 10);
        DURABILITY     = b.comment("Durability (uses)").defineInRange("durability", 8888, 1, 100000);
        SPEED          = b.comment("Mining speed").defineInRange("speed", 10.0, 0.0, 100.0);
        ATTACK_DAMAGE  = b.comment("Attack damage bonus").defineInRange("attackDamageBonus", 8.0, 0.0, 100.0);
        ENCHANTABILITY = b.comment("Enchantability").defineInRange("enchantability", 35, 0, 100);
        b.pop();

        b.comment("Etherium Shield trait (defaults mirror Enigmatic Legacy's etherium shield)").push("shield");
        SHIELD_THRESHOLD     = b.comment("Health fraction at/below which the shield reaches full strength").defineInRange("shieldThreshold", 0.40, 0.0, 1.0);
        SHIELD_MAX_REDUCTION = b.comment("Melee damage reduction at full shield").defineInRange("maxShieldReduction", 0.50, 0.0, 1.0);
        DRAIN_PERCENT        = b.comment("Fraction of max health drained per attack while above the threshold").defineInRange("drainPercent", 0.05, 0.0, 1.0);
        DRAIN_ENABLED        = b.comment("Whether attacking drains your own health above the threshold").define("drainEnabled", true);
        REACH_BONUS          = b.comment("Bonus entity (attack) reach while holding").defineInRange("reachBonus", 1.0, 0.0, 16.0);
        b.pop();

        SPEC = b.build();
    }

    public static void bake() {
        harvestLevel = HARVEST_LEVEL.get();
        durability = DURABILITY.get();
        speed = SPEED.get().floatValue();
        attackDamage = ATTACK_DAMAGE.get().floatValue();
        enchantability = ENCHANTABILITY.get();
        shieldThreshold = SHIELD_THRESHOLD.get();
        shieldMaxReduction = SHIELD_MAX_REDUCTION.get();
        drainPercent = DRAIN_PERCENT.get();
        drainEnabled = DRAIN_ENABLED.get();
        reachBonus = REACH_BONUS.get();
    }
}
