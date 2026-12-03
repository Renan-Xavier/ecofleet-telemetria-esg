# EcoFleet Manager — Telemetria, Carbono ESG & Criptografia Pós-Quântica (ML-DSA-65)

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Next.js](https://img.shields.io/badge/Next.js-15-black?style=for-the-badge&logo=next.js&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-5.6-3178C6?style=for-the-badge&logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)
[![Portfólio](https://img.shields.io/badge/Portfólio-renan--xavier.vercel.app-000000?style=for-the-badge&logo=vercel&logoColor=white)](https://renan-xavier.vercel.app)

**Autor:** Renan Santa Rosa Xavier — RM566997 | 🌐 **Portfólio:** [renan-xavier.vercel.app](https://renan-xavier.vercel.app)  
**Instituição:** FIAP — Análise e Desenvolvimento de Sistemas

---

## 📌 A Dor do Negócio & O Problema Real

No setor de transporte rodoviário de cargas no Brasil, o óleo diesel representa entre **40% e 50% de todo o custo operacional de uma transportadora**. As empresas enfrentam duas dores que afetam diretamente o caixa:

1. **Fraudes e Desvios de Combustível:** Notas fiscais com volume de litros superior à capacidade física do tanque do caminhão e desvios de rota só são descobertos semanas depois, quando a contabilidade fecha planilhas manuais.
2. **Exigência ESG por Grandes Embarcadores (Escopo 3):** Indústrias e clientes corporativos de grande porte exigem relatórios auditáveis de emissão de gases de efeito estufa para renovar contratos de frete.

---

## 💡 A Solução: EcoFleet Manager

O **EcoFleet Manager** é uma plataforma corporativa Full Stack que audita cada abastecimento no momento exato do lançamento e calcula o inventário de carbono em tempo real:

* **Auditoria de Capacidade Física:** Validação automática que impede ou sinaliza abastecimentos cujo volume informado exceda o tanque do caminhão (ex: Carreta 900L, Truck 600L, Toco 300L).
* **Detecção Instantânea de Anomalias de Consumo:** Compara o rendimento em km/l apurado com a meta histórica do veículo e classifica em `NORMAL`, `ATENÇÃO` ou `CRÍTICO` (disparando alertas automáticos em desvios acima de 30%).
* **Inventário de Emissões no Padrão GHG Protocol Brasil:** Converte o consumo de Diesel B S-10 em kg e toneladas de CO₂e utilizando o fator oficial de **2,671 kg CO₂e por litro**.
* **Painel Executivo & Exportação:** Dashboard com gráficos analíticos de tendência e botão para exportação do relatório de auditoria em CSV.
* **Certificados de Auditoria ESG com Criptografia Pós-Quântica (ML-DSA-65):** Emissão e verificação de certificados de emissões e anomalias assinados com FIPS 204 (`ML-DSA-65` via Bouncy Castle) nos endpoints `/auditoria-esg/certificado`, `/auditoria-esg/verificar` e `/auditoria-esg/chave-publica`.

---

## 📸 Demonstração & Validação do Sistema

### 1. Dashboard de Telemetria & Carbono ESG
Visão consolidada com KPIs em tempo real (diesel total consumido, emissões de CO₂e no padrão GHG Protocol, contagem de desvios críticos e taxa de anomalias na frota), acompanhado de gráficos analíticos em Recharts:
![Dashboard de Telemetria](docs/screenshots/01-dashboard-telemetria.png)

### 2. Tabela de Lançamentos & Auditoria de Desvios
Listagem de abastecimentos com histórico de odômetro, volume, valor por litro, rendimento apurado (km/l), pegada de carbono e classificação visual de auditoria (`NORMAL`, `ATENÇÃO` ou `CRÍTICO`), além de exportação para CSV e filtros dinâmicos:
![Tabela de Abastecimentos e Auditoria](docs/screenshots/02-auditoria-abastecimentos.png)

### 3. Modal de Lançamento com Validação em Tempo Real
Interface de registro com cálculo de prévia instantânea de rendimento, estimativa de emissões de CO₂e e alertas automáticos caso a litragem ultrapasse a capacidade física do tanque do caminhão selecionado:
![Modal de Registro de Abastecimento](docs/screenshots/03-modal-novo-abastecimento.png)

### 4. Gestão da Frota & Metas Operacionais
Visualização e controle dos veículos com tipo de rodagem (`TOCO`, `TRUCK`, `CARRETA`), capacidades volumétricas máximas de tanque e metas operacionais de km/l:
![Gestão de Frotas e Metas](docs/screenshots/04-gestao-frota-metas.png)

### 5. Validação de Testes Automatizados (JUnit 5 & Mockito)
Bateria de 11 testes unitários aprovados com 100% de sucesso, cobrindo cálculo oficial de emissões GHG Protocol (Diesel S-10 a 2,671 kg CO₂e/L), integridade física de tanques e regras de detecção de fraudes:
![Validação dos Testes Unitários](docs/screenshots/05-validacao-testes-junit.png)

---

## 🏛️ Arquitetura da Solução

```mermaid
flowchart LR
    subgraph Frontend ["Front-end (Next.js 15 App Router + TypeScript)"]
        UI["Interface Reativa\n(Dashboard, Tabela Paginada, Modais com Prévia)"]
        Zod["Validação em Tempo Real (Zod)"]
        Recharts["Gráficos Analíticos (Recharts)"]
    end

    subgraph Backend ["Back-end (Java 21 + Spring Boot 3.3)"]
        Security["Spring Security 6 (JWT Stateless)"]
        Controller["REST Controllers (/dashboard, /abastecimentos, /veiculos)"]
        Auditoria["AuditoriaAbastecimentoService\n(Validação de Tanque & Classificação de Desvio)"]
        Emissao["CalculoEmissaoService\n(Fator GHG Protocol: 2.671 kg/L)"]
        Repository["Spring Data JPA (Consultas customizadas & paginação)"]
    end

    subgraph Database ["Persistência de Dados"]
        Flyway["Flyway Migrations (V1 Schema, V2 Seeds)"]
        DB[("PostgreSQL / H2")]
    end

    UI --> Zod
    Zod --> Security
    Security --> Controller
    Controller --> Auditoria & Emissao
    Auditoria & Emissao --> Repository
    Repository --> DB
    Flyway --> DB
    Controller --> Recharts
```

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Responsabilidade no Projeto |
| :--- | :--- |
| **Java 21 (LTS)** | Linguagem base moderna utilizando Records para DTOs imutáveis e Pattern Matching. |
| **Spring Boot 3.3** | Framework corporativo para injeção de dependências e construção da API RESTful. |
| **Spring Security 6 & JWT** | Autenticação stateless com tokens assinados com chave HMAC-SHA. |
| **Spring Data JPA & Hibernate** | Camada de persistência relacional com paginação e agregações de telemetria. |
| **Flyway** | Versionamento automático do schema de banco de dados (`V1` criação e `V2` carga inicial). |
| **PostgreSQL 16 / H2** | Banco de dados relacional (H2 em testes unitários e PostgreSQL para produção). |
| **JUnit 5 & Mockito** | Testes automatizados de unidade validando os cálculos de km/l, capacidade e emissões de carbono. |
| **Next.js 15 (App Router)** | Framework React com renderização híbrida rápida e roteamento baseado em arquivos. |
| **TypeScript** | Tipagem estática em toda a camada de cliente eliminando erros em tempo de desenvolvimento. |
| **Tailwind CSS** | Estilização sóbria corporativa com modo escuro profissional. |
| **Recharts** | Biblioteca de visualização de dados para gráficos de linha (evolução) e barras (frota). |
| **Docker & Docker Compose** | Orquestração com um único comando do banco PostgreSQL, backend e frontend. |

---

## 🔌 Principais Endpoints da API

| Método | Endpoint | Descrição |
| :---: | :--- | :--- |
| `POST` | `/auth/login` | Autenticação e geração do token JWT |
| `POST` | `/auth/cadastro` | Cadastro de novos gestores de frota |
| `GET` | `/dashboard/publico` | Métricas consolidadas, KPIs e histórico para exibição no dashboard |
| `GET` | `/veiculos/ativos` | Lista todos os caminhões ativos com capacidade de tanque e metas |
| `POST` | `/veiculos` | Cadastro de novo veículo na frota |
| `GET` | `/abastecimentos` | Listagem paginada com suporte a filtros por veículo |
| `GET` | `/abastecimentos/previa` | Cálculo dinâmico em tempo real da prévia de km/l e kg CO₂e para o modal |
| `POST` | `/abastecimentos` | Lançamento e auditoria de abastecimento com geração automática de alerta |

---

## 🚀 Como Executar Localmente

### Opção 1: Via Docker Compose (Mais Rápido)
Clone o repositório e execute na raiz:
```bash
docker compose up --build
```
* **Front-end:** Acesse em `http://localhost:3001`
* **API REST:** Acesse em `http://localhost:8080`

### Opção 2: Execução Manual

#### 1. Iniciar o Back-end (Java 21):
```bash
cd backend
mvn clean test
mvn spring-boot:run
```

#### 2. Iniciar o Front-end (Next.js 15):
```bash
cd frontend
npm install
npm run dev
```
Acesse no navegador: `http://localhost:3000`

---

## 🔑 Credenciais Pré-Cadastradas de Teste

| Perfil | E-mail | Senha |
| :--- | :--- | :--- |
| **Administrador** | `admin@ecofleet.com` | `admin123` |
| **Gestor Operacional** | `gestor@ecofleet.com` | `admin123` |
