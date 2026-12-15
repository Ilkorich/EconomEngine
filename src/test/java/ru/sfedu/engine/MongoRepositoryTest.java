/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package ru.sfedu.engine;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;
import clases.*;
import ru.sfedu.engine.DB.*;
/**
 *
 * @author Пользователь
 */
public class MongoRepositoryTest {
    
    public MongoRepositoryTest() {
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
     * Test of saveHistory method, of class MongoRepository.
     */
    @Test
    public void testSaveHistory() {
        System.out.println("--- Тест: Сохранение истории в MongoDB ---");
        MongoRepository repo = new MongoRepository();
        
        HistoryContent history = new HistoryContent();
        history.setClassName("Player");
        history.setMethodName("addMoney");
        history.setStatus(HistoryStatus.SUCCESS);
        
        Player testPlayer = new Player();
        testPlayer.setName("Ivan");
        testPlayer.setMoney(100.0);
        
        String playerJson = JsonUtil.objectToJson(testPlayer);
        System.out.println("Player JSON: " + playerJson);
        
        history.setObjectJson(playerJson);

        repo.saveHistory(history);
        System.out.println("История сохранена!");
    }
    
}
