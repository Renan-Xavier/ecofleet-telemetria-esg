import React from "react";
import { LucideIcon } from "lucide-react";

interface KPICardProps {
  titulo: string;
  valor: string;
  subtitulo: string;
  icon: LucideIcon;
  badge?: string;
  badgeTipo?: "sucesso" | "alerta" | "critico" | "neutro";
}

export function KPICard({ titulo, valor, subtitulo, icon: Icon, badge, badgeTipo = "neutro" }: KPICardProps) {
  const badgeClasses = {
    sucesso: "bg-emerald-500/10 text-emerald-400 border-emerald-500/20",
    alerta: "bg-amber-500/10 text-amber-400 border-amber-500/20",
    critico: "bg-rose-500/10 text-rose-400 border-rose-500/20",
    neutro: "bg-slate-800 text-slate-300 border-slate-700",
  }[badgeTipo];

  return (
    <div className="rounded-xl border border-slate-800 bg-slate-900/60 p-5 shadow-sm hover:border-slate-700 transition-colors">
      <div className="flex items-center justify-between mb-3">
        <span className="text-xs font-medium text-slate-400 uppercase tracking-wider">{titulo}</span>
        <div className="p-2 rounded-lg bg-slate-800/80 border border-slate-700/60 text-emerald-400">
          <Icon className="h-4 w-4" />
        </div>
      </div>
      <div className="flex items-baseline gap-2 mb-1">
        <span className="text-2xl font-bold tracking-tight text-white">{valor}</span>
        {badge && (
          <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full border ${badgeClasses}`}>
            {badge}
          </span>
        )}
      </div>
      <p className="text-xs text-slate-400 leading-relaxed">{subtitulo}</p>
    </div>
  );
}
