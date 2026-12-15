/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4Suite.java to edit this template
 */
package clases;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 *
 * @author Пользователь
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({clases.WorkerRoleTest.class, clases.TradeStatusTest.class, clases.PlayerTest.class, clases.GameSessionTest.class, clases.ResourcePoolTest.class, clases.WorkerTest.class, clases.MarketTest.class, clases.InventoryTest.class, clases.BuildingTypeTest.class, clases.ResourceTypeTest.class, clases.RecipeTest.class, clases.BuildingTest.class, clases.GoalTypeTest.class, clases.TradeOfferTest.class, clases.GoalTest.class})
public class ClasesSuite {

    @BeforeClass
    public static void setUpClass() throws Exception {
    }

    @AfterClass
    public static void tearDownClass() throws Exception {
    }

    @Before
    public void setUp() throws Exception {
    }

    @After
    public void tearDown() throws Exception {
    }
    
}
