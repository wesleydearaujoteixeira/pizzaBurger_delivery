-- Povoamento do cardapio: nova categoria Combos e mais produtos em todas
-- as categorias (fotos Unsplash conferidas visualmente).

INSERT INTO categories (uuid, name, slug, icon_name, display_order)
VALUES (gen_random_uuid(), 'Combos', 'combos', 'package', 6)
ON CONFLICT (slug) DO NOTHING;

-- Pizzas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'PIZZA', p.price, p.image
FROM categories c,
     (VALUES
        ('Pizza da Casa',
         'Mucarela, ovo, azeitonas pretas e oregano ao molho de tomate',
         57.90, 'https://images.unsplash.com/photo-1571066811602-716837d681de?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Vegetariana',
         'Abobrinha, pimentao, milho, azeitonas e cebola roxa com mucarela',
         52.90, 'https://images.unsplash.com/photo-1552539618-7eec9b4d1796?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Mista',
         'Presunto, calabresa, pepperoni e mucarela ao molho de tomate',
         58.90, 'https://images.unsplash.com/photo-1628840042765-356cda07504e?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Frango Barbecue',
         'Frango desfiado ao molho barbecue, abacaxi e cebola roxa',
         56.90, 'https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?auto=format&fit=crop&w=800&q=70'),
        ('Pizza Rucula com Burrata',
         'Molho de tomate, burrata cremosa e rucula fresca',
         61.90, 'https://images.unsplash.com/photo-1593560708920-61dd98c46a4e?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'pizzas';

-- Hamburgueres
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'BURGER', p.price, p.image
FROM categories c,
     (VALUES
        ('Duplo Cheddar Bacon',
         'Dois blends de 100g, dobro de cheddar, bacon e cebola caramelizada no pao de gergelim',
         41.90, 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?auto=format&fit=crop&w=800&q=70'),
        ('X-Bacon com Ovo',
         'Blend 160g, bacon crocante, ovo frito, queijo prato, alface e tomate',
         35.90, 'https://images.unsplash.com/photo-1550317138-10000687a72b?auto=format&fit=crop&w=800&q=70'),
        ('Burger da Casa',
         'Blend 160g, presunto grelhado, mucarela e cascata de cheddar cremoso',
         38.90, 'https://images.unsplash.com/photo-1565299507177-b0ac66763828?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'hamburgueres';

-- Bebidas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DRINK', p.price, p.image
FROM categories c,
     (VALUES
        ('Suco de Manga 500ml',
         'Manga madura batida na hora, servida bem gelada',
         10.90, 'https://images.unsplash.com/photo-1623065422902-30a2d299bbe4?auto=format&fit=crop&w=800&q=70'),
        ('Smoothie de Frutas Vermelhas 400ml',
         'Morango, mirtilo e amora batidos com gelo',
         13.90, 'https://images.unsplash.com/photo-1553530666-ba11a7da3888?auto=format&fit=crop&w=800&q=70'),
        ('Refresco de Morango com Hortela 400ml',
         'Morangos macerados com hortela, gelo e um toque citrico',
         11.90, 'https://images.unsplash.com/photo-1560508180-03f285f67ded?auto=format&fit=crop&w=800&q=70'),
        ('Soda Italiana de Frutas Vermelhas',
         'Soda gelada com roma, frutas vermelhas e ervas frescas',
         12.90, 'https://images.unsplash.com/photo-1595981267035-7b04ca84a82d?auto=format&fit=crop&w=800&q=70'),
        ('Cha Mate Gelado com Limao 500ml',
         'Cha mate gelado com rodelas de limao e hortela',
         8.90, 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?auto=format&fit=crop&w=800&q=70'),
        ('Chopp Artesanal 400ml',
         'Chopp claro e gelado com colarinho cremoso',
         12.90, 'https://images.unsplash.com/photo-1608270586620-248524c67de9?auto=format&fit=crop&w=800&q=70'),
        ('Coca-Cola Zero Lata 350ml',
         'Gelada, zero acucar',
         6.50, 'https://images.unsplash.com/photo-1543253687-c931c8e01820?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'bebidas';

-- Sobremesas
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'DESSERT', p.price, p.image
FROM categories c,
     (VALUES
        ('Torta de Limao',
         'Massa amanteigada, creme de limao e merengue macaricado',
         15.90, 'https://images.unsplash.com/photo-1519915028121-7d3463d20b13?auto=format&fit=crop&w=800&q=70'),
        ('Bolo de Frutas Vermelhas',
         'Fatia generosa de bolo com creme e framboesas frescas',
         14.90, 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?auto=format&fit=crop&w=800&q=70'),
        ('Bolo Mousse de Chocolate',
         'Camadas de mousse de chocolate belga com cobertura de ganache',
         16.90, 'https://images.unsplash.com/photo-1602351447937-745cb720612f?auto=format&fit=crop&w=800&q=70'),
        ('Cheesecake de Frutas Vermelhas',
         'Fatia cremosa com calda de mirtilo e massa crocante',
         16.90, 'https://images.unsplash.com/photo-1533134242443-d4fd215305ad?auto=format&fit=crop&w=800&q=70'),
        ('Sundae de Caramelo com Brownie',
         'Sorvete de creme sobre brownie quente com calda de caramelo',
         15.90, 'https://images.unsplash.com/photo-1551024506-0bccd828d307?auto=format&fit=crop&w=800&q=70'),
        ('Milk-shake de Baunilha 400ml',
         'Sorvete de baunilha batido com leite e chantilly',
         15.90, 'https://images.unsplash.com/photo-1568901839119-631418a3910d?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'sobremesas';

-- Acompanhamentos
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'SIDE', p.price, p.image
FROM categories c,
     (VALUES
        ('Nuggets de Frango (10 un)',
         'Dez unidades douradas e crocantes com molho a escolha',
         16.90, 'https://images.unsplash.com/photo-1619881590738-a111d176d906?auto=format&fit=crop&w=800&q=70'),
        ('Mozzarella Sticks (6 un)',
         'Palitos de mucarela empanados com molho de tomate da casa',
         18.90, 'https://images.unsplash.com/photo-1548340748-6d2b7d7da280?auto=format&fit=crop&w=800&q=70'),
        ('Salada Caesar',
         'Alface americana, croutons, tomatinhos, lascas de parmesao e molho caesar',
         21.90, 'https://images.unsplash.com/photo-1546793665-c74683f339c1?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'acompanhamentos';

-- Combos
INSERT INTO products (uuid, category_id, name, description, type, base_price, image_url)
SELECT gen_random_uuid(), c.id, p.name, p.description, 'COMBO', p.price, p.image
FROM categories c,
     (VALUES
        ('Combo Burger + Batata',
         'Classic Burger com porcao individual de batata frita',
         39.90, 'https://images.unsplash.com/photo-1594212699903-ec8a3eca50f5?auto=format&fit=crop&w=800&q=70'),
        ('Combo Duplo Cheddar',
         'Burger duplo com queijo, batata rustica e refrigerante lata',
         46.90, 'https://images.unsplash.com/photo-1561758033-d89a9ad46330?auto=format&fit=crop&w=800&q=70'),
        ('Combo Casal',
         'Dois burgers artesanais e duas bebidas geladas',
         74.90, 'https://images.unsplash.com/photo-1550547660-d9450f859349?auto=format&fit=crop&w=800&q=70'),
        ('Combo Crispy',
         'Burger de frango crocante com ovo e porcao de batata frita',
         42.90, 'https://images.unsplash.com/photo-1551782450-a2132b4ba21d?auto=format&fit=crop&w=800&q=70'),
        ('Combo Pizza da Familia',
         'Pizza grande de ate 2 sabores com refrigerante 600ml e molhos da casa',
         69.90, 'https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?auto=format&fit=crop&w=800&q=70')
     ) AS p(name, description, price, image)
WHERE c.slug = 'combos';
