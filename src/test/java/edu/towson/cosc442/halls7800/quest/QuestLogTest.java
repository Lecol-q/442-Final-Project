package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countQuestItemsIncludesEveryItemInAStack() {
        Inventory pack = new Inventory();
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));
        pack.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));

        assertEquals(3, QuestLog.countQuestItems(pack, QuestItem.Kind.REQUIREMENTS_PAGE));
        assertEquals(1, QuestLog.countQuestItems(pack, QuestItem.Kind.DIPLOMA));
    }
}
