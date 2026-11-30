-- TABELA DE USUARIOS
CREATE TABLE IF NOT EXISTS usuario (
    id_usuario SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    tipo_usuario VARCHAR(20) NOT NULL CHECK (tipo_usuario IN ('PROPRIETARIO', 'CLIENTE')),
    ativo BOOLEAN DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT NOW()
);

-- TABELA DE CLIENTES
CREATE TABLE IF NOT EXISTS cliente (
    id_cliente SERIAL PRIMARY KEY,
    id_usuario INTEGER NOT NULL REFERENCES usuario(id_usuario),
    telefone VARCHAR(20) NOT NULL,
    cep VARCHAR(10) NOT NULL,
    logradouro VARCHAR(200) NOT NULL,
    numero VARCHAR(20) NOT NULL,
    complemento VARCHAR(100),
    bairro VARCHAR(100) NOT NULL,
    cidade VARCHAR(100) NOT NULL,
    uf VARCHAR(2) NOT NULL,
    ativo BOOLEAN DEFAULT TRUE
);

-- TABELA DE CATEGORIAS
CREATE TABLE IF NOT EXISTS categoria (
    id_categoria SERIAL PRIMARY KEY,
    nome VARCHAR(100) UNIQUE NOT NULL,
    descricao TEXT,
    ativo BOOLEAN DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT NOW()
);

-- TABELA DE PRODUTOS
CREATE TABLE IF NOT EXISTS produto (
    id_produto SERIAL PRIMARY KEY,
    id_categoria INTEGER NOT NULL REFERENCES categoria(id_categoria),
    nome VARCHAR(150) NOT NULL,
    descricao TEXT,
    preco NUMERIC(10, 2) NOT NULL,
    quantidade_estoque INTEGER,
    caminho_imagem VARCHAR(255),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- TABELA DE PEDIDOS
CREATE TABLE IF NOT EXISTS pedido (
    id_pedido SERIAL PRIMARY KEY,
    numero_pedido VARCHAR(50) UNIQUE NOT NULL,
    id_cliente INTEGER NOT NULL REFERENCES cliente(id_cliente),
    status VARCHAR(30) NOT NULL CHECK (status IN ('PENDENTE','EM_PRODUCAO','PRONTO','ENVIADO','ENTREGUE','CANCELADO')),
    total NUMERIC(10, 2) NOT NULL,
    modalidade_recebimento VARCHAR(20) NOT NULL CHECK (modalidade_recebimento IN ('ENTREGA', 'RETIRADA')),
    tipo_pagamento VARCHAR(30) NOT NULL CHECK (tipo_pagamento IN ('PIX','CARTAO_CREDITO','CARTAO_DEBITO','DINHEIRO','BOLETO')),
    observacao TEXT,
    motivo_cancelamento TEXT,
    criado_em TIMESTAMP DEFAULT NOW(),
    atualizado_em TIMESTAMP DEFAULT NOW()
);

-- TABELA DE ITENS DO PEDIDO
CREATE TABLE IF NOT EXISTS item_pedido (
    id_item_pedido SERIAL PRIMARY KEY,
    id_pedido INTEGER NOT NULL REFERENCES pedido(id_pedido),
    id_produto INTEGER NOT NULL REFERENCES produto(id_produto),
    nome_produto_snapshot VARCHAR(150) NOT NULL,
    preco_unitario NUMERIC(10, 2) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade > 0),
    subtotal NUMERIC(10, 2) NOT NULL
);

-- DADOS INICIAIS
INSERT INTO categoria (id_categoria, nome, descricao, ativo)
VALUES
    (1, 'Espelhos', 'Espelhos personalizados', TRUE),
    (2, 'Agendas', 'Agendas personalizadas', TRUE),
    (3, 'Camisa', 'Camisas personalizadas', TRUE),
    (4, 'Bottons', 'Bottons personalizados', TRUE),
    (5, 'Azulejos', 'Azulejos personalizados 20x20', TRUE),
    (6, 'Garrafas', 'Garrafas personalizadas', TRUE),
    (7, 'Copos', 'Copos personalizados', TRUE),
    (8, 'Canecas', 'Canecas personalizadas', TRUE),
    (9, 'Mouse Pad', 'Mouse pads personalizados', TRUE)
ON CONFLICT (id_categoria) DO NOTHING;

-- CLIENTE TESTE INICIAL
INSERT INTO usuario ( id_usuario, nome, email, senha_hash, tipo_usuario, ativo, criado_em)
VALUES (321, 'Teste da Silva', 'login@poo.com', 123, 'CLIENTE', TRUE, '2026-11-30 15:02:20.160637') 
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO cliente (id_cliente,id_usuario,telefone,cep,logradouro,numero,complemento,bairro,cidade,uf,ativo)
VALUES (1,321,'13987321654','11425780','AV SEN', 221, 'nada', 'vila maia', 'santos','sp',TRUE)ON CONFLICT (id_cliente) DO NOTHING;

-- PRODUTOS PARA O CATÁLOGO
INSERT INTO produto (id_categoria, nome, descricao, preco, quantidade_estoque, caminho_imagem, ativo) VALUES
    (1, 'Espelho Personalizado', 'Espelho compacto personalizado com estampas e artes exclusivas.', 25.00, 20, 'espelho.jpg', TRUE),
    (2, 'Agenda 2027', 'Agenda personalizada com capa estampada e acabamento de qualidade.', 45.00, 20, 'agenda.png', TRUE),
    (3, 'Camisa Natal Personalizada', 'Camisa personalizado com impressão de imagens, nomes ou frases.', 40.00, 20, 'camisanatal.jpg', TRUE),
    (4, 'Botton Personalizado', 'Botton personalizado com arte exclusiva para lembranças e divulgação.', 8.00, 20, 'botton.jpg', TRUE),
    (5, 'Azulejo Personalizado 20x20', 'Azulejo de 20x20 cm personalizado com fotos, ilustrações ou mensagens.', 40.00, 20, 'azulejo.jpg', TRUE),
    (6, 'Garrafa Personalizada', 'Garrafa personalizada com impressão de artes e nomes.', 38.00, 20, 'garrafa.jpg', TRUE),
    (7, 'Copo Colorido Personalizado', 'Copo personalizado com estampas e artes exclusivas.', 15.00, 20, 'copo.jpg', TRUE),
    (8, 'Caneca Natal com Nome', 'Caneca de cerâmica personalizada por sublimação.', 35.00, 20, 'canecanatal.jpg', TRUE),
    (9, 'Mouse Pad Personalizado', 'Mouse pad personalizado com superfície estampada e base antiderrapante.', 30.00, 20, 'mousepad.jpg', TRUE),
    (2, 'Agenda Personalizada com Nome', 'Agenda personalizada com capa estampada e acabamento de qualidade.', 50.00, 20, 'agendab.jpg', TRUE),
    (3, 'Camisa Estampada', 'Camisa personalizado com impressão de imagens, nomes ou frases.', 45.00, 20, 'camisa.jpg', TRUE),
    (8, 'Caneca Estampa Nome', 'Caneca de cerâmica personalizada por sublimação.', 35.00, 20, 'caneca.png', TRUE)
ON CONFLICT DO NOTHING;


