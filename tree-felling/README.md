# Tree Felling

Tap sneak 5 times quickly while holding an axe: for 30 seconds, breaking one log brings the whole tree down.

## How to use it

1. Hold an axe.
2. Tap sneak (Shift) 5 times, each tap within half a second of the last. A ring around the crosshair appears on the second tap and fills one fifth per tap.
3. The ring flashes white, then stays armed for 30 seconds and drains as time runs out.
4. Break any log of a tree with an axe. Every log of that tree breaks and drops. Keep going: every tree you chop while the ring is up falls the same way.

Without an armed ring, logs break one at a time as usual.

| Ring | Meaning |
|------|---------|
| Hidden | Nothing charged. |
| White, filling | Charging: 2 to 4 taps so far. A single tap shows nothing, so a normal sneak stays quiet. A pause of more than half a second empties it. |
| Green | Armed, more than 15 s left. |
| Yellow | Armed, 15 to 5 s left. |
| Red | Armed, last 5 s. |

Rules:

- Taps only count with an axe in your main hand. A tap with anything else empties the ring. Normal sneaking (holding Shift) never charges it.
- Tapping 5 times again while armed restarts the 30 s, and the ring flashes again.
- A tap without an axe while armed does not cancel it.
- Breaking a log while armed but holding something other than an axe breaks one log.

## What counts as a tree

- Every log connected to the one you broke, including diagonal connections (acacia and oak branches).
- The logs must touch **natural** leaves. Leaves you place yourself don't count, so a cabin made of placed logs and placed leaves never falls.
- Crimson and warped stems count. Nether wart blocks, warped wart blocks and shroomlights act as their leaves.
- More than 256 connected logs is not treated as a tree: only the one log breaks, and the ring stays armed.

**Known risk:** logs you placed that touch a real tree (a cabin wall against a trunk, a treehouse) are part of that tree and fall with it.

## Your axe

- Each log costs 1 durability, as if you chopped it yourself. Unbreaking, Silk Touch and Fortune work as usual.
- Felling never breaks your axe. It stops when the axe has 1 durability left, and the rest of the tree stays up.
- Logs break nearest first, so the part left standing is the top.
- Creative mode costs no durability.

Leaves are not cleared. They decay on their own, as usual.

## Where it works

Runs on the server. Works in single-player and on any Fabric server with the mod installed. Players who don't have the mod can still fell trees on that server; they just don't see the ring.

## How it works

The server watches your sneak key, counts the taps, and tells your game what the ring should show. When you break a log while armed, the server finds the rest of the tree and breaks each log as if you had chopped it.

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/sequence-dark.png">
  <img alt="Sequence: you tap sneak five times, your game sends the sneak key to the server, the server counts the taps and sends the ring state back so your game draws the ring; then you break a log, the server finds the tree and breaks each log, and the tree falls while the ring stays armed for the next tree." src="docs/sequence-light.png">
</picture>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/flow-dark.png">
  <img alt="When breaking a log fells the whole tree: only if the ring is armed, an axe is in your main hand, and the logs look like a tree (natural leaves touch them, 256 logs or fewer). Otherwise one log breaks like vanilla and the ring stays armed. The axe pays 1 durability per log and felling stops at 1 left." src="docs/flow-light.png">
</picture>

*Diagram sources: [`docs/diagrams/gen.py`](docs/diagrams/gen.py). Edit the labels there when the logic changes, regenerate the HTML, then export to PNG.*

## Code map

| File | Role |
|------|------|
| `src/main/.../Charge.java` | Pure logic: counts sneak taps and the 30 s arm, in server ticks. |
| `src/main/.../TreeFinder.java` | Pure logic: finds a tree's logs, nearest first; checks for natural leaves and the 256-log cap. |
| `src/main/.../TreeFellingMod.java` | Server: reads each player's sneak key every tick, fells the tree when an armed log breaks, sends the ring state. |
| `src/main/.../ChargePayload.java` | Server-to-client message: taps so far, or ticks left while armed. |
| `src/client/.../TreeFellingClient.java` | Draws the ring around the crosshair. |

## Build and test

From the repo root:

```bash
./gradlew :tree-felling:test       # 15 unit tests (tap timing, tree search, leaf rule)
./gradlew :tree-felling:runClient  # launch Minecraft with the mod
./gradlew :tree-felling:build      # jar in tree-felling/build/libs/
```

Install steps are in the [root README](../README.md#install-single-player).
