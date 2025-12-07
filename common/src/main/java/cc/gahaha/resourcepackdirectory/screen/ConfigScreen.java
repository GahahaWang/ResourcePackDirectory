package cc.gahaha.resourcepackdirectory.screen;

import cc.gahaha.resourcepackdirectory.AsyncFileDialogs;
import cc.gahaha.resourcepackdirectory.config.ConfigManager;
import cc.gahaha.resourcepackdirectory.event.PathChangeEvent;
import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EditBoxWidget;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.nio.file.Path;


public class ConfigScreen extends Screen{
    private final Screen parent;
    private static String curPath = ConfigManager.getResourcepackdirectory(), newPath;
    private EditBoxWidget pathTextField;

    public ConfigScreen(Screen parent) {
        super(Text.translatable("resourcepackdirectory.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        // 路徑輸入框 - 使用較寬的尺寸以容納更長的路徑
        this.pathTextField = new EditBoxWidget(
                this.textRenderer,
                this.width / 2 - 200,
                this.height / 2 - 30,
                400,
                30,
                Text.literal(""),
                Text.translatable("resourcepackdirectory.config.path")
        );

        this.pathTextField.setMaxLength(250); // 最大長度限制
        this.pathTextField.setText(newPath == null ? curPath : newPath);
        this.addDrawableChild(this.pathTextField);

        // 確認按鈕
        ButtonWidget confirmButton = ButtonWidget.builder(
                Text.translatable("resourcepackdirectory.config.confirm"),
                button -> {
                    String inputPath = this.pathTextField.getText().trim();
                    if (!inputPath.isEmpty()) {
                        if(ConfigManager.setResourcepackdirectory(inputPath)) {
                            curPath = inputPath;
                            newPath = inputPath;
                            PathChangeEvent.setPath(Path.of(inputPath));
                        }
                    }
                    this.client.setScreen(this.parent);
                }
        ).position(this.width / 2 - 205, this.height / 2 + 10).size(100, 20).build();
        this.addDrawableChild(confirmButton);

        // 取消按鈕
        ButtonWidget cancelButton = ButtonWidget.builder(
                Text.translatable("resourcepackdirectory.config.cancel"),
                button -> {
                    pathTextField.setText(curPath);
                    newPath = null;
                    this.client.setScreen(this.parent);
                }
        ).position(this.width / 2 - 100, this.height / 2 + 10).size(100, 20).build();
        this.addDrawableChild(cancelButton);


        // 瀏覽按鈕
        ButtonWidget browseButton = ButtonWidget.builder(
                Text.translatable("resourcepackdirectory.config.browse"),
                button -> {
                    try {
                        String s = curPath;
                        File f = Path.of(s).toFile();
                        if(!f.exists() || !f.isDirectory()) s = null;
                        AsyncFileDialogs.openFolderDialog(s).thenAccept(selectedPath -> {
                            LogUtils.getLogger().info("selectedPath {}", selectedPath);
                            if (selectedPath != null && this.client.currentScreen == this ) {
                                newPath = selectedPath;
                                this.pathTextField.setText(selectedPath);
                            }
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
        ).position(this.width / 2 + 5, this.height / 2 + 10).size(100, 20).build();
        this.addDrawableChild(browseButton);

        //重置
        ButtonWidget resetButton = ButtonWidget.builder(
                Text.translatable("resourcepackdirectory.button.reset_folder"),
                button -> {
                    pathTextField.setText(ConfigManager.DEFAULT_PATH);
                    newPath = ConfigManager.DEFAULT_PATH;
                    ConfigManager.reset();
                }
        ).position(this.width / 2 + 110, this.height / 2 + 10).size(100, 20).build();
        this.addDrawableChild(resetButton);
    }

    @Override
    public void render(@NotNull DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        // 標題
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                this.height / 2 - 60,
                0xFFFFFF
        );

        // 說明文字
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.translatable("resourcepackdirectory.config.description"),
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
