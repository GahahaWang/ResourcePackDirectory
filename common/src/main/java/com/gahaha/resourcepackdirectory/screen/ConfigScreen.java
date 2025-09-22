package com.gahaha.resourcepackdirectory.screen;

import com.gahaha.resourcepackdirectory.config.ConfigManager;
import com.gahaha.resourcepackdirectory.event.PathChangeEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.nio.file.Path;
import static com.gahaha.resourcepackdirectory.config.ConfigManager.Config.resourcepackdirectory;

public class ConfigScreen extends Screen{
    private final @Nullable Screen parent;
    private static String curPath = resourcepackdirectory, newPath;
    private EditBox pathTextField;

    public ConfigScreen(@Nullable Screen parent) {
        super(Component.translatable("resourcepackdirectory.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // 路徑輸入框
        this.pathTextField = new EditBox(
                this.font,
                this.width / 2 - 150,
                this.height / 2 - 20,
                300,
                20,

                Component.translatable("resourcepackdirectory.config.path")
        );

        this.pathTextField.setMaxLength(200);
        this.pathTextField.setValue(curPath);
        this.addRenderableWidget(this.pathTextField);

        // 確認按鈕
        Button confirmButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.confirm"),
                button -> {
                    if (newPath != null && !newPath.isEmpty()) {
                        if(ConfigManager.setResourcepackdirectory(newPath)) {
                            curPath = newPath;
                            PathChangeEvent.setPath(Path.of(newPath));
                        }
                    }
                    this.minecraft.setScreen(this.parent);
                }
        ).pos(this.width / 2 - 155, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(confirmButton);

        // 取消按鈕
        Button cancelButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.cancel"),
                button -> {
                    pathTextField.setValue(curPath);
                    this.minecraft.setScreen(this.parent);
                }
        ).pos(this.width / 2 - 50, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(cancelButton);


        // 瀏覽按鈕
        Button browseButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.browse"),
                button -> {
                    try {
                        newPath = TinyFileDialogs.tinyfd_selectFolderDialog("Select New ResourePack Directory", curPath);
                        if (newPath != null) {
                            this.pathTextField.setValue(newPath);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        ).pos(this.width / 2 + 55, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(browseButton);

        //重置
        Button resetButton = Button.builder(
                Component.translatable("resourcepackdirectory.button.reset_folder"),
                button -> {
                    pathTextField.setValue(ConfigManager.d4);
                    newPath = ConfigManager.d4;
                    ConfigManager.reset();
                }
        ).pos(this.width / 2 - 155, this.height / 2 + 35).size(100, 20).build();

        this.addRenderableWidget(resetButton);
    }

    @Override
    public void render(@NotNull GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        // 標題
        context.drawCenteredString(
                this.font,
                this.title,
                this.width / 2,
                this.height / 2 - 60,
                0xFFFFFF
        );

        // 說明文字
        context.drawCenteredString(
                this.font,
                Component.translatable("resourcepackdirectory.config.description"),
                this.width / 2,
                this.height / 2 - 40,
                0xAAAAAA
        );

        this.pathTextField.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.pathTextField.isFocused()) {
            return this.pathTextField.keyPressed(keyCode, scanCode, modifiers);
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
