package com.luckypenny;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup("luckypennyunfiltered")
public interface LuckyPennyConfig extends Config
{
    @ConfigItem(
        keyName = "showLuckyPenny",
        name = "Lucky penny saves",
        description = "Show Ghommal's lucky-penny charge saves with Game chat filtered",
        position = 0
    )
    default boolean showLuckyPenny()
    {
        return true;
    }

    @ConfigItem(
        keyName = "showSlaughter",
        name = "Slaughter bracelet procs",
        description = "Show when a bracelet of slaughter prevents Slayer task progress",
        position = 1
    )
    default boolean showSlaughter()
    {
        return false;
    }

    @ConfigItem(
        keyName = "showExpeditious",
        name = "Expeditious bracelet procs",
        description = "Show when an expeditious bracelet grants extra Slayer task progress",
        position = 2
    )
    default boolean showExpeditious()
    {
        return false;
    }
}
