package cc.gahaha.resourcepackdirectory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ResourcePackDirectory {

    public static final String MOD_ID = "resourcepackdirectory";
    public static final String MOD_NAME = "ResourcePackDirectory";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    public static void init() {
        CommonClass.init();
    }
}
