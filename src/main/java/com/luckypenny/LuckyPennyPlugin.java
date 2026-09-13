package com.luckypenny;

import com.google.inject.Provides;
import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.inject.Inject;
import net.runelite.api.ChatLineBuffer;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.MessageNode;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.Text;

@PluginDescriptor(
    name = "Game Chat Filter Exceptions",
    description = "Show lucky penny saves and optional Slayer bracelet procs while keeping game chat filtered",
    tags = {"ghommal", "lucky", "penny", "charges", "chat", "filtered", "slaughter", "expeditious", "bracelet"}
)
public class LuckyPennyPlugin extends Plugin
{
    private static final Pattern SAVE_MESSAGE = Pattern.compile("^ghommal's luck saves a charge on your .+\\.$");

    @Inject
    private Client client;

    @Inject
    private ClientThread clientThread;

    @Inject
    private LuckyPennyConfig config;

    private boolean active;
    private int generation;

    @Provides
    LuckyPennyConfig provideConfig(ConfigManager configManager)
    {
        return configManager.getConfig(LuckyPennyConfig.class);
    }

    @Override
    protected void startUp()
    {
        active = true;
        generation++;
    }

    @Override
    protected void shutDown()
    {
        active = false;
        generation++;
    }

    static boolean isPennySave(String message)
    {
        if (message == null)
        {
            return false;
        }
        String plain = Text.removeTags(message).toLowerCase(Locale.ROOT);
        return SAVE_MESSAGE.matcher(plain).matches();
    }

    boolean shouldUnfilter(String message)
    {
        if (message == null)
        {
            return false;
        }
        String plain = Text.removeTags(message).toLowerCase(Locale.ROOT);
        return (config.showLuckyPenny() && isPennySave(message))
            || (config.showSlaughter() && plain.startsWith("your bracelet of slaughter prevents your slayer "))
            || (config.showExpeditious() && plain.startsWith("your expeditious bracelet helps you progress your "));
    }

    @Subscribe
    public void onChatMessage(ChatMessage event)
    {
        // Normal game messages are already visible. Restricting this to SPAM also
        // prevents recursion and prevents players from spoofing a notification.
        if (!active || event.getType() != ChatMessageType.SPAM || !shouldUnfilter(event.getMessage()))
        {
            return;
        }

        MessageNode original = event.getMessageNode();
        if (original == null)
        {
            return;
        }
        int id = original.getId();
        String message = event.getMessage();
        String name = event.getName() == null ? "" : event.getName();
        String sender = event.getSender();
        int timestamp = event.getTimestamp();
        int scheduledGeneration = generation;

        // Wait until the current message event has finished for every subscriber.
        clientThread.invokeLater(() ->
        {
            if (!active || generation != scheduledGeneration || !shouldUnfilter(message))
            {
                return;
            }
            ChatLineBuffer buffer = client.getChatLineMap().get(ChatMessageType.SPAM.getType());
            // Nodes may be cleared or reused before this callback runs.
            if (buffer == null || original.getId() != id
                || !message.equals(original.getValue())
                || Arrays.stream(buffer.getLines()).noneMatch(node -> node == original))
            {
                return;
            }
            // Other plugins already received the original event; do not count the
            // same save or bracelet proc again in a tracker.
            MessageNode replacement = client.addChatMessage(ChatMessageType.GAMEMESSAGE, name, message, sender, false);
            replacement.setTimestamp(timestamp);
            buffer.removeMessageNode(original);
            client.refreshChat();
        });
    }
}
