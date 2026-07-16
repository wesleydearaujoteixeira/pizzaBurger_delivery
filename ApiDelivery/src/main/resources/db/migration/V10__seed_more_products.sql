-- Mais produtos em todas as categorias (fotos Unsplash conferidas visualmente)

-- Pizzas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'PIZZA', p.price, p.image
FROM categories c,
     (VALUES
        ('Pizza Napolitana',
         'Molho de tomate, mucarela fresca, rodelas de tomate e manjericao',
         54.90, 'https://images.unsplash.com/photo-1595854341625-f33ee10dbf94?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Frango com Catupiry',
         'Frango desfiado, generosas colheradas de catupiry e oregano',
         56.90, 'https://images.unsplash.com/photo-1573821663912-6df460f9c684?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'pizzas';

-- Hamburgueres
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'BURGER', p.price, p.image
FROM categories c,
     (VALUES
        ('Chicken Crispy Burger',
         'Frango empanado crocante, coleslaw cremoso, picles e molho da casa no brioche',
         33.90, 'https://images.unsplash.com/photo-1606755962773-d324e0a13086?auto=format&fit=crop&w=800&q=70'),
        ('X-Salada da Casa',
         'Blend 160g, queijo prato, alface crespa, tomate, cebola e maionese no pao de gergelim',
         29.90, 'https://images.unsplash.com/photo-1571091718767-18b5b1457add?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'hamburgueres';

-- Bebidas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DRINK', p.price, p.image
FROM categories c,
     (VALUES
        ('Limonada Suica 500ml',
         'Limao siciliano batido com gelo e um toque de leite condensado',
         9.90, 'https://images.unsplash.com/photo-1623084921164-4a8c5c37a912?auto=format&fit=crop&w=800&q=70'),
        ('Refrigerante Cola 500ml',
         'Copo caprichado com muito gelo, servido bem gelado',
         7.90, 'https://images.unsplash.com/photo-1629654613528-5d0a2e4166de?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'bebidas';

-- Sobremesas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DESSERT', p.price, p.image
FROM categories c,
     (VALUES
        ('Cookie com Gotas de Chocolate',
         'Cookie grande de baunilha com gotas de chocolate meio amargo e flor de sal',
         9.90, 'https://images.unsplash.com/photo-1499636136210-6f4ee915583e?auto=format&fit=crop&w=800&q=70'),
        ('Acai na Tigela 500ml',
         'Acai cremoso com granola, banana, morango e frutas vermelhas',
         18.90, 'https://images.unsplash.com/photo-1684403620650-81dc661a69db?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'sobremesas';

-- Acompanhamentos
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'SIDE', p.price, p.image
FROM categories c,
     (VALUES
        ('Onion Rings',
         'Aneis de cebola empanados e fritos ate dourar, com molho barbecue',
         16.90, 'https://images.unsplash.com/photo-1639024471283-03518883512d?auto=format&fit=crop&w=800&q=70'),
        ('Batata Media Temperada',
         'Porcao individual de batatas crocantes com tempero da casa',
         9.90, 'https://images.unsplash.com/photo-1585109649139-366815a0d713?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'acompanhamentos';
