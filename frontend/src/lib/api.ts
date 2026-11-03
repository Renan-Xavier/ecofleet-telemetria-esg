import { DashboardCompleto, Abastecimento, Veiculo } from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

// Dados iniciais de demonstração para renderização instantânea (Live Demo)
const MOCK_VEICULOS: Veiculo[] = [
  { id: 1, placa: "ABC1D23", modelo: "Scania R450 6x2", tipoVeiculo: "CARRETA", tipoVeiculoDescricao: "Cavalo Mecânico (Carreta)", capacidadeTanque: 900, metaConsumoKmL: 2.2, ativo: true },
  { id: 2, placa: "XYZ8K90", modelo: "Volvo FH 540 6x4", tipoVeiculo: "CARRETA", tipoVeiculoDescricao: "Cavalo Mecânico (Carreta)", capacidadeTanque: 1050, metaConsumoKmL: 2.0, ativo: true },
  { id: 3, placa: "MTR4J55", modelo: "Volvo VM 270 6x2", tipoVeiculo: "TRUCK", tipoVeiculoDescricao: "Caminhão Truck (3 Eixos)", capacidadeTanque: 550, metaConsumoKmL: 3.4, ativo: true },
  { id: 4, placa: "FLT9A12", modelo: "Mercedes-Benz Accelo 1016", tipoVeiculo: "TOCO", tipoVeiculoDescricao: "Caminhão Toco (2 Eixos)", capacidadeTanque: 300, metaConsumoKmL: 5.2, ativo: true }
];

