package com.example.elementalmagic;

import com.example.elementalmagic.entity.ModEntities;
import com.example.elementalmagic.magic.Element;
import com.example.elementalmagic.magic.ElementalSwordItem;
import com.example.elementalmagic.magic.Spell;
import com.example.elementalmagic.world.RandomScrollFunction;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public final class ModRegistry {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MagicMod.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MagicMod.MODID);
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MagicMod.MODID);
    private static final DeferredRegister<DataComponentType<?>> COMPONENTS =
            DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, MagicMod.MODID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MagicMod.MODID);
    private static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, MagicMod.MODID);
    private static final DeferredRegister<Potion> POTIONS =
            DeferredRegister.create(Registries.POTION, MagicMod.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MagicMod.MODID);
    private static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MagicMod.MODID);
    private static final DeferredRegister<LootItemFunctionType<?>> LOOT_FUNCTIONS =
            DeferredRegister.create(Registries.LOOT_FUNCTION_TYPE, MagicMod.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MagicMod.MODID);

    public static final List<ArmorItem.Type> ARMOR_TYPES = List.of(
            ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS);

    public static final Supplier<AttachmentType<Integer>> MANA = ATTACHMENTS.register("mana",
            () -> AttachmentType.builder(() -> Mana.BASE_MAX).serialize(Codec.INT).copyOnDeath().build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> SPELL_INDEX =
            COMPONENTS.register("spell_index", () -> DataComponentType.<Integer>builder()
                    .persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Integer>>> LEARNED_SPELLS =
            COMPONENTS.register("learned_spells", () -> DataComponentType.<List<Integer>>builder()
                    .persistent(Codec.INT.listOf())
                    .networkSynchronized(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<String>>> LEARNED_IDS =
            COMPONENTS.register("learned_ids", () -> DataComponentType.<List<String>>builder()
                    .persistent(Codec.STRING.listOf())
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()))
                    .build());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<String, Long>>> SPELL_COOLDOWNS =
            COMPONENTS.register("spell_cooldowns", () -> DataComponentType.<Map<String, Long>>builder()
                    .persistent(Codec.unboundedMap(Codec.STRING, Codec.LONG))
                    .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG))
                    .build());

    public static final DeferredItem<Item> MANA_ITEM =
            ITEMS.registerSimpleItem("mana", new Item.Properties().rarity(Rarity.UNCOMMON));

    public static final DeferredItem<Item> FIRE_MANA_PIECE = ITEMS.registerSimpleItem("fire_mana_piece",
            new Item.Properties().rarity(Rarity.RARE));

    public static final DeferredItem<Item> FIRE_ESSENCE = ITEMS.registerSimpleItem("fire_essence",
            new Item.Properties().rarity(Rarity.EPIC));

    public static final DeferredItem<Item> CONCENTRATED_MANA = ITEMS.registerSimpleItem("concentrated_mana",
            new Item.Properties().rarity(Rarity.EPIC));

    public static final Map<Element, DeferredItem<Item>> CONCENTRATED_MANAS = new EnumMap<>(Element.class);

    public static final DeferredHolder<MobEffect, MobEffect> MANA_RESTORE =
            EFFECTS.register("mana_restore", ManaRestoreEffect::new);

    public static final DeferredHolder<Potion, Potion> MANA_POTION = POTIONS.register("mana_restore",
            () -> new Potion("mana_restore", new MobEffectInstance(MANA_RESTORE, 1, 0)));

    public static final DeferredHolder<Potion, Potion> STRONG_MANA_POTION = POTIONS.register("strong_mana_restore",
            () -> new Potion("mana_restore", new MobEffectInstance(MANA_RESTORE, 1, 1)));

    public static final DeferredBlock<MagicTableBlock> MAGIC_TABLE = BLOCKS.register("magic_table",
            () -> new MagicTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0f, 1200f)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 7)));
    public static final DeferredItem<BlockItem> MAGIC_TABLE_ITEM =
            ITEMS.registerSimpleBlockItem("magic_table", MAGIC_TABLE);

    public static final DeferredBlock<ManaConcentratorBlock> MANA_CONCENTRATOR = BLOCKS.register("mana_concentrator",
            () -> new ManaConcentratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(3.0f, 1200f)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 7)
                    .noOcclusion()));

    public static final DeferredItem<BlockItem> MANA_CONCENTRATOR_ITEM =
            ITEMS.registerSimpleBlockItem("mana_concentrator", MANA_CONCENTRATOR);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ManaConcentratorBlockEntity>> MANA_CONCENTRATOR_BE =
            BLOCK_ENTITIES.register("mana_concentrator_be", () -> BlockEntityType.Builder.of(
                    ManaConcentratorBlockEntity::new, MANA_CONCENTRATOR.get()).build(null));

    public static final Supplier<LootItemFunctionType<?>> RANDOM_SCROLL =
            LOOT_FUNCTIONS.register("random_scroll",
                    () -> new LootItemFunctionType<>(RandomScrollFunction.CODEC));

    public static final Map<Element, DeferredItem<SpellbookItem>> BOOKS = new EnumMap<>(Element.class);
    public static final Map<Element, DeferredHolder<ArmorMaterial, ArmorMaterial>> ARMOR_MATS = new EnumMap<>(Element.class);
    public static final Map<Element, Map<ArmorItem.Type, DeferredItem<ElementalArmorItem>>> ARMOR = new EnumMap<>(Element.class);
    public static final Map<Element, DeferredItem<StaffItem>> STAVES = new EnumMap<>(Element.class);
    public static final Map<Element, DeferredItem<ElementalSwordItem>> SWORDS = new EnumMap<>(Element.class);
    public static final Map<Element, DeferredItem<AccessoryItem>> AMULETS = new EnumMap<>(Element.class);
    public static final Map<Element, DeferredItem<AccessoryItem>> RINGS = new EnumMap<>(Element.class);
    public static final Map<Element, List<DeferredItem<ScrollItem>>> SCROLLS = new EnumMap<>(Element.class);

    // ===== НОВЫЕ КНИГИ И ПОСОХИ (ПРОГРЕССИЯ) =====
    public static final Map<Element, List<DeferredItem<SpellbookItem>>> TIERED_BOOKS = new EnumMap<>(Element.class);
    public static final Map<Element, List<DeferredItem<StaffItem>>> TIERED_STAVES = new EnumMap<>(Element.class);

    // ===== УНИВЕРСАЛЬНЫЕ КНИГИ И ПОСОХИ (ПРОГРЕССИЯ) =====
    public static final List<DeferredItem<UniversalSpellbookItem>> UNIVERSAL_BOOKS = new ArrayList<>();
    public static final List<DeferredItem<UniversalStaffItem>> UNIVERSAL_STAVES = new ArrayList<>();

    public static final DeferredItem<AbsorptionSwordItem> ABSORPTION_SWORD =
            ITEMS.register("absorption_sword",
                    () -> new AbsorptionSwordItem(AbsorptionSwordItem.properties()));

    static {
        for (Element e : Element.values()) {
            // ===== СТАРЫЕ КНИГИ И ПОСОХИ =====
            BOOKS.put(e, ITEMS.register(e.id + "_spellbook",
                    () -> new SpellbookItem(e, 99, new Item.Properties().stacksTo(1)
                            .rarity(e.bossOnly ? Rarity.EPIC : Rarity.RARE))));
            STAVES.put(e, ITEMS.register(e.id + "_staff",
                    () -> new StaffItem(e, 99, new Item.Properties().stacksTo(1)
                            .rarity(e.bossOnly ? Rarity.EPIC : Rarity.RARE))));

            // ===== НОВЫЕ КНИГИ (6/8/10/12/15) =====
            List<DeferredItem<SpellbookItem>> tieredBooks = new ArrayList<>();
            int[] bookSlots = {6, 8, 10, 12, 15};
            for (int i = 0; i < 5; i++) {
                final int level = i + 1;
                final int slots = bookSlots[i];
                tieredBooks.add(ITEMS.register(e.id + "_spellbook_t" + level,
                        () -> new SpellbookItem(e, slots, new Item.Properties().stacksTo(1).rarity(Rarity.RARE))));
            }
            TIERED_BOOKS.put(e, tieredBooks);

            // ===== НОВЫЕ ПОСОХИ (6/8/10/12/18) =====
            List<DeferredItem<StaffItem>> tieredStaves = new ArrayList<>();
            int[] staffSlots = {6, 8, 10, 12, 18};
            for (int i = 0; i < 5; i++) {
                final int level = i + 1;
                final int slots = staffSlots[i];
                tieredStaves.add(ITEMS.register(e.id + "_staff_t" + level,
                        () -> new StaffItem(e, slots, new Item.Properties().stacksTo(1).rarity(Rarity.RARE))));
            }
            TIERED_STAVES.put(e, tieredStaves);

            // ===== ОСТАЛЬНОЕ =====
            ARMOR_MATS.put(e, ARMOR_MATERIALS.register(e.id, () -> new ArmorMaterial(
                    defense(e), 20, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(MagicMod.MODID, e.id))),
                    e == Element.EARTH ? 3f : 2f,
                    e == Element.EARTH ? 0.1f : 0f)));

            Map<ArmorItem.Type, DeferredItem<ElementalArmorItem>> set = new EnumMap<>(ArmorItem.Type.class);
            for (ArmorItem.Type type : ARMOR_TYPES) {
                set.put(type, ITEMS.register(e.id + "_" + type.getName(),
                        () -> new ElementalArmorItem(e, ARMOR_MATS.get(e), type, new Item.Properties()
                                .durability(type.getDurability(33)).rarity(Rarity.RARE))));
            }
            ARMOR.put(e, set);

            if (ElementalSwordItem.HAS_SWORD.contains(e)) {
                SWORDS.put(e, ITEMS.register(e.id + "_sword",
                        () -> new ElementalSwordItem(e, ElementalSwordItem.properties(e))));
            }

            AMULETS.put(e, ITEMS.register(e.id + "_amulet",
                    () -> new AccessoryItem(e, AccessoryItem.Kind.AMULET,
                            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))));
            RINGS.put(e, ITEMS.register(e.id + "_ring",
                    () -> new AccessoryItem(e, AccessoryItem.Kind.RING,
                            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))));

            List<DeferredItem<ScrollItem>> scrolls = new ArrayList<>();
            for (Spell spell : SpellbookItem.allSpells(e)) {
                scrolls.add(ITEMS.register(spell.id() + "_scroll",
                        () -> new ScrollItem(spell, new Item.Properties()
                                .stacksTo(16).rarity(ScrollItem.rarity(spell)))));
            }
            SCROLLS.put(e, scrolls);
        }

        for (Element e : Element.values()) {
            CONCENTRATED_MANAS.put(e, ITEMS.register(e.id + "_concentrated_mana",
                    () -> new Item(new Item.Properties().rarity(Rarity.EPIC))));
        }

        // ===== УНИВЕРСАЛЬНЫЕ КНИГИ (6/8/10/12/15) =====
        int[] uBookSlots = {6, 8, 10, 12, 15};
        for (int i = 0; i < 5; i++) {
            final int level = i + 1;
            final int slots = uBookSlots[i];
            UNIVERSAL_BOOKS.add(ITEMS.register("universal_spellbook_t" + level,
                    () -> new UniversalSpellbookItem(slots, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))));
        }

        // ===== УНИВЕРСАЛЬНЫЕ ПОСОХИ (6/8/10/12/18) =====
        int[] uStaffSlots = {6, 8, 10, 12, 18};
        for (int i = 0; i < 5; i++) {
            final int level = i + 1;
            final int slots = uStaffSlots[i];
            UNIVERSAL_STAVES.add(ITEMS.register("universal_staff_t" + level,
                    () -> new UniversalStaffItem(slots, new Item.Properties().stacksTo(1).rarity(Rarity.EPIC))));
        }
    }

    private static Map<ArmorItem.Type, Integer> defense(Element e) {
        int helmet, chest, legs, boots;
        switch (e) {
            case EARTH -> { helmet = 3; chest = 8; legs = 6; boots = 3; }
            case DARKNESS, AIR -> { helmet = 2; chest = 6; legs = 5; boots = 2; }
            default -> { helmet = 3; chest = 7; legs = 5; boots = 2; }
        }
        Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
        map.put(ArmorItem.Type.HELMET, helmet);
        map.put(ArmorItem.Type.CHESTPLATE, chest);
        map.put(ArmorItem.Type.LEGGINGS, legs);
        map.put(ArmorItem.Type.BOOTS, boots);
        map.put(ArmorItem.Type.BODY, chest + 3);
        return map;
    }

    public static ItemStack fullBook(Element e) {
        ItemStack stack = new ItemStack(BOOKS.get(e).get());
        List<String> ids = new ArrayList<>();
        for (Spell s : SpellbookItem.allSpells(e)) ids.add(s.id());
        stack.set(LEARNED_IDS.get(), List.copyOf(ids));
        return stack;
    }

    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatableWithFallback("itemGroup.elementalmagic", "Стихийная магия"))
            .icon(() -> new ItemStack(BOOKS.get(Element.FIRE).get()))
            .displayItems((params, out) -> {
                out.accept(MAGIC_TABLE_ITEM.get());
                out.accept(MANA_ITEM.get());
                out.accept(FIRE_MANA_PIECE.get());
                out.accept(FIRE_ESSENCE.get());
                out.accept(MANA_CONCENTRATOR_ITEM.get());
                out.accept(CONCENTRATED_MANA.get());
                for (var book : UNIVERSAL_BOOKS) out.accept(book.get());
                for (var staff : UNIVERSAL_STAVES) out.accept(staff.get());
                out.accept(ABSORPTION_SWORD.get());
                for (Element e : Element.values()) {
                    out.accept(BOOKS.get(e).get());
                    out.accept(STAVES.get(e).get());
                    for (var book : TIERED_BOOKS.get(e)) out.accept(book.get());
                    for (var staff : TIERED_STAVES.get(e)) out.accept(staff.get());

                    out.accept(CONCENTRATED_MANAS.get(e).get());
                    if (SWORDS.containsKey(e)) out.accept(SWORDS.get(e).get());
                    for (ArmorItem.Type type : ARMOR_TYPES) out.accept(ARMOR.get(e).get(type).get());
                    out.accept(AMULETS.get(e).get());
                    out.accept(RINGS.get(e).get());
                    for (ModEntities.MobEntry m : ModEntities.ALL) {
                        if (m.element() == e) out.accept(m.material().get());
                    }
                    for (ModEntities.MobEntry m : ModEntities.ALL) {
                        if (m.element() == e) out.accept(m.egg().get());
                    }
                    for (DeferredItem<ScrollItem> scroll : SCROLLS.get(e)) out.accept(scroll.get());
                }
            })
            .build());

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        ARMOR_MATERIALS.register(bus);
        COMPONENTS.register(bus);
        ATTACHMENTS.register(bus);
        EFFECTS.register(bus);
        POTIONS.register(bus);
        TABS.register(bus);
        FEATURES.register(bus);
        LOOT_FUNCTIONS.register(bus);
        ModEntities.register(bus);
    }

    private ModRegistry() {}
}
