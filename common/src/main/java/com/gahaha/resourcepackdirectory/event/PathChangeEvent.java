package com.gahaha.resourcepackdirectory.event;

import java.nio.file.Path;
import java.util.function.Consumer;

public class PathChangeEvent {

    public static Consumer<Path> resourcePackDir = (path) -> {};

    public static void setModifier(Consumer<Path> func) {
        resourcePackDir = func;
    }

    public static void setPath (Path p) {
        resourcePackDir.accept(p);
    }
}
