package cc.gahaha.resourcepackdirectory.Extends;

import net.minecraft.resource.FileResourcePackProvider;
import net.minecraft.resource.ResourcePackSource;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.path.SymlinkFinder;

import java.nio.file.Path;

public class ExtendFileResourcePackProvider extends FileResourcePackProvider {

    public ExtendFileResourcePackProvider(Path packsDir, ResourceType type, ResourcePackSource source, SymlinkFinder symlinkFinder) {
        super(packsDir, type, source, symlinkFinder);
    }
}
