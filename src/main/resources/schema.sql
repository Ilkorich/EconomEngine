CREATE TABLE IF NOT EXISTS game_sessions (
    id BIGINT PRIMARY KEY,
    is_active BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS players (
    id BIGINT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    money DOUBLE PRECISION NOT NULL
);

CREATE TABLE IF NOT EXISTS buildings (
    id BIGINT PRIMARY KEY,
    player_id BIGINT NOT NULL,
    building_type VARCHAR(64),
    level INT NOT NULL,
    worker_slots INT NOT NULL,
    care_building DOUBLE PRECISION NOT NULL,
    storage_capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS workers (
    id BIGINT PRIMARY KEY,
    player_id BIGINT NOT NULL,
    building_id BIGINT NULL,
    role VARCHAR(64),
    qualification_level INT NOT NULL,
    salary DOUBLE PRECISION NOT NULL,
    productivity DOUBLE PRECISION NOT NULL,
    is_work BOOLEAN NOT NULL
);

CREATE TABLE IF NOT EXISTS goals (
    id BIGINT PRIMARY KEY,
    player_id BIGINT NOT NULL,
    goal_type VARCHAR(64),
    target_value DOUBLE PRECISION NOT NULL,
    target_entity VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS inventories (
    id BIGINT PRIMARY KEY,
    player_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS inventory_items (
    inventory_id BIGINT NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (inventory_id, resource_type),
    FOREIGN KEY (inventory_id) REFERENCES inventories(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS markets (
    id BIGINT PRIMARY KEY,
    session_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS market_prices (
    market_id BIGINT NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    price DOUBLE PRECISION NOT NULL,
    PRIMARY KEY (market_id, resource_type),
    FOREIGN KEY (market_id) REFERENCES markets(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS resource_pools (
    id BIGINT PRIMARY KEY,
    session_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS resource_pool_items (
    resource_pool_id BIGINT NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    remaining_resources INT NOT NULL,
    PRIMARY KEY (resource_pool_id, resource_type),
    FOREIGN KEY (resource_pool_id) REFERENCES resource_pools(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS recipes (
    id BIGINT PRIMARY KEY,
    session_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS recipe_components (
    recipe_id BIGINT NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    component_type VARCHAR(16) NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (recipe_id, resource_type, component_type),
    FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS trade_offers (
    id BIGINT PRIMARY KEY,
    sender_player_id BIGINT NOT NULL,
    receiver_player_id BIGINT NOT NULL,
    status VARCHAR(32)
);

CREATE TABLE IF NOT EXISTS trade_offer_resources (
    trade_offer_id BIGINT NOT NULL,
    resource_type VARCHAR(64) NOT NULL,
    direction VARCHAR(16) NOT NULL,
    quantity INT NOT NULL,
    PRIMARY KEY (trade_offer_id, resource_type, direction),
    FOREIGN KEY (trade_offer_id) REFERENCES trade_offers(id) ON DELETE CASCADE
);
