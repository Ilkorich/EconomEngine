package ru.sfedu.engine.api.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import ru.sfedu.engine.api.Identifiable;
import ru.sfedu.engine.exception.DataProviderException;
import ru.sfedu.engine.model.Building;
import ru.sfedu.engine.model.BuildingType;
import ru.sfedu.engine.model.GameSession;
import ru.sfedu.engine.model.Goal;
import ru.sfedu.engine.model.GoalType;
import ru.sfedu.engine.model.Inventory;
import ru.sfedu.engine.model.Market;
import ru.sfedu.engine.model.Player;
import ru.sfedu.engine.model.Recipe;
import ru.sfedu.engine.model.ResourcePool;
import ru.sfedu.engine.model.ResourceType;
import ru.sfedu.engine.model.TradeOffer;
import ru.sfedu.engine.model.TradeStatus;
import ru.sfedu.engine.model.Worker;
import ru.sfedu.engine.model.WorkerRole;

/**
 * Реестр JDBC-мапперов для всех сущностей предметной области.
 */
public final class JdbcMapperRegistry {

    private static final Map< Class<?>, JdbcEntityMapper<?> > MAPPERS = new HashMap<>();

    static {
        MAPPERS.put(GameSession.class, new GameSessionMapper());
        MAPPERS.put(Player.class, new PlayerMapper());
        MAPPERS.put(Building.class, new BuildingMapper());
        MAPPERS.put(Worker.class, new WorkerMapper());
        MAPPERS.put(Goal.class, new GoalMapper());
        MAPPERS.put(Inventory.class, new InventoryMapper());
        MAPPERS.put(Market.class, new MarketMapper());
        MAPPERS.put(ResourcePool.class, new ResourcePoolMapper());
        MAPPERS.put(Recipe.class, new RecipeMapper());
        MAPPERS.put(TradeOffer.class, new TradeOfferMapper());
    }

    private JdbcMapperRegistry() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Identifiable> JdbcEntityMapper<T> getMapper(Class<T> type) {
        JdbcEntityMapper<T> mapper = (JdbcEntityMapper<T>) MAPPERS.get(type);
        if (mapper == null) {
            throw new DataProviderException("No JDBC mapper registered for entity: " + type.getName());
        }
        return mapper;
    }

