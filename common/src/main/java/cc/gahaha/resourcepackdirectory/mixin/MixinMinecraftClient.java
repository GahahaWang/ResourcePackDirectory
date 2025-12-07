package cc.gahaha.resourcepackdirectory.mixin;

import cc.gahaha.resourcepackdirectory.Extends.ExtendFileResourcePackProvider;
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
import java.util.Set;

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

    @Redirect(method = "<init>(Lnet/minecraft/client/RunArgs;)V", at = @At(value = "NEW", target = "net/minecraft/resource/FileResourcePackProvider"))
    private  FileResourcePackProvider frpp(Path packsDir, ResourceType type, ResourcePackSource source, SymlinkFinder symlinkFinder) {
        return new ExtendFileResourcePackProvider(packsDir, type, source, symlinkFinder);
    }

    @Unique
    private void setResourcePackDirectory(Path p) {
        resourcePackDir = p;
        ResourcePackProvider resourcePackProvider = new ExtendFileResourcePackProvider(this.resourcePackDir, ResourceType.CLIENT_RESOURCES, ResourcePackSource.NONE, this.symlinkFinder);
        
        // Get current providers from the existing ResourcePackManager to preserve all dynamically added providers
        // This is important for NeoForge's "Mod Resources" pack and other providers added after initialization
        Set<ResourcePackProvider> currentProviders = ((ResourcePackManagerAccessor) this.resourcePackManager).getProviders();
        ResourcePackProvider[] updatedProviders = currentProviders.stream()
                .map(provider -> provider instanceof ExtendFileResourcePackProvider ? resourcePackProvider : provider)
                .toArray(ResourcePackProvider[]::new);

        this.resourcePackManager = new ResourcePackManager(updatedProviders);
        this.options.refreshResourcePacks(this.resourcePackManager);
    }
}
