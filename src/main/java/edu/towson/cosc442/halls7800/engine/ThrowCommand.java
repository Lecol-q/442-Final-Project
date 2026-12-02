package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile from a pack slot at the nearest visible monster within range. Thrown weapons
 * land under the target (or where their flight stopped) and can be picked up; potions always
 * shatter on impact.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon) && !(item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        if (item instanceof Potion potion) {
            return throwPotion(session, player, potion, target);
        }
        return throwWeapon(session, player, (ThrownWeapon) item, target);
    }

    private static CommandResult throwWeapon(GameSession session, Player player, ThrownWeapon missiles,
                                             Monster target) {
        ThrownWeapon one = (ThrownWeapon) player.inventory().removeOne(missiles);
        List<Position> flight = trajectory(session, player, target);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, one.profile(player.accuracy()), true);
            session.placeItem(target.position(), one);
        } else {
            session.placeItem(landing, one);
            session.message("The " + one.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    private static CommandResult throwPotion(GameSession session, Player player, Potion potion, Monster target) {
        Potion one = (Potion) player.inventory().removeOne(potion);
        List<Position> flight = trajectory(session, player, target);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        String text;
        if (landing.equals(target.position())) {
            target.alert();
            target.setLastKnownPlayerPosition(player.position());
            PotionImpact impact = applyPotion(one, target);
            boolean newlyKnown = impact.affects() && session.identification().learn(one.kind());
            String prefix = newlyKnown ? "It was a potion of " + one.kind().displayName() + "! " : "";
            text = prefix + impact.message();
        } else {
            text = "The potion falls short and shatters.";
        }
        if (one.kind() == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, landing);
        }
        return CommandResult.acted(player.actionCost(), text);
    }

    private static PotionImpact applyPotion(Potion potion, Monster target) {
        return switch (potion.kind()) {
            case POISON -> outcome(target.applyEffect(EffectType.POISONED, 6, 2),
                    "The potion shatters on " + target.object() + " and poisons it.",
                    "The potion shatters on " + target.object() + ", but it resists the poison.");
            case CONFUSION -> outcome(target.applyEffect(EffectType.CONFUSED, 8, 0),
                    "The potion shatters on " + target.object() + " and confuses it.",
                    "The potion shatters on " + target.object() + ", but has no effect.");
            case BLINDNESS -> outcome(target.applyEffect(EffectType.BLINDED, 10, 0),
                    "The potion shatters on " + target.object() + " and blinds it.",
                    "The potion shatters on " + target.object() + ", but has no effect.");
            case LIQUID_FIRE -> {
                EffectManager.Outcome applied = target.applyEffect(EffectType.BURNING, 4, 2);
                if (applied != EffectManager.Outcome.RESISTED) {
                    yield new PotionImpact(true,
                            "The potion shatters on " + target.object() + " and sets it on fire.");
                }
                String resistance = target.effects().has(EffectType.WET)
                        ? "it hisses into steam against " + target.object() + "."
                        : target.object() + " is immune to fire.";
                yield new PotionImpact(false, "The potion shatters, but " + resistance);
            }
            default -> new PotionImpact(false,
                    "The potion shatters on " + target.object() + ", but its effects are wasted.");
        };
    }

    private static PotionImpact outcome(EffectManager.Outcome outcome, String applied, String resisted) {
        boolean affects = outcome != EffectManager.Outcome.RESISTED;
        return new PotionImpact(affects, affects ? applied : resisted);
    }

    private static List<Position> trajectory(GameSession session, Player player, Monster target) {
        return LineOfSight.trajectory(session.floor(), player.position(), target.position(), ThrownWeapon.RANGE);
    }

    private record PotionImpact(boolean affects, String message) {
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
