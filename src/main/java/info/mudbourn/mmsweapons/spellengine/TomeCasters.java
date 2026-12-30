package info.mudbourn.mmsweapons.spellengine;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import info.mudbourn.mmsweapons.focus.Focus;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.spell_engine.internals.container.SpellContainerSource;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class TomeCasters {

    public static final TagKey<Item> TAG = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "tome_casters"));
    private static final TagKey<Item> SPELL_BOOKS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("spell_engine", "spell_books"));
    private static final TagKey<Item> BARD_WEAPONS = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("mms_weapons", "bard_weapons"));

    private static final List<String> SCHOOLS = List.of(
        "arcane",
        "fire",
        "frost",
        "healing",
        "lightning",
        "soul",
        "earth",
        "water",
        "air",
        "nature"
    );

    private static final Map<String, Map<String, Float>> TIER_POWER = Map.ofEntries(
        Map.entry(
            "tome_casters/light",
            tome(2.4F)
        ),
        Map.entry(
            "tome_casters/medium",
            tome(4.0F)
        ),
        Map.entry(
            "tome_casters/heavy",
            tome(4.4F)
        ),
        Map.entry(
            "paladin_weapons/light",
            paladin(2.4F)
        ),
        Map.entry(
            "paladin_weapons/medium",
            paladin(4.0F)
        ),
        Map.entry(
            "paladin_weapons/heavy",
            paladin(4.4F)
        ),
        Map.entry(
            "bard_weapons/light",
            bard(
                2.25F,
                1.5F
            )
        ),
        Map.entry(
            "bard_weapons/medium",
            bard(
                2.6F,
                1.75F
            )
        ),
        Map.entry(
            "bard_weapons/heavy",
            bard(
                3.0F,
                2.0F
            )
        ),
        Map.entry(
            "bard_weapons/phoenix",
            bard(
                5.0F,
                3.3F
            )
        ),
        Map.entry(
            "twin_blades/light",
            everySchool(2.0F)
        ),
        Map.entry(
            "twin_blades/medium",
            everySchool(3.0F)
        ),
        Map.entry(
            "twin_blades/heavy",
            everySchool(4.0F)
        )
    );

    private TomeCasters() {
    }

    public static void register() {
        Map<Identifier, Map<String, Float>> power = loadPower();
        DefaultItemComponentEvents.MODIFY.register(context ->
            context.modify(item -> power.containsKey(BuiltInRegistries.ITEM.getKey(item)), (builder, item) ->
                builder.set(DataComponents.ATTRIBUTE_MODIFIERS, withPower(item, power.get(BuiltInRegistries.ITEM.getKey(item))))));
    }

    public static boolean isCaster(ItemStack stack) {
        return stack.is(TAG) || stack.is(BARD_WEAPONS);
    }

    public static List<SpellContainerSource.SourcedContainer> withoutLockedBooks(Player player, List<SpellContainerSource.SourcedContainer> sources) {
        ItemStack held = player.getMainHandItem();
        if (Focus.spellFocus(held) || isCaster(held)) {
            return sources;
        }
        return sources.stream().filter(source -> !source.itemStack().is(SPELL_BOOKS)).toList();
    }

    private static ItemAttributeModifiers withPower(Item item, Map<String, Float> power) {
        ItemAttributeModifiers.Builder rebuilt = ItemAttributeModifiers.builder();
        ItemAttributeModifiers current = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (current != null) {
            for (ItemAttributeModifiers.Entry entry : current.modifiers()) {
                rebuilt.add(
                    entry.attribute(),
                    entry.modifier(),
                    entry.slot(),
                    entry.display()
                );
            }
        }

        boolean everySchool = power.keySet().containsAll(SCHOOLS);

        power.forEach((school, amount) -> {
            Holder<Attribute> attribute = BuiltInRegistries.ATTRIBUTE.get(Identifier.fromNamespaceAndPath("spell_power", school)).orElseThrow();

            rebuilt.add(
                attribute,
                new AttributeModifier(
                    Identifier.fromNamespaceAndPath("mms_weapons", "tome_caster_" + school),
                    amount,
                    AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND,
                everySchool
                    ? sharedLine(school, amount)
                    : ItemAttributeModifiers.Display.attributeModifiers()
            );
        });

        return rebuilt.build();
    }

    private static Map<String, Float> tome(float power) {
        return Map.of(
            "arcane",
            power,
            "fire",
            power,
            "frost",
            power
        );
    }

    private static Map<String, Float> paladin(float power) {
        return Map.of(
            "arcane",
            power,
            "fire",
            power,
            "frost",
            power,
            "healing",
            power
        );
    }

    private static Map<String, Float> everySchool(float power) {
        return SCHOOLS.stream().collect(Collectors.toMap(
            Function.identity(),
            school -> power
        ));
    }

    private static ItemAttributeModifiers.Display sharedLine(String school, float amount) {
        if (!school.equals(SCHOOLS.getFirst())) return ItemAttributeModifiers.Display.hidden();

        return ItemAttributeModifiers.Display.override(
            Component
                .translatable(
                    "attribute.modifier.plus.0",
                    ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(amount),
                    Component.translatable("attribute.mms_weapons.all_spell_power")
                )
                .withStyle(ChatFormatting.BLUE)
        );
    }

    private static Map<String, Float> bard(float arcane, float healing) {
        return Map.of(
            "arcane",
            arcane,
            "healing",
            healing
        );
    }

    private static Map<Identifier, Map<String, Float>> loadPower() {
        Map<Identifier, Map<String, Float>> power = new HashMap<>();
        for (Map.Entry<String, Map<String, Float>> tier : TIER_POWER.entrySet()) {
            String path = "/data/mms_weapons/tags/item/" + tier.getKey() + ".json";
            try (Reader reader = new InputStreamReader(TomeCasters.class.getResourceAsStream(path), StandardCharsets.UTF_8)) {
                for (JsonElement value : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values")) {
                    String id = value.isJsonObject() ? ((JsonObject) value).get("id").getAsString() : value.getAsString();
                    power.put(Identifier.parse(id), tier.getValue());
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return power;
    }
}
