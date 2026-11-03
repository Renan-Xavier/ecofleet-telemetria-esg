export type StatusAuditoria = "NORMAL" | "ATENCAO" | "CRITICO";

export interface Veiculo {
  id: number;
  placa: string;
  modelo: string;
  tipoVeiculo: "TOCO" | "TRUCK" | "CARRETA";
  tipoVeiculoDescricao: string;
  capacidadeTanque: number;
  metaConsumoKmL: number;
  ativo: boolean;
}

export interface Abastecimento {
  id: number;
  veiculoId: number;
  veiculoPlaca: string;
  veiculoModelo: string;
  dataAbastecimento: string;
  kmAtual: number;
  kmAnterior: number;
  kmRodado: number;
  litros: number;
  valorTotal: number;
  precoLitro: number;
  posto: string;
  tipoCombustivel: string;
  consumoKmL: number;
  emissaoCo2eKg: number;
  emissaoCo2eToneladas: number;
  statusAuditoria: StatusAuditoria;
  statusAuditoriaDescricao: string;
  observacao?: string;
  criadoEm: string;
}

export interface DashboardMetricas {
  totalKmRodado: number;
  totalLitrosDiesel: number;
  totalGastoReais: number;
  totalEmissoesKgCo2e: number;
  totalEmissoesToneladasCo2e: number;
  mediaFrotaKmL: number;
  totalVeiculosAtivos: number;
  alertasPendentes: number;
  abastecimentosNormais: number;
  abastecimentosAtencao: number;
  abastecimentosCriticos: number;
}

export interface DistribuicaoTipo {
  tipoVeiculo: string;
  totalLitros: number;
  totalEmissoesToneladas: number;
  consumoMedioKmL: number;
}

export interface HistoricoMensal {
  mes: string;
  litros: number;
  emissoesToneladas: number;
  custoReais: number;
}

export interface DashboardCompleto {
  resumo: DashboardMetricas;
  distribuicaoPorTipo: DistribuicaoTipo[];
  historicoMensal: HistoricoMensal[];
  ultimosLancamentos: Abastecimento[];
}
