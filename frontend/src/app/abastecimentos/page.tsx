"use client";

import { useEffect, useState } from "react";
import {
  Fuel,
  Search,
  Filter,
  Download,
  PlusCircle,
  AlertCircle,
} from "lucide-react";
import { fetchAbastecimentos, fetchVeiculos } from "@/lib/api";
import { Abastecimento, Veiculo } from "@/lib/types";
import { ModalNovoAbastecimento } from "@/components/ModalNovoAbastecimento";

export default function AbastecimentosPage() {
  const [lista, setLista] = useState<Abastecimento[]>([]);
  const [veiculos, setVeiculos] = useState<Veiculo[]>([]);
  const [busca, setBusca] = useState("");
  const [filtroStatus, setFiltroStatus] = useState<string>("TODOS");
  const [modalAberto, setModalAberto] = useState(false);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    async function carregar() {
      try {
        const [abast, veic] = await Promise.all([fetchAbastecimentos(), fetchVeiculos()]);
        setLista(abast);
        setVeiculos(veic);
      } finally {
        setCarregando(false);
      }
    }
    carregar();
  }, []);

  const filtrados = lista.filter((item) => {
    const matchBusca =
      item.veiculoPlaca.toLowerCase().includes(busca.toLowerCase()) ||
      item.posto.toLowerCase().includes(busca.toLowerCase()) ||
      item.veiculoModelo.toLowerCase().includes(busca.toLowerCase());
    const matchStatus = filtroStatus === "TODOS" || item.statusAuditoria === filtroStatus;
    return matchBusca && matchStatus;
  });

  const exportarCSV = () => {
    const cabecalho = "ID,Placa,Modelo,Data,Km_Atual,Km_Rodado,Litros,Valor_Total,Preco_Litro,Consumo_KmL,Emissao_CO2e_Kg,Status,Posto\n";
    const linhas = filtrados
      .map(
        (a) =>
          `${a.id},"${a.veiculoPlaca}","${a.veiculoModelo}",${a.dataAbastecimento},${a.kmAtual},${a.kmRodado},${a.litros},${a.valorTotal},${a.precoLitro},${a.consumoKmL},${a.emissaoCo2eKg},${a.statusAuditoria},"${a.posto}"`
      )
      .join("\n");

    const blob = new Blob([cabecalho + linhas], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.setAttribute("href", url);
    link.setAttribute("download", `relatorio-ecofleet-${new Date().toISOString().split("T")[0]}.csv`);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  };

  const handleNovo = (novo: Abastecimento) => {
    setLista([novo, ...lista]);
  };

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 pb-4 border-b border-slate-800">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-white flex items-center gap-2">
            <Fuel className="h-6 w-6 text-emerald-400" />
            Lançamentos & Auditoria de Abastecimentos
          </h1>
          <p className="text-xs text-slate-400 mt-1">
            Registro detalhado de combustível, cálculo instantâneo de km/l e inventário de gases de efeito estufa.
          </p>
        </div>

        <div className="flex items-center gap-2">
          <button
            onClick={exportarCSV}
            className="flex items-center gap-1.5 px-3 py-2 rounded-lg text-xs font-medium border border-slate-700 bg-slate-900 text-slate-200 hover:bg-slate-800 transition-colors"
          >
            <Download className="h-3.5 w-3.5 text-emerald-400" />
            Exportar CSV
          </button>
          <button
            onClick={() => setModalAberto(true)}
            className="flex items-center gap-1.5 px-4 py-2 rounded-lg text-xs font-semibold bg-emerald-600 hover:bg-emerald-500 text-white transition-colors"
          >
            <PlusCircle className="h-4 w-4" />
            Novo Lançamento
          </button>
        </div>
      </div>

      {/* Barra de Filtros */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
        <div className="relative sm:col-span-2">
          <Search className="absolute left-3 top-2.5 h-4 w-4 text-slate-500" />
          <input
            type="text"
            placeholder="Buscar por placa, modelo ou nome do posto..."
            value={busca}
            onChange={(e) => setBusca(e.target.value)}
            className="w-full rounded-lg border border-slate-800 bg-slate-900/80 pl-9 pr-4 py-2 text-xs text-white placeholder-slate-500 focus:border-emerald-500 focus:outline-none"
          />
        </div>

        <div className="flex items-center gap-2">
          <Filter className="h-4 w-4 text-slate-500 shrink-0" />
          <select
            value={filtroStatus}
            onChange={(e) => setFiltroStatus(e.target.value)}
            className="w-full rounded-lg border border-slate-800 bg-slate-900/80 px-3 py-2 text-xs text-white focus:border-emerald-500 focus:outline-none"
          >
            <option value="TODOS">Todos os Status</option>
            <option value="NORMAL">Apenas Normais</option>
            <option value="ATENCAO">Apenas Atenção</option>
            <option value="CRITICO">Apenas Críticos</option>
          </select>
        </div>
      </div>

      {/* Tabela de Abastecimentos */}
      <div className="rounded-xl border border-slate-800 bg-slate-900/60 overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full text-left text-xs">
            <thead>
              <tr className="border-b border-slate-800 bg-slate-950/60 text-slate-400">
                <th className="py-3 px-4">Veículo</th>
                <th className="py-3 px-4">Data</th>
                <th className="py-3 px-4">Odômetro</th>
                <th className="py-3 px-4">Volume</th>
                <th className="py-3 px-4">Valor Total</th>
                <th className="py-3 px-4">Rendimento</th>
                <th className="py-3 px-4">Emissão CO₂e</th>
                <th className="py-3 px-4">Auditoria</th>
                <th className="py-3 px-4">Posto</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800/60 text-slate-300">
              {filtrados.length === 0 ? (
                <tr>
                  <td colSpan={9} className="py-12 text-center text-slate-500">
                    Nenhum abastecimento encontrado para os filtros selecionados.
                  </td>
                </tr>
              ) : (
                filtrados.map((item) => {
                  const statusBadges = {
                    NORMAL: "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
                    ATENCAO: "bg-amber-500/10 text-amber-400 border-amber-500/20",
                    CRITICO: "bg-rose-500/10 text-rose-400 border-rose-500/20",
                  }[item.statusAuditoria];

                  return (
                    <tr key={item.id} className="hover:bg-slate-800/40 transition-colors">
                      <td className="py-3 px-4 font-medium text-white">
                        <span className="font-mono text-emerald-400 block">{item.veiculoPlaca}</span>
                        <span className="text-slate-400 text-[10px]">{item.veiculoModelo}</span>
                      </td>
                      <td className="py-3 px-4 text-slate-400">{item.dataAbastecimento}</td>
                      <td className="py-3 px-4 font-mono">
                        <div>{item.kmAtual.toLocaleString("pt-BR")} km</div>
                        <span className="text-[10px] text-slate-500">+{item.kmRodado} km rodados</span>
                      </td>
                      <td className="py-3 px-4 font-mono">{item.litros.toFixed(2)} L</td>
                      <td className="py-3 px-4 font-mono">
                        <div>R$ {item.valorTotal.toFixed(2)}</div>
                        <span className="text-[10px] text-slate-500">R$ {item.precoLitro.toFixed(3)}/L</span>
                      </td>
                      <td className="py-3 px-4 font-mono font-bold">
                        <span className={item.statusAuditoria === "CRITICO" ? "text-rose-400" : "text-white"}>
                          {item.consumoKmL.toFixed(2)} km/l
                        </span>
                      </td>
                      <td className="py-3 px-4 font-mono text-emerald-400">
                        {item.emissaoCo2eKg.toFixed(2)} kg
                      </td>
                      <td className="py-3 px-4">
                        <span className={`inline-block px-2 py-0.5 rounded-full text-[10px] font-semibold border ${statusBadges}`}>
                          {item.statusAuditoria}
                        </span>
                      </td>
                      <td className="py-3 px-4 text-slate-400 max-w-[150px] truncate" title={item.posto}>
                        {item.posto}
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </div>

      <ModalNovoAbastecimento
        aberto={modalAberto}
        onFechar={() => setModalAberto(false)}
        veiculos={veiculos}
        onSucesso={handleNovo}
      />
    </div>
  );
}
