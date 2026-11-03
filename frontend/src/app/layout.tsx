import type { Metadata } from "next";
import "./globals.css";
import { Navbar } from "@/components/Navbar";

export const metadata: Metadata = {
  title: "EcoFleet Manager — Telemetria de Combustível & Carbono ESG",
  description: "Plataforma Full Stack para auditoria de consumo de diesel, prevenção de desvios e inventário de emissões de carbono no padrão GHG Protocol.",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="pt-BR">
      <body className="min-h-screen bg-[#070b14] text-slate-100 flex flex-col">
        <Navbar />
        <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
          {children}
        </main>
        <footer className="border-t border-slate-900 py-6 text-center text-xs text-slate-500">
          EcoFleet Manager — Desenvolvido por Renan Santa Rosa Xavier (FIAP ADS · RM566997)
        </footer>
      </body>
    </html>
  );
}
