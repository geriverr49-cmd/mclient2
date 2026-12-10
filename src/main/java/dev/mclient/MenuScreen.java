package dev.mclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.awt.Color;

public class MenuScreen extends Screen {
    private String currentCategory = "Combat";

    public MenuScreen() {
        super(Text.literal("MClient - Meteor Menu"));
    }

    @Override
    protected void init() {
        this.clearChildren();
        int leftX = 20;
        int rightX = 130;
        int startY = 40;

        addCategoryButton("Combat", leftX, startY);
        addCategoryButton("Movement", leftX, startY + 25);
        addCategoryButton("Render", leftX, startY + 50);
        addCategoryButton("Player", leftX, startY + 75);

        if (currentCategory.equals("Combat")) {
            addModuleButton("KillAura", MClient.killaura, rightX, startY, () -> {
                MClient.killaura = !MClient.killaura;
                init();
            });
            addSettingButton("Menzil: " + MClient.killauraRange, rightX, startY + 25, 
                () -> { MClient.killauraRange = Math.max(3.0f, MClient.killauraRange - 0.5f); init(); },
                () -> { MClient.killauraRange = Math.min(6.0f, MClient.killauraRange + 0.5f); init(); });
            addSettingButton("Hiz (CPS): " + MClient.killauraCps, rightX, startY + 50,
                () -> { MClient.killauraCps = Math.max(1, MClient.killauraCps - 1); init(); },
                () -> { MClient.killauraCps = Math.min(20, MClient.killauraCps + 1); init(); });

        } else if (currentCategory.equals("Movement")) {
            addModuleButton("Fly", MClient.fly, rightX, startY, () -> {
                MClient.fly = !MClient.fly;
                init();
            });
            addSettingButton("Yatay Hiz: " + String.format("%.1f", MClient.flySpeed), rightX, startY + 25,
                () -> { MClient.flySpeed = Math.max(0.1, MClient.flySpeed - 0.1); init(); },
                () -> { MClient.flySpeed = Math.min(3.0, MClient.flySpeed + 0.1); init(); });
            addSettingButton("Dikey Hiz: " + String.format("%.1f", MClient.flyVertSpeed), rightX, startY + 50,
                () -> { MClient.flyVertSpeed = Math.max(0.1, MClient.flyVertSpeed - 0.1); init(); },
                () -> { MClient.flyVertSpeed = Math.min(3.0, MClient.flyVertSpeed + 0.1); init(); });
            
            addModuleButton("Sprint", MClient.sprint, rightX, startY + 75, () -> {
                MClient.sprint = !MClient.sprint;
                init();
            });

        } else if (currentCategory.equals("Render")) {
            addModuleButton("Xray", MClient.xray, rightX, startY, () -> {
                MClient.xray = !MClient.xray;
                if (MClient.minecraft.world != null) MClient.minecraft.worldRenderer.reload();
                init();
            });
            addModuleButton("Fullbright", MClient.bright, rightX, startY + 25, () -> {
                MClient.bright = !MClient.bright;
                init();
            });
        }

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Kapat (ESC)"), button -> this.close())
            .dimensions(this.width - 120, this.height - 30, 100, 20).build());
    }

    private void addCategoryButton(String name, int x, int y) {
        boolean isSelected = currentCategory.equals(name);
        Text text = Text.literal(name).styled(style -> style.withColor(isSelected ? 0x00FF00 : 0xAAAAAA));
        this.addDrawableChild(ButtonWidget.builder(text, button -> {
            currentCategory = name;
            init();
        }).dimensions(x, y, 100, 20).build());
    }

    private void addModuleButton(String name, boolean isEnabled, int x, int y, Runnable onClick) {
        Text text = Text.literal(name + ": " + (isEnabled ? "AÇIK" : "KAPALI"))
            .styled(style -> style.withColor(isEnabled ? 0x00FF00 : 0xFF5555));
        this.addDrawableChild(ButtonWidget.builder(text, button -> onClick.run())
            .dimensions(x, y, 180, 20).build());
    }

    private void addSettingButton(String name, int x, int y, Runnable onMinus, Runnable onPlus) {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("-"), b -> onMinus.run())
            .dimensions(x + 120, y, 20, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> {})
            .dimensions(x, y, 115, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("+"), b -> onPlus.run())
            .dimensions(x + 145, y, 20, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, new Color(20, 20, 20, 200).getRGB());
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 15, 0xFFFFFF);
        context.fill(125, 30, 126, this.height - 40, 0xFF555555);
        super.render(context, mouseX, mouseY, delta);
    }
}
