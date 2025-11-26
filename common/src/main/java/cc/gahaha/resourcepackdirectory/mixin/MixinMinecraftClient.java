package cc.gahaha.resourcepackdirectory.mixin;

import cc.gahaha.resourcepackdirectory.config.ConfigManager;
import cc.gahaha.resourcepackdirectory.event.PathChangeEvent;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.resource.DefaultClientResourcePackProvider;
import net.minecraft.client.resource.server.ServerResourcePackLoader;
import net.minecraft.resource.*;
import net.minecraft.util.path.SymlinkFinder;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import java.io.File;
import java.nio.file.Path;

@Mixin(MinecraftClient.class)
public class MixinMinecraftClient {

    @Mutable
    @Shadow
    @Final
    private Path resourcePackDir;

    @Final
    @Shadow
    private ServerResourcePackLoader serverResourcePackLoader;

    @Final
    @Shadow
    private SymlinkFinder symlinkFinder;

    @Mutable
    @Shadow
    @Final
    private ResourcePackManager resourcePackManager;

    @Shadow
    @Final
    public GameOptions options;
    @Unique
    private DefaultClientResourcePackProvider defaultClientResourcePackProvider;


    @Redirect(method = "<init>(Lnet/minecraft/client/RunArgs;)V", at = @At(value = "INVOKE", target = "Ljava/io/File;toPath()Ljava/nio/file/Path;", ordinal = 0))
    private Path rpd(File instance) {
        PathChangeEvent.setModifier(this::setResourcePackDirectory);
        return Path.of(ConfigManager.getResourcepackdirectory());
    }

    @Redirect(method = "<init>(Lnet/minecraft/client/RunArgs;)V", at = @At(value = "NEW", target = "net/minecraft/client/resource/DefaultClientResourcePackProvider"))
    private DefaultClientResourcePackProvider dcrpp(Path assetsPath, SymlinkFinder symlinkFinder) {
        this.defaultClientResourcePackProvider = new DefaultClientResourcePackProvider(assetsPath, symlinkFinder);
        return this.defaultClientResourcePackProvider;
    }

    @Unique
    private void setResourcePackDirectory(Path p) {
        resourcePackDir = p;
        ResourcePackProvider resourcePackProvider = new FileResourcePackProvider(this.resourcePackDir, ResourceType.CLIENT_RESOURCES, ResourcePackSource.NONE, this.symlinkFinder);
        this.resourcePackManager = new ResourcePackManager(new ResourcePackProvider[]{defaultClientResourcePackProvider, this.serverResourcePackLoader.getPassthroughPackProvider(), resourcePackProvider});
        this.options.refreshResourcePacks(this.resourcePackManager);
    }
}
