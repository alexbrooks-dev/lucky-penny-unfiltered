package com.luckypenny;

import java.lang.reflect.Method;
import java.util.Properties;
import net.runelite.client.RuneLite;
import net.runelite.client.RuneLiteProperties;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class LuckyPennyPluginLauncher
{
    public static void main(String[] args) throws Exception
    {
        // Development-only title; never included in the distributed plugin JAR.
        Method properties = RuneLiteProperties.class.getDeclaredMethod("getProperties");
        properties.setAccessible(true);
        ((Properties) properties.invoke(null)).setProperty("runelite.title", "Game Chat Filter Exceptions TEST");
        ExternalPluginManager.loadBuiltin(LuckyPennyPlugin.class);
        RuneLite.main(args);
    }
}
