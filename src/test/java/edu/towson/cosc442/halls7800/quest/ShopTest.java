package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void rejectedPurchaseFromFullPackPreservesGoldAndStock() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(1));
        Player player = playerWithFullPack();
        player.addGold(1000);
        Item armor = shop.stock().get(10);
        int startingGold = player.gold();
        int startingStock = shop.stock().size();

        String message = shop.buy(10, player, new Identification(new SplitMixRng(2)));

        assertTrue(message.contains("Your pack's full"));
        assertEquals(startingGold, player.gold());
        assertEquals(startingStock, shop.stock().size());
        assertSame(armor, shop.stock().get(10));
        assertFalse(player.inventory().contains(armor));
    }

    @Test
    void stackablePurchaseSucceedsWhenPackIsFull() {
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(1));
        Player player = new Player("Buyer", new Position(1, 1));
        Potion healing = new Potion(Potion.Kind.HEALING, 1);
        player.inventory().add(healing);
        fillRemainingSlots(player);
        player.addGold(1000);
        Item stockPotion = shop.stock().get(0);
        int price = Shop.buyPrice(stockPotion);

        String message = shop.buy(0, player, new Identification(new SplitMixRng(2)));

        assertTrue(message.startsWith("You buy"));
        assertEquals(2, healing.quantity());
        assertEquals(player.inventory().capacity(), player.inventory().size());
        assertEquals(1000 - price, player.gold());
        assertFalse(shop.stock().contains(stockPotion));
    }

    private static Player playerWithFullPack() {
        Player player = new Player("Buyer", new Position(1, 1));
        fillRemainingSlots(player);
        return player;
    }

    private static void fillRemainingSlots(Player player) {
        while (!player.inventory().isFull()) {
            player.inventory().add(new Armor(Armor.Kind.LEATHER, 0, true));
        }
    }
}
