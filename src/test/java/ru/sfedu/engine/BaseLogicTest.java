/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package ru.sfedu.engine;

import clases.*;
import java.util.*;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author Пользователь
 */
public class BaseLogicTest {
    
    public BaseLogicTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
    }
    
    @After
    public void tearDown() {
    }

    /**
     * Test of calculateTotalResourceForAllPlayers method, of class BaseLogic.
    */
    
     @Test
    public void testCalculateTotalResourceForAllPlayers() {
        System.out.println("testCalculateTotalResourceForAllPlayers");
        BaseLogic logic = new BaseLogic();
        
        Player p1 = new Player();
        p1.setName("PlayerOne");
        Inventory inv1 = new Inventory();
        Map<ResourceType, Integer> items1 = new HashMap<>();
        items1.put(ResourceType.iron, 10);
        items1.put(ResourceType.gold, 5);
        inv1.setItems(items1);
        p1.setInventory(inv1);

        Player p2 = new Player();
        p2.setName("PlayerTwo");
        Inventory inv2 = new Inventory();
        Map<ResourceType, Integer> items2 = new HashMap<>();
        items2.put(ResourceType.iron, 20);
        inv2.setItems(items2);
        p2.setInventory(inv2);

        List<Player> players = Arrays.asList(p1, p2);


        int totalIron = logic.calculateTotalResourceForAllPlayers(players, ResourceType.iron);
        System.out.println("Total iron for all players: " + totalIron);
        assertEquals(30, totalIron); // 10 + 20 = 30
    }

     @Test
    public void testGetCheapestResourceOnMarket() {
        System.out.println("testGetCheapestResourceOnMarket");
        BaseLogic logic = new BaseLogic();

        Market market = new Market();
        Map<ResourceType, Double> prices = new HashMap<>();
        prices.put(ResourceType.iron, 15.5);
        prices.put(ResourceType.gold, 100.0);
        prices.put(ResourceType.tree, 2.5);
        market.setPrices(prices);

        ResourceType cheapest = logic.getCheapestResourceOnMarket(market);
        System.out.println("Cheapest resource is: " + cheapest);
        assertEquals(ResourceType.tree, cheapest);
    }

    /**
     * Test of main method, of class BaseLogic.
     */
    @Test
    public void testMain() {
        System.out.println("main");
        String[] args = null;
        BaseLogic.main(args);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
