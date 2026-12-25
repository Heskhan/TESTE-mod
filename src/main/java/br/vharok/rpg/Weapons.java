package br.vharok.rpg;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Gerado por tools/gen_weapons.py. */
public final class Weapons {
    /** Estilo e classe favorecida de cada arma. */
    public record Info(Style style, String clazz) {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("vharok");
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "vharok");
    private static final Map<DeferredItem<Item>, Info> ALL = new LinkedHashMap<>();

    public static final DeferredItem<Item> GREATAXE = weapon("greataxe", Style.PESADO, "BARBARIAN",
            p -> p.axe(ToolMaterial.IRON, 7.0f, -3.2f));
    public static final DeferredItem<Item> GREATSWORD = weapon("greatsword", Style.PESADO, "FIGHTER",
            p -> p.sword(ToolMaterial.IRON, 6.0f, -3.0f));
    public static final DeferredItem<Item> LONGSWORD = weapon("longsword", Style.ESPADA, "FIGHTER",
            p -> p.sword(ToolMaterial.IRON, 4.0f, -2.4f));
    public static final DeferredItem<Item> RAPIER = weapon("rapier", Style.ESTOCADA, "BARD",
            p -> p.sword(ToolMaterial.IRON, 2.0f, -1.8f));
    public static final DeferredItem<Item> DAGGER = weapon("dagger", Style.VELOZ, "ROGUE",
            p -> p.sword(ToolMaterial.IRON, 1.0f, -1.2f));
    public static final DeferredItem<Item> HANDWRAPS = weapon("handwraps", Style.DESARMADO, "MONK",
            p -> p.sword(ToolMaterial.IRON, 1.0f, -1.0f));
    public static final DeferredItem<Item> WAR_MACE = weapon("war_mace", Style.CONTUNDENTE, "CLERIC",
            p -> p.sword(ToolMaterial.IRON, 5.0f, -2.8f));
    public static final DeferredItem<Item> OATH_BLADE = weapon("oath_blade", Style.ESPADA, "PALADIN",
            p -> p.sword(ToolMaterial.DIAMOND, 4.0f, -2.6f));
    public static final DeferredItem<Item> HUNTING_SPEAR = weapon("hunting_spear", Style.ESTOCADA, "RANGER",
            p -> p.sword(ToolMaterial.IRON, 3.0f, -2.6f));
    public static final DeferredItem<Item> DRUID_STAFF = weapon("druid_staff", Style.CONTUNDENTE, "DRUID",
            p -> p.sword(ToolMaterial.WOOD, 3.0f, -2.4f));
    public static final DeferredItem<Item> SORCERER_FOCUS = weapon("sorcerer_focus", Style.ARCANO, "SORCERER",
            p -> p.sword(ToolMaterial.GOLD, 2.0f, -2.0f));
    public static final DeferredItem<Item> WIZARD_STAFF = weapon("wizard_staff", Style.ARCANO, "WIZARD",
            p -> p.sword(ToolMaterial.WOOD, 2.0f, -2.4f));
    public static final DeferredItem<Item> PACT_BLADE = weapon("pact_blade", Style.ARCANO, "WARLOCK",
            p -> p.sword(ToolMaterial.IRON, 3.0f, -2.4f));
    public static final DeferredItem<Item> KATANA = weapon("katana", Style.ESPADA, "FIGHTER",
            p -> p.sword(ToolMaterial.IRON, 4.0f, -2.2f));
    public static final DeferredItem<Item> WAKIZASHI = weapon("wakizashi", Style.VELOZ, "ROGUE",
            p -> p.sword(ToolMaterial.IRON, 2.0f, -1.5f));
    public static final DeferredItem<Item> NUNCHAKU = weapon("nunchaku", Style.VELOZ, "MONK",
            p -> p.sword(ToolMaterial.IRON, 2.0f, -1.4f));
    public static final DeferredItem<Item> BO_STAFF = weapon("bo_staff", Style.CONTUNDENTE, "MONK",
            p -> p.sword(ToolMaterial.WOOD, 3.0f, -2.0f));
    public static final DeferredItem<Item> SAI = weapon("sai", Style.VELOZ, "MONK",
            p -> p.sword(ToolMaterial.IRON, 2.0f, -1.3f));
    public static final DeferredItem<Item> NAGINATA = weapon("naginata", Style.PESADO, "FIGHTER",
            p -> p.sword(ToolMaterial.IRON, 5.0f, -2.9f));
    public static final DeferredItem<Item> WAR_FAN = weapon("war_fan", Style.ESPADA, "BARD",
            p -> p.sword(ToolMaterial.IRON, 2.0f, -1.8f));

    static {
        TABS.register("weapons", () -> CreativeModeTab.builder()
                .title(Component.translatable("vharok.tab"))
                .icon(() -> new ItemStack(LONGSWORD.get()))
                .displayItems((params, output) -> ALL.keySet().forEach(item -> output.accept(item.get())))
                .build());
    }

    private static DeferredItem<Item> weapon(String id, Style style, String clazz, UnaryOperator<Item.Properties> props) {
        DeferredItem<Item> item = ITEMS.registerItem(id, Item::new, props);
        ALL.put(item, new Info(style, clazz));
        return item;
    }

    static Info info(ItemStack stack) {
        for (var e : ALL.entrySet()) {
            if (stack.is(e.getKey().get())) return e.getValue();
        }
        return null;
    }

    /** Arma entregue ao criar o personagem. */
    static Item starter(String clazz) {
        DeferredItem<Item> item = switch (clazz) {
            case "BARBARIAN" -> GREATAXE;
            case "BARD" -> RAPIER;
            case "CLERIC" -> WAR_MACE;
            case "DRUID" -> DRUID_STAFF;
            case "FIGHTER" -> LONGSWORD;
            case "MONK" -> BO_STAFF;
            case "PALADIN" -> OATH_BLADE;
            case "RANGER" -> HUNTING_SPEAR;
            case "ROGUE" -> DAGGER;
            case "SORCERER" -> SORCERER_FOCUS;
            case "WARLOCK" -> PACT_BLADE;
            case "WIZARD" -> WIZARD_STAFF;
            default -> null;
        };
        return item == null ? null : item.get();
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }

    private Weapons() {}
}
