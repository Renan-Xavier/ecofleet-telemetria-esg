-- Inserção de Usuários de Demonstração
-- Senha de ambos: 'admin123'
INSERT INTO usuarios (nome, email, senha, perfil) VALUES
('Renan Xavier - Gestor', 'admin@ecofleet.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN'),
('Carlos Operações', 'gestor@ecofleet.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'GESTOR');

-- Inserção de Veículos da Frota
INSERT INTO veiculos (placa, modelo, tipo_veiculo, capacidade_tanque, meta_consumo_kml, ativo) VALUES
('ABC1D23', 'Scania R450 6x2', 'CARRETA', 900.00, 2.20, TRUE),
('XYZ8K90', 'Volvo FH 540 6x4', 'CARRETA', 1050.00, 2.00, TRUE),
('MTR4J55', 'Volvo VM 270 6x2', 'TRUCK', 550.00, 3.40, TRUE),
('FLT9A12', 'Mercedes-Benz Accelo 1016', 'TOCO', 300.00, 5.20, TRUE);

-- Inserção de Abastecimentos Recentes
-- Veículo 1 (ABC1D23): Carreta Scania - Viagens SP x Santos / Curitiba
INSERT INTO abastecimentos (veiculo_id, data_abastecimento, km_atual, km_anterior, km_rodado, litros, valor_total, preco_litro, posto, tipo_combustivel, consumo_kml, emissao_co2e_kg, status_auditoria, observacao) VALUES
(1, '2026-10-15', 152400, 151520, 880, 400.00, 2360.00, 5.900, 'Auto Posto Graal Buenos Aires', 'DIESEL_S10', 2.20, 1068.400, 'NORMAL', 'Rota regular SP x Curitiba'),
(1, '2026-10-22', 153350, 152400, 950, 435.00, 2566.50, 5.900, 'Posto RodoRede Regis Bittencourt', 'DIESEL_S10', 2.18, 1161.885, 'NORMAL', 'Retorno com carga pesada'),
(1, '2026-10-29', 154100, 153350, 750, 480.00, 2832.00, 5.900, 'Posto Estrela do Sul', 'DIESEL_S10', 1.56, 1282.080, 'CRITICO', 'Consumo anômalo: queda de 29% no rendimento');

-- Veículo 2 (XYZ8K90): Carreta Volvo FH 540
INSERT INTO abastecimentos (veiculo_id, data_abastecimento, km_atual, km_anterior, km_rodado, litros, valor_total, preco_litro, posto, tipo_combustivel, consumo_kml, emissao_co2e_kg, status_auditoria, observacao) VALUES
(2, '2026-10-18', 210500, 209500, 1000, 490.00, 2891.00, 5.900, 'Posto Sakamoto Guarulhos', 'DIESEL_S10', 2.04, 1308.790, 'NORMAL', 'Rota Dutra SP x RJ'),
(2, '2026-10-26', 211600, 210500, 1100, 560.00, 3304.00, 5.900, 'Posto Olá Resende RJ', 'DIESEL_S10', 1.96, 1495.760, 'NORMAL', 'Operação sob chuva na Serra das Araras');

-- Veículo 3 (MTR4J55): Truck Volvo VM 270
INSERT INTO abastecimentos (veiculo_id, data_abastecimento, km_atual, km_anterior, km_rodado, litros, valor_total, preco_litro, posto, tipo_combustivel, consumo_kml, emissao_co2e_kg, status_auditoria, observacao) VALUES
(3, '2026-10-20', 88400, 87600, 800, 240.00, 1416.00, 5.900, 'Posto Ipiranga Campinas', 'DIESEL_S10', 3.33, 641.040, 'NORMAL', 'Distribuição regional Campinas/Sorocaba'),
(3, '2026-10-28', 89250, 88400, 850, 310.00, 1829.00, 5.900, 'Posto Shell Anhanguera km 72', 'DIESEL_S10', 2.74, 828.010, 'ATENCAO', 'Consumo abaixo da meta esperada de 3.4 km/l');

-- Veículo 4 (FLT9A12): Toco Accelo
INSERT INTO abastecimentos (veiculo_id, data_abastecimento, km_atual, km_anterior, km_rodado, litros, valor_total, preco_litro, posto, tipo_combustivel, consumo_kml, emissao_co2e_kg, status_auditoria, observacao) VALUES
(4, '2026-10-25', 45100, 44550, 550, 105.00, 619.50, 5.900, 'Posto BR Marginal Tiete', 'DIESEL_S10', 5.24, 280.455, 'NORMAL', 'Entregas urbanas Grande SP');

-- Alertas Gerados pelas Auditorias
INSERT INTO alertas_desvio (abastecimento_id, tipo_alerta, descricao, resolvido) VALUES
(3, 'CONSUMO_ANOMALO', 'Rendimento registrado de 1.56 km/l ficou 29.1% abaixo da meta estipulada de 2.20 km/l para este veículo.', FALSE),
(7, 'CONSUMO_ANOMALO', 'Rendimento de 2.74 km/l está 19.4% abaixo da meta de 3.40 km/l.', FALSE);
