package ru.sfedu.engine;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.ResourceType;
import static org.junit.Assert.*;

public class BaseLogicTest extends TestBase {

    private final BaseLogic logic = new BaseLogic();

    @Test
    public void testCalculateTotalResourcePositive() {
        Player p1 = createTestPlayer(1L, 1L, "PlayerOne", 100.0);
        Inventory inv1 = new Inventory();
        Map<ResourceType, Integer> items1 = new HashMap<>();
        items1.put(ResourceType.IRON, 10);
        items1.put(ResourceType.GOLD, 5);
        inv1.setItems(items1);
        p1.setInventory(inv1);

        Player p2 = createTestPlayer(2L, 1L, "PlayerTwo", 200.0);
        Inventory inv2 = new Inventory();
        Map<ResourceType, Integer> items2 = new HashMap<>();
        items2.put(ResourceType.IRON, 20);
        inv2.setItems(items2);
        p2.setInventory(inv2);

        int totalIron = logic.calculateTotalResourceForAllPlayers(Arrays.asList(p1, p2), ResourceType.IRON);
        assertEquals(30, totalIron);
    }

    @Test
    public void testCalculateTotalResourceNegative() {
        assertEquals(0, logic.calculateTotalResourceForAllPlayers(Collections.emptyList(), ResourceType.IRON));
        assertEquals(0, logic.calculateTotalResourceForAllPlayers(null, ResourceType.IRON));
    }

    @Test
    public void testGetCheapestResourceOnMarketPositive() {
        Market market = createTestMarket(1L, 1L);
        Optional<ResourceType> cheapest = logic.getCheapestResourceOnMarket(market);
        assertTrue(cheapest.isPresent());
        assertEquals(ResourceType.TREE, cheapest.get());
    }

    @Test
    public void testGetCheapestResourceOnMarketNegative() {
        assertTrue(logic.getCheapestResourceOnMarket(null).isEmpty());
        assertTrue(logic.getCheapestResourceOnMarket(new Market()).isEmpty());
    }
}