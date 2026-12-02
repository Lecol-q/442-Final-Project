# Bug reports

Reports collected from people who have played The Halls of 7800. They are copied here as they
were submitted, lightly formatted. Current investigation and verification status is recorded
under each report; open questions remain linked to the corresponding GitHub Issues.

---

## 1. Shield doesn't stop poison

**Reported by:** a player on Undergraduate

I drank a potion of shielding before going into a room full of bugs. A few of them bit me and the
message log said the hits were completely absorbed ("for 0 (3 absorbed)" or something like that),
but right after that it said I was poisoned and I started losing health anyway. I thought the
whole point of the shield was that the hit doesn't land.

**Expected:** if the shield soaks up the entire hit, I shouldn't get poisoned by it.

**Steps:** drink a potion of shielding (the tiger statue's blessing seems to do the same thing) and
let something with a poison bite attack you. Happened more than once.

**Status:** Confirmed and fixed. On-hit effects now require damage to remain after shield
absorption. Full and partial shield cases are covered by `CombatResolverTest`; see
[issue #1](https://github.com/Lecol-q/442-Final-Project/issues/1).

---

## 2. Lost my gold buying from Conover

**Reported by:** a player on Freshman

My pack was full (I'd been hoarding everything). I went to Conover's shop and tried to buy the
armor. He said "Your pack's full. Even I can't fit more in there." which is fair, but my gold went
down anyway, and the armor was gone from his list. It's not in my pack and it's not on the floor.
I just paid for nothing.

**Expected:** either it doesn't let me buy it and I keep my gold, or it puts it at my feet.

I think buying a healing potion with a full pack worked fine a bit earlier, so maybe it's only
some items?

**Status:** Confirmed and fixed. A rejected non-stackable purchase now leaves gold and shop stock
unchanged; a stackable potion can still be purchased into a full pack. See
[issue #2](https://github.com/Lecol-q/442-Final-Project/issues/2).

---

## 3. Archivist only counts one requirements page

**Reported by:** a player on Undergraduate

I found all three torn requirements pages on the first few floors. They all show up in my pack
on one line ("3 torn requirements pages"). When I go back and talk to Archivist Dehlinger, the
Archivist says "You have 1 of 3 pages". The quest log also says 1/3. I checked every floor again and there
aren't any more pages.

**Expected:** three pages should finish the quest.

**Status:** Confirmed and fixed. Quest progress now counts the quantity of matching items in each
inventory stack, so the quest log and Archivist use the correct total. See
[issue #3](https://github.com/Lecol-q/442-Final-Project/issues/3).

---

## 4. "Continue" puts me somewhere else

**Reported by:** a player on Graduate, seed 61 (from the side panel)

I pressed Esc to save partway through floor 2 and came back later with Continue. The game loaded
but things were wrong: a monster I'm pretty sure I had already killed was alive again, I was
standing in a different spot, and my health didn't match what I remembered. Earlier on that
floor I'd stepped on a snare and was stuck for a turn or two, not sure if that matters.

Other saves have loaded fine for me, so it doesn't happen every time.

**Expected:** Continue should put me back exactly where I left off. The README says the same
seed and actions always produce the same game.

**Status:** A matching cause was confirmed and fixed: commands that consume a turn while the player
is stunned (such as after a snare) were omitted from the run recording. A regression test now
checks the consumed turn is recorded. The exact seed-61 action history was not available for a
full end-to-end replay, so keep [issue #4](https://github.com/Lecol-q/442-Final-Project/issues/4)
open for that verification.

---

## 5. Fell past a guardian

**Reported by:** a player on Undergraduate, seed 4

On one of the guardian floors (I think it was the Spaghetti Hydra one, depth 3) I stepped on a
hidden trapdoor before I'd even found the guardian, and fell to the next floor. I didn't have to
fight it at all. I thought the guardians are supposed to seal the way down until you beat them?
The notice board in the Atrium says so too.

**Status:** Not yet reproduced or fixed. See
[issue #5](https://github.com/Lecol-q/442-Final-Project/issues/5).
