# Week 8 Evidence

## 1. BEFORE — the two problems

### Problem A: mode checks scattered across commands

```bash
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
```

**Paste it. How many command classes re-implement the same check?**

```bash
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
src/main/java/dungeonforge/commands/CommandParser.java:172:        if (room.hasLivingMonsters()) {
src/main/java/dungeonforge/commands/DropCommand.java:21:        if (room().hasLivingMonsters()) {
src/main/java/dungeonforge/commands/MoveCommand.java:19:        if (room().hasLivingMonsters()) {
src/main/java/dungeonforge/commands/TakeCommand.java:13:        if (room().hasLivingMonsters()) {
```

**Play a turn: start a fight, then type `north`. Paste what happens:**

```bash
north
[HP 80/80] > 
  You go north.
  ACHIEVEMENT: Cornered -- Force an enemy to change tactics
  Ghost changes tactics: idle -> hunting.
  Ghost hits you for 2.

hit
[HP 78/80] > 
  You hit Ghost for 10.
  Ghost changes tactics: hunting -> enraged.
  Ghost hits you for 3.

north
[HP 75/80] > 
  You cannot walk away with enemies still standing.

```

**Now type `help` during that fight. Does it list `north`?** ____
**Should it?**


### Problem B: the monster lifecycle as a string plus conditionals

```bash
grep -n "getStateName" src/main/java/dungeonforge/core/Combat.java
```

**Paste it. Which three methods branch on the state name?**

```
CombatState, ExploringState, and the GameState
```

**Answer before you refactor:**

1. To add a "stunned" state, which methods must you edit?

2. Reading `updateMonsterState()`, which states can follow `enraged`? How long did it take you
   to be sure?

3. What stops `setStateName("dancing")` from compiling?


## 2. AFTER — US-6.1 and US-6.2

**Paste `help` in Exploring and in Combat, side by side:**

```bash
Combat: [dungeonforge.states.CombatState@1b7bca6e | HP 80/80] > help

  [Combat] you can : attack, look, use, inventory, status, history, undo, help, quit
  
Exploring: [dungeonforge.states.ExploringState@65fabf75 | HP 78/80] > help

  [Exploring] you can : north, south, down, look, loot, drop, use, 
    inventory, pack, status, quest, history, undo, help, quit
```

**Paste an attempt to move during combat:**

```bash
[dungeonforge.states.CombatState@1b7bca6e | HP 80/80] > north

  You cannot do that in Combat mode. 
    Available here: attack, look, use, inventory, status, history, undo, help, quit
```

**Paste the grep proving the guards are gone:**

```bash
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
```

```
grep -rn "hasLivingMonsters" src/main/java/dungeonforge/commands/
src/main/java/dungeonforge/commands/CommandParser.java:181:        if (room.hasLivingMonsters()) {
src/main/java/dungeonforge/commands/GameContext.java:57:        if (currentRoom.hasLivingMonsters()) transitionsTo(new CombatState()
```

**Paste entering and leaving the pack, and the prompt in each mode:**

```bash
[dungeonforge.states.ExploringState@311968ec | HP 80/80] > north

  You go north.
  Ghost is now: hunting.
  Combat!1 hostile(s). Try 'attack'.

[dungeonforge.states.CombatState@223dd5d6 | HP 80/80] > hit

  You hit Ghost for 10.
  Ghost hits you for 2.
  ACHIEVEMENT: Cornered -- Force an enemy to change tactics
  Ghost changes tactics: dungeonforge.behavior.RangedStrategy@20152847 -> aggressive.
  Ghost is now: enraged.

[dungeonforge.states.CombatState@223dd5d6 | HP 78/80] > pack

  You cannot do that in Combat mode. 
    Available here: attack, look, use, inventory, status, history, undo, help, quit

[dungeonforge.states.CombatState@223dd5d6 | HP 78/80] > hit

  You hit Ghost for 10.
  ACHIEVEMENT: First Blood -- Defeat your first monster
  Ghost dies. +12 XP.
  The room falls dead quiet.

[dungeonforge.states.ExploringState@1f072c87 | HP 78/80] > pack

   --- Your Pack --- ('back' to closes)

[dungeonforge.states.InventoryState@14841fc0 | HP 78/80] > back


[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > take

  You cannot do that in Exploring mode. 
    Available here: north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > take

  You cannot do that in Exploring mode. 
    Available here: north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > look

  [L1R1] Level 1: Crypt
  "Damp stone. Something drips in the dark, patiently."
  Iron-bound Chest:
    - Vial of Still Water [heals 21] (0.4kg, 25g)
    - Bone Shortsword [dmg 6] (2.0kg, 50g)
    - Grave Shroud [def 3] (3.0kg, 43g)
  Exits: south, north

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > take

  You cannot do that in Exploring mode. 
    Available here: north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > take

  You cannot do that in Exploring mode. 
    Available here: north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > inv

  You are carrying:
    - Small Healing Draught [heals 22] (0.3kg, 20g)
    - Chronomancer's Hourglass [2 charges] (rewinds one turn)

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > look

  [L1R1] Level 1: Crypt
  "Damp stone. Something drips in the dark, patiently."
  Iron-bound Chest:
    - Vial of Still Water [heals 21] (0.4kg, 25g)
    - Bone Shortsword [dmg 6] (2.0kg, 50g)
    - Grave Shroud [def 3] (3.0kg, 43g)
  Exits: south, north

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > loot

  You take Vial of Still Water.
  You take Bone Shortsword.
  You take Grave Shroud.

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > inv

  You are carrying:
    - Small Healing Draught [heals 22] (0.3kg, 20g)
    - Chronomancer's Hourglass [2 charges] (rewinds one turn)
    - Vial of Still Water [heals 21] (0.4kg, 25g)
    - Bone Shortsword [dmg 6] (2.0kg, 50g)
    - Grave Shroud [def 3] (3.0kg, 43g)

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > back

  You cannot do that in Exploring mode. 
    Available here: north, south, down, look, loot, drop, use, inventory, pack, status, quest, history, undo, help, quit

[dungeonforge.states.ExploringState@3bbf7e1a | HP 78/80] > pack

   --- Your Pack --- ('back' to closes)

[dungeonforge.states.InventoryState@6da96cdd | HP 78/80] > back


[dungeonforge.states.ExploringState@5d98670a | HP 78/80] > 
```

