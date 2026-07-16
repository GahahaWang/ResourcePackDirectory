package cc.gahaha.resourcepackdirectory;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Util;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.nfd.NativeFileDialog;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class AsyncFileDialogs {

    private static final AtomicBoolean dialogOpen = new AtomicBoolean(false);
    private static volatile boolean isInit = false;

    private static final ExecutorService dialogThread = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "NFD-Dialog-Thread");
        t.setDaemon(true);
        return t;
    });

    public static CompletableFuture<String> openFolderDialog(String defaultPath) {
        // 原子上鎖：只有從 false -> true 成功的那條執行緒能繼續，其餘直接返回
        if (!dialogOpen.compareAndSet(false, true)) {
            return CompletableFuture.completedFuture(null);
        }

        CompletableFuture<String> future = new CompletableFuture<>();

        Runnable runnable = () -> {
            String resultPath = null;
            try {
                if (!isInit) {
                    LogUtils.getLogger().warn("Start NFD Init");
                    NativeFileDialog.NFD_Init();
                    isInit = true;
                    LogUtils.getLogger().warn("NFD Inited");
                }

                try (MemoryStack stack = MemoryStack.stackPush()) {
                    PointerBuffer out = stack.callocPointer(1);

                    int result = NativeFileDialog.NFD_PickFolder(out, filter(defaultPath));

                    if (result != NativeFileDialog.NFD_OKAY) {
                        LogUtils.getLogger().warn("Not OK");
                    } else {
                        LogUtils.getLogger().warn("OK");
                        resultPath = out.getStringUTF8(0);
                        NativeFileDialog.NFD_FreePath(out.get(0));
                    }
                }
            } catch (Throwable t) {
                t.printStackTrace();
            } finally {
                dialogOpen.set(false);   // 解鎖
                future.complete(resultPath);
            }
        };

        if (Util.getPlatform() == Util.OS.OSX) {
            // MacOS needs dialogs to be run from the main thread
            Minecraft.getInstance().submit(runnable);
        } else {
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
