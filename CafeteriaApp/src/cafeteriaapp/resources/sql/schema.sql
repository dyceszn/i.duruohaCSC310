
-- PAU Cafeteria App - Database Schema

CREATE TABLE IF NOT EXISTS users (
    id               SERIAL PRIMARY KEY,
    first_name       VARCHAR(100)   NOT NULL,
    last_name        VARCHAR(100)   NOT NULL,
    email            VARCHAR(255)   UNIQUE NOT NULL,
    password         VARCHAR(255)   NOT NULL,
    role             VARCHAR(20)    DEFAULT 'customer',  -- 'customer' or 'manager'
    account_balance  DECIMAL(10,2)  DEFAULT 0.00,
    created_at       TIMESTAMP      DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS menu_items (
    id                SERIAL PRIMARY KEY,
    name              VARCHAR(200)  NOT NULL,
    category          VARCHAR(50)   NOT NULL,  -- 'Drinks','Main Meal','Swallow','Protein','Snacks'
    price             DECIMAL(10,2) NOT NULL,
    quantity_in_stock INTEGER       DEFAULT 0,
    description       TEXT,
    image             VARCHAR(200),             -- filename only, e.g. soft_drink.png
    created_at        TIMESTAMP     DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE IF NOT EXISTS orders (
    id            SERIAL PRIMARY KEY,
    user_id       INTEGER        NOT NULL REFERENCES users(id),
    order_date    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP,
    total_amount  DECIMAL(10,2)  NOT NULL,
    status        VARCHAR(20)    DEFAULT 'pending'  -- 'pending','completed','cancelled'
);


CREATE TABLE IF NOT EXISTS order_items (
    id            SERIAL PRIMARY KEY,
    order_id      INTEGER        NOT NULL REFERENCES orders(id),
    menu_item_id  INTEGER        NOT NULL REFERENCES menu_items(id),
    quantity      INTEGER        NOT NULL,
    unit_price    DECIMAL(10,2)  NOT NULL,
    subtotal      DECIMAL(10,2)  NOT NULL
);


INSERT INTO users (first_name, last_name, email, password, role, account_balance)
VALUES ('Admin', 'Manager', 'manager@paucafe.com',
        '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW',
        'manager', 0.00)
ON CONFLICT (email) DO NOTHING;

INSERT INTO menu_items (name, category, price, quantity_in_stock, description, image) VALUES
-- Drinks
('Glass (35cl) Soft Drink',   'Drinks',    300.00,  92, 'Chilled assorted soft drinks in glass bottle (Coke / Fanta / Sprite)', 'soft_drink.png'),
('Malta Guinness Can',         'Drinks',    800.00,   5, 'Rich malt drink served in a chilled can',                               'malta_can.png'),
('Malta Guinness Glass',       'Drinks',    800.00,  19, 'Rich malt drink served in a glass bottle',                              'malta_glass.png'),
('Zobo Drink (35cl)',          'Drinks',    600.00,  68, 'Chilled hibiscus drink sweetened and spiced',                           'zobo.png'),
('Water (50cl)',               'Drinks',    250.00,  38, 'Chilled sachet or bottle water',                                        'water.png'),
('Chivita Juice (35cl)',       'Drinks',    500.00,  44, 'Assorted fruit juice in chilled pack',                                  'juice.png'),
('Chapman',                    'Drinks',   1200.00,  25, 'Nigerian cocktail with Fanta Orange and Ribena',                        'chapman.png'),
('Smoothie (35cl)',            'Drinks',   1500.00,  20, 'Fresh blended fruit smoothie of the day',                               'smoothie.png'),

-- Main Meals
('Jollof Rice',                'Main Meal', 1500.00, 60, 'Party-style jollof rice served with fried plantain',                   'jollof_rice.png'),
('Fried Rice',                 'Main Meal', 1500.00, 45, 'Vegetable fried rice with carrots and green peas',                     'fried_rice.png'),
('White Rice and Stew',        'Main Meal', 1200.00, 50, 'Plain white rice served with tomato beef stew',                        'white_rice_stew.png'),
('Spaghetti Jollof',           'Main Meal', 1400.00, 30, 'Tomato-based jollof spaghetti with chicken',                           'spaghetti.png'),
('Beans and Plantain',         'Main Meal', 1200.00, 35, 'Porridge beans served with fried ripe plantain',                       'beans_plantain.png'),
('Yam and Egg Sauce',          'Main Meal', 1300.00, 25, 'Boiled yam served with spiced egg and pepper sauce',                   'yam_egg.png'),

-- Swallow
('Eba and Egusi Soup',              'Swallow', 1800.00, 20, 'Eba served with rich egusi soup and assorted meat',              'eba_egusi.png'),
('Amala and Ewedu',                 'Swallow', 1800.00, 18, 'Amala served with ewedu soup and gbegiri',                       'amala_ewedu.png'),
('Pounded Yam and Ofe Onugbu',      'Swallow', 2000.00, 15, 'Pounded yam served with bitter leaf soup',                      'pounded_yam.png'),
('Semovita and Okra Soup',          'Swallow', 1800.00, 22, 'Semovita served with draw okra and assorted fish',               'semo_okra.png'),

-- Protein
('Grilled Chicken',            'Protein',  2500.00, 40, 'Seasoned whole chicken leg grilled to perfection',                     'grilled_chicken.png'),
('Fried Chicken',              'Protein',  2200.00, 55, 'Crispy fried chicken piece marinated in spices',                       'fried_chicken.png'),
('Beef Suya',                  'Protein',  1000.00, 60, 'Spiced grilled beef skewers with onion and tomato',                    'suya.png'),
('Boiled Egg (x2)',            'Protein',   300.00, 80, 'Hard boiled eggs served plain or with pepper',                         'boiled_egg.png'),
('Fried Fish',                 'Protein',  1500.00, 35, 'Whole tilapia fish seasoned and deep fried',                           'fried_fish.png'),

-- Snacks
('Meat Pie',                   'Snacks',   1350.00, 12, 'Baked pastry filled with seasoned minced meat and potato',             'meat_pie.png'),
('Sausage Roll',               'Snacks',    600.00, 30, 'Flaky pastry roll with seasoned sausage filling',                      'sausage_roll.png'),
('Puff Puff (6 pieces)',       'Snacks',    500.00, 50, 'Soft deep-fried dough balls lightly sweetened',                        'puff_puff.png'),
('Chin Chin (pack)',           'Snacks',    400.00, 70, 'Crunchy fried dough snack lightly sweetened',                          'chin_chin.png'),
('Egg Roll',                   'Snacks',    700.00, 40, 'Deep-fried pastry wrapped around a boiled egg',                        'egg_roll.png')
ON CONFLICT DO NOTHING;
