"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import {
  Gauge,
  Fuel,
  Coins,
  Leaf,
  PlusCircle,
  FileSpreadsheet,
  AlertTriangle,
  ArrowRight,
  ShieldCheck,
} from "lucide-react";
import { KPICard } from "@/components/KPICard";
import { GraficosEmissao } from "@/components/GraficosEmissao";
import { ModalNovoAbastecimento } from "@/components/ModalNovoAbastecimento";
import { fetchDashboard, fetchVeiculos } from "@/lib/api";
import { DashboardCompleto, Veiculo, Abastecimento } from "@/lib/types";

export default function DashboardPage() {
  const [dados, setDados] = useState<DashboardCompleto | null>(null);
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [modalAberto, setModalAberto] = useState(false);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    async function carregar() {
      try {
        const [dashData, veicData] = await Promise.all([fetchDashboard(), fetchVeiculos()]);
        setDados(dashData);
        setVeiculos(veicData);
      } finally {
        setCarregando(false);
      }
    }
    carregar();
  }, []);

  const handleNovoAbastecimento = (novo: Abastecimento) => {
    if (!dados) return;
    setDados({
      ...dados,
      resumo: {
        ...dados.resumo,
        totalKmRodado: dados.resumo.totalKmRodado + novo.kmRodado,
        totalLitrosDiesel: dados.resumo.totalLitrosDiesel + novo.litros,
        totalGastoReais: dados.resumo.totalGastoReais + novo.valorTotal,
        totalEmissoesKgCo2e: dados.resumo.totalEmissoesKgCo2e + novo.emissaoCo2eKg,
        totalEmissoesToneladasCo2e: Number((dados.resumo.totalEmissoesToneladasCo2e + novo.emissaoCo2eToneladas).toFixed(3)),
      },
      ultimosLancamentos: [novo, ...dados.ultimosLancamentos.slice(0, 7)],
    });
  };

  if (carregando || !dados) {
    return (
      <div className="py-20 text-center">
        <div className="inline-block h-8 w-8 animate-spin rounded-full border-2 border-emerald-500 border-t-transparent" />
        <p className="mt-3 text-xs text-slate-400">Carregando telemetria e dados de auditoria...</p>
      </div>
    );
  }

  const { resumo } = dados;

  return (
    <div className="space-y-8">
      {/* Top Header do Dashboard */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            Painel Executivo de Telemetria & Carbono
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Auditoria em tempo real de consumo de diesel e emissões no padrão oficial do GHG Protocol Brasil (Escopo 3).
          </p>
        </div>

        <div className="flex items-center gap-2.5">
          <Link
            href="/abastecimentos"
            className="flex items-center gap-1.5 px-3 py-2 rounded-lg text-xs font-medium border border-slate-700 bg-slate-900 text-slate-200 hover:bg-slate-800 transition-colors"
          >
            <FileSpreadsheet className="h-4 w-4 text-emerald-400" />
            Ver Relatórios
          </Link>
          <button
            onClick={() => setModalAberto(true)}
            className="flex items-center gap-1.5 px-4 py-2 rounded-lg text-xs font-semibold bg-emerald-600 hover:bg-emerald-500 text-white shadow-lg shadow-emerald-900/20 transition-all"
          >
            <PlusCircle className="h-4 w-4" />
            Novo Lançamento
          </button>
        </div>
      </div>

      {/* Grid de KPIs Principais */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <KPICard
          titulo="Quilometragem Auditada"
          valor={`${resumo.totalKmRodado.toLocaleString("pt-BR")} km`}
          subtitulo={`Média geral da frota: ${resumo.mediaFrotaKmL} km/l`}
          icon={Gauge}
          badge={`${resumo.totalVeiculosAtivos} caminhões`}
          badgeTipo="neutro"
        />
        <KPICard
          titulo="Consumo de Diesel S-10"
          valor={`${resumo.totalLitrosDiesel.toLocaleString("pt-BR")} L`}
          subtitulo="Total apurado com verificação de tanque"
          icon={Fuel}
          badge="Auditado"
          badgeTipo="sucesso"
        />
        <KPICard
          titulo="Custo Operacional Total"
          valor={`R$ ${resumo.totalGastoReais.toLocaleString("pt-BR", { minimumFractionDigits: 2 })}`}
          subtitulo="Gasto consolidado em abastecimentos"
          icon={Coins}
          badge="Preço Médio R$ 5,90"
          badgeTipo="neutro"
        />
        <KPICard
          titulo="Emissões de Carbono (Escopo 3)"
          valor={`${resumo.totalEmissoesToneladasCo2e.toLocaleString("pt-BR", { minimumFractionDigits: 3 })} t`}
          subtitulo="Fator oficial GHG Protocol: 2,671 kg/L"
          icon={Leaf}
          badge={resumo.alertasPendentes > 0 ? `${resumo.alertasPendentes} Alertas` : "Conforme"}
          badgeTipo={resumo.alertasPendentes > 0 ? "alerta" : "sucesso"}
        />
      </div>

      {/* Banner de Conformidade / Alertas */}
      {resumo.alertasPendentes > 0 && (
        <div className="p-4 rounded-xl border border-amber-500/30 bg-amber-950/20 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-lg bg-amber-500/10 text-amber-400">
              <AlertTriangle className="h-5 w-5" />
            </div>
            <div>
              <h4 className="text-xs font-semibold text-amber-300">
                Auditoria identificou {resumo.alertasPendentes} anomalias de consumo na frota
              </h4>
              <p className="text-[11px] text-amber-400/80">
                Veículos apresentaram rendimento km/l abaixo de 70% da meta estipulada. Verifique os lançamentos.
              </p>
            </div>
          </div>
          <Link
            href="/abastecimentos"
            className="flex items-center gap-1 text-xs font-medium text-amber-300 hover:underline"
          >
            Ver detalhes <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>
      )}

      {/* Gráficos Analíticos */}
      <GraficosEmissao
        historico={dados.historicoMensal}
        distribuicao={dados.distribuicaoPorTipo}
      />

      {/* Tabela Rápida de Últimos Lançamentos */}
      <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-5 space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="text-sm font-semibold text-white">Últimos Abastecimentos Auditados</h3>
            <p className="text-xs text-slate-400">Registro imediato com cálculo de rendimento e auditoria de nota</p>
          </div>
          <Link
            href="/abastecimentos"
            className="text-xs font-medium text-emerald-400 hover:text-emerald-300 flex items-center gap-1"
          >
            Ver todos <ArrowRight className="h-3 w-3" />
          </Link>
        </div>

        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-800 text-slate-400">
                <th className="py-2.5 px-3">Veículo</th>
                <th className="py-2.5 px-3">Data</th>
                <th className="py-2.5 px-3">Km Rodado</th>
                <th className="py-2.5 px-3">Litros</th>
                <th className="py-2.5 px-3">Consumo</th>
                <th className="py-2.5 px-3">Emissão (kg)</th>
                <th className="py-2.5 px-3">Status Auditoria</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 text-slate-300">
              {dados.ultimosLancamentos.slice(0, 6).map((item) => {
                const statusBadges = {
                  NORMAL: "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
                  ATENCAO: "bg-amber-500/10 text-amber-400 border-amber-500/20",
                  CRITICO: "bg-rose-500/10 text-rose-400 border-rose-500/20",
                }[item.statusAuditoria];

                return (
                  <tr key={item.id} className="hover:bg-slate-800/40 transition-colors">
                    <td className="py-3 px-3 font-medium text-white">
                      <span className="font-mono text-emerald-400 mr-2">{item.veiculoPlaca}</span>
                      <span className="text-slate-400 text-[11px] hidden sm:inline">{item.veiculoModelo}</span>
                    </td>
                    <td className="py-3 px-3 text-slate-400">{item.dataAbastecimento}</td>
                    <td className="py-3 px-3 font-mono">{item.kmRodado} km</td>
                    <td className="py-3 px-3 font-mono">{item.litros} L</td>
                    <td className="py-3 px-3 font-mono font-semibold">{item.consumoKmL} km/l</td>
                    <td className="py-3 px-3 font-mono text-emerald-400">{item.emissaoCo2eKg} kg</td>
                    <td className="py-3 px-3">
                      <span className={`inline-block px-2 py-0.5 rounded-full text-[10px] font-semibold border ${statusBadges}`}>
                        {item.statusAuditoria}
                      </span>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      <ModalNovoAbastecimento
        aberto={modalAberto}
        onFechar={() => setModalAberto(false)}
        veiculos={veiculos}
        onSucesso={handleNovoAbastecimento}
      />
    </div>
  );
}
