package br.vharok.rpg;

import br.vharok.model.Looks;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Painel lateral de aparencia; a camera vira para o personagem, que muda ao vivo. */
public class LookScreen extends Screen {
    private static final String[] KEYS = {"gender", "hair", "haircolor", "beard", "skin", "eyes", "clothes"};
    private final int[] options = new int[Looks.OPTIONS];
    private CameraType before;

    LookScreen(String look) {
        super(Component.translatable("vharok.look.title"));
        String[] s = look.split(",");
        for (int i = 0; i < options.length && i < s.length; i++) options[i] = Integer.parseInt(s[i]);
    }

    @Override
    protected void init() {
        var settings = Minecraft.getInstance().options;
        if (before == null) before = settings.getCameraType();
        settings.setCameraType(CameraType.THIRD_PERSON_FRONT);
        for (int i = 0; i < KEYS.length; i++) {
            int index = i;
            addRenderableWidget(Button.builder(label(i), b -> {
                options[index] = (options[index] + 1) % Looks.COUNT[index];
                b.setMessage(label(index));
                send();
            }).bounds(12, 34 + i * 24, 150, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("vharok.look.done"), b -> onClose())
                .bounds(12, 34 + KEYS.length * 24 + 8, 150, 20).build());
    }

    private Component label(int i) {
        String key = "vharok.look." + KEYS[i];
        Component value;
        if (i == 0 || i == 1 || i == 3) value = Component.translatable(key + "." + options[i]);
        else if (i == 4 && options[i] == 0) value = Component.translatable("vharok.look.skin.race");
        else value = Component.literal((i == 4 ? options[i] : options[i] + 1) + "/" + (i == 4 ? Looks.COUNT[i] - 1 : Looks.COUNT[i]));
        return Component.translatable(key, value);
    }

    private void send() {
        StringBuilder b = new StringBuilder("look:");
        for (int i = 0; i < options.length; i++) b.append(i == 0 ? "" : ",").append(options[i]);
        ClientPacketDistributor.sendToServer(new Net.Action(b.toString()));
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        // sem desfoque: o personagem precisa aparecer
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(font, title, 87, 16, 0xFFFFD27F);
    }

    @Override
    public void removed() {
        if (before != null) Minecraft.getInstance().options.setCameraType(before);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