    private static boolean deleteById(Connection conn, String table, long id) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement("DELETE FROM " + table + " WHERE id = ?")) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    // --- 1. GameSession ---

    private static class GameSessionMapper implements JdbcEntityMapper<GameSession> {
        @Override
        public void save(Connection conn, GameSession s) throws SQLException {
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE game_sessions SET is_active = ? WHERE id = ?")) {
                st.setBoolean(1, s.isActive());
                st.setLong(2, s.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO game_sessions (id, is_active) VALUES (?, ?)")) {
                    st.setLong(1, s.getId());
                    st.setBoolean(2, s.isActive());
                    st.executeUpdate();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "game_sessions", id);
        }

        @Override
        public Optional<GameSession> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, is_active FROM game_sessions WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        }

        @Override
        public List<GameSession> findAll(Connection conn) throws SQLException {
            List<GameSession> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, is_active FROM game_sessions ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        private GameSession map(ResultSet rs) throws SQLException {
            GameSession s = new GameSession();
            s.setId(rs.getLong("id"));
            s.setActive(rs.getBoolean("is_active"));
            return s;
        }
    }

    // --- 2. Player ---

    private static class PlayerMapper implements JdbcEntityMapper<Player> {
        @Override
        public void save(Connection conn, Player p) throws SQLException {
            if (p.getName() == null) {
                throw new DataProviderException("Player name must not be null");
            }
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE players SET session_id = ?, name = ?, money = ? WHERE id = ?")) {
                st.setLong(1, p.getSessionId());
                st.setString(2, p.getName());
                st.setDouble(3, p.getMoney());
                st.setLong(4, p.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO players (id, session_id, name, money) VALUES (?, ?, ?, ?)")) {
                    st.setLong(1, p.getId());
                    st.setLong(2, p.getSessionId());
                    st.setString(3, p.getName());
                    st.setDouble(4, p.getMoney());
                    st.executeUpdate();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "players", id);
        }

        @Override
        public Optional<Player> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id, name, money FROM players WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        }

        @Override
        public List<Player> findAll(Connection conn) throws SQLException {
            List<Player> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id, name, money FROM players ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        private Player map(ResultSet rs) throws SQLException {
            Player p = new Player();
            p.setId(rs.getLong("id"));
            p.setSessionId(rs.getLong("session_id"));
            p.setName(rs.getString("name"));
            p.setMoney(rs.getDouble("money"));
            return p;
        }
    }

    // --- 3. Building ---

    private static class BuildingMapper implements JdbcEntityMapper<Building> {
        @Override
        public void save(Connection conn, Building b) throws SQLException {
            String typeName = b.getType() != null ? b.getType().name() : null;
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE buildings SET player_id=?, building_type=?, level=?, worker_slots=?, "
                            + "care_building=?, storage_capacity=? WHERE id=?")) {
                st.setLong(1, b.getPlayerId());
                st.setString(2, typeName);
                st.setInt(3, b.getLevel());
                st.setInt(4, b.getWorkerSlots());
                st.setDouble(5, b.getCareBuilding());
                st.setInt(6, b.getStorageCapacity());
                st.setLong(7, b.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO buildings (id, player_id, building_type, level, worker_slots, "
                                + "care_building, storage_capacity) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                    st.setLong(1, b.getId());
                    st.setLong(2, b.getPlayerId());
                    st.setString(3, typeName);
                    st.setInt(4, b.getLevel());
                    st.setInt(5, b.getWorkerSlots());
                    st.setDouble(6, b.getCareBuilding());
                    st.setInt(7, b.getStorageCapacity());
                    st.executeUpdate();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "buildings", id);
        }

        @Override
        public Optional<Building> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, building_type, level, worker_slots, care_building, storage_capacity "
                            + "FROM buildings WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        }

        @Override
        public List<Building> findAll(Connection conn) throws SQLException {
            List<Building> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, building_type, level, worker_slots, care_building, storage_capacity "
                            + "FROM buildings ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        private Building map(ResultSet rs) throws SQLException {
            Building b = new Building();
            b.setId(rs.getLong("id"));
            b.setPlayerId(rs.getLong("player_id"));
            String t = rs.getString("building_type");
            b.setType(t != null ? BuildingType.valueOf(t) : null);
            b.setLevel(rs.getInt("level"));
            b.setWorkerSlots(rs.getInt("worker_slots"));
            b.setCareBuilding(rs.getDouble("care_building"));
            b.setStorageCapacity(rs.getInt("storage_capacity"));
            return b;
        }
    }

    // --- 4. Worker ---

    private static class WorkerMapper implements JdbcEntityMapper<Worker> {
        @Override
        public void save(Connection conn, Worker w) throws SQLException {
            String roleName = w.getRole() != null ? w.getRole().name() : null;
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE workers SET player_id=?, building_id=?, role=?, qualification_level=?, "
                            + "salary=?, productivity=?, is_work=? WHERE id=?")) {
                st.setLong(1, w.getPlayerId());
                if (w.getIdPlaceOfWork() != null) st.setLong(2, w.getIdPlaceOfWork());
                else st.setNull(2, Types.BIGINT);
                st.setString(3, roleName);
                st.setInt(4, w.getQualificationLevel());
                st.setDouble(5, w.getSalary());
                st.setDouble(6, w.getProductivity());
                st.setBoolean(7, w.isWork());
                st.setLong(8, w.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO workers (id, player_id, building_id, role, qualification_level, "
                                + "salary, productivity, is_work) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                    st.setLong(1, w.getId());
                    st.setLong(2, w.getPlayerId());
                    if (w.getIdPlaceOfWork() != null) st.setLong(3, w.getIdPlaceOfWork());
                    else st.setNull(3, Types.BIGINT);
                    st.setString(4, roleName);
                    st.setInt(5, w.getQualificationLevel());
                    st.setDouble(6, w.getSalary());
                    st.setDouble(7, w.getProductivity());
                    st.setBoolean(8, w.isWork());
                    st.executeUpdate();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "workers", id);
        }

        @Override
        public Optional<Worker> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, building_id, role, qualification_level, salary, productivity, is_work "
                            + "FROM workers WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        }

        @Override
        public List<Worker> findAll(Connection conn) throws SQLException {
            List<Worker> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, building_id, role, qualification_level, salary, productivity, is_work "
                            + "FROM workers ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        private Worker map(ResultSet rs) throws SQLException {
            Worker w = new Worker();
            w.setId(rs.getLong("id"));
            w.setPlayerId(rs.getLong("player_id"));
            long bId = rs.getLong("building_id");
            w.setIdPlaceOfWork(rs.wasNull() ? null : bId);
            String r = rs.getString("role");
            w.setRole(r != null ? WorkerRole.valueOf(r) : null);
            w.setQualificationLevel(rs.getInt("qualification_level"));
            w.setSalary(rs.getDouble("salary"));
            w.setProductivity(rs.getDouble("productivity"));
            w.setWork(rs.getBoolean("is_work"));
            return w;
        }
    }

    // --- 5. Goal ---

    private static class GoalMapper implements JdbcEntityMapper<Goal> {
        @Override
        public void save(Connection conn, Goal g) throws SQLException {
            String typeName = g.getType() != null ? g.getType().name() : null;
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE goals SET player_id=?, goal_type=?, target_value=?, target_entity=? WHERE id=?")) {
                st.setLong(1, g.getPlayerId());
                st.setString(2, typeName);
                st.setDouble(3, g.getTargetValue());
                st.setString(4, g.getTargetEntity());
                st.setLong(5, g.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO goals (id, player_id, goal_type, target_value, target_entity) VALUES (?, ?, ?, ?, ?)")) {
                    st.setLong(1, g.getId());
                    st.setLong(2, g.getPlayerId());
                    st.setString(3, typeName);
                    st.setDouble(4, g.getTargetValue());
                    st.setString(5, g.getTargetEntity());
                    st.executeUpdate();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "goals", id);
        }

        @Override
        public Optional<Goal> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, goal_type, target_value, target_entity FROM goals WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next() ? Optional.of(map(rs)) : Optional.empty();
                }
            }
        }

        @Override
        public List<Goal> findAll(Connection conn) throws SQLException {
            List<Goal> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id, goal_type, target_value, target_entity FROM goals ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
            return list;
        }

        private Goal map(ResultSet rs) throws SQLException {
            Goal g = new Goal();
            g.setId(rs.getLong("id"));
            g.setPlayerId(rs.getLong("player_id"));
            String t = rs.getString("goal_type");
            g.setType(t != null ? GoalType.valueOf(t) : null);
            g.setTargetValue(rs.getDouble("target_value"));
            g.setTargetEntity(rs.getString("target_entity"));
            return g;
        }
    }

    // --- 6. Inventory (+ inventory_items) ---

    private static class InventoryMapper implements JdbcEntityMapper<Inventory> {
        @Override
        public void save(Connection conn, Inventory inv) throws SQLException {
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE inventories SET player_id = ? WHERE id = ?")) {
                st.setLong(1, inv.getPlayerId());
                st.setLong(2, inv.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO inventories (id, player_id) VALUES (?, ?)")) {
                    st.setLong(1, inv.getId());
                    st.setLong(2, inv.getPlayerId());
                    st.executeUpdate();
                }
            }
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM inventory_items WHERE inventory_id = ?")) {
                del.setLong(1, inv.getId());
                del.executeUpdate();
            }
            if (inv.getItems() != null && !inv.getItems().isEmpty()) {
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO inventory_items (inventory_id, resource_type, quantity) VALUES (?, ?, ?)")) {
                    for (Map.Entry<ResourceType, Integer> entry : inv.getItems().entrySet()) {
                        ins.setLong(1, inv.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setInt(3, entry.getValue());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "inventories", id);
        }

        @Override
        public Optional<Inventory> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id FROM inventories WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(mapWithItems(conn, rs));
                }
            }
        }

        @Override
        public List<Inventory> findAll(Connection conn) throws SQLException {
            List<Inventory> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, player_id FROM inventories ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapWithItems(conn, rs));
            }
            return list;
        }

        private Inventory mapWithItems(Connection conn, ResultSet rs) throws SQLException {
            Inventory inv = new Inventory();
            inv.setId(rs.getLong("id"));
            inv.setPlayerId(rs.getLong("player_id"));
            Map<ResourceType, Integer> items = new HashMap<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT resource_type, quantity FROM inventory_items WHERE inventory_id = ?")) {
                st.setLong(1, inv.getId());
                try (ResultSet irs = st.executeQuery()) {
                    while (irs.next()) {
                        items.put(ResourceType.valueOf(irs.getString("resource_type")), irs.getInt("quantity"));
                    }
                }
            }
            inv.setItems(items);
            return inv;
        }
    }

    // --- 7. Market (+ market_prices) ---

    private static class MarketMapper implements JdbcEntityMapper<Market> {
        @Override
        public void save(Connection conn, Market m) throws SQLException {
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE markets SET session_id = ? WHERE id = ?")) {
                st.setLong(1, m.getSessionId());
                st.setLong(2, m.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO markets (id, session_id) VALUES (?, ?)")) {
                    st.setLong(1, m.getId());
                    st.setLong(2, m.getSessionId());
                    st.executeUpdate();
                }
            }
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM market_prices WHERE market_id = ?")) {
                del.setLong(1, m.getId());
                del.executeUpdate();
            }
            if (m.getPrices() != null && !m.getPrices().isEmpty()) {
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO market_prices (market_id, resource_type, price) VALUES (?, ?, ?)")) {
                    for (Map.Entry<ResourceType, Double> entry : m.getPrices().entrySet()) {
                        ins.setLong(1, m.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setDouble(3, entry.getValue());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "markets", id);
        }

        @Override
        public Optional<Market> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM markets WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(mapWithPrices(conn, rs));
                }
            }
        }

        @Override
        public List<Market> findAll(Connection conn) throws SQLException {
            List<Market> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM markets ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapWithPrices(conn, rs));
            }
            return list;
        }

        private Market mapWithPrices(Connection conn, ResultSet rs) throws SQLException {
            Market m = new Market();
            m.setId(rs.getLong("id"));
            m.setSessionId(rs.getLong("session_id"));
            Map<ResourceType, Double> prices = new HashMap<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT resource_type, price FROM market_prices WHERE market_id = ?")) {
                st.setLong(1, m.getId());
                try (ResultSet prs = st.executeQuery()) {
                    while (prs.next()) {
                        prices.put(ResourceType.valueOf(prs.getString("resource_type")), prs.getDouble("price"));
                    }
                }
            }
            m.setPrices(prices);
            return m;
        }
    }

    // --- 8. ResourcePool (+ resource_pool_items) ---

    private static class ResourcePoolMapper implements JdbcEntityMapper<ResourcePool> {
        @Override
        public void save(Connection conn, ResourcePool rp) throws SQLException {
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE resource_pools SET session_id = ? WHERE id = ?")) {
                st.setLong(1, rp.getSessionId());
                st.setLong(2, rp.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO resource_pools (id, session_id) VALUES (?, ?)")) {
                    st.setLong(1, rp.getId());
                    st.setLong(2, rp.getSessionId());
                    st.executeUpdate();
                }
            }
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM resource_pool_items WHERE resource_pool_id = ?")) {
                del.setLong(1, rp.getId());
                del.executeUpdate();
            }
            if (rp.getRemainingResources() != null && !rp.getRemainingResources().isEmpty()) {
                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO resource_pool_items (resource_pool_id, resource_type, remaining_resources) VALUES (?, ?, ?)")) {
                    for (Map.Entry<ResourceType, Integer> entry : rp.getRemainingResources().entrySet()) {
                        ins.setLong(1, rp.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setInt(3, entry.getValue());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "resource_pools", id);
        }

        @Override
        public Optional<ResourcePool> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM resource_pools WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(mapWithItems(conn, rs));
                }
            }
        }

        @Override
        public List<ResourcePool> findAll(Connection conn) throws SQLException {
            List<ResourcePool> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM resource_pools ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapWithItems(conn, rs));
            }
            return list;
        }

        private ResourcePool mapWithItems(Connection conn, ResultSet rs) throws SQLException {
            ResourcePool rp = new ResourcePool();
            rp.setId(rs.getLong("id"));
            rp.setSessionId(rs.getLong("session_id"));
            Map<ResourceType, Integer> items = new HashMap<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT resource_type, remaining_resources FROM resource_pool_items WHERE resource_pool_id = ?")) {
                st.setLong(1, rp.getId());
                try (ResultSet irs = st.executeQuery()) {
                    while (irs.next()) {
                        items.put(ResourceType.valueOf(irs.getString("resource_type")), irs.getInt("remaining_resources"));
                    }
                }
            }
            rp.setRemainingResources(items);
            return rp;
        }
    }

    // --- 9. Recipe (+ recipe_components) ---

    private static class RecipeMapper implements JdbcEntityMapper<Recipe> {
        @Override
        public void save(Connection conn, Recipe r) throws SQLException {
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE recipes SET session_id = ? WHERE id = ?")) {
                st.setLong(1, r.getSessionId());
                st.setLong(2, r.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO recipes (id, session_id) VALUES (?, ?)")) {
                    st.setLong(1, r.getId());
                    st.setLong(2, r.getSessionId());
                    st.executeUpdate();
                }
            }
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM recipe_components WHERE recipe_id = ?")) {
                del.setLong(1, r.getId());
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO recipe_components (recipe_id, resource_type, component_type, quantity) VALUES (?, ?, ?, ?)")) {
                if (r.getInput() != null) {
                    for (Map.Entry<ResourceType, Integer> entry : r.getInput().entrySet()) {
                        ins.setLong(1, r.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setString(3, "INPUT");
                        ins.setInt(4, entry.getValue());
                        ins.addBatch();
                    }
                }
                if (r.getOutput() != null) {
                    for (Map.Entry<ResourceType, Integer> entry : r.getOutput().entrySet()) {
                        ins.setLong(1, r.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setString(3, "OUTPUT");
                        ins.setInt(4, entry.getValue());
                        ins.addBatch();
                    }
                }
                ins.executeBatch();
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "recipes", id);
        }

        @Override
        public Optional<Recipe> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM recipes WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(mapWithComponents(conn, rs));
                }
            }
        }

        @Override
        public List<Recipe> findAll(Connection conn) throws SQLException {
            List<Recipe> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, session_id FROM recipes ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapWithComponents(conn, rs));
            }
            return list;
        }

        private Recipe mapWithComponents(Connection conn, ResultSet rs) throws SQLException {
            Recipe r = new Recipe();
            r.setId(rs.getLong("id"));
            r.setSessionId(rs.getLong("session_id"));
            Map<ResourceType, Integer> input = new HashMap<>();
            Map<ResourceType, Integer> output = new HashMap<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT resource_type, component_type, quantity FROM recipe_components WHERE recipe_id = ?")) {
                st.setLong(1, r.getId());
                try (ResultSet crs = st.executeQuery()) {
                    while (crs.next()) {
                        ResourceType rt = ResourceType.valueOf(crs.getString("resource_type"));
                        int qty = crs.getInt("quantity");
                        if ("INPUT".equals(crs.getString("component_type"))) {
                            input.put(rt, qty);
                        } else {
                            output.put(rt, qty);
                        }
                    }
                }
            }
            r.setInput(input);
            r.setOutput(output);
            return r;
        }
    }

    // --- 10. TradeOffer (+ trade_offer_resources) ---

    private static class TradeOfferMapper implements JdbcEntityMapper<TradeOffer> {
        @Override
        public void save(Connection conn, TradeOffer t) throws SQLException {
            String statusName = t.getStatus() != null ? t.getStatus().name() : null;
            int updated;
            try (PreparedStatement st = conn.prepareStatement(
                    "UPDATE trade_offers SET sender_player_id=?, receiver_player_id=?, status=? WHERE id=?")) {
                st.setLong(1, t.getSenderPlayerId());
                st.setLong(2, t.getReceiverPlayerId());
                st.setString(3, statusName);
                st.setLong(4, t.getId());
                updated = st.executeUpdate();
            }
            if (updated == 0) {
                try (PreparedStatement st = conn.prepareStatement(
                        "INSERT INTO trade_offers (id, sender_player_id, receiver_player_id, status) VALUES (?, ?, ?, ?)")) {
                    st.setLong(1, t.getId());
                    st.setLong(2, t.getSenderPlayerId());
                    st.setLong(3, t.getReceiverPlayerId());
                    st.setString(4, statusName);
                    st.executeUpdate();
                }
            }
            try (PreparedStatement del = conn.prepareStatement(
                    "DELETE FROM trade_offer_resources WHERE trade_offer_id = ?")) {
                del.setLong(1, t.getId());
                del.executeUpdate();
            }
            try (PreparedStatement ins = conn.prepareStatement(
                    "INSERT INTO trade_offer_resources (trade_offer_id, resource_type, direction, quantity) VALUES (?, ?, ?, ?)")) {
                if (t.getOfferedResources() != null) {
                    for (Map.Entry<ResourceType, Integer> entry : t.getOfferedResources().entrySet()) {
                        ins.setLong(1, t.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setString(3, "OFFERED");
                        ins.setInt(4, entry.getValue());
                        ins.addBatch();
                    }
                }
                if (t.getRequestedResources() != null) {
                    for (Map.Entry<ResourceType, Integer> entry : t.getRequestedResources().entrySet()) {
                        ins.setLong(1, t.getId());
                        ins.setString(2, entry.getKey().name());
                        ins.setString(3, "REQUESTED");
                        ins.setInt(4, entry.getValue());
                        ins.addBatch();
                    }
                }
                ins.executeBatch();
            }
        }

        @Override
        public boolean delete(Connection conn, long id) throws SQLException {
            return deleteById(conn, "trade_offers", id);
        }

        @Override
        public Optional<TradeOffer> findById(Connection conn, long id) throws SQLException {
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, sender_player_id, receiver_player_id, status FROM trade_offers WHERE id = ?")) {
                st.setLong(1, id);
                try (ResultSet rs = st.executeQuery()) {
                    if (!rs.next()) return Optional.empty();
                    return Optional.of(mapWithResources(conn, rs));
                }
            }
        }

        @Override
        public List<TradeOffer> findAll(Connection conn) throws SQLException {
            List<TradeOffer> list = new ArrayList<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT id, sender_player_id, receiver_player_id, status FROM trade_offers ORDER BY id");
                 ResultSet rs = st.executeQuery()) {
                while (rs.next()) list.add(mapWithResources(conn, rs));
            }
            return list;
        }

        private TradeOffer mapWithResources(Connection conn, ResultSet rs) throws SQLException {
            TradeOffer t = new TradeOffer();
            t.setId(rs.getLong("id"));
            t.setSenderPlayerId(rs.getLong("sender_player_id"));
            t.setReceiverPlayerId(rs.getLong("receiver_player_id"));
            String s = rs.getString("status");
            t.setStatus(s != null ? TradeStatus.valueOf(s) : null);

            Map<ResourceType, Integer> offered = new HashMap<>();
            Map<ResourceType, Integer> requested = new HashMap<>();
            try (PreparedStatement st = conn.prepareStatement(
                    "SELECT resource_type, direction, quantity FROM trade_offer_resources WHERE trade_offer_id = ?")) {
                st.setLong(1, t.getId());
                try (ResultSet rrs = st.executeQuery()) {
                    while (rrs.next()) {
                        ResourceType rt = ResourceType.valueOf(rrs.getString("resource_type"));
                        int qty = rrs.getInt("quantity");
                        if ("OFFERED".equals(rrs.getString("direction"))) {
                            offered.put(rt, qty);
                        } else {
                            requested.put(rt, qty);
                        }
                    }
                }
            }
            t.setOfferedResources(offered);
            t.setRequestedResources(requested);
            return t;
        }
    }
}
