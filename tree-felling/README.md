# Tree Felling

Tap sneak 5 times quickly while holding an axe, then break one log: the whole tree comes down.

## How to use it

1. Hold an axe.
2. Tap sneak (Shift) 5 times, each tap within half a second of the last. A ring around the crosshair fills one fifth per tap.
3. The ring is now armed for 30 seconds and drains as time runs out.
4. Break any log of a tree with an axe. Every log of that tree breaks and drops, and the ring disappears.

Without an armed ring, logs break one at a time as usual.

| Ring | Meaning |
|------|---------|
| Hidden | Nothing charged. |
| White, filling | Charging: 1 to 4 taps so far. A pause of more than half a second empties it. |
| Green | Armed, more than 15 s left. |
| Yellow | Armed, 15 to 5 s left. |
| Red | Armed, last 5 s. |

Rules:

- Taps only count with an axe in your main hand. A tap with anything else empties the ring. Normal sneaking (holding Shift) never charges it.
- Tapping while armed does nothing. It does not restart the 30 s.
- One charge fells one tree.
- Breaking a log while armed but holding something other than an axe breaks one log, and the ring stays armed.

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
