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
    caminho_imagem VARCHAR(255),
    ativo BOOLEAN DEFAULT TRUE,
    criado_em TIMESTAMP DEFAULT NOW(),
    atualizado_em TIMESTAMP DEFAULT NOW()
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
INSERT INTO categoria (nome, descricao, ativo)
VALUES
    ('Canecas', 'Canecas de cerâmica, chopp e polímero para sublimação', TRUE),
    ('Camisetas', 'Camisetas 100% poliéster e PV para estamparia', TRUE),
    ('Acessórios', 'Mousepads, tirantes e porta-copos personalizados', TRUE)
ON CONFLICT (nome) DO NOTHING;

-- CARGA INICIAL DE PRODUTOS PARA O CATÁLOGO
INSERT INTO produto (id_categoria, nome, descricao, preco, caminho_imagem, ativo) VALUES
    (1, 'Caneca Mágica de Cerâmica 325ml','Caneca preta fosca que revela a arte impressa ao receber líquido quente.',45.90, 'caneca_magica.png', TRUE),
    (2, 'Camiseta Poliéster Sublimação Total','Camiseta 100% poliéster toque de algodão com estampa sem limite de cores.',59.90, 'camiseta_poliester.png', TRUE),
    (3, 'Mousepad Ergonômico Personalizado','Base em borracha antiderrapante com superfície em tecido de alta precisão.',35.00, 'mousepad.png', TRUE)

ON CONFLICT DO NOTHING;
