package ru.sfedu.engine.history;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.Test;
import ru.sfedu.engine.model.Player;
import static org.junit.Assert.*;

public class JsonUtilTest {

    @Test
    public void testObjectToJsonPositive() {
        Player p = new Player();
        p.setId(1L);
        p.setName("Ivan");
        p.setMoney(150.0);

        Optional<String> json = JsonUtil.objectToJson(p);
        assertTrue(json.isPresent());
        assertTrue(json.get().contains("\"name\":\"Ivan\""));
    }

    @Test
    public void testObjectToJsonNegative() {
        Optional<String> json = JsonUtil.objectToJson(null);
        assertTrue(json.isEmpty());
    }

    @Test
    public void testJsonToObjectPositive() {
        String json = "{\"id\":2,\"sessionId\":1,\"name\":\"Petr\",\"money\":500.0}";
        Optional<Player> player = JsonUtil.jsonToObject(json, Player.class);
        assertTrue(player.isPresent());
        assertEquals("Petr", player.get().getName());
        assertEquals(500.0, player.get().getMoney(), 0.0001);
    }

    @Test
    public void testJsonToObjectNegative() {
        Optional<Player> player = JsonUtil.jsonToObject("{broken_json", Player.class);
        assertTrue(player.isEmpty());
    }

    @Test
    public void testObjectToMapPositive() {
        Player p = new Player();
        p.setId(3L);
        p.setName("Anna");
        p.setMoney(300.0);

        Map<String, Object> map = JsonUtil.objectToMap(p);
        assertFalse(map.isEmpty());
        assertEquals("Anna", map.get("name"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testObjectToMapNegative() {
        JsonUtil.objectToMap(null);
    }

    @Test
    public void testObjectListToJsonArrayPositive() {
        Player p = new Player();
        p.setId(4L);
        p.setName("Olga");
        p.setMoney(200.0);

        List< Map<String, Object> > jsonList = JsonUtil.objectListToJsonArray(List.of(p));
        assertEquals(1, jsonList.size());
        assertEquals("Olga", jsonList.get(0).get("name"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testObjectListToJsonArrayNegative() {
        JsonUtil.objectListToJsonArray(null);
    }

    @Test
    public void testJsonArrayToObjectListPositive() {
        Player p = new Player();
        p.setId(5L);
        p.setName("Dmitry");
        p.setMoney(400.0);

        List< Map<String, Object> > jsonList = JsonUtil.objectListToJsonArray(List.of(p));
        List<Player> restored = JsonUtil.jsonArrayToObjectList(jsonList, Player.class);

        assertEquals(1, restored.size());
        assertEquals("Dmitry", restored.get(0).getName());
        assertEquals(400.0, restored.get(0).getMoney(), 0.0001);
    }

    @Test(expected = ClassCastException.class)
    public void testJsonArrayToObjectListNegative() {
        JsonUtil.jsonArrayToObjectList(null, Player.class);
    }
}
