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
        return ("," + data[6] + ",").contains("," + skill + ",");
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
        addRenderableWidget(Button.builder(Component.translatable("vharok.book.journal"),
                        x -> ClientPacketDistributor.sendToServer(new Net.Action("journal")))
                .bounds(width / 2 - 154, 180, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("vharok.book.look"),
                        x -> ClientPacketDistributor.sendToServer(new Net.Action("look")))
                .bounds(width / 2 + 4, 180, 150, 20).build());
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
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
