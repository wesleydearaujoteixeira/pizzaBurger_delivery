-- Catalogo completo para demonstracao: produtos com fotos (Unsplash).
-- Os dois produtos da V3 ganham imagem; os demais sao novos.

INSERT INTO categories (uuid, name, slug, icon_name, display_order)
VALUES (gen_random_uuid(), 'Acompanhamentos', 'acompanhamentos', 'french-fries', 5)
ON CONFLICT (slug) DO NOTHING;

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Classic Burger' AND image_url IS NULL;

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1554866585-cd94860890b7?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Coca-Cola Lata 350ml' AND image_url IS NULL;

-- Pizzas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'PIZZA', p.price, p.image
FROM categories c,
     (VALUES
        ('Pizza Margherita',
         'Molho de tomate italiano, mucarela de bufala, tomate e manjericao fresco',
         49.90, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Calabresa',
         'Molho de tomate, mucarela, calabresa artesanal fatiada e cebola roxa',
         54.90, 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Quatro Queijos',
         'Mucarela, provolone defumado, parmesao e catupiry original',
         59.90, 'https://images.unsplash.com/photo-1513104890138-7c749659a591?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Pepperoni',
         'Molho de tomate, mucarela e generosas fatias de pepperoni levemente picante',
         62.90, 'https://images.unsplash.com/photo-1628840042765-356cda07504e?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'pizzas';

-- Hamburgueres
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'BURGER', p.price, p.image
FROM categories c,
     (VALUES
        ('Cheddar Bacon',
         'Pao brioche, blend 160g, cheddar cremoso, bacon crocante e cebola caramelizada',
         36.90, 'https://images.unsplash.com/photo-1553979459-d2229ba7433b?auto=format&fit=crop&w=800&q=70'),
        ('Duplo Smash',
         'Dois smash burgers de 100g, queijo prato duplo, picles e molho especial',
         39.90, 'https://images.unsplash.com/photo-1607013251379-e6eecfffe234?auto=format&fit=crop&w=800&q=70'),
        ('Veggie Burger',
         'Burger de grao de bico e cogumelos, queijo vegano, rucula e tomate seco',
         34.90, 'https://images.unsplash.com/photo-1520072959219-c595dc870360?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'hamburgueres';

-- Bebidas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DRINK', p.price, p.image
FROM categories c,
     (VALUES
        ('Suco de Laranja 500ml',
         'Laranja espremida na hora, sem acucar e sem conservantes',
         9.90, 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?auto=format&fit=crop&w=800&q=70'),
        ('Agua Mineral 500ml',
         'Agua mineral sem gas, gelada',
         4.90, 'https://images.unsplash.com/photo-1548839140-29a749e1cf4d?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'bebidas';

-- Sobremesas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DESSERT', p.price, p.image
FROM categories c,
     (VALUES
        ('Petit Gateau',
         'Bolo quente de chocolate com centro cremoso e bola de sorvete de creme',
         19.90, 'https://images.unsplash.com/photo-1606313564200-e75d5e30476c?auto=format&fit=crop&w=800&q=70'),
        ('Brownie com Sorvete',
         'Brownie de chocolate meio amargo com nozes e sorvete de baunilha',
         17.90, 'https://images.unsplash.com/photo-1564355808539-22fda35bed7e?auto=format&fit=crop&w=800&q=70'),
        ('Milk-shake de Chocolate 400ml',
         'Sorvete de chocolate batido com leite e cobertura de calda quente',
         16.90, 'https://images.unsplash.com/photo-1572490122747-3968b75cc699?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'sobremesas';

-- Acompanhamentos
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'SIDE', p.price, p.image
FROM categories c,
     (VALUES
        ('Batata Frita Grande',
         'Porcao generosa de batatas crocantes com sal e alecrim',
         14.90, 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877?auto=format&fit=crop&w=800&q=70'),
        ('Frango Crispy',
         'Tiras de frango empanadas e crocantes com molho barbecue',
         18.90, 'https://images.unsplash.com/photo-1562967914-608f82629710?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'acompanhamentos';
