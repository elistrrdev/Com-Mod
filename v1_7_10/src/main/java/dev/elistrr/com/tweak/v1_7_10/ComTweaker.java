package dev.elistrr.com.tweak.v1_7_10;

import net.minecraft.launchwrapper.ITweaker;
import net.minecraft.launchwrapper.LaunchClassLoader;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ComTweaker implements ITweaker {
    private final List<String> launchArgs = new ArrayList<String>();

    @Override
    public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile) {
        if (args != null) {
            launchArgs.addAll(args);
        }
        addArgIfMissing("--version", profile);
        if (gameDir != null) {
            addArgIfMissing("--gameDir", gameDir.getAbsolutePath());
        }
        if (assetsDir != null) {
            addArgIfMissing("--assetsDir", assetsDir.getAbsolutePath());
        }
    }

    @Override
    public void injectIntoClassLoader(LaunchClassLoader classLoader) {
        classLoader.addClassLoaderExclusion("net.java.games.");
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.com.1_7_10.json");
        MixinEnvironment.getDefaultEnvironment().setSide(MixinEnvironment.Side.CLIENT);
    }

    @Override
    public String getLaunchTarget() {
        return "net.minecraft.client.main.Main";
    }

    @Override
    public String[] getLaunchArguments() {
        return launchArgs.toArray(new String[0]);
    }

    private void addArgIfMissing(String key, String value) {
        if (value == null || launchArgs.contains(key)) {
            return;
        }
        launchArgs.add(key);
        launchArgs.add(value);
    }
}