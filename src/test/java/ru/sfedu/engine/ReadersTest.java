
package ru.sfedu.engine;

import org.junit.Test;
import ru.sfedu.engine.readers.*;


import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadersTest {

    String propPath = getClass().getClassLoader().getResource("config.properties").getPath();
    String xmlPath = getClass().getClassLoader().getResource("config.xml").getPath();
    String ymlPath = getClass().getClassLoader().getResource("config.yml").getPath();

    @Test
    public void testPropertiesUtil() {
        System.out.println("Тест: Чтение Properties");
        String dbUrl = PropertiesReader.getProperty(Constants.DB_URL, propPath);
        System.out.println("DB URL из Properties: " + dbUrl);
        assertEquals("mongodb+srv://korsuniluha_db_user:iy24oMDstk1LvTXW@economeenginetest.pytlvpv.mongodb.net/", dbUrl);
    }

    @Test
    public void testXmlUtil() {
        System.out.println("Чтение XML");
        String appName = XmlReader.getProperty("app.name", xmlPath);
        System.out.println("App Name из XML: " + appName);
        assertEquals("Economical_Engine", appName);
    }

    @Test
    public void testYamlUtil() {
        System.out.println("Чтение YAML");
        // Проверяем вложенный ключ
        String dbUrl = YamlReader.getProperty("db.url", ymlPath);
        System.out.println("DB URL из YAML: " + dbUrl);
        assertEquals("mongodb+srv://korsuniluha_db_user:iy24oMDstk1LvTXW@economeenginetest.pytlvpv.mongodb.net/", dbUrl);
    }

    @Test
    public void testGetPlanetsList() {
        System.out.println("List<String> (Планеты)");
        
        List<String> planets = Arrays.asList("Земля", "Сатурн", "Марс", "Венера");
        
        System.out.println("Список планет: " + planets);
        System.out.println("Количество планет: " + planets.size());
        
        assertTrue(planets.contains("Земля"));
        assertTrue(planets.contains("Марс"));
        assertEquals(4, planets.size());
    }

    @Test
    public void testGetMonthsMap() {
        System.out.println("Map<Integer, String> (Месяцы)");

        Map<Integer, String> months = new HashMap<>();
        months.put(1, "Январь");
        months.put(2, "Февраль");
        months.put(3, "Март");
        months.put(4, "Апрель");
        months.put(5, "Май");
        months.put(6, "Июнь");
        months.put(7, "Июль");
        months.put(8, "Август");
        months.put(9, "Сентябрь");
        months.put(10, "Октябрь");
        months.put(11, "Ноябрь");
        months.put(12, "Декабрь");

        System.out.println("Месяц под номером 1: " + months.get(1));
        System.out.println("Месяц под номером 3: " + months.get(3));
        System.out.println("Вся коллекция месяцев: " + months);

        assertEquals("Февраль", months.get(2));
        assertTrue(months.containsKey(4));
        assertEquals(12, months.size());
    }
}
