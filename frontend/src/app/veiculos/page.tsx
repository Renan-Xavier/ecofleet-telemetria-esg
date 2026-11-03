"use client";

import { useEffect, useState } from "react";
import { Truck, CheckCircle2, Shield, Fuel } from "lucide-react";
import { fetchVeiculos } from "@/lib/api";
import { Veiculo } from "@/lib/types";

export default function VeiculosPage() {
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    async function carregar() {
      try {
        const data = await fetchVeiculos();
        setVeiculos(data);
      } finally {
        setCarregando(false);
      }
    }
    carregar();
  }, []);

  if (carregando) {
    return (
      <div className="py-20 text-center">
        <div className="inline-block h-8 w-8 animate-spin rounded-full border-2 border-emerald-500 border-t-transparent" />
        <p className="mt-3 text-xs text-slate-400">Carregando frota de veículos...</p>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div className="pb-4 border-b border-slate-800">
        <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
          <Truck className="h-6 w-6 text-emerald-400" />
          Frota de Veículos & Metas de Consumo
        </h1>
        <p className="text-xs text-slate-400 mt-1">
          Configuração de capacidade máxima de tanque e metas operacionais para cálculo de desvios e emissões.
        </p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {veiculos.map((v) => (
          <div
            key={v.id}
            className="rounded-xl border border-slate-800 bg-slate-900/60 p-5 hover:border-slate-700 transition-colors"
          >
            <div className="flex items-start justify-between mb-4">
              <div>
                <span className="font-mono text-lg font-bold text-emerald-400 tracking-wider block">
                  {v.placa}
                </span>
                <h3 className="font-semibold text-white text-sm">{v.modelo}</h3>
                <span className="text-xs text-slate-400">{v.tipoVeiculoDescricao}</span>
              </div>
              <span className="flex items-center gap-1 text-[11px] font-medium text-emerald-400 bg-emerald-500/10 border border-emerald-500/20 px-2.5 py-0.5 rounded-full">
                <CheckCircle2 className="h-3.5 w-3.5" />
                Ativo
              </span>
            </div>

            <div className="grid grid-cols-2 gap-3 pt-3 border-t border-slate-800 text-xs">
              <div className="rounded-lg bg-slate-950/60 p-3 border border-slate-800/80">
                <span className="text-slate-400 block text-[11px] mb-1">Capacidade do Tanque</span>
                <span className="font-mono font-bold text-white text-base">{v.capacidadeTanque} L</span>
                <span className="text-[10px] text-slate-500 block">Limite físico para auditoria</span>
              </div>

              <div className="rounded-lg bg-slate-950/60 p-3 border border-slate-800/80">
                <span className="text-slate-400 block text-[11px] mb-1">Meta de Rendimento</span>
                <span className="font-mono font-bold text-emerald-400 text-base">{v.metaConsumoKmL} km/l</span>
                <span className="text-[10px] text-slate-500 block">Classifica desvios abaixo de 70%</span>
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
