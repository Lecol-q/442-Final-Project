package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmor() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void hitChanceIsClampedAtBothBounds() {
        assertEquals(CombatResolver.MIN_HIT_PERCENT, CombatResolver.hitChance(-100, 100));
        assertEquals(CombatResolver.BASE_HIT_PERCENT, CombatResolver.hitChance(4, 4));
        assertEquals(CombatResolver.MAX_HIT_PERCENT, CombatResolver.hitChance(100, -100));
    }

    @Test
    void blindnessPenaltyCanTurnAHitIntoAMissAtTheThreshold() {
        player.applyEffect(EffectType.BLINDED, 2, 0);
        ScriptedRng rng = new ScriptedRng(70);
        int startingHp = goblin.hp();

        AttackResult result = CombatResolver.resolve(player, goblin,
                AttackProfile.basic(4, 1, 1, 0, "strike"), rng);

        assertFalse(result.hit());
        assertEquals(startingHp, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void missDoesNotDamageDefenderOrRollDamage() {
        ScriptedRng rng = new ScriptedRng(CombatResolver.MIN_HIT_PERCENT);
        int startingHp = goblin.hp();

        AttackResult result = CombatResolver.resolve(player, goblin,
                AttackProfile.basic(-100, 1, 1, 0, "strike"), rng);

        assertFalse(result.hit());
        assertEquals(startingHp, goblin.hp());
        assertEquals(0, rng.remaining());
    }

    @Test
    void stunnedDefenderIsHitWithoutAHitChanceRoll() {
        goblin.applyEffect(EffectType.STUNNED, 2, 0);
        ScriptedRng rng = new ScriptedRng(99, 0);

        AttackResult result = CombatResolver.resolve(player, goblin, testAttack(DamageType.ARCANE, null, 0), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(0, rng.remaining());
    }

    @Test
    void criticalChanceBoundaryIsExclusive() {
        AttackProfile attack = new AttackProfile(20, 3, 3, DamageType.ARCANE, 50, null, 0, 0, 0, "strike");

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(0, 50, 0));

        assertFalse(result.critical());
        assertEquals(3, result.damage());
    }

    @Test
    void criticalHitIgnoresPhysicalArmor() {
        Monster armored = new Monster(MonsterType.STACK_OVERFLOW_CONSTRUCT, new Position(2, 1), false);
        AttackProfile attack = new AttackProfile(100, 4, 4, DamageType.PHYSICAL, 100, null, 0, 0, 0, "strike");
        ScriptedRng rng = new ScriptedRng(0, 0, 0);

        AttackResult result = CombatResolver.resolve(player, armored, attack, rng);

        assertTrue(result.critical());
        assertEquals(6, result.damage());
        assertEquals(0, rng.remaining());
    }

    @Test
    void physicalAttackAgainstUnarmoredDefenderDoesNotRollArmor() {
        ScriptedRng rng = new ScriptedRng(0, 99, 0);

        AttackResult result = CombatResolver.resolve(player, new Player("Target", new Position(2, 1)),
                AttackProfile.basic(20, 3, 3, 0, "strike"), rng);

        assertEquals(3, result.damage());
        assertEquals(0, rng.remaining());
    }

    @Test
    void sleepingDefenderIsAutomaticallyHitAndCriticallyHit() {
        Monster sleeping = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), true);
        ScriptedRng rng = new ScriptedRng(0);

        AttackResult result = CombatResolver.resolve(player, sleeping,
                AttackProfile.basic(0, 3, 3, 0, "strike"), rng);

        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(5, result.damage());
        assertEquals(0, rng.remaining());
    }

    @Test
    void immuneDefenderTakesNoDamageAndCannotReceiveOnHitEffect() {
        Monster immune = new Monster(MonsterType.FIREWALL_ELEMENTAL, new Position(2, 1), false);
        ScriptedRng rng = new ScriptedRng(0, 99, 0);

        AttackResult result = CombatResolver.resolve(player, immune, testAttack(DamageType.FIRE, EffectType.BURNING, 100),
                rng);

        assertTrue(result.immune());
        assertEquals(0, result.damage());
        assertNull(result.inflicted());
        assertFalse(immune.effects().has(EffectType.BURNING));
        assertEquals(0, rng.remaining());
    }

    @Test
    void fullyAbsorbedDamageDoesNotApplyOnHitEffect() {
        goblin.applyEffect(EffectType.SHIELDED, 5, 3);
        ScriptedRng rng = new ScriptedRng(0, 99, 0, 0);

        AttackResult result = CombatResolver.resolve(player, goblin,
                testAttack(DamageType.ARCANE, EffectType.POISONED, 100), rng);

        assertEquals(0, result.damage());
        assertEquals(3, result.absorbed());
        assertNull(result.inflicted());
        assertFalse(goblin.effects().has(EffectType.POISONED));
        assertEquals(1, rng.remaining());
    }

    @Test
    void partiallyAbsorbedDamageCanApplyOnHitEffect() {
        goblin.applyEffect(EffectType.SHIELDED, 5, 2);
        ScriptedRng rng = new ScriptedRng(0, 99, 0, 0);

        AttackResult result = CombatResolver.resolve(player, goblin,
                testAttack(DamageType.ARCANE, EffectType.POISONED, 100), rng);

        assertEquals(1, result.damage());
        assertEquals(2, result.absorbed());
        assertEquals(EffectType.POISONED, result.inflicted());
        assertTrue(goblin.effects().has(EffectType.POISONED));
        assertEquals(0, rng.remaining());
    }

    @Test
    void onHitChanceBoundaryIsExclusive() {
        AttackProfile attack = testAttack(DamageType.ARCANE, EffectType.POISONED, 50);

        AttackResult result = CombatResolver.resolve(player, goblin, attack, new ScriptedRng(0, 99, 0, 50));

        assertNull(result.inflicted());
        assertFalse(goblin.effects().has(EffectType.POISONED));
    }

    @Test
    void resistedOnHitEffectIsNotReportedAsInflicted() {
        goblin.applyEffect(EffectType.WET, 5, 0);

        AttackResult result = CombatResolver.resolve(player, goblin,
                testAttack(DamageType.ARCANE, EffectType.BURNING, 100), new ScriptedRng(0, 99, 0, 0));

        assertTrue(goblin.effects().has(EffectType.WET));
        assertFalse(goblin.effects().has(EffectType.BURNING));
        assertNull(result.inflicted());
    }

    @Test
    void lethalDamageSetsKilledAndReducesHpToZero() {
        goblin.takeDamage(goblin.hp() - 1);

        AttackResult result = CombatResolver.resolve(player, goblin, testAttack(DamageType.ARCANE, null, 0),
                new ScriptedRng(0, 99, 0));

        assertTrue(result.killed());
        assertEquals(0, goblin.hp());
    }

    private static AttackProfile testAttack(DamageType damageType, EffectType onHitEffect, int onHitPercent) {
        return new AttackProfile(20, 3, 3, damageType, 0, onHitEffect, onHitPercent, 3, 1, "strike");
    }
}
