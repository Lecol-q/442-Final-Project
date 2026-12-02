package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    private GameSession game;
    private Monster target;
    private Position targetPosition;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        targetPosition = new Position(4, 1);
        target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
    }

    @Test
    void throwingPoisonAppliesAndIdentifiesItWithoutLeavingAnItem() {
        Potion potion = addPotion(Potion.Kind.POISON, 2);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.performed());
        assertEquals(game.player().actionCost(), result.timeCost());
        assertEquals(1, potion.quantity());
        assertTrue(target.effects().has(EffectType.POISONED));
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(2, target.effects().magnitude(EffectType.POISONED));
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.HUNTING, target.state());
        assertTrue(game.itemsAt(targetPosition).isEmpty());
    }

    @Test
    void repeatedPoisonThrowUsesTheExistingStackingRule() {
        target.applyEffect(EffectType.POISONED, 3, 1);
        Potion potion = addPotion(Potion.Kind.POISON, 1);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(3, target.effects().magnitude(EffectType.POISONED));
    }

    @Test
    void throwingConfusionAndBlindnessAppliesTheirNormalDurations() {
        assertThrownEffect(Potion.Kind.CONFUSION, EffectType.CONFUSED, 8);
        assertThrownEffect(Potion.Kind.BLINDNESS, EffectType.BLINDED, 10);
    }

    @Test
    void throwingBeneficialPotionWastesItWithoutIdentifyingIt() {
        Potion potion = addPotion(Potion.Kind.HASTE, 1);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.performed());
        assertFalse(game.player().inventory().contains(potion));
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));
        assertFalse(target.effects().has(EffectType.HASTED));
        assertTrue(result.message().contains("wasted"));
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void poisonImmunityResistsThePotionAndDoesNotIdentifyIt() {
        game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        targetPosition = new Position(4, 1);
        target = new Monster(MonsterType.MEMORY_LEAK_OOZE, targetPosition, true);
        game.addMonster(target);
        Potion potion = addPotion(Potion.Kind.POISON, 1);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertEquals(Monster.State.HUNTING, target.state());
    }

    @Test
    void liquidFireIgnitesGrassAndDoesNotAffectImmuneOrWetMonsters() {
        game.floor().setTerrain(targetPosition, Terrain.TALL_GRASS);
        Potion fire = addPotion(Potion.Kind.LIQUID_FIRE, 1);

        new ThrowCommand(game.player().inventory().indexOf(fire)).execute(game);

        assertTrue(target.effects().has(EffectType.BURNING));
        assertTrue(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertEquals(4, game.contents().fireAt(targetPosition));

        GameSession wetGame = new GameSession(8L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position wetPosition = new Position(4, 1);
        Monster wetTarget = new Monster(MonsterType.GIANT_RAT, wetPosition, true);
        wetTarget.applyEffect(EffectType.WET, 5, 0);
        wetGame.addMonster(wetTarget);
        Potion wetFire = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        wetGame.player().inventory().add(wetFire);

        new ThrowCommand(wetGame.player().inventory().indexOf(wetFire)).execute(wetGame);

        assertTrue(wetTarget.effects().has(EffectType.WET));
        assertFalse(wetTarget.effects().has(EffectType.BURNING));
        assertFalse(wetGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));

        GameSession immuneGame = new GameSession(9L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position immunePosition = new Position(4, 1);
        Monster immuneTarget = new Monster(MonsterType.FIREWALL_ELEMENTAL, immunePosition, true);
        immuneGame.addMonster(immuneTarget);
        Potion immuneFire = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        immuneGame.player().inventory().add(immuneFire);

        new ThrowCommand(immuneGame.player().inventory().indexOf(immuneFire)).execute(immuneGame);

        assertFalse(immuneTarget.effects().has(EffectType.BURNING));
        assertFalse(immuneGame.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void blockedLiquidFireFallsShortWithoutAffectingTheMonster() {
        Position landing = new Position(2, 1);
        Position obstruction = new Position(3, 1);
        game.floor().setTerrain(obstruction, Terrain.CHASM);
        Potion potion = addPotion(Potion.Kind.LIQUID_FIRE, 1);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.message().contains("falls short"));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertEquals(0, game.contents().fireAt(landing));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertTrue(game.itemsAt(landing).isEmpty());
    }

    @Test
    void liquidFireIgnitesGrassWhenTheProjectileIsBlockedImmediately() {
        Position landing = game.player().position();
        game.floor().setTerrain(landing, Terrain.TALL_GRASS);
        game.floor().setTerrain(new Position(2, 1), Terrain.CHASM);
        Potion potion = addPotion(Potion.Kind.LIQUID_FIRE, 1);

        CommandResult result = new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(result.message().contains("falls short"));
        assertEquals(4, game.contents().fireAt(landing));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void successfulPotionThrowConsumesOneTurnAndRecordsTheExistingThrowToken() {
        Potion potion = addPotion(Potion.Kind.CONFUSION, 2);
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(1, game.turn());
        assertEquals(1, potion.quantity());
        assertEquals("T:" + slot, game.recording().get(0));
    }

    @Test
    void recordedPotionThrowReplaysWithTheSameEffectsAndInventory() {
        Potion potion = addPotion(Potion.Kind.POISON, 2);
        int slot = game.player().inventory().indexOf(potion);
        GameSession replay = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position replayTargetPosition = new Position(4, 1);
        Monster replayTarget = new Monster(MonsterType.GIANT_RAT, replayTargetPosition, true);
        replay.addMonster(replayTarget);
        Potion replayPotion = new Potion(Potion.Kind.POISON, 2);
        replay.player().inventory().add(replayPotion);

        game.submit(new ThrowCommand(slot));
        String action = RunRecord.of(game).actions().get(0);
        CommandCodec.apply(replay, action);

        assertEquals(game.turn(), replay.turn());
        assertEquals(potion.quantity(), replayPotion.quantity());
        assertEquals(target.effects().remaining(EffectType.POISONED),
                replayTarget.effects().remaining(EffectType.POISONED));
        assertEquals(target.effects().magnitude(EffectType.POISONED),
                replayTarget.effects().magnitude(EffectType.POISONED));
        assertEquals(target.state(), replayTarget.state());
    }

    @Test
    void potionThrowWithoutTargetIsRejectedWithoutConsumingThePotion() {
        game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Potion potion = addPotion(Potion.Kind.POISON, 1);

        CommandResult result = game.submit(new ThrowCommand(game.player().inventory().indexOf(potion)));

        assertFalse(result.performed());
        assertTrue(game.player().inventory().contains(potion));
        assertEquals(0, game.turn());
    }

    private void assertThrownEffect(Potion.Kind kind, EffectType effect, int duration) {
        Potion potion = addPotion(kind, 1);

        new ThrowCommand(game.player().inventory().indexOf(potion)).execute(game);

        assertTrue(target.effects().has(effect));
        assertEquals(duration, target.effects().remaining(effect));
        assertTrue(game.identification().isKnown(kind));
        assertTrue(game.itemsAt(targetPosition).isEmpty());
    }

    private Potion addPotion(Potion.Kind kind, int quantity) {
        Potion potion = new Potion(kind, quantity);
        game.player().inventory().add(potion);
        return potion;
    }
}
