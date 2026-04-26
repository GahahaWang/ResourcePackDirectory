package cc.gahaha.resourcepackdirectory.screen;

import cc.gahaha.resourcepackdirectory.AsyncFileDialogs;
import cc.gahaha.resourcepackdirectory.config.ConfigManager;
import cc.gahaha.resourcepackdirectory.event.PathChangeEvent;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.file.Path;


public class ConfigScreen extends Screen {
    private final Screen parent;
    private static String curPath = ConfigManager.getResourcepackdirectory(), newPath;
    private EditBox pathTextField;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("resourcepackdirectory.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // 路徑輸入框 - 使用較寬的尺寸以容納更長的路徑
        this.pathTextField = new EditBox(
                this.font,
                this.width / 2 - 200,
                this.height / 2 - 20,
                400,
                20,
                Component.translatable("resourcepackdirectory.config.path")
        );

        this.pathTextField.setMaxLength(250); // 最大長度限制
        this.pathTextField.setValue(newPath == null ? curPath : newPath);
        this.addRenderableWidget(this.pathTextField);

        // 確認按鈕
        Button confirmButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.confirm"),
                button -> {
                    String inputPath = this.pathTextField.getValue().trim();
                    if (!inputPath.isEmpty()) {
                        if(ConfigManager.setResourcepackdirectory(inputPath)) {
                            curPath = inputPath;
                            newPath = inputPath;
                            PathChangeEvent.setPath(Path.of(inputPath));
                        }
                    }
                    this.minecraft.setScreen(this.parent);
                }
        ).pos(this.width / 2 - 205, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(confirmButton);

        // 取消按鈕
        Button cancelButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.cancel"),
                button -> {
                    pathTextField.setValue(curPath);
                    newPath = null;
                    this.minecraft.setScreen(this.parent);
                }
        ).pos(this.width / 2 - 100, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(cancelButton);


        // 瀏覽按鈕
        Button browseButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.browse"),
                button -> {
                    try {
                        String s = curPath;
                        File f = Path.of(s).toFile();
                        if(!f.exists() || !f.isDirectory()) s = null;
                        AsyncFileDialogs.openFolderDialog(s).thenAccept(selectedPath -> {
                            LogUtils.getLogger().info("selectedPath {}", selectedPath);
                            this.minecraft.submit(() -> {
                                if (selectedPath != null && this.minecraft.screen == this ) {
                                    newPath = selectedPath;
                                    this.pathTextField.setValue(selectedPath);
                                }
                            });
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        ).pos(this.width / 2 + 5, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(browseButton);

        //重置
        Button resetButton = Button.builder(
                Component.translatable("resourcepackdirectory.button.reset_folder"),
                button -> {
                    pathTextField.setValue(ConfigManager.DEFAULT_PATH);
                    newPath = ConfigManager.DEFAULT_PATH;
                    ConfigManager.reset();
                }
        ).pos(this.width / 2 + 110, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(resetButton);
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        // 標題
        context.centeredText(
                this.font,
                this.title,
                this.width / 2,
                this.height / 2 - 60,
                0xFFFFFF
        );

        // 說明文字
        context.centeredText(
                this.font,
                Component.translatable("resourcepackdirectory.config.description"),
                this.width / 2,
                this.height / 2 - 40,
                0xAAAAAA
        );

        this.pathTextField.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.pathTextField.isFocused()) {
            return this.pathTextField.keyPressed(event);
        }
        return super.keyPressed(event);
    }
}
