package com.luckypenny;

import java.lang.reflect.Field;
import java.util.Collections;
import net.runelite.api.ChatLineBuffer;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.MessageNode;
import net.runelite.api.events.ChatMessage;
import net.runelite.client.callback.ClientThread;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class LuckyPennyPluginTest
{
    // Wording verified against the installed Lucky Penny tracker's pattern.
    private static final String MESSAGE = "<col=ff0000>Ghommal's luck saves a charge on your toxic blowpipe.</col>";
    private Client client;
    private ClientThread thread;
    private ChatLineBuffer buffer;
    private MessageNode original;
    private MessageNode replacement;
    private LuckyPennyPlugin plugin;

    @Before
    public void setUp() throws Exception
    {
        client = mock(Client.class);
        thread = mock(ClientThread.class);
        buffer = mock(ChatLineBuffer.class);
        original = mock(MessageNode.class);
        replacement = mock(MessageNode.class);
        plugin = new LuckyPennyPlugin();
        inject("client", client);
        inject("clientThread", thread);
        when(original.getId()).thenReturn(42);
        when(original.getValue()).thenReturn(MESSAGE);
        when(buffer.getLines()).thenReturn(new MessageNode[]{original});
        when(client.getChatLineMap()).thenReturn(Collections.singletonMap(ChatMessageType.SPAM.getType(), buffer));
        when(client.addChatMessage(any(), anyString(), anyString(), any(), anyBoolean())).thenReturn(replacement);
        plugin.startUp();
    }

    private void inject(String name, Object value) throws Exception
    {
        Field field = LuckyPennyPlugin.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(plugin, value);
    }

    private ChatMessage event(ChatMessageType type)
    {
        return new ChatMessage(original, type, "", MESSAGE, null, 1234);
    }

    private Runnable pending()
    {
        ArgumentCaptor<Runnable> callback = ArgumentCaptor.forClass(Runnable.class);
        verify(thread).invokeLater(callback.capture());
        return callback.getValue();
    }

    @Test
    public void preservesTextAndTimestampAndRemovesDuplicate()
    {
        plugin.onChatMessage(event(ChatMessageType.SPAM));
        verifyNoInteractions(replacement);
        pending().run();
        verify(client).addChatMessage(ChatMessageType.GAMEMESSAGE, "", MESSAGE, null, false);
        verify(replacement).setTimestamp(1234);
        verify(buffer).removeMessageNode(original);
        verify(client).refreshChat();
    }

    @Test
    public void neverDuplicatesNormalMessagesOrPlayerChat()
    {
        for (ChatMessageType type : ChatMessageType.values())
        {
            if (type != ChatMessageType.SPAM)
            {
                plugin.onChatMessage(event(type));
            }
        }
        verifyNoInteractions(thread, client);
    }

    @Test
    public void ignoresUnrelatedSpam()
    {
        ChatMessage event = event(ChatMessageType.SPAM);
        event.setMessage("Your weapon has run out of charges.");
        plugin.onChatMessage(event);
        verifyNoInteractions(thread, client);
    }

    @Test
    public void cancelledWhenDisabledAndReenabled() throws Exception
    {
        plugin.onChatMessage(event(ChatMessageType.SPAM));
        plugin.shutDown();
        plugin.startUp();
        pending().run();
        verifyNoInteractions(client);
    }

    @Test
    public void skipsReusedNodes()
    {
        plugin.onChatMessage(event(ChatMessageType.SPAM));
        when(original.getId()).thenReturn(43);
        pending().run();
        verify(client, never()).addChatMessage(any(), anyString(), anyString(), any(), anyBoolean());
        verify(buffer, never()).removeMessageNode(any());
    }

    @Test
    public void skipsClearedChat()
    {
        plugin.onChatMessage(event(ChatMessageType.SPAM));
        when(buffer.getLines()).thenReturn(new MessageNode[0]);
        pending().run();
        verify(client, never()).addChatMessage(any(), anyString(), anyString(), any(), anyBoolean());
    }

    @Test
    public void matchesOnlyPennyChargeSavingText()
    {
        assertTrue(LuckyPennyPlugin.isPennySave(MESSAGE));
        assertTrue(LuckyPennyPlugin.isPennySave("Ghommal's luck saves a charge on your scythe of vitur."));
        assertTrue(LuckyPennyPlugin.isPennySave("GHOMMAL'S LUCK SAVES A CHARGE ON YOUR amulet of blood fury."));
        assertFalse(LuckyPennyPlugin.isPennySave("Ghommal's luck saves a charge on your ."));
        assertFalse(LuckyPennyPlugin.isPennySave(null));
        assertFalse(LuckyPennyPlugin.isPennySave("You consume Ghommal's lucky penny."));
        assertFalse(LuckyPennyPlugin.isPennySave("Your celestial signet saves a charge."));
        assertFalse(LuckyPennyPlugin.isPennySave("Your weapon has 100 charges."));
    }
}
