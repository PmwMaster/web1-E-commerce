-- =====================================================================
-- Loja Web - Dados iniciais para testes
-- =====================================================================

INSERT INTO usuario (nome, email, senha, ativo) VALUES
    ('Cristiano Xavier', 'cristiano@email.com', '123456', TRUE),
    ('Carlos Lima',      'carlos@email.com',    '123456', TRUE),
    ('Usuário Inativo',  'inativo@email.com',   '123456', FALSE)
ON CONFLICT (email) DO NOTHING;

INSERT INTO produto (nome, descricao, preco, ativo)
SELECT v.nome, v.descricao, v.preco, v.ativo
FROM (VALUES
    ('Notebook',         'Notebook para trabalho e estudos.',      3500.00, TRUE),
    ('Mouse',            'Mouse óptico USB para uso diário.',        80.00, TRUE),
    ('Teclado Mecânico', 'Teclado mecânico para produtividade.',    250.00, TRUE),
    ('Monitor',          'Monitor para estação de trabalho.',      1200.00, TRUE),
    ('Headset',          'Headset para aulas, reuniões e jogos.',   180.00, TRUE),
    ('Impressora',       'Produto fora de linha (inativo).',        900.00, FALSE)
) AS v (nome, descricao, preco, ativo)
WHERE NOT EXISTS (SELECT 1 FROM produto);
