package cc.gahaha.resourcepackdirectory;

import com.mojang.logging.LogUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Util;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.nfd.NativeFileDialog;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AsyncFileDialogs {

    private static CompletableFuture<String> currentSaveOrOpenFileDialog = null;
    private static final ExecutorService dialogThread = Executors.newSingleThreadExecutor();
    public static boolean hasDialog() {
        return currentSaveOrOpenFileDialog != null;
    }
    private static boolean isInit = false;

    public static CompletableFuture<String> openFolderDialog(String defaultPath) {
        if (hasDialog()) return CompletableFuture.completedFuture(null);

        currentSaveOrOpenFileDialog = new CompletableFuture<>();
        CompletableFuture<String> future = currentSaveOrOpenFileDialog;

        Runnable runnable = () -> {
            if(!isInit) {
                LogUtils.getLogger().warn("Start NFD Init");
                NativeFileDialog.NFD_Init(); isInit = true;
                LogUtils.getLogger().warn("NFD Inited");
            }
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer out = stack.callocPointer(1);

                int result = NativeFileDialog.NFD_PickFolder(out, filter(defaultPath));

                if (result != NativeFileDialog.NFD_OKAY) {
                    LogUtils.getLogger().warn("Not OK");
                    currentSaveOrOpenFileDialog.complete(null);
                    currentSaveOrOpenFileDialog = null;
                } else {
                    LogUtils.getLogger().warn("OK");
                    currentSaveOrOpenFileDialog.complete(out.getStringUTF8(0));
                    currentSaveOrOpenFileDialog = null;
                    NativeFileDialog.NFD_FreePath(out.get(0));
                }
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                if (currentSaveOrOpenFileDialog != null) {
                    currentSaveOrOpenFileDialog.complete(null);
                    currentSaveOrOpenFileDialog = null;
                }
            }
        };

        if (Util.getOperatingSystem() == Util.OperatingSystem.OSX) {
            // MacOS needs dialogs to be run from the main thread
            MinecraftClient.getInstance().submit(runnable);
        } else {
            //MinecraftClient.getInstance().submit(runnable);
            dialogThread.submit(runnable);
        }

        return future;
    }

    public static String filter(CharSequence in) {
        return filterLT20(in.toString()
                .replace("'", "")
                .replace("\"", "")
                .replace("$", "")
                .replace("`", ""));
    }

    public static String filterLT20(CharSequence in) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < in.length(); i++) {
            char c = in.charAt(i);
            if (c >= 32 || c == '\n') builder.append(c);
        }
        return builder.toString();
    }
}
