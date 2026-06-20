package com.maxz.enigmaticspartan;

import com.oblivioussp.spartanweaponry.api.trait.WeaponTrait;
import krelox.spartantoolkit.*;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@Mod(EnigmaticSpartan.MODID)
public class EnigmaticSpartan extends SpartanAddon {
    public static final String MODID = "enigmaticspartan";

    public static final WeaponMap WEAPONS = new WeaponMap();
    public static final DeferredRegister<Item> ITEMS = itemRegister(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = tabRegister(MODID);
    public static final DeferredRegister<WeaponTrait> TRAITS = traitRegister(MODID);

    // 以太护盾：抽血换护盾 + 血量越低护盾越强 + 攻击距离
    public static final RegistryObject<WeaponTrait> ETHERIUM_SHIELD = registerTrait(TRAITS, new EtheriumShieldTrait());

    // 手柄/杆使用神秘遗物的末影棍；弓的木棍位使用本模组定义的末影棍标签
    private static final TagKey<Item> ENDER_RODS = ItemTags.create(new ResourceLocation(MODID, "ender_rods"));

    private static ItemLike enderRod() {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation("enigmaticlegacy", "ender_rod"));
    }

    public static final ArrayList<SpartanMaterial> MATERIALS = new ArrayList<>();

    // 以太：刃料=以太锭，带以太护盾 trait。数值由 EtheriumTier(可配置) 提供
    public static final SpartanMaterial ETHERIUM = material(
            "etherium", EtheriumTier.INSTANCE, "forge:ingots/etherium", ETHERIUM_SHIELD);

    @SafeVarargs
    private static SpartanMaterial material(String name, Tier tier, String tagPath,
            RegistryObject<WeaponTrait>... traits) {
        SpartanMaterial mat = new SpartanMaterial(name, MODID, tier,
                ItemTags.create(new ResourceLocation(tagPath)), traits) {
            @Override
            public TagKey<Item> getStick() { return ENDER_RODS; }

            @Override
            public ItemLike getHandle() { return enderRod(); }

            @Override
            public ItemLike getPole() { return enderRod(); }
        };
        MATERIALS.add(mat);
        return mat;
    }

    public static final RegistryObject<CreativeModeTab> ENIGMATIC_SPARTAN_TAB = registerTab(
            TABS, MODID,
            () -> WEAPONS.get(ETHERIUM, WeaponType.GREATSWORD).get(),
            (parameters, output) -> ITEMS.getEntries().forEach(item -> output.accept(item.get())));

    public EnigmaticSpartan() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EtheriumConfig.SPEC);
        bus.addListener(this::onConfig);

        registerSpartanWeapons(ITEMS);
        ITEMS.register(bus);
        TRAITS.register(bus);
        TABS.register(bus);
    }

    private void onConfig(ModConfigEvent event) {
        if (event.getConfig().getSpec() == EtheriumConfig.SPEC) {
            EtheriumConfig.bake();
        }
    }

    @Override
    protected void buildCraftingRecipes(Consumer<FinishedRecipe> consumer) {
        WEAPONS.forEach((key, item) -> {
            WeaponType type = key.second();
            SpartanMaterial material = key.first();
            if (type.name().equals("GLAIVE")) {
                com.oblivioussp.spartanweaponry.api.data.recipe.RecipeProviderHelper
                        .recipeGlaive(consumer, material.getPole(), material.getRepairTag(),
                                item.get(), "has_" + material.getMaterialName(), "");
            } else if (type.name().equals("QUARTERSTAFF")) {
                com.oblivioussp.spartanweaponry.api.data.recipe.RecipeProviderHelper
                        .recipeQuarterstaff(consumer, material.getPole(), material.getRepairTag(),
                                item.get(), "has_" + material.getMaterialName(), "");
            } else {
                type.recipe.accept(getWeaponMap(), consumer, material);
            }
        });
    }

    @Override
    public String modid() { return MODID; }

    @Override
    public List<SpartanMaterial> getMaterials() { return MATERIALS; }

    @Override
    public WeaponMap getWeaponMap() { return WEAPONS; }
}
