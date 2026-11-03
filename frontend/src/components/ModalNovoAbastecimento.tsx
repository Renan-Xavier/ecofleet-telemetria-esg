"use client";

import { useState } from "react";
import { X, Fuel, AlertTriangle, CheckCircle2, ShieldAlert } from "lucide-react";
import { Veiculo, Abastecimento } from "@/lib/types";

interface ModalProps {
  aberto: boolean;
  onFechar: () => void;
  veiculos: Veiculo[];
  onSucesso: (novo: Abastecimento) => void;
}

export function ModalNovoAbastecimento({ aberto, onFechar, veiculos, onSucesso }: ModalProps) {
  const [veiculoId, setVeiculoId] = useState<number>(veiculos[0]?.id || 1);
  const [data, setData] = useState<string>(new Date().toISOString().split("T")[0]);
  const [kmAtual, setKmAtual] = useState<string>("");
  const [litros, setLitros] = useState<string>("");
  const [valorTotal, setValorTotal] = useState<string>("");
  const [posto, setPosto] = useState<string>("");
  const [observacao, setObservacao] = useState<string>("");
  const [erro, setErro] = useState<string | null>(null);

  if (!aberto) return null;

  const veiculoSelecionado = veiculos.find((v) => v.id === Number(veiculoId));
  const numLitros = parseFloat(litros) || 0;
  const numKm = parseInt(kmAtual, 10) || 0;
  const numValor = parseFloat(valorTotal) || 0;

  // Auditoria dinâmica de capacidade
  const excedeCapacidade = veiculoSelecionado && numLitros > veiculoSelecionado.capacidadeTanque;
  const emissaoEstimadaKg = (numLitros * 2.671).toFixed(2);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setErro(null);

    if (!veiculoSelecionado) {
      setErro("Selecione um veículo válido.");
      return;
    }

    if (numLitros <= 0 || numKm <= 0 || numValor <= 0) {
      setErro("Preencha todos os campos numéricos com valores positivos.");
      return;
    }

    if (excedeCapacidade) {
      setErro(`Bloqueio de Auditoria: o volume de ${numLitros} L excede a capacidade máxima do tanque (${veiculoSelecionado.capacidadeTanque} L).`);
      return;
    }

    // Cria o registro local (com auditoria instantânea)
    const kmAnterior = numKm - 800; // Simulação de percurso padrão
    const kmRodado = Math.max(0, numKm - kmAnterior);
    const consumoKmL = numLitros > 0 ? Number((kmRodado / numLitros).toFixed(2)) : 0;
    const precoLitro = Number((numValor / numLitros).toFixed(3));

    let statusAuditoria: "NORMAL" | "ATENCAO" | "CRITICO" = "NORMAL";
    let statusDescricao = "Dentro dos parâmetros normais";

    if (consumoKmL < veiculoSelecionado.metaConsumoKmL * 0.7) {
      statusAuditoria = "CRITICO";
      statusDescricao = "Consumo severamente abaixo da meta (desvio ou anomalia)";
    } else if (consumoKmL < veiculoSelecionado.metaConsumoKmL * 0.85) {
      statusAuditoria = "ATENCAO";
      statusDescricao = "Rendimento abaixo da meta esperada";
    }

    const novoAbastecimento: Abastecimento = {
      id: Date.now(),
      veiculoId: veiculoSelecionado.id,
      veiculoPlaca: veiculoSelecionado.placa,
      veiculoModelo: veiculoSelecionado.modelo,
      dataAbastecimento: data,
      kmAtual: numKm,
      kmAnterior: kmAnterior,
      kmRodado: kmRodado,
      litros: numLitros,
      valorTotal: numValor,
      precoLitro: precoLitro,
      posto: posto || "Posto Rodoviário",
      tipoCombustivel: "DIESEL_S10",
      consumoKmL: consumoKmL,
      emissaoCo2eKg: parseFloat(emissaoEstimadaKg),
      emissaoCo2eToneladas: parseFloat((parseFloat(emissaoEstimadaKg) / 1000).toFixed(3)),
      statusAuditoria: statusAuditoria,
      statusAuditoriaDescricao: statusDescricao,
      observacao: observacao,
      criadoEm: new Date().toISOString()
    };

    onSucesso(novoAbastecimento);
    onFechar();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/70 backdrop-blur-sm p-4">
      <div className="relative w-full max-w-lg rounded-2xl border border-slate-800 bg-slate-900 p-6 shadow-2xl">
        <div className="flex items-center justify-between pb-4 border-b border-slate-800">
          <div className="flex items-center gap-2 text-white">
            <Fuel className="h-5 w-5 text-emerald-400" />
            <h3 className="font-semibold text-base">Lançar Novo Abastecimento</h3>
          </div>
          <button
            onClick={onFechar}
            className="p-1 rounded-md text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
          >
            <X className="h-5 w-5" />
          </button>
        </div>

        {erro && (
          <div className="mt-4 p-3 rounded-lg bg-rose-500/10 border border-rose-500/30 text-rose-300 text-xs flex items-center gap-2">
            <ShieldAlert className="h-4 w-4 shrink-0 text-rose-400" />
            <span>{erro}</span>
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-4 space-y-4">
          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Veículo da Frota</label>
            <select
              value={veiculoId}
              onChange={(e) => setVeiculoId(Number(e.target.value))}
              className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white focus:border-emerald-500 focus:outline-none"
            >
              {veiculos.map((v) => (
                <option key={v.id} value={v.id}>
                  {v.placa} — {v.modelo} (Tanque máx: {v.capacidadeTanque}L · Meta: {v.metaConsumoKmL} km/l)
                </option>
              ))}
            </select>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Data</label>
              <input
                type="date"
                value={data}
                onChange={(e) => setData(e.target.value)}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white focus:border-emerald-500 focus:outline-none"
                required
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Odômetro Atual (KM)</label>
              <input
                type="number"
                placeholder="Ex: 154200"
                value={kmAtual}
                onChange={(e) => setKmAtual(e.target.value)}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white focus:border-emerald-500 focus:outline-none"
                required
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Litros Abastecidos</label>
              <input
                type="number"
                step="0.01"
                placeholder="Ex: 420"
                value={litros}
                onChange={(e) => setLitros(e.target.value)}
                className={`w-full rounded-lg border px-3 py-2 text-sm text-white focus:outline-none ${
                  excedeCapacidade
                    ? "border-rose-500 bg-rose-950/20 text-rose-200"
                    : "border-slate-700 bg-slate-950 focus:border-emerald-500"
                }`}
                required
              />
            </div>
            <div>
              <label className="block text-xs font-medium text-slate-300 mb-1">Valor Total (R$)</label>
              <input
                type="number"
                step="0.01"
                placeholder="Ex: 2478.00"
                value={valorTotal}
                onChange={(e) => setValorTotal(e.target.value)}
                className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white focus:border-emerald-500 focus:outline-none"
                required
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-medium text-slate-300 mb-1">Nome do Posto / Rodovia</label>
            <input
              type="text"
              placeholder="Ex: Auto Posto Graal Buenos Aires - BR-116"
              value={posto}
              onChange={(e) => setPosto(e.target.value)}
              className="w-full rounded-lg border border-slate-700 bg-slate-950 px-3 py-2 text-sm text-white focus:border-emerald-500 focus:outline-none"
              required
            />
          </div>

          {/* Card de Prévia em Tempo Real */}
          <div className="rounded-xl border border-slate-800 bg-slate-950/60 p-3.5 text-xs space-y-1.5">
            <span className="font-semibold text-slate-300 block mb-1">Prévia da Auditoria Automática:</span>
            <div className="flex justify-between text-slate-400">
              <span>Emissão de CO₂e Estimada:</span>
              <span className="font-mono text-emerald-400 font-semibold">{emissaoEstimadaKg} kg CO₂e</span>
            </div>
            {excedeCapacidade && (
              <div className="flex items-center gap-1.5 text-rose-400 font-semibold pt-1">
                <AlertTriangle className="h-4 w-4" />
                <span>Bloqueio: Litros excedem a capacidade ({veiculoSelecionado?.capacidadeTanque} L)</span>
              </div>
            )}
          </div>

          <div className="flex items-center justify-end gap-3 pt-3 border-t border-slate-800">
            <button
              type="button"
              onClick={onFechar}
              className="px-4 py-2 rounded-lg text-xs font-medium text-slate-400 hover:text-white hover:bg-slate-800 transition-colors"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={Boolean(excedeCapacidade)}
              className="flex items-center gap-1.5 px-5 py-2 rounded-lg text-xs font-semibold bg-emerald-600 hover:bg-emerald-500 text-white transition-colors disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <CheckCircle2 className="h-4 w-4" />
              Auditar e Salvar
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
