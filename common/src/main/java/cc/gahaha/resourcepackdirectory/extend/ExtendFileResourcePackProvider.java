package cc.gahaha.resourcepackdirectory.extend;

import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.level.validation.DirectoryValidator;

import java.nio.file.Path;

public class ExtendFileResourcePackProvider extends FolderRepositorySource {

    public ExtendFileResourcePackProvider(Path folder, PackType packType, PackSource packSource, DirectoryValidator validator) {
        super(folder, packType, packSource, validator);
    }
}
