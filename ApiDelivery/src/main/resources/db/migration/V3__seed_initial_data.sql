-- Dados iniciais para desenvolvimento
INSERT INTO categories (uuid, name, slug, icon_name, display_order) VALUES
    (gen_random_uuid(), 'Pizzas', 'pizzas', 'pizza', 1),
    (gen_random_uuid(), 'Hamburgueres', 'hamburgueres', 'sandwich', 2),
    (gen_random_uuid(), 'Bebidas', 'bebidas', 'cup-soda', 3),
    (gen_random_uuid(), 'Sobremesas', 'sobremesas', 'ice-cream', 4);

INSERT INTO pizza_sizes (uuid, name, slices, max_flavors, price_factor) VALUES
    (gen_random_uuid(), 'Broto', 4, 1, 0.60),
    (gen_random_uuid(), 'Media', 6, 2, 0.80),
    (gen_random_uuid(), 'Grande', 8, 2, 1.00),
    (gen_random_uuid(), 'Familia', 12, 3, 1.30);

INSERT INTO pizza_flavors (uuid, name, ingredients, reference_price) VALUES
    (gen_random_uuid(), 'Margherita', 'Molho de tomate, mucarela, tomate e manjericao', 49.90),
    (gen_random_uuid(), 'Calabresa', 'Molho de tomate, mucarela, calabresa e cebola', 52.90),
    (gen_random_uuid(), 'Portuguesa', 'Molho, mucarela, presunto, ovo, cebola e azeitona', 56.90),
    (gen_random_uuid(), 'Quatro Queijos', 'Mucarela, provolone, parmesao e catupiry', 59.90);

INSERT INTO additionals (uuid, name, price, is_crust) VALUES
    (gen_random_uuid(), 'Borda de Catupiry', 12.00, TRUE),
    (gen_random_uuid(), 'Borda de Cheddar', 12.00, TRUE),
    (gen_random_uuid(), 'Bacon Extra', 6.00, FALSE),
    (gen_random_uuid(), 'Cheddar Extra', 5.00, FALSE);

INSERT INTO products (uuid, category_id, name, description, type, base_price)
SELECT gen_random_uuid(), c.id, 'Classic Burger',
       'Pao brioche, blend 160g, queijo prato, alface, tomate e molho da casa',
       'BURGER', 32.90
FROM categories c WHERE c.slug = 'hamburgueres';

INSERT INTO products (uuid, category_id, name, description, type, base_price)
SELECT gen_random_uuid(), c.id, 'Coca-Cola Lata 350ml', 'Gelada', 'DRINK', 6.50
FROM categories c WHERE c.slug = 'bebidas';
