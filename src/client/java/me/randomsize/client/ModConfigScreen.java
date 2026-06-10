package me.randomsize.client;

import me.randomsize.ModConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ModConfigScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget minField;
    private TextFieldWidget maxField;

    public ModConfigScreen(Screen parent) {
        super(Text.translatable("config.randomsize.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;

        // Input field for the minimum player scale
        this.minField = new TextFieldWidget(this.textRenderer, centerX - 50, 80, 100, 20, Text.literal("Min Size"));
        this.minField.setText(String.valueOf(ModConfig.minSize));
        this.addDrawableChild(this.minField);

        // Input field for the maximum player scale
        this.maxField = new TextFieldWidget(this.textRenderer, centerX - 50, 140, 100, 20, Text.literal("Max Size"));
        this.maxField.setText(String.valueOf(ModConfig.maxSize));
        this.addDrawableChild(this.maxField);

        // Save & Close button
        this.addDrawableChild(ButtonWidget.builder(Text.translatable("config.randomsize.save"), button -> {
            try {
                ModConfig.minSize = Double.parseDouble(this.minField.getText());
                ModConfig.maxSize = Double.parseDouble(this.maxField.getText());
                ModConfig.save();
            } catch (NumberFormatException e) {
                // Ignore invalid numeric input to prevent crashes
            }
            this.client.setScreen(this.parent);
        }).dimensions(centerX - 75, 190, 150, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Render the default dark background tint behind the screen
        context.fill(0, 0, this.width, this.height, 0x80000000);

        // Render standard widgets (buttons and text fields)
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;

        // Render the configuration screen title
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 20, 0xFFFFFFFF);

        // Define localized text labels for the input boxes
        Text minLabel = Text.translatable("config.randomsize.min_size");
        Text maxLabel = Text.translatable("config.randomsize.max_size");

        // Align and center labels to the left of the corresponding text fields
        int minLabelX = (centerX - 50) - this.textRenderer.getWidth(minLabel) - 6;
        int minLabelY = this.minField.getY() + (this.minField.getHeight() - 8) / 2;

        int maxLabelX = (centerX - 50) - this.textRenderer.getWidth(maxLabel) - 6;
        int maxLabelY = this.maxField.getY() + (this.maxField.getHeight() - 8) / 2;

        // Draw labels with text shadow using fully opaque white (ARGB)
        context.drawTextWithShadow(this.textRenderer, minLabel, minLabelX, minLabelY, 0xFFFFFFFF);
        context.drawTextWithShadow(this.textRenderer, maxLabel, maxLabelX, maxLabelY, 0xFFFFFFFF);
    }

    @Override
    public void close() {
        this.client.setScreen(this.parent);
    }
}