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
import org.jspecify.annotations.NonNull;

import java.io.File;
import java.nio.file.Path;


public class ConfigScreen extends Screen {
    private static final int COLOR_VALID = EditBox.DEFAULT_TEXT_COLOR;   // EditBox 預設文字色
    private static final int COLOR_INVALID = 0xFFE00000; // 紅色

    private final Screen parent;
    private static String curPath = ConfigManager.getResourcepackdirectory();
    private EditBox pathTextField;
    private static String pendingText;
    private Button confirmButton;
    private boolean pathValid = true;

    public ConfigScreen(Screen parent) {
        super(Component.translatable("resourcepackdirectory.config.title"));
        this.parent = parent;
    }

    /** 檢查字串是否含有不允許出現在路徑中的字元 */
    private static boolean isPathValid(String path) {
        if (path == null || path.trim().isEmpty()) return false;
        File f = Path.of(path).toFile();
        if (!f.exists() || !f.isDirectory()) return false;
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            // 控制字元一律不允許
            if (c < 32) return false;
            // 這些字元在多數檔案系統中不合法
            if (c == '<' || c == '>' || c == '"' || c == '|' || c == '?' || c == '*') return false;
            // 冒號只允許出現在 Windows 磁碟機代號位置（索引 1，例如 C:\）
            if (c == ':' && i != 1) return false;
        }
        return true;
    }

    /** 依目前輸入更新 pathValid、文字顏色與確認按鈕狀態 */
    private void refreshValidation(String text) {
        pendingText = text;
        this.pathValid = isPathValid(text.trim());
        this.pathTextField.setTextColor(this.pathValid ? COLOR_VALID : COLOR_INVALID);
        if (this.confirmButton != null) {
            this.confirmButton.active = this.pathValid;
        }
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
        String initText = pendingText == null ? curPath : pendingText;
        this.pathTextField.setValue(initText);
        this.pathTextField.moveCursorToStart(false);
        // 每次文字改變時檢查並更新顏色與按鈕狀態
        this.pathTextField.setResponder(this::refreshValidation);
        this.addRenderableWidget(this.pathTextField);

        // 確認按鈕
        this.confirmButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.confirm"),
                button -> {
                    // 非法字元 -> 不儲存、不關閉畫面，讓使用者修正
                    if (!this.pathValid) {
                        return;
                    }
                    String inputPath = this.pathTextField.getValue().trim();
                    if (!inputPath.isEmpty()) {
                        if (ConfigManager.setResourcepackdirectory(inputPath)) {
                            curPath = inputPath;
                            PathChangeEvent.setPath(Path.of(inputPath));
                        }
                    }
                    this.onClose();
                }
        ).pos(this.width / 2 - 205, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(this.confirmButton);

        // 取消按鈕
        Button cancelButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.cancel"),
                button -> this.onClose()
        ).pos(this.width / 2 - 100, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(cancelButton);


        // 瀏覽按鈕
        Button browseButton = Button.builder(
                Component.translatable("resourcepackdirectory.config.browse"),
                button -> {
                    try {
                        String s = curPath;
                        File f = Path.of(s).toFile();
                        if (!f.exists() || !f.isDirectory()) s = null;
                        AsyncFileDialogs.openFolderDialog(s).thenAccept(selectedPath -> {
                            LogUtils.getLogger().info("selectedPath {}", selectedPath);
                            this.minecraft.submit(() -> {
                                if (selectedPath != null && this.minecraft.gui.screen() == this) {
                                    this.pathTextField.setValue(selectedPath); // 觸發 responder，顏色與按鈕會同步更新
                                    this.pathTextField.moveCursorToStart(false);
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
                    pathTextField.setValue(ConfigManager.DEFAULT_PATH); // 觸發 responder
                    pathTextField.moveCursorToStart(false);
                    //ConfigManager.reset();
                }
        ).pos(this.width / 2 + 110, this.height / 2 + 10).size(100, 20).build();
        this.addRenderableWidget(resetButton);

        refreshValidation(this.pathTextField.getValue());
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
                0xFFFFFFFF
        );

        // 說明文字
        context.centeredText(
                this.font,
                Component.translatable("resourcepackdirectory.config.description"),
                this.width / 2,
                this.height / 2 - 40,
                0xFFAAAAAA
        );

        this.pathTextField.extractRenderState(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(final @NonNull KeyEvent event) {
        if (this.pathTextField.isFocused()) {
            this.pathTextField.keyPressed(event);
            if(event.isEscape()) {
                this.pathTextField.setFocused(false);
            }
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose(){
        pendingText = null;
        this.minecraft.gui.setScreen(this.parent);
    }
}
