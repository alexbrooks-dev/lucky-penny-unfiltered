# Game Chat Filter Exceptions

Keep OSRS **Game → Filtered** enabled while choosing which lucky-penny saves
and Slayer bracelet activation messages stay visible. Previously named
**Lucky Penny Unfiltered**.

## Usage

Enable **Game Chat Filter Exceptions** and leave Game chat on **Filtered**.
Choose the messages to show in the plugin's settings:

| Setting | Default | Shows |
| --- | --- | --- |
| Lucky penny saves | On | Ghommal's lucky-penny charge saves |
| Slaughter bracelet procs | Off | Activations that prevent Slayer task progress |
| Expeditious bracelet procs | Off | Activations that grant extra Slayer task progress |

Each option works independently. Bracelet-break messages already appear with
filtered chat and do not need an exception.

The plugin preserves the text and timestamp and removes the filtered original,
so switching Game chat to All does not reveal a duplicate. It does not emit a
second chat event, allowing charge trackers to count each save once.

## Scope

- Matches lucky-penny saves and the selected slaughter/expeditious proc messages.
- Does not match bracelet charge checks or bracelet-break messages.
- Leaves player chat and unrelated game messages unchanged.
- Handles new messages received while enabled; it does not recover old messages.
- Game chat Off and other plugins that hide or collapse messages still apply.
- Does not track savings, send desktop notifications, or infer unreported saves.

## Installation

The renamed version and bracelet options require approval of the Plugin Hub
update before they become available in the normal client. Until then, the Hub
release remains listed under **Lucky Penny Unfiltered**.

1. Open RuneLite normally, including through the Jagex Launcher.
2. Open the plugin settings and select **Plugin Hub**.
3. Search for **Game Chat Filter Exceptions** (or **Lucky Penny Unfiltered**
   while the update is pending) and click **Install**.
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

Use `gradlew.bat` on Windows. The development client is titled **Game Chat Filter Exceptions TEST**.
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
- Automated tests cover message preservation, duplicate removal, channel
  restrictions, independent settings, excluded bracelet messages, disabled-plugin
  callbacks, and cleared/reused nodes.
- In-game testing on September 9, 2026 confirmed the charge-saving notification
  appeared with Game chat set to Filtered.

The new bracelet options still need in-game validation. To smoke-test changes,
trigger each proc with its option on and off while Game chat is Filtered, verify
other spam stays hidden, and switch to All to check for duplicates. Also test with the
chat plugins you normally use.

## Implementation

The plugin listens for matching `ChatMessageType.SPAM` events. After the current
event finishes, it adds the original text as a `GAMEMESSAGE` without reposting the
event, preserves the timestamp, removes the original message node, and refreshes
chat. Deferred callbacks check plugin lifecycle and node identity before changing
chat history.

Built using the [RuneLite example plugin](https://github.com/runelite/example-plugin)
and public [RuneLite APIs](https://github.com/runelite/runelite).
