package br.vharok.rpg;

import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Diario de missoes (tecla J): historia principal, missao secundaria e contrato. */
public class JournalScreen extends Screen {
    private final String[] data;

    /** data = etapa;contagem;total;secundaria;contagem;total;contrato */
    JournalScreen(String data) {
        super(Component.translatable("vharok.journal.title"));
        this.data = data.split(";", -1);
    }

    private int num(int i) {
        return Integer.parseInt(data[i]);
    }

    @Override
    protected void init() {
        if (Quests.STAGES[num(0)].kind() == Quests.Kind.ESCOLHA) {
            String[] endings = {"reacender", "matar", "tomar"};
            for (int i = 0; i < 3; i++) {
                String ending = endings[i];
                addRenderableWidget(Button.builder(Component.translatable("vharok.choice." + ending), button -> {
                    ClientPacketDistributor.sendToServer(new Net.Action("choose:" + ending));
                    onClose();
                }).bounds(width / 2 - 154 + i * 104, height - 28, 100, 20).build());
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int left = width / 2 - 170;
        graphics.centeredText(font, title, width / 2, 14, 0xFFFFD27F);
        int stage = num(0);
        int act = stage < 5 ? 1 : stage < 8 ? 2 : 3;
        graphics.text(font, Component.translatable("vharok.journal.main", act), left, 34, 0xFFFFD27F);
        // ultimas etapas concluidas
        int y = 48;
        for (int i = Math.max(0, stage - 4); i < stage; i++) {
            graphics.text(font, Component.literal("\u2714 ").append(Component.translatable("vharok.quest." + i + ".goal")), left, y, 0xFF7A7A7A);
            y += 12;
        }
        graphics.text(font, Component.literal("\u25B6 ").append(Component.translatable("vharok.quest." + stage + ".goal")), left, y, 0xFFFFFFFF);
        if (Quests.STAGES[stage].amount() > 1) {
            graphics.text(font, Component.translatable("vharok.quest.progress", num(1), num(2)), left + 12, y += 12, 0xFFB0B0B0);
        }
        y += 24;
        graphics.text(font, Component.translatable("vharok.journal.side"), left, y, 0xFFC9B6FF);
        if (data[3].isEmpty()) {
            graphics.text(font, Component.translatable("vharok.journal.noside"), left, y += 14, 0xFF9A9A9A);
        } else {
            String id = data[3].toLowerCase(Locale.ROOT);
            graphics.text(font, Component.translatable("vharok.side." + id + ".goal", num(5)), left, y += 14, 0xFFFFFFFF);
            graphics.text(font, Component.translatable("vharok.quest.progress", num(4), num(5)), left + 12, y += 12, 0xFFB0B0B0);
        }
        y += 24;
        graphics.text(font, Component.translatable("vharok.journal.bounty"), left, y, 0xFF9FE89F);
        graphics.text(font, num(6) < 0 ? Component.translatable("vharok.journal.nobounty")
                : Component.translatable("vharok.bounty.count", num(6), Quests.BOUNTY), left, y += 14, 0xFFFFFFFF);
        graphics.text(font, Component.translatable("vharok.journal.hint"), left, y + 22, 0xFF8A8A8A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
