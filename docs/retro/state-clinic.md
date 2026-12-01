# The Twins Clinic — Lab 8, Part D

> Week 5 you were asked to guess what could possibly distinguish State from Strategy, given
> that their UML is nearly identical. **This is where you find out.**

## D1 — Grade your own Week 5 prediction · 8 pts

Open `docs/strategy-observer-clinic.md` from Week 5 and find your D4 answer.

**Paste it here, unedited:**

```
I think the main difference between Strategy and State is what the object is trying to accomplish. 
Strategy allows an object to choose between different ways of performing an action, 
while State represents the object's current condition and determines what it is allowed to do next. 
I predict that Strategy is selected to change behavior, while State can change automatically as the object moves through different conditions.
```

**Now, having built both, mark your own work:**

| | Your Week 5 guess                                           | What you would say now                               |
|---|-------------------------------------------------------------|------------------------------------------------------|
| Who decides which one is active? | the Client - the factory assigns it from data               | the object - next() returns its own successor        |
| Do the alternatives know about each other? | No. AggressiveStrategy has never heard of SkittishStrategy. | Yes. HuntingState() names Enraged, Fleeing and Dead. |
| What question does it answer about a monster? | HOW the monster fights                                      | WHEN it fights, rages, runs, or stops existing       |

**How close were you?** Circle one and justify it in a sentence:
*dead on · half right · reasonable but wrong · nowhere near*

I was partly right, the reason I say this is cause I know that Strategy controls how the monster fights, while State
controls the current conditions. But I still do not fully understand how State transition works?

> **You are not graded on having been right.** You are graded on the honesty of the comparison
> and on what you can now articulate that you could not in Week 5.

## D2 — What does a new state cost? · 7 pts

The Week 7 code stored a monster's state as a **string** with conditionals in three places.
Your Week 8 code stores it as an **object**. Measure the difference.

### First, on the STARTER code (before your refactor)

Add a `"stunned"` state that lasts one turn and prevents acting.

| Question | Your answer |
|---|---|
| Which methods in `Combat` did you have to edit? |The methods that check the monster's state, decide whether it can act, and change its state.|
| How many conditionals did you add or change? |Count the if/else checks you actually changed in Combat.java when adding the stunned behavior. |
| What stops someone typing `setStateName("stnuned")` and getting no error? | Nothing at compile time. A string can contain a misspelling, and Java will not know it is an invalid state unless the program checks it at runtime.|

> Revert this experiment before continuing. It exists to be measured, not kept.

### Then, on YOUR refactored code

Add the same `StunnedState`.

| Question | Your answer                                                                                                                        |
|---|------------------------------------------------------------------------------------------------------------------------------------|
| New files | StunnedState.java                                                                                                                  |
| Existing files modified | None, if the existing Monster class already supports assigning a MonsterState and the new state handles its own return transition. |
| Did `Combat.java` change? | No                                                                                                                                 |
| Did `Monster.java` change? | No                                                                                                                                 |

**Paste `git diff --stat`:**

```bash
$ git diff --stat
warning: in the working copy of 'src/test/java/dungeonforge/StateTest.java', LF will be replaced by CRLF the next time Git touches it
 docs/retro/evidence.md                             | 196 ++++++++++++++++++++-
 docs/retro/state-clinic.md                         |  36 ++--
 docs/retro/strategy-observer-clinic.md             |   6 +
 src/main/java/dungeonforge/core/Monster.java       |   2 +-
 .../java/dungeonforge/states/StunnedState.java     |  20 ++-
 src/test/java/dungeonforge/StateTest.java          |  72 +++++++-
 6 files changed, 302 insertions(+), 30 deletions(-)
```

**One paragraph: what did the compiler start doing for you that it could not do when the
state was a string?**

When the monster's state was stored as a string, the compiler couldn't catch spelling mistakes such as "stnuned" because strings are just text. 
After changing to the State pattern, the compiler checks that each state is a valid MonsterState object and implements the required methods,
such as canAct(), next(), and label(). This helps catch missing methods and incompatible state types before the program runs, 
making the code safer and easier to maintain.

## D3 — Rejected versus impossible · 7 pts

In Week 7, typing `north` during a fight got you told off. In Week 8 it is not on the menu.

**Paste your Week 7 behaviour (from `git show` on an old tag, or just describe it):**

```bash
In Week 7, typing north during combat was rejected by the command system. The player received a message that movement was not allowed while fighting. 
The command was recognized, but it was not an available action during combat.
```

**Paste your Week 8 behaviour, including the `help` output in both modes:**

```bash
Exploring: [dungeonforge.states.ExploringState@15427c30 | HP 80/80] > help

  [Exploring] you can : north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

Combat: [dungeonforge.states.ExploringState@15427c30 | HP 80/80] > north

  You go north.
  Ghost is now: hunting.
  Combat!1 hostile(s). Try 'attack'.

[dungeonforge.states.CombatState@9efe4bc | HP 80/80] > help

  [Combat] you can : attack, look, use, inventory, status, history, undo, help, quit
```

### The questions

**1.** Count the mode guards you deleted from command classes: __3__
Which files were they in?

MoveCommand.java, TakeCommand.java, and DropCommand.java.

**2.** `help` now prints a different list in each mode, and you did not write any code to make
that happen. **Why not?**

Because the State pattern handles which commands are available. Each state provides its own list of available commands. 
Exploring mode and Combat mode return different command lists, so help automatically displays the correct list based on
the current state without needing extra conditionals in the help command.

**3.** Here is the one that matters. Suppose a teammate adds an `equip` command next week and
forgets to think about combat. **In the Week 7 design, what goes wrong? In the Week 8 design,
what goes wrong?** Be specific about *when* the mistake would be noticed.


## D4 — One honest question · 3 pts

`GameContext.syncState()` deliberately does **not** pull the player out of the pack screen
when a monster arrives.

**Is that the right call?** Argue either side in a short paragraph. There is no answer key —
real games disagree about this, and knowing that a design decision is *contested* is worth
more than picking the popular side.

I believe that it is the right call because opening the pack is a player choice, and the game should not interrupt that 
choice just because a monster arrives. Automatically pulling the player out could feel frustrating, especially if they 
were trying to use an item or manage their inventory.

**And anything still unclear:**

Something that I am still unclear about is how the game should notify the player that 
combat has started while they are in the pack screen.