## 3. AFTER — US-6.3

**Paste the grep proving `Combat` no longer knows any state name:**

```bash
grep -n "getStateName\|\"enraged\"\|\"idle\"" src/main/java/dungeonforge/core/Combat.java
```

```bash
 grep -n "getStateName\|\"enraged\"\|\"idle\"" src/main/java/dungeonforge/core/Combat.java
```

**Paste a fight showing a monster moving through its lifecycle:**

```bash
[dungeonforge.states.ExploringState@311968ec | HP 80/80] > north

  You go north.
  Ghost is now: hunting.
  Combat!1 hostile(s). Try 'attack'.

[dungeonforge.states.CombatState@223dd5d6 | HP 80/80] > hit

  You hit Ghost for 10.
  Ghost hits you for 2.
  ACHIEVEMENT: Cornered -- Force an enemy to change tactics
  Ghost changes tactics: dungeonforge.behavior.RangedStrategy@20152847 -> aggressive.
  Ghost is now: enraged.

[dungeonforge.states.CombatState@223dd5d6 | HP 78/80] > hit

  You hit Ghost for 10.
  ACHIEVEMENT: First Blood -- Defeat your first monster
  Ghost dies. +12 XP.
  The room falls dead quiet.

```

## 4. AFTER — US-6.4

**Paste the test output (or a demo) showing a healer that becomes aggressive when enraged:**

```bash
mvn test
[INFO] Scanning for projects...
[INFO] 
[INFO] ------------------< edu.redwoods.cis18:dungeonforge >-------------------
[INFO] Building DungeonForge 0.7.0
[INFO]   from pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- resources:3.4.0:resources (default-resources) @ dungeonforge ---
[INFO] Copying 3 resources from src\main\resources to target\classes
[INFO] 
[INFO] --- compiler:3.13.0:compile (default-compile) @ dungeonforge ---
[INFO] Recompiling the module because of added or removed source files.
[INFO] Compiling 71 source files with javac [debug release 21] to target\classes
[INFO] 
[INFO] --- resources:3.4.0:testResources (default-testResources) @ dungeonforge ---
[INFO] skip non existing resourceDirectory C:\Users\richi\IdeaProjects\dungenforge\src\test\resources
[INFO] 
[INFO] --- compiler:3.13.0:testCompile (default-testCompile) @ dungeonforge ---
[INFO] Recompiling the module because of changed dependency.
[INFO] Compiling 6 source files with javac [debug release 21] to target\test-classes
[INFO] 
[INFO] --- surefire:3.2.5:test (default-test) @ dungeonforge ---
[INFO] Using auto detected provider org.apache.maven.surefire.junitplatform.JUnitPlatformProvider
[INFO] 
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running dungeonforge.CommandTest
[INFO] Tests run: 19, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.089 s -- in dungeonforge.CommandTest
[INFO] Running dungeonforge.FactoryTest
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.033 s -- in dungeonforge.FactoryTest
[INFO] Running dungeonforge.SingletonTest
[INFO] Tests run: 10, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in dungeonforge.SingletonTest
[INFO] Running dungeonforge.SkeletonTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.004 s -- in dungeonforge.SkeletonTest
[INFO] Running dungeonforge.StateTest
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.035 s -- in dungeonforge.StateTest
[INFO] Running dungeonforge.StrategyObserverTest
[INFO] Tests run: 17, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.015 s -- in dungeonforge.StrategyObserverTest
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 86, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  2.386 s
[INFO] Finished at: 2026-11-23T18:40:35-08:00
[INFO] ------------------------------------------------------------------------
```

**In one sentence: which one changed the other, and could it have gone the other way?**

The state change the strategy, and we proved in until tests that it didn't go the other way(i.e strategy > state.)

## 5. Tests and CI

**`mvn test` summary:**

```
Already pasted up above.
```

**Green CI URL:**

## 6. Sprint review — one sentence

> What can the project do now that it could not do last week?

One thing that the project can now do that it could not do before was reverse and undo previous actions of the player.