package ru.sfedu.engine;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import org.junit.After;
import org.junit.Test;
import ru.sfedu.engine.readers.PropertiesReader;
import ru.sfedu.engine.readers.XmlReader;
import ru.sfedu.engine.readers.YamlReader;
import ru.sfedu.engine.util.PathUtil;
import static org.junit.Assert.*;

public class ReadersTest {

    @After
    public void cleanSystemProperties() {
        System.clearProperty(Constants.CONFIG_PATH_PROPERTIES);
        System.clearProperty(Constants.CONFIG_PATH_XML);
        System.clearProperty(Constants.CONFIG_PATH_YML);
        System.clearProperty("custom.test.key");
    }

    // --- PropertiesReader ---

    @Test
    public void testPropertiesGetPropertyPositive() {
        String dbUrl = PropertiesReader.getProperty(Constants.DB_URL, Constants.DEFAULT_PROPERTIES_CONFIG);
        assertEquals(Constants.DEFAULT_DB_URL, dbUrl);
    }

    @Test
    public void testPropertiesGetPropertyNegative() {
        String missing = PropertiesReader.getProperty("non.existent.key", Constants.DEFAULT_PROPERTIES_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testPropertiesGetListPositive() {
        List<String> planets = PropertiesReader.getList(Constants.PLANETS_LIST_KEY, Constants.DEFAULT_PROPERTIES_CONFIG);
        assertEquals(4, planets.size());
        assertTrue(planets.contains("Земля"));
        assertTrue(planets.contains("Марс"));
    }

    @Test
    public void testPropertiesGetListNegative() {
        List<String> missing = PropertiesReader.getList("unknown.list", Constants.DEFAULT_PROPERTIES_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testPropertiesGetMapPositive() {
        Map<Integer, String> months = PropertiesReader.getMap(Constants.MONTHS_MAP_KEY, Constants.DEFAULT_PROPERTIES_CONFIG);
        assertEquals(12, months.size());
        assertEquals("Январь", months.get(1));
        assertEquals("Февраль", months.get(2));
    }

    @Test
    public void testPropertiesGetMapNegative() {
        Map<Integer, String> missing = PropertiesReader.getMap("unknown.map", Constants.DEFAULT_PROPERTIES_CONFIG);
        assertTrue(missing.isEmpty());
    }

    // --- XmlReader ---

    @Test
    public void testXmlGetPropertyPositive() {
        String appName = XmlReader.getProperty(Constants.APP_NAME, Constants.DEFAULT_XML_CONFIG);
        assertEquals("Economical_Engine", appName);
    }

    @Test
    public void testXmlGetPropertyNegative() {
        String missing = XmlReader.getProperty("non.existent.tag", Constants.DEFAULT_XML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testXmlGetListPositive() {
        List<String> planets = XmlReader.getList(Constants.PLANETS_LIST_KEY, Constants.DEFAULT_XML_CONFIG);
        assertEquals(4, planets.size());
        assertTrue(planets.contains("Сатурн"));
        assertTrue(planets.contains("Венера"));
    }

    @Test
    public void testXmlGetListNegative() {
        List<String> missing = XmlReader.getList("unknown.list", Constants.DEFAULT_XML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testXmlGetMapPositive() {
        Map<Integer, String> months = XmlReader.getMap(Constants.MONTHS_MAP_KEY, Constants.DEFAULT_XML_CONFIG);
        assertEquals(12, months.size());
        assertEquals("Март", months.get(3));
        assertEquals("Декабрь", months.get(12));
    }

    @Test
    public void testXmlGetMapNegative() {
        Map<Integer, String> missing = XmlReader.getMap("unknown.map", Constants.DEFAULT_XML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    // --- YamlReader ---

    @Test
    public void testYamlGetPropertyPositive() {
        String dbUrl = YamlReader.getProperty(Constants.DB_URL, Constants.DEFAULT_YML_CONFIG);
        assertEquals(Constants.DEFAULT_DB_URL, dbUrl);
    }

    @Test
    public void testYamlGetPropertyNegative() {
        String missing = YamlReader.getProperty("unknown.nested.key", Constants.DEFAULT_YML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testYamlGetListPositive() {
        List<String> planets = YamlReader.getList(Constants.PLANETS_LIST_KEY, Constants.DEFAULT_YML_CONFIG);
        assertEquals(4, planets.size());
        assertTrue(planets.contains("Земля"));
        assertTrue(planets.contains("Венера"));
    }

    @Test
    public void testYamlGetListNegative() {
        List<String> missing = YamlReader.getList("unknown.list", Constants.DEFAULT_YML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    @Test
    public void testYamlGetMapPositive() {
        Map<Integer, String> months = YamlReader.getMap(Constants.MONTHS_MAP_KEY, Constants.DEFAULT_YML_CONFIG);
        assertEquals(12, months.size());
        assertEquals("Апрель", months.get(4));
        assertEquals("Ноябрь", months.get(11));
    }

    @Test
    public void testYamlGetMapNegative() {
        Map<Integer, String> missing = YamlReader.getMap("unknown.map", Constants.DEFAULT_YML_CONFIG);
        assertTrue(missing.isEmpty());
    }

    // --- PathUtil ---

    @Test
    public void testResolvePathPositive() {
        System.setProperty("custom.test.key", "/custom/override/path");
        String resolved = PathUtil.resolvePath("custom.test.key", "fallback/path");
        assertEquals("/custom/override/path", resolved);
    }

    @Test
    public void testResolvePathNegative() {
        String resolved = PathUtil.resolvePath("non.existent.key", "fallback/path");
        assertEquals("fallback/path", resolved);
    }

    @Test
    public void testOpenResourceOrFilePositive() throws Exception {
        try (InputStream is = PathUtil.openResourceOrFile(Constants.DEFAULT_PROPERTIES_CONFIG)) {
            assertNotNull(is);
        }
    }

    @Test(expected = IOException.class)
    public void testOpenResourceOrFileNegative() throws Exception {
        PathUtil.openResourceOrFile("definitely_missing_file_12345.properties");
    }
}