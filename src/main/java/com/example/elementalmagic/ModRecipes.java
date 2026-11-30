package com.example.elementalmagic;

import com.example.elementalmagic.entity.ElementalMob;
import com.example.elementalmagic.entity.ModEntities;
import com.example.elementalmagic.magic.Element;
import com.example.elementalmagic.magic.Spell;
import com.example.elementalmagic.magic.Spells;
import com.mojang.logging.LogUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@EventBusSubscriber(modid = MagicMod.MODID)
public final class ModRecipes {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation MARKER = id("magic_table");

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        RecipeManager manager = event.getPlayerList().getServer().getRecipeManager();
        if (manager.byKey(MARKER).isPresent()) return; // уже добавлены

        List<RecipeHolder<?>> all = new ArrayList<>(manager.getRecipes());
        all.addAll(build());
        manager.replaceRecipes(all);
    }

    private static List<RecipeHolder<?>> build() {
        List<RecipeHolder<?>> out = new ArrayList<>();
        Item mana = ModRegistry.MANA_ITEM.get();
        CraftingBookCategory equip = CraftingBookCategory.EQUIPMENT;

        // Огненная эссенция: 9 кусочков огненной маны (3x3)
        out.add(shaped("fire_essence", CraftingBookCategory.MISC, ModRegistry.FIRE_ESSENCE.get(),
                Map.of('P', ModRegistry.FIRE_MANA_PIECE.get()), "PPP", "PPP", "PPP"));

        // Свиток метеоритного дождя: 7 огненных эссенций, бумага, огненный заряд
        Item meteorScroll = findMeteorScroll();
        if (meteorScroll != null) {
            out.add(shaped("meteor_shower_scroll", CraftingBookCategory.MISC, meteorScroll,
                    Map.of('E', ModRegistry.FIRE_ESSENCE.get(), 'P', Items.PAPER, 'F', Items.FIRE_CHARGE),
                    "EEE", "EPE", "EFE"));
        } else {
            LOGGER.warn("[ElementalMagic] Свиток метеоритного дождя не найден. "
                    + "Свитки огня: {}", fireScrollIds());
        }

        // ===== РЕЦЕПТ ДЛЯ КОНЦЕНТРАТОРА МАНЫ =====
        List<Item> elementItems = new ArrayList<>();
        for (Element e : Element.values()) {
            elementItems.add(ModEntities.material(e, ElementalMob.Kind.GOLEM));
            elementItems.add(ModEntities.material(e, ElementalMob.Kind.MAGE));
            elementItems.add(ModEntities.material(e, ElementalMob.Kind.WISP));
        }
        Ingredient anyElementItem = Ingredient.of(elementItems.toArray(new Item[0]));

        Map<Character, Ingredient> concentratorIngredients = new HashMap<>();
        concentratorIngredients.put('D', Ingredient.of(Items.DIAMOND));
        concentratorIngredients.put('M', Ingredient.of(mana));
        concentratorIngredients.put('E', anyElementItem);

        ShapedRecipe concentratorRecipe = new ShapedRecipe("", CraftingBookCategory.MISC,
                ShapedRecipePattern.of(concentratorIngredients, "DED", "EME", "DED"),
                new ItemStack(ModRegistry.MANA_CONCENTRATOR_ITEM.get()));
        out.add(new RecipeHolder<>(id("mana_concentrator"), concentratorRecipe));

        for (Element e : Element.values()) {
            Item s = ModEntities.material(e, ElementalMob.Kind.GOLEM);
            Item c = ModEntities.material(e, ElementalMob.Kind.MAGE);
            Item k = ModEntities.material(e, ElementalMob.Kind.WISP);
            var armor = ModRegistry.ARMOR.get(e);

            // ===== НОВЫЙ РЕЦЕПТ: стихийная концентрированная мана (1 нейтральная + 8 сгустков) =====
            out.add(shaped(e.id + "_concentrated_mana", CraftingBookCategory.MISC,
                    ModRegistry.CONCENTRATED_MANAS.get(e).get(),
                    Map.of('C', ModRegistry.CONCENTRATED_MANA.get(), 'W', k),
                    "WWW", "WCW", "WWW"));

            out.add(shaped(e.id + "_helmet", equip, armor.get(ArmorItem.Type.HELMET).get(),
                    Map.of('S', s), "SSS", "S S"));
            out.add(shaped(e.id + "_chestplate", equip, armor.get(ArmorItem.Type.CHESTPLATE).get(),
                    Map.of('S', s, 'M', mana), "SMS", "SSS", "SSS"));
            out.add(shaped(e.id + "_leggings", equip, armor.get(ArmorItem.Type.LEGGINGS).get(),
                    Map.of('S', s), "SSS", "S S", "S S"));
            out.add(shaped(e.id + "_boots", equip, armor.get(ArmorItem.Type.BOOTS).get(),
                    Map.of('S', s), "S S", "S S"));

            out.add(shaped(e.id + "_staff", equip, ModRegistry.STAVES.get(e).get(),
                    Map.of('S', s, 'C', c, 'K', k, 'M', mana), " MK", " CM", "S  "));
            out.add(shaped(e.id + "_ring", equip, ModRegistry.RINGS.get(e).get(),
                    Map.of('K', k, 'G', Items.GOLD_INGOT), " K ", "G G", " G "));
            out.add(shaped(e.id + "_amulet", equip, ModRegistry.AMULETS.get(e).get(),
                    Map.of('T', Items.STRING, 'G', Items.GOLD_INGOT, 'C', c, 'K', k), "T T", " G ", "CKC"));

            if (!e.bossOnly) {
                out.add(shaped(e.id + "_spellbook", CraftingBookCategory.MISC, ModRegistry.BOOKS.get(e).get(),
                        Map.of('M', mana, 'C', c, 'B', Items.BOOK), "MCM", "CBC", "MCM"));
            }
        }

        out.add(shaped("magic_table", CraftingBookCategory.MISC, ModRegistry.MAGIC_TABLE_ITEM.get(),
                Map.of('M', mana, 'B', Items.BOOK, 'D', Items.DIAMOND, 'O', Items.OBSIDIAN),
                "MBM", "ODO", "OOO"));

        Ingredient m = Ingredient.of(mana);
        out.add(new RecipeHolder<>(id("experience_bottle_from_mana"), new ShapelessRecipe("",
                CraftingBookCategory.MISC, new ItemStack(Items.EXPERIENCE_BOTTLE),
                NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.GLASS_BOTTLE), m, m, m))));
        return out;
    }

    private static Item findMeteorScroll() {
        for (var s : ModRegistry.SCROLLS.get(Element.FIRE)) {
            if (s.getId().getPath().equals("meteor_shower_scroll")) return s.get();
        }
        Spell spell = Spells.byId("meteor_shower");
        if (spell != null) {
            String expected = spell.id() + "_scroll";
            for (var s : ModRegistry.SCROLLS.get(spell.school().element)) {
                if (s.getId().getPath().equals(expected)) return s.get();
            }
            for (var s : ModRegistry.SCROLLS.get(spell.school().element)) {
                if (s.getId().getPath().contains("meteor")) return s.get();
            }
        }
        for (var s : ModRegistry.SCROLLS.get(Element.FIRE)) {
            if (s.getId().getPath().contains("meteor")) return s.get();
        }
        return null;
    }

    private static List<String> fireScrollIds() {
        List<String> ids = new ArrayList<>();
        for (var s : ModRegistry.SCROLLS.get(Element.FIRE)) {
            ids.add(s.getId().getPath());
        }
        return ids;
    }

    private static RecipeHolder<?> shaped(String name, CraftingBookCategory category, ItemLike result,
                                          Map<Character, ItemLike> key, String... pattern) {
        Map<Character, Ingredient> ingredients = new HashMap<>();
        key.forEach((ch, item) -> ingredients.put(ch, Ingredient.of(item)));
        ShapedRecipe recipe = new ShapedRecipe("", category, ShapedRecipePattern.of(ingredients, pattern),
                new ItemStack(result));
        return new RecipeHolder<>(id(name), recipe);
    }

    private static ResourceLocation id(String name) {
        return ResourceLocation.fromNamespaceAndPath(MagicMod.MODID, "auto/" + name);
    }

    private ModRecipes() {}
}
