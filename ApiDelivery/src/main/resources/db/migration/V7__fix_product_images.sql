-- Corrige fotos que nao condiziam com o produto (conferidas visualmente):
-- calabresa era pizza de frango c/ abacaxi, petit gateau era pilha de brownies,
-- pepperoni misturava presunto e agua mostrava um copo em vez de garrafa.

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1692737580547-b45bb4a02356?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Pizza Calabresa';

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1534308983496-4fabb1a015ee?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Pizza Pepperoni';

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1673551490812-eaee2e9bf0ef?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Petit Gateau';

UPDATE products
SET image_url = 'https://images.unsplash.com/photo-1523362628745-0c100150b504?auto=format&fit=crop&w=800&q=70'
WHERE name = 'Agua Mineral 500ml';
