"""Gera Weapons.java, texturas, modelos, receitas e traducoes. Rodar na raiz do repositorio."""
import json, zipfile, pathlib
from PIL import Image

#  id, pt, en, classe, estilo, metodo, material, dano, velocidade, forma, cor, receita
W = [
 ('greataxe','Machado Grande do Clã','Clan Greataxe','BARBARIAN','PESADO','axe','IRON',7,-3.2,'axe',(160,60,50),['MM','MS',' S']),
 ('greatsword','Montante de Cinzas','Ash Greatsword','FIGHTER','PESADO','sword','IRON',6,-3.0,'great',(130,130,140),[' M ','MMM',' S ']),
 ('longsword','Espada Longa','Longsword','FIGHTER','ESPADA','sword','IRON',4,-2.4,'sword',(200,205,215),['M','M','S']),
 ('rapier','Florete do Trovador','Troubadour Rapier','BARD','ESTOCADA','sword','IRON',2,-1.8,'thin',(220,200,120),['  M',' M ','SG ']),
 ('dagger','Adaga Sombria','Shadow Dagger','ROGUE','VELOZ','sword','IRON',1,-1.2,'dagger',(110,90,150),['M','S']),
 ('handwraps','Manoplas do Monge','Monk Handwraps','MONK','VELOZ','sword','IRON',1,-1.0,'fist',(190,160,120),['LL','LS']),
 ('war_mace','Maça Sagrada','Sacred War Mace','CLERIC','CONTUNDENTE','sword','IRON',5,-2.8,'mace',(230,210,130),[' MM',' GM','S  ']),
 ('oath_blade','Lâmina do Juramento','Oath Blade','PALADIN','ESPADA','sword','DIAMOND',4,-2.6,'sword',(250,230,150),['G','M','S']),
 ('hunting_spear','Lança de Caça','Hunting Spear','RANGER','ESTOCADA','sword','IRON',3,-2.6,'spear',(150,170,150),['  M',' S ','S  ']),
 ('druid_staff','Cajado do Bosque','Grove Staff','DRUID','CONTUNDENTE','sword','WOOD',3,-2.4,'staff',(90,180,90),['  L',' S ','S  ']),
 ('sorcerer_focus','Foco de Sangue','Blood Focus','SORCERER','ARCANO','sword','GOLD',2,-2.0,'orb',(220,60,90),[' A ','AGA',' S ']),
 ('wizard_staff','Cajado Arcano','Arcane Staff','WIZARD','ARCANO','sword','WOOD',2,-2.4,'staff',(90,150,240),['  A',' S ','S  ']),
 ('pact_blade','Lâmina do Pacto','Pact Blade','WARLOCK','ARCANO','sword','IRON',3,-2.4,'curved',(150,60,200),[' A',' M','S ']),
]
KEYS = {'M':'minecraft:iron_ingot','S':'minecraft:stick','G':'minecraft:gold_ingot','L':'minecraft:leather','A':'minecraft:amethyst_shard'}

