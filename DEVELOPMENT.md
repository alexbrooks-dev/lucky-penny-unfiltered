# Development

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
