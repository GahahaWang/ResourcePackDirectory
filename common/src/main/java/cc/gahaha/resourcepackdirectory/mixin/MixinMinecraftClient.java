package cc.gahaha.resourcepackdirectory.mixin;

import cc.gahaha.resourcepackdirectory.extend.ExtendFileResourcePackProvider;
import cc.gahaha.resourcepackdirectory.config.ConfigManager;
import cc.gahaha.resourcepackdirectory.event.PathChangeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.File;
import java.nio.file.Path;
import java.util.Set;


@Mixin(Minecraft.class)
public class MixinMinecraftClient {

    @Mutable
    @Shadow
    @Final
    private Path resourcePackDirectory;

    @Final
    @Shadow
    private DownloadedPackSource downloadedPackSource;

    @Final
    @Shadow
    private DirectoryValidator directoryValidator;

    @Mutable
    @Shadow
    @Final
    private PackRepository resourcePackRepository;

    @Shadow
    @Final
    public Options options;

    @Unique
    private ClientPackSource defaultClientResourcePackProvider;


    @Redirect(method = "<init>(Lnet/minecraft/client/main/GameConfig;)V", at = @At(value = "INVOKE", target = "Ljava/io/File;toPath()Ljava/nio/file/Path;", ordinal = 0))
    private Path rpd(File instance) {
        PathChangeEvent.setModifier(this::setResourcePackDirectory);
        return Path.of(ConfigManager.getResourcepackdirectory());
    }

    @Redirect(method = "<init>(Lnet/minecraft/client/main/GameConfig;)V", at = @At(value = "NEW", target = "net/minecraft/client/resources/ClientPackSource"))
    private ClientPackSource dcrpp(Path assetsPath, DirectoryValidator symlinkFinder) {
        this.defaultClientResourcePackProvider = new ClientPackSource(assetsPath, symlinkFinder);
        return this.defaultClientResourcePackProvider;
    }

    @Redirect(method = "<init>(Lnet/minecraft/client/main/GameConfig;)V", at = @At(value = "NEW", target = "net/minecraft/server/packs/repository/FolderRepositorySource"))
    private FolderRepositorySource frpp(Path folder, PackType packType, PackSource packSource, DirectoryValidator validator) {
        return new ExtendFileResourcePackProvider(folder, packType, packSource, directoryValidator);
    }

    @Unique
    private void setResourcePackDirectory(Path p) {
        resourcePackDirectory = p;
        RepositorySource resourcePackProvider = new ExtendFileResourcePackProvider(this.resourcePackDirectory, PackType.CLIENT_RESOURCES, PackSource.DEFAULT, this.directoryValidator);
        
        // Get current providers from the existing ResourcePackManager to preserve all dynamically added providers
        // This is important for NeoForge's "Mod Resources" pack and other providers added after initialization
        Set<RepositorySource> currentProviders = ((ResourcePackManagerAccessor) this.resourcePackRepository).getProviders();
        RepositorySource[] updatedProviders = currentProviders.stream()
                .map(provider -> provider instanceof ExtendFileResourcePackProvider ? resourcePackProvider : provider)
                .toArray(RepositorySource[]::new);

        this.resourcePackRepository = new PackRepository(updatedProviders);
        this.options.updateResourcePacks(this.resourcePackRepository);
    }
}