def texture(shape, col):
    im = Image.new('RGBA', (16, 16)); hi = tuple(min(255, int(c*1.3)) for c in col); lo = tuple(int(c*.55) for c in col)
    wood, wood2 = (120, 85, 50), (80, 55, 30)
    def p(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: im.putpixel((x, y), tuple(c) + (255,))
    def diag(a, b, c):  # cabo com 2 px de espessura
        for i in range(a, b): p(i, 15-i, c); p(i+1, 15-i, tuple(int(v*.7) for v in c))
    def blade(a, b, width):
        for i in range(a, b):
            p(i, 15-i, col); p(i, 14-i, hi)
            if width > 1: p(i+1, 15-i, lo)
    def guard(i, n):
        for k in range(-n, n+1): p(i+k, 15-i+k, lo)
    if shape in ('sword', 'great', 'thin', 'dagger', 'curved'):
        start, end = (8, 13) if shape == 'dagger' else (6, 15)
        diag(start-4, start, wood); p(start-5, 20-start, lo)
        if shape == 'thin': diag(start, end+1, col); p(end, 14-end, hi)
        else: blade(start, end, 2 if shape in ('sword', 'great', 'dagger', 'curved') else 1)
        if shape == 'great':
            for i in range(start, end-1): p(i-1, 14-i, col); p(i+1, 16-i, lo)
        if shape == 'curved': p(13, 0, hi); p(12, 1, hi); p(15, 1, col); p(15, 2, lo)
        guard(start, 3 if shape == 'great' else 2)
    elif shape == 'axe':
        diag(1, 13, wood); diag(1, 6, wood2)
        for y, (a, b) in enumerate([(7,11),(6,12),(6,13),(7,14),(12,15),(13,15),(13,14)]):
            for x in range(a, b): p(x, y+1, hi if x == a else col)
    elif shape == 'mace':
        diag(1, 10, wood)
        for x in range(9, 15):
            for y in range(1, 7):
                if (x in (9, 14)) and (y in (1, 6)): continue
                p(x, y, hi if y < 3 else col if y < 5 else lo)
        for x, y in ((11,0),(15,3),(8,4),(12,7)): p(x, y, hi)
    elif shape == 'spear':
        diag(1, 12, wood)
        for x, y in ((12,3),(13,2),(14,1),(15,0),(12,2),(13,1),(14,0),(13,3),(14,2),(15,1)): p(x, y, col)
        p(11, 3, (170, 40, 40)); p(12, 4, (170, 40, 40))
    elif shape == 'staff':
        diag(1, 12, wood); diag(1, 5, wood2)
        for x, y in ((12,1),(13,1),(14,2),(14,3),(13,4),(12,4),(11,3),(11,2)): p(x, y, wood2)
        for x in (12, 13):
            for y in (2, 3): p(x, y, col)
        p(12, 2, hi)
    elif shape == 'orb':
        for x in range(16):
            for y in range(16):
                d = (x-8)**2 + (y-6)**2
                if d <= 20: p(x, y, hi if (x-6)**2+(y-4)**2 <= 3 else col if d <= 11 else lo)
        for y in range(11, 15): p(7, y, wood); p(8, y, wood2)
        p(6, 11, (230,200,90)); p(9, 11, (230,200,90))
    else:  # fist
        for x in range(4, 13):
            for y in range(4, 13):
                p(x, y, lo if (y % 3 == 0) else col)
        for x in (5, 7, 9, 11): p(x, 3, hi)
        for y in range(8, 12): p(3, y, col)
    return im

root = pathlib.Path('src/main/resources'); A = root/'assets/vharok'
def dump(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')

lines, lang = [], {'pt_br': {}, 'en_us': {}}
for i, pt, en, cls, style, method, mat, dmg, spd, shape, col, pat in W:
    lines.append(f'    public static final DeferredItem<Item> {i.upper()} = weapon("{i}", Style.{style}, "{cls}",\n'
                 f'            p -> p.{method}(ToolMaterial.{mat}, {float(dmg)}f, {spd}f));')
    (A/'textures/item').mkdir(parents=True, exist_ok=True); texture(shape, col).save(A/f'textures/item/{i}.png')
    dump(A/f'items/{i}.json', {'model': {'type': 'minecraft:model', 'model': f'vharok:item/{i}'}})
    dump(A/f'models/item/{i}.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'vharok:item/{i}'}})
    used = {c for row in pat for c in row if c != ' '}
    dump(root/f'data/vharok/recipe/{i}.json', {'type': 'minecraft:crafting_shaped', 'pattern': pat,
         'key': {c: KEYS[c] for c in sorted(used)}, 'result': {'id': f'vharok:{i}'}})
    lang['pt_br'][f'item.vharok.{i}'] = pt; lang['en_us'][f'item.vharok.{i}'] = en
lang['pt_br'].update({'vharok.tab': 'Armas de Vharok', 'vharok.combo': 'Golpe %s de %s', 'vharok.finisher': 'Golpe final!'})
lang['en_us'].update({'vharok.tab': 'Weapons of Vharok', 'vharok.combo': 'Strike %s of %s', 'vharok.finisher': 'Finisher!'})
import sys; sys.path.insert(0, 'tools'); from lang import T
for k, (pt, en) in T.items():
    lang['pt_br'][k] = pt; lang['en_us'][k] = en
with zipfile.ZipFile('libs/vharok-base.jar') as z:
    for code, extra in lang.items():
        dump(A/f'lang/{code}.json', {**json.loads(z.read(f'assets/vharok/lang/{code}.json')), **extra})

pathlib.Path('src/main/java/br/vharok/rpg/Weapons.java').write_text('''package br.vharok.rpg;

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

''' + '\n'.join(lines) + '''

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

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }

    private Weapons() {}
}
''', encoding='utf-8')

import subprocess
subprocess.run([sys.executable, 'tools/gen_models.py'], check=True)
