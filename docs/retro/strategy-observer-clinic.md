# The Coupling Clinic — Lab 5, Part D

> Week 3 was about refusing a pattern. Week 4 was about telling three similar patterns apart.
> **Week 5 is about coupling** — and both of this week's patterns exist to reduce it, in two
> completely different directions.

## D1 — The arithmetic, BEFORE you write any code · 8 pts

**Do this section first.** It takes ten minutes and it decides whether the rest of the week
makes sense to you.

DungeonForge has **15 monster species**. We want **4 combat behaviours**: aggressive, ranged,
skittish, healer.

### The subclassing approach

Suppose behaviour is expressed by subclassing `Monster` — `AggressiveSkeleton`,
`SkittishSkeleton`, `RangedImp`, and so on.

| Question | Your answer |
|---|-------------|
| How many classes for 15 species × 4 behaviours? | 60          |
| Add a 5th behaviour (say, "berserk"). How many NEW classes? | 15          |
| Add a 16th species. How many NEW classes? | 4           |
| A skeleton is losing badly and should start running. **Can a `SkittishSkeleton` object become an `AggressiveSkeleton` object at runtime?** Answer yes or no and say why. | No          |

### The composition approach

| Question | Your answer |
|---|-------------|
| How many classes for 15 species + 4 strategies? | 19          |
| Add a 5th behaviour. How many NEW classes? | 1           |
| Add a 16th species. How many NEW **Java** files? | 1           |
| Can a monster change behaviour at runtime? How? | Yes         |

**Now write two or three sentences.** Head First calls this the SimUDuck problem. In your own
words: **what is the actual defect in the subclassing design?** Not "it's more classes" —
there's a deeper problem that the last row of each table points at.

The deeper problem with the subclassing design: behavior that should be changeable at runtime is tied to the object's class.


## D2 — The coupling experiment · 9 pts

The Observer pattern's claim is that **a publisher need never know its subscribers**. Measure
it.

**Commit your work first**, so `git diff --stat` means something.

**Add a fourth listener.** Something simple — a `StatisticsCollector` that counts events by
type, or a `DamageMeter` that notices when your HP drops below 25%. Subscribe it in `Main`.

| Question | Your answer              |
|---|--------------------------|
| How many **new** files? | 1                        |
| Did `Combat.java` change? | No                       |
| Did `EventBus.java` change? | No                       |
| Did any existing listener change? | No                       |
| Which files changed at all? | Added 1 and changed Main |

**Paste `git diff --stat`:**

```bash
docs/retro/strategy-observer-clinic.md             | 25 ++++++++++++++++------
 src/main/java/dungeonforge/Main.java               |  3 +++
 src/main/java/dungeonforge/events/DangerMeter.java | 24 ++++++++++++++++++++-
 3 files changed, 44 insertions(+), 8 deletions(-)

```

### Then the question that matters

`Combat` could simply have called `questTracker.onMonsterKilled(monster)` directly. That's one
line, it's obvious, and it needs no `EventBus`, no `GameEvent`, and no `GameEventListener` —
**three fewer classes.**

**Write a paragraph.** What does the direct call cost you that the bus does not? Give a
*concrete* scenario — a change somebody might ask for — where the direct-call version forces
you to edit `Combat` and the bus version does not.

> A good answer names a specific future feature. A great answer names one from this course's
> remaining schedule.

The direct-call approach costs you flexibility and makes Combat more tightly coupled to other classes, while the bus allows those classes to communicate without Combat needing to know about each one. For example, 
suppose someone asks to add a combat log that records every attack and displays a message whenever a monster takes damage. With direct calls, 
I would have to edit Combat to call the new logging class whenever damage occurs. 
With the bus, the logging class could subscribe to the appropriate combat event and handle it independently, without changing Combat.

## D3 — The swap, demonstrated · 5 pts

**Run the game and find a line in the combat log like:**

```
Forge Golem changes tactics: aggressive -> skittish.
```

**Paste yours:**

```bash
-- strategy highlights --
  Skeletonflees into the darkness
  Bone PriestmendsWight
  Wightflees into the darkness
  Impflees into the darkness
  Impflees into the darkness
  Ember Spriteflees into the darkness
  Impflees into the darkness
  Hoar Shadecircles, looking for an opening
  Frost Wightflees into the darkness
  Hoar Shadeflees into the darkness

```

**Now answer:** at the moment that line was printed, what changed about the `Forge Golem`
object? Be precise. Its class? Its fields? Its identity? What *specifically* is different
about it one instruction later?


**Then add a fifth strategy** of your own invention. How many existing files did you have to
modify, and which?


## D4 — One honest question · 3 pts

**A prompt, because this one is worth surfacing now:** `CombatStrategy` and Week 8's `State`
pattern have almost identical UML — an interface, several implementations, an object that
holds one and delegates to it.

**Without looking ahead, guess:** what could possibly distinguish them? You are not expected
to be right. You're expected to have a hypothesis on record before Week 8 tells you.

I think the main difference between Strategy and State is what the object is trying to accomplish. 
Strategy allows the object to choose between different ways of performing an action, 
and on the other hand State represents the object's current condition and determines what it is allowed to do next. 
I predict that Strategy is selected to change behavior, while State can change automatically as the object moves through different conditions.

**And anything else that's still unclear:**

I'm still a little unclear about how State decides when to transition to another state and whether the state object itself 
controls that transition or whether the main game object makes that decision.