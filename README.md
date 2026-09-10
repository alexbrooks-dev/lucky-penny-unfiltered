# Lucky Penny Unfiltered

Keep OSRS **Game → Filtered** enabled while still seeing Ghommal's lucky-penny
charge-saving messages.

## Usage

Enable **Lucky Penny Unfiltered** in RuneLite's plugin list and leave Game chat
on **Filtered**. When Ghommal's luck saves a charge, the original notification
appears in the chatbox. No configuration is needed.

The plugin preserves the text and timestamp and removes the filtered original,
so switching Game chat to All does not reveal a duplicate. It does not emit a
second chat event, allowing charge trackers to count each save once.

## Scope

- Only matches `Ghommal's luck saves a charge on your <item>.` game messages.
- Leaves player chat and unrelated game messages unchanged.
- Handles new messages received while enabled; it does not recover old messages.
- Game chat Off and other plugins that hide or collapse messages still apply.
- Does not track savings, send desktop notifications, or infer unreported saves.

## Installation

1. Open RuneLite normally, including through the Jagex Launcher.
2. Open the plugin settings and select **Plugin Hub**.
3. Search for **Lucky Penny Unfiltered** and click **Install**.
4. Enable the plugin and set OSRS **Game** chat to **Filtered**.

The [Plugin Hub submission](https://github.com/runelite/plugin-hub/pull/16341)
has been merged. If the plugin is not listed yet, restart RuneLite and check again
after the Hub finishes publishing it. The development launcher is not needed for
normal use once the plugin is installed from the Hub.

## Development

Use JDK 11 or newer:

```sh
./gradlew test jar
./gradlew run
```

Use `gradlew.bat` on Windows. The development client is titled **Lucky Penny TEST**.
To explicitly select an existing RuneLite configuration profile:

```sh
./gradlew run -PruneliteProfile="Your profile name"
```

A RuneLite configuration profile is separate from the game character. For Jagex
accounts, follow RuneLite's [official development login guide](https://github.com/runelite/runelite/wiki/Using-Jagex-Accounts).
Never commit the resulting credential file. Remove the temporary credentials and
export setting after the development client has loaded them.

## Validation

- Built against RuneLite 1.12.38 with Java 11.
- Seven automated tests cover message preservation, duplicate removal, channel
  restrictions, message matching, disabled-plugin callbacks, and cleared/reused nodes.
- In-game testing on September 9, 2026 confirmed the charge-saving notification
  appeared with Game chat set to Filtered.

To smoke-test changes, trigger a real save with Game chat Filtered, verify other
spam stays hidden, and switch to All to check for duplicates. Also test with the
chat plugins you normally use.

## Implementation

The plugin listens for matching `ChatMessageType.SPAM` events. After the current
event finishes, it adds the original text as a `GAMEMESSAGE` without reposting the
event, preserves the timestamp, removes the original message node, and refreshes
chat. Deferred callbacks check plugin lifecycle and node identity before changing
chat history.

Built using the [RuneLite example plugin](https://github.com/runelite/example-plugin)
and public [RuneLite APIs](https://github.com/runelite/runelite).