const MOCK_ABASTECIMENTOS: Abastecimento[] = [
  { id: 1, veiculoId: 1, veiculoPlaca: "ABC1D23", veiculoModelo: "Scania R450", dataAbastecimento: "2026-10-15", kmAtual: 152400, kmAnterior: 151520, kmRodado: 880, litros: 400, valorTotal: 2360, precoLitro: 5.90, posto: "Auto Posto Graal Buenos Aires", tipoCombustivel: "DIESEL_S10", consumoKmL: 2.20, emissaoCo2eKg: 1068.4, emissaoCo2eToneladas: 1.068, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-15T10:30:00" },
  { id: 2, veiculoId: 2, veiculoPlaca: "XYZ8K90", veiculoModelo: "Volvo FH 540", dataAbastecimento: "2026-10-18", kmAtual: 210500, kmAnterior: 209500, kmRodado: 1000, litros: 490, valorTotal: 2891, precoLitro: 5.90, posto: "Posto Sakamoto Guarulhos", tipoCombustivel: "DIESEL_S10", consumoKmL: 2.04, emissaoCo2eKg: 1308.79, emissaoCo2eToneladas: 1.309, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-18T14:20:00" },
  { id: 3, veiculoId: 3, veiculoPlaca: "MTR4J55", veiculoModelo: "Volvo VM 270", dataAbastecimento: "2026-10-20", kmAtual: 88400, kmAnterior: 87600, kmRodado: 800, litros: 240, valorTotal: 1416, precoLitro: 5.90, posto: "Posto Ipiranga Campinas", tipoCombustivel: "DIESEL_S10", consumoKmL: 3.33, emissaoCo2eKg: 641.04, emissaoCo2eToneladas: 0.641, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-20T16:45:00" },
  { id: 4, veiculoId: 1, veiculoPlaca: "ABC1D23", veiculoModelo: "Scania R450", dataAbastecimento: "2026-10-22", kmAtual: 153350, kmAnterior: 152400, kmRodado: 950, litros: 435, valorTotal: 2566.5, precoLitro: 5.90, posto: "Posto RodoRede Regis Bittencourt", tipoCombustivel: "DIESEL_S10", consumoKmL: 2.18, emissaoCo2eKg: 1161.88, emissaoCo2eToneladas: 1.162, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-22T09:15:00" },
  { id: 5, veiculoId: 4, veiculoPlaca: "FLT9A12", veiculoModelo: "Mercedes-Benz Accelo", dataAbastecimento: "2026-10-25", kmAtual: 45100, kmAnterior: 44550, kmRodado: 550, litros: 105, valorTotal: 619.5, precoLitro: 5.90, posto: "Posto BR Marginal Tiete", tipoCombustivel: "DIESEL_S10", consumoKmL: 5.24, emissaoCo2eKg: 280.45, emissaoCo2eToneladas: 0.280, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-25T11:00:00" },
  { id: 6, veiculoId: 2, veiculoPlaca: "XYZ8K90", veiculoModelo: "Volvo FH 540", dataAbastecimento: "2026-10-26", kmAtual: 211600, kmAnterior: 210500, kmRodado: 1100, litros: 560, valorTotal: 3304, precoLitro: 5.90, posto: "Posto Olá Resende RJ", tipoCombustivel: "DIESEL_S10", consumoKmL: 1.96, emissaoCo2eKg: 1495.76, emissaoCo2eToneladas: 1.496, statusAuditoria: "NORMAL", statusAuditoriaDescricao: "Dentro dos parâmetros normais", criadoEm: "2026-10-26T18:30:00" },
  { id: 7, veiculoId: 3, veiculoPlaca: "MTR4J55", veiculoModelo: "Volvo VM 270", dataAbastecimento: "2026-10-28", kmAtual: 89250, kmAnterior: 88400, kmRodado: 850, litros: 310, valorTotal: 1829, precoLitro: 5.90, posto: "Posto Shell Anhanguera", tipoCombustivel: "DIESEL_S10", consumoKmL: 2.74, emissaoCo2eKg: 828.01, emissaoCo2eToneladas: 0.828, statusAuditoria: "ATENCAO", statusAuditoriaDescricao: "Consumo 19% abaixo da meta esperada", criadoEm: "2026-10-28T12:00:00" },
  { id: 8, veiculoId: 1, veiculoPlaca: "ABC1D23", veiculoModelo: "Scania R450", dataAbastecimento: "2026-10-29", kmAtual: 154100, kmAnterior: 153350, kmRodado: 750, litros: 480, valorTotal: 2832, precoLitro: 5.90, posto: "Posto Estrela do Sul", tipoCombustivel: "DIESEL_S10", consumoKmL: 1.56, emissaoCo2eKg: 1282.08, emissaoCo2eToneladas: 1.282, statusAuditoria: "CRITICO", statusAuditoriaDescricao: "Queda crítica de 29% no rendimento de diesel", criadoEm: "2026-10-29T15:10:00" }
];

export async function fetchDashboard(): Promise<DashboardCompleto> {
  try {
    const res = await fetch(`${API_BASE}/dashboard/publico`, { cache: "no-store" });
    if (res.ok) {
      return await res.json();
    }
  } catch {
    // Fallback silencioso para dados de demonstração
  }

  return {
    resumo: {
      totalKmRodado: 6880,
      totalLitrosDiesel: 3020,
      totalGastoReais: 17818,
      totalEmissoesKgCo2e: 8066.41,
      totalEmissoesToneladasCo2e: 8.066,
      mediaFrotaKmL: 2.28,
      totalVeiculosAtivos: 4,
      alertasPendentes: 2,
      abastecimentosNormais: 6,
      abastecimentosAtencao: 1,
      abastecimentosCriticos: 1
    },
    distribuicaoPorTipo: [
      { tipoVeiculo: "Cavalo Mecânico (Carreta)", totalLitros: 2365, totalEmissoesToneladas: 6.316, consumoMedioKmL: 2.10 },
      { tipoVeiculo: "Caminhão Truck (3 Eixos)", totalLitros: 550, totalEmissoesToneladas: 1.469, consumoMedioKmL: 3.00 },
      { tipoVeiculo: "Caminhão Toco (2 Eixos)", totalLitros: 105, totalEmissoesToneladas: 0.280, consumoMedioKmL: 5.24 }
    ],
    historicoMensal: [
      { mes: "Ago", litros: 1850, emissoesToneladas: 4.94, custoReais: 10915 },
      { mes: "Set", litros: 2100, emissoesToneladas: 5.61, custoReais: 12390 },
      { mes: "Out", litros: 3020, emissoesToneladas: 8.066, custoReais: 17818 }
    ],
    ultimosLancamentos: MOCK_ABASTECIMENTOS
  };
}

export async function fetchVeiculos(): Promise<Veiculo[]> {
  try {
    const res = await fetch(`${API_BASE}/veiculos`, { cache: "no-store" });
    if (res.ok) return await res.json();
  } catch {}
  return MOCK_VEICULOS;
}

export async function fetchAbastecimentos(): Promise<Abastecimento[]> {
  try {
    const res = await fetch(`${API_BASE}/abastecimentos`, { cache: "no-store" });
    if (res.ok) {
      const data = await res.json();
      return data.content || data;
    }
  } catch {}
  return MOCK_ABASTECIMENTOS;
}
