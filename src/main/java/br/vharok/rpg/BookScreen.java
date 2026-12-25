package br.vharok.rpg;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Livro do personagem: nivel, missao atual e arvore de habilidades. */
public class BookScreen extends Screen {
    private final String[] data;

    BookScreen(String data) {
        super(Component.translatable("vharok.book.title"));
        this.data = data.split(";", -1);
    }

    private int num(int i) {
        return Integer.parseInt(data[i]);
    }

    private boolean has(String skill) {
        return ("," + data[8] + ",").contains("," + skill + ",");
    }

    @Override
    protected void init() {
        int left = width / 2 - 204;
        for (int b = 0; b < Skills.BRANCHES.length; b++) {
            for (int tier = 1; tier <= 3; tier++) {
                String id = Skills.BRANCHES[b] + tier;
                skill(id, left + b * 104, 74 + (tier - 1) * 24, tier == 1 || has(Skills.BRANCHES[b] + (tier - 1)));
            }
        }
        skill(Skills.CAPSTONE, width / 2 - 50, 148, num(0) >= 8);
        if (Quests.STAGES[num(5)].kind() == Quests.Kind.ESCOLHA) {
            String[] endings = {"reacender", "matar", "tomar"};
            for (int i = 0; i < 3; i++) {
                String ending = endings[i];
                addRenderableWidget(Button.builder(Component.translatable("vharok.choice." + ending),
                                button -> ClientPacketDistributor.sendToServer(new Net.Action("choose:" + ending)))
                        .bounds(width / 2 - 154 + i * 104, height - 28, 100, 20).build());
            }
        }
    }

    private void skill(String id, int x, int y, boolean unlocked) {
        Component label = Component.translatable("vharok.skill." + id);
        if (has(id)) label = Component.literal("\u2714 ").append(label);
        Button button = addRenderableWidget(Button.builder(label,
                        b -> ClientPacketDistributor.sendToServer(new Net.Action("learn:" + id)))
                .bounds(x, y, 100, 20).build());
        button.active = !has(id) && unlocked && num(3) > 0;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, width / 2, 14, 0xFFFFD27F);
        graphics.centeredText(font, Component.translatable("vharok.book.stats", num(0), num(1), num(2), num(4)), width / 2, 30, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("vharok.book.points", num(3)), width / 2, 44, 0xFF9FE89F);
        graphics.centeredText(font, Component.translatable("vharok.book.bonus"), width / 2, 58, 0xFFB0B0B0);
        graphics.centeredText(font, Component.translatable("vharok.quest." + num(5) + ".goal"), width / 2, 178, 0xFFFFFFFF);
        if (Quests.STAGES[num(5)].amount() > 1) {
            graphics.centeredText(font, Component.translatable("vharok.quest.progress", num(6), num(7)), width / 2, 192, 0xFFB0B0B0);
        }
        side(graphics);
    }

    private void side(GuiGraphicsExtractor graphics) {
        if (data[9].isEmpty()) return;
        String id = data[9].toLowerCase(java.util.Locale.ROOT);
        graphics.centeredText(font, Component.translatable("vharok.side." + id + ".goal", num(11)), width / 2, 210, 0xFFC9B6FF);
        graphics.centeredText(font, Component.translatable("vharok.quest.progress", num(10), num(11)), width / 2, 224, 0xFFB0B0B0);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
