package com.gahaha.resourcepackdirectory.mixin;

import com.gahaha.resourcepackdirectory.Constants;
import com.gahaha.resourcepackdirectory.config.ConfigManager;
import com.gahaha.resourcepackdirectory.event.PathChangeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.client.resources.server.DownloadedPackSource;
import net.minecraft.client.resources.server.ServerPackManager;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.VanillaPackResources;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.world.level.validation.DirectoryValidator;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.nio.file.Path;

@Mixin(Minecraft.class)
public class MixinMinecraft {

    @Inject(at = @At("TAIL"), method = "<init>")
    private void init(CallbackInfo info) {
        Constants.LOG.info("This line is printed by the ResourcePackDirectory common mixin!");
        Constants.LOG.info("MC Version: {}", Minecraft.getInstance().getVersionType());
    }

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
        //ConfigManager.Config.d4 = instance.toPath().toString();
        PathChangeEvent.setModifier(this::setResourcePackDirectory);
        return Path.of(ConfigManager.getResourcepackdirectory());
    }

    @Redirect(method = "<init>(Lnet/minecraft/client/main/GameConfig;)V", at = @At(value = "NEW", target = "net/minecraft/client/resources/ClientPackSource"))
    private ClientPackSource dcrpp(Path assetsPath, DirectoryValidator symlinkFinder) {
        this.defaultClientResourcePackProvider = new ClientPackSource(assetsPath, symlinkFinder);
        return this.defaultClientResourcePackProvider;
    }

    @Unique
    private void setResourcePackDirectory(Path p) {
        resourcePackDirectory = p;
        RepositorySource resourcePackProvider = new FolderRepositorySource(this.resourcePackDirectory, PackType.CLIENT_RESOURCES, PackSource.DEFAULT, this.directoryValidator);
        this.resourcePackRepository = new PackRepository(new RepositorySource[]{defaultClientResourcePackProvider, this.downloadedPackSource.createRepositorySource(), resourcePackProvider});
        this.options.updateResourcePacks(this.resourcePackRepository);
    }
}
