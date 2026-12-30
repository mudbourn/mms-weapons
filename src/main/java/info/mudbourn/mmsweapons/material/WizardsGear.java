package info.mudbourn.mmsweapons.material;

import fr.factionbedrock.aerialhell.Registry.Misc.AerialHellRarities;
import info.mudbourn.mmsweapons.aerial.AerialGear;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.spell_engine.api.item.weapon.StaffItem;
import net.spell_engine.api.spell.SpellDataComponents;
import net.spell_engine.api.spell.container.SpellChoice;
import net.spell_engine.api.spell.container.SpellContainers;
import net.spell_engine.rpg_series.item.Armor;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WizardsGear {

    private static final Identifier BONUS_ID = Identifier.fromNamespaceAndPath("mms_weapons", "equipment_bonus");
    private static final List<ArmorType> TYPES = List.of(ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS);
    private static final String WIZARD_ROBES = "wizards:geo/wizard_robes.geo.json";
    private static final String PALADIN_ARMOR = "paladins:geo/paladin_armor.geo.json";
    private static final String PRIEST_ROBES = "paladins:geo/priest_robes.geo.json";
    private static final String BARD_GARB = "bards_rpg:geo/troubadour_armor.geo.json";
    private static final float ETHERNANO_HASTE = 0.07457F;
    private static final float ETHERNANO_SPELL_BOOST = 1.3F;
    private static final float RAPIER_SPEED = -2.0F;
    private static final int[] ROBE = {1, 3, 2, 1};
    private static final int[] PLATE = {3, 8, 6, 3};

    private record Bonus(String attribute, float value, AttributeModifier.Operation op) {
    }

    private record Set(String mod, String name, String geo, int[] armor, int durability, List<Bonus> bonuses) {
    }

    private record Caster(String mod, String name, String school, String wandSpell, String staffSpell) {
    }

    private record Instrument(String name, double damage, double speed, float arcane, float healing) {
    }

    private record Tier(
        String name,
        TagKey<Item> repairs,
        float boost,
        float spellBoost,
        float castHaste,
        float wandPower,
        float staffPower,
        float instrumentPower,
        float rapierDamage,
        int enchantability,
        Holder<SoundEvent> equipSound,
        Rarity rarity,
        boolean fireResistant,
        List<Set> sets
    ) {

        private Item.Properties style(Item.Properties p) {
            p.rarity(this.rarity);
            return this.fireResistant ? p.fireResistant() : p;
        }
    }

    private record Piece(Tier tier, Set set) {
    }

    public record Worn(Identifier geo, Identifier texture, boolean glowing, List<Item> pieces) {
    }

    private static final List<Caster> CASTERS = List.of(
        new Caster(
            "wizards",
            "arcane",
            "arcane",
            "arcane_bolt",
            "arcane_blast"
        ),
        new Caster(
            "wizards",
            "fire",
            "fire",
            "fireball",
            "fire_blast"
        ),
        new Caster(
            "wizards",
            "frost",
            "frost",
            "frost_shard",
            "frostbolt"
        ),
        new Caster(
            "elemental_wizards_rpg",
            "aqua",
            "water",
            "aqua_splash",
            "aqua_water_whip"
        ),
        new Caster(
            "elemental_wizards_rpg",
            "terra",
            "earth",
            "terra_stone_throw",
            "terra_stone_spear"
        ),
        new Caster(
            "elemental_wizards_rpg",
            "wind",
            "air",
            "wind_gust",
            "wind_air_cutter"
        )
    );

    private static final List<Instrument> INSTRUMENTS = List.of(
        new Instrument(
            "lute",
            4.0,
            -3.0,
            0.0F,
            0.0F
        ),
        new Instrument(
            "lyre",
            2.0,
            -2.2,
            -1.5F,
            1.5F
        )
    );

    private static final Map<String, Tier> TIERS = Map.of(
        "arsonist",
        new Tier(
            "arsonist",
            repairs("repairs_arsonist_material"),
            AerialGear.STAT_MULTIPLIER,
            ETHERNANO_SPELL_BOOST,
            ETHERNANO_HASTE,
            5.5F,
            7.0F,
            4.5F,
            -0.5F,
            15,
            SoundEvents.ARMOR_EQUIP_NETHERITE,
            AerialHellRarities.MYTHICAL,
            true,
            List.of(
                new Set("wizards", "arcane_robe", WIZARD_ROBES, ROBE, 30, List.of(mult("spell_power:arcane", 0.3F), mult("spell_power:haste", 0.03F))),
                new Set("wizards", "fire_robe", WIZARD_ROBES, ROBE, 30, List.of(mult("spell_power:fire", 0.3F), mult("spell_power:critical_chance", 0.03F))),
                new Set("wizards", "frost_robe", WIZARD_ROBES, ROBE, 30, List.of(mult("spell_power:frost", 0.3F), mult("spell_power:critical_damage", 0.06F))),
                new Set("paladins", "crusader_armor", PALADIN_ARMOR, PLATE, 37, List.of(add("minecraft:armor_toughness", 1.0F), add("spell_power:healing", 1.0F))),
                new Set("paladins", "prior_robe", PRIEST_ROBES, ROBE, 30, List.of(mult("spell_power:healing", 0.3F), mult("spell_power:haste", 0.04F))),
                new Set(
                    "bards_rpg",
                    "troubadour_garb",
                    BARD_GARB,
                    ROBE,
                    30,
                    List.of(
                        mult("spell_power:arcane", 0.3F),
                        mult("spell_power:healing", 0.3F),
                        mult("minecraft:movement_speed", 0.05F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "aqua_robe",
                    WIZARD_ROBES,
                    ROBE,
                    30,
                    List.of(
                        mult("spell_power:water", 0.3F),
                        mult("spell_power:haste", 0.03F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "terra_robe",
                    WIZARD_ROBES,
                    ROBE,
                    30,
                    List.of(
                        mult("spell_power:earth", 0.3F),
                        mult("spell_power:critical_chance", 0.03F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "wind_robe",
                    WIZARD_ROBES,
                    ROBE,
                    30,
                    List.of(
                        mult("spell_power:air", 0.3F),
                        mult("spell_power:critical_damage", 0.06F)
                    )
                )
            )
        ),
        "ruby",
        new Tier(
            "ruby",
            repairs("repairs_ruby_material"),
            1.0F,
            1.0F,
            0.0F,
            5.0F,
            6.0F,
            4.0F,
            2.0F,
            14,
            SoundEvents.ARMOR_EQUIP_IRON,
            Rarity.COMMON,
            false,
            List.of(
                new Set("wizards", "arcane_robe", WIZARD_ROBES, ROBE, 20, List.of(mult("spell_power:arcane", 0.25F), mult("spell_power:haste", 0.02F))),
                new Set("wizards", "fire_robe", WIZARD_ROBES, ROBE, 20, List.of(mult("spell_power:fire", 0.25F), mult("spell_power:critical_chance", 0.02F))),
                new Set("wizards", "frost_robe", WIZARD_ROBES, ROBE, 20, List.of(mult("spell_power:frost", 0.25F), mult("spell_power:critical_damage", 0.05F))),
                new Set("paladins", "templar_armor", PALADIN_ARMOR, PLATE, 25, List.of(add("spell_power:healing", 1.0F))),
                new Set("paladins", "bishop_robe", PRIEST_ROBES, ROBE, 20, List.of(mult("spell_power:healing", 0.25F), mult("spell_power:haste", 0.03F))),
                new Set(
                    "bards_rpg",
                    "troubadour_garb",
                    BARD_GARB,
                    ROBE,
                    20,
                    List.of(
                        mult("spell_power:arcane", 0.25F),
                        mult("spell_power:healing", 0.25F),
                        mult("minecraft:movement_speed", 0.05F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "aqua_robe",
                    WIZARD_ROBES,
                    ROBE,
                    20,
                    List.of(
                        mult("spell_power:water", 0.25F),
                        mult("spell_power:haste", 0.02F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "terra_robe",
                    WIZARD_ROBES,
                    ROBE,
                    20,
                    List.of(
                        mult("spell_power:earth", 0.25F),
                        mult("spell_power:critical_chance", 0.02F)
                    )
                ),
                new Set(
                    "elemental_wizards_rpg",
                    "wind_robe",
                    WIZARD_ROBES,
                    ROBE,
                    20,
                    List.of(
                        mult("spell_power:air", 0.25F),
                        mult("spell_power:critical_damage", 0.05F)
                    )
                )
            )
        )
    );

    public static final List<Worn> WORN = new ArrayList<>();
    private static final Map<Item, Piece> PIECES = new LinkedHashMap<>();

    private WizardsGear() {
    }

    static void registerAttributes() {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(PIECES::containsKey, (builder, item) -> {
            ItemAttributeModifiers attributes = armorAttributes((Armor.CustomItem) item);
            ((Armor.CustomItem) item).setAttributes(attributes);
            builder.set(DataComponents.ATTRIBUTE_MODIFIERS, attributes);
        }));
    }

    static void register(String name, ToolMaterial material) {
        Tier tier = TIERS.get(name);
        if (tier == null) {
            return;
        }

        FabricLoader loader = FabricLoader.getInstance();
        for (Set set : tier.sets()) {
            if (loader.isModLoaded(set.mod())) {
                armorSet(tier, set);
            }
        }

        for (Caster caster : CASTERS) {
            if (loader.isModLoaded(caster.mod())) {
                casterWeapons(material, tier, caster);
            }
        }

        if (loader.isModLoaded("bards_rpg")) {
            for (Instrument instrument : INSTRUMENTS) {
                CompatWeapons.add(
                    tab("bards_rpg"),
                    tier.name() + "_" + instrument.name(),
                    p -> instrument(material, tier, instrument, p)
                );
            }

            CompatWeapons.add(
                tab("bards_rpg"),
                tier.name() + "_rapier",
                p -> new Item(tier.style(p).sword(
                    material,
                    tier.rapierDamage(),
                    RAPIER_SPEED
                ))
            );
        }
    }

    private static void casterWeapons(ToolMaterial material, Tier tier, Caster caster) {
        String item = tier.name() + "_" + caster.name();
        String power = "spell_power:" + caster.school();

        CompatWeapons.add(
            tab(caster.mod()),
            item + "_wand",
            p -> staff(
                material,
                tier.style(p),
                2.0,
                -2.4,
                power,
                tier.wandPower() * tier.spellBoost(),
                caster.mod() + ":" + caster.wandSpell()
            )
        );
        CompatWeapons.add(
            tab(caster.mod()),
            item + "_staff",
            p -> staff(
                material,
                tier.style(p),
                4.0,
                -3.0,
                power,
                tier.staffPower() * tier.spellBoost(),
                caster.mod() + ":" + caster.staffSpell()
            )
        );
    }

    private static void armorSet(Tier tier, Set set) {
        String name = tier.name() + "_" + set.name();
        ResourceKey<EquipmentAsset> asset = ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath("mms_weapons", name));
        Map<ArmorType, Integer> defense = new EnumMap<>(ArmorType.class);
        for (int i = 0; i < 4; i++) {
            defense.put(TYPES.get(i), Math.round(set.armor()[i] * tier.boost()));
        }

        ArmorMaterial material = new ArmorMaterial(
            Math.round(set.durability() * tier.boost()),
            defense,
            Math.round(tier.enchantability() * tier.boost()),
            tier.equipSound(),
            0.0F,
            0.0F,
            tier.repairs(),
            asset
        );

        List<Item> pieces = new ArrayList<>();
        for (ArmorType type : TYPES) {
            CompatWeapons.add(tab(set.mod()), name + "_" + slotName(type), p -> {
                Item piece = new Armor.CustomItem(material, type, tier.style(p.durability(type.getDurability(material.durability()))));
                pieces.add(piece);
                PIECES.put(piece, new Piece(tier, set));
                return piece;
            });
        }

        WORN.add(new Worn(
            Identifier.parse(set.geo()),
            Identifier.fromNamespaceAndPath("mms_weapons", "textures/armor/" + name + ".png"),
            tier.castHaste() > 0.0F,
            pieces
        ));
    }

    private static ItemAttributeModifiers armorAttributes(Armor.CustomItem item) {
        Piece piece = PIECES.get(item);
        float boost = piece.tier().boost();
        ArmorType type = item.getType();
        EquipmentSlotGroup slot = EquipmentSlotGroup.bySlot(type.getSlot());
        Identifier id = Identifier.withDefaultNamespace("armor." + type.getName());
        float armor = piece.set().armor()[TYPES.indexOf(type)] * boost;

        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder()
            .add(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE), slot);
        for (Bonus bonus : piece.set().bonuses()) {
            builder.add(attribute(bonus.attribute()), new AttributeModifier(id, bonus.value() * piece.tier().spellBoost(), bonus.op()), slot);
        }
        if (piece.tier().castHaste() > 0.0F) {
            Identifier castingId = Identifier.fromNamespaceAndPath("mms_weapons", "ethernano_casting." + type.getName());
            builder.add(
                attribute("spell_power:haste"),
                new AttributeModifier(castingId, piece.tier().castHaste(), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL),
                slot);
        }
        return builder.build();
    }

    private static Bonus mult(String attribute, float value) {
        return new Bonus(attribute, value, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
    }

    private static Bonus add(String attribute, float value) {
        return new Bonus(attribute, value, AttributeModifier.Operation.ADD_VALUE);
    }

    private static TagKey<Item> repairs(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("aerialhell", path));
    }

    private static String slotName(ArmorType type) {
        return switch (type) {
            case HELMET -> "head";
            case CHESTPLATE -> "chest";
            case LEGGINGS -> "legs";
            default -> "feet";
        };
    }

    private static ResourceKey<CreativeModeTab> tab(String mod) {
        String path = mod.equals("bards_rpg") ? "general" : "generic";

        return ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(mod, path)
        );
    }

    private static Holder<Attribute> attribute(String id) {
        return BuiltInRegistries.ATTRIBUTE.get(Identifier.parse(id)).orElseThrow();
    }

    private static Item staff(ToolMaterial material, Item.Properties p, double damage, double speed, String power, float amount, String spell) {
        p.durability(material.durability()).enchantable(material.enchantmentValue()).repairable(material.repairItems());
        p.delayedComponent(DataComponents.ATTRIBUTE_MODIFIERS, context -> ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .add(attribute(power), new AttributeModifier(BONUS_ID, amount, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
            .build());
        p.component(SpellDataComponents.SPELL_CONTAINER, SpellContainers.forMagicWeapon().withSpellId(Identifier.parse(spell)));
        return new StaffItem(material, p);
    }

    private static Item instrument(ToolMaterial material, Tier tier, Instrument instrument, Item.Properties p) {
        float arcane = (tier.instrumentPower() + instrument.arcane()) * tier.spellBoost();
        float healing = (tier.instrumentPower() + instrument.healing()) * tier.spellBoost();

        tier.style(p)
            .durability(material.durability())
            .enchantable(material.enchantmentValue())
            .repairable(material.repairItems());

        p.delayedComponent(DataComponents.ATTRIBUTE_MODIFIERS, context -> ItemAttributeModifiers.builder()
            .add(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                    Item.BASE_ATTACK_DAMAGE_ID,
                    instrument.damage(),
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .add(
                Attributes.ATTACK_SPEED,
                new AttributeModifier(
                    Item.BASE_ATTACK_SPEED_ID,
                    instrument.speed(),
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .add(
                attribute("spell_power:arcane"),
                new AttributeModifier(
                    BONUS_ID,
                    arcane,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .add(
                attribute("spell_power:healing"),
                new AttributeModifier(
                    BONUS_ID,
                    healing,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
            )
            .build());

        p.component(SpellDataComponents.SPELL_CONTAINER, SpellContainers.forMagicWeapon());

        p.component(
            SpellDataComponents.SPELL_CHOICE,
            SpellChoice.of("bards_rpg:weapon/" + instrument.name())
        );

        return new StaffItem(material, p);
    }
}
