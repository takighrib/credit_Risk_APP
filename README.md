# 🏦 Bank Credit Risk Analyzer - AI-Powered Country Risk Assessment

![Java](https://img.shields.io/badge/Java-17+-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-green)
![React](https://img.shields.io/badge/React-18+-blue)
![Ollama](https://img.shields.io/badge/Ollama-AI-purple)
![License](https://img.shields.io/badge/License-MIT-yellow)

> **Automated geopolitical and economic risk analysis for international banking credit decisions**

Intelligent system combining web scraping, Large Language Models (LLM), and vector search (RAG) to provide real-time country risk assessments in 6+ languages.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Configuration](#-configuration)
- [Usage Examples](#-usage-examples)
- [Project Structure](#-project-structure)
- [Contributing](#-contributing)
- [License](#-license)

---

## ✨ Features

### 🌐 Intelligent Web Scraping
- **Multi-source scraping** with Selenium (Al Jazeera, Reuters, IMF, World Bank, etc.)
- **Dynamic content loading** (JavaScript rendering)
- **Smart filtering** with 30+ banking-related keywords
- **Auto-detection** of 24+ countries
- **Deduplication** and rate limiting

### 🤖 AI-Powered Classification
- **Multilingual support**: English, French, Arabic, Spanish, German, Italian
- **Automatic categorization** into 13 risk categories:
  - Economic Stability, Inflation, Unemployment
  - Political Stability, Security, Currency Stability
  - Banking Sector, Debt Level, Corruption
  - Natural Disasters, Social Unrest, International Relations

- **Risk assessment** on 5 levels:
  - 🟢 VERY_LOW (Excellent)
  - 🟢 LOW (Good)
  - 🟡 MEDIUM (Moderate)
  - 🟠 HIGH (Elevated)
  - 🔴 VERY_HIGH (Critical)

### 📊 Advanced Analysis
- **Sentiment analysis**: POSITIVE / NEGATIVE / NEUTRAL
- **Entity extraction**: Central banks, IMF, governments, financial amounts
- **Credit recommendations**: APPROVE / MONITOR / CAUTION / REJECT
- **Time horizon**: Short-term / Medium-term / Long-term
- **Confidence scoring**: 0-100 reliability index
- **Alert system**: Automatic detection of critical events

### 🔍 RAG Chatbot
- **Vector search** with semantic similarity
- **Context-aware responses** based on indexed articles
- **Banking-focused answers** with actionable recommendations
- **Multilingual queries** (answers in French)
- **Source citation** with metadata

### 📈 React Dashboard
- **Risk visualization** by country
- **Interactive charts** and graphs
- **Multi-criteria filtering**
- **Real-time updates**
- **Integrated chatbot**

---

## 🛠 Tech Stack

### Backend
- **Framework**: Spring Boot 3.x
- **AI Engine**: Spring AI + Ollama (Mistral, Llama models)
- **Web Scraping**: Selenium WebDriver + Jsoup
- **Database**: PostgreSQL / MySQL (JPA/Hibernate)
- **Vector Store**: SimpleVectorStore (dev) / ChromaDB (prod)
- **Embeddings**: nomic-embed-text

### Frontend
- **Framework**: React.js 18+
- **UI Library**: Material-UI / Tailwind CSS
- **Charts**: Recharts / Chart.js
- **State Management**: React Hooks / Context API

### Infrastructure
- **AI Runtime**: Ollama (local LLMs)
- **Build Tool**: Maven
- **Java Version**: 17+

---

## 🏗 Architecture
```
┌─────────────────────────────────────────────────┐
│          React Frontend (Dashboard)             │
│  ┌──────────┐  ┌──────────┐  ┌─────────────┐  │
│  │ Risk Map │  │  Charts  │  │ RAG Chatbot │  │
│  └──────────┘  └──────────┘  └─────────────┘  │
└─────────────────────┬───────────────────────────┘
                      │ REST API
┌─────────────────────▼───────────────────────────┐
│          Spring Boot Backend                    │
│  ┌──────────────────────────────────────────┐  │
│  │         Controllers Layer                │  │
│  ├──────────────────────────────────────────┤  │
│  │         Services Layer                   │  │
│  │  • SeleniumScrapingService              │  │
│  │  • ArticleClassificationService         │  │
│  │  • EntityExtractionService              │  │
│  │  • VectorStoreService                   │  │
│  │  • RAGChatbotService                    │  │
│  ├──────────────────────────────────────────┤  │
│  │      Repository Layer (JPA)              │  │
│  └──────────────────────────────────────────┘  │
└─────────────────────┬───────────────────────────┘
                      │
      ┌───────────────┼───────────────┐
      │               │               │
┌─────▼─────┐  ┌──────▼──────┐  ┌────▼────┐
│ PostgreSQL │  │   Ollama    │  │ Vector  │
│  Database  │  │  (Mistral)  │  │  Store  │
└────────────┘  └─────────────┘  └─────────┘
```

### Data Flow
```
1. Web Scraping (Selenium)
   ↓
2. AI Classification (Ollama + Spring AI)
   ↓
3. Entity Extraction & Enrichment
   ↓
4. Vectorization (Embeddings)
   ↓
5. Storage (PostgreSQL + Vector Store)
   ↓
6. RAG Search & Chat
   ↓
7. React Dashboard Visualization
```

---

## 🚀 Getting Started

### Prerequisites
```bash
# Java 17+
java -version

# Ollama (local installation)
ollama --version

# Node.js & npm (for React frontend)
node --version
npm --version

# PostgreSQL
psql --version
```

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/bank-credit-risk-analyzer.git
cd bank-credit-risk-analyzer
```

### 2. Install & Configure Ollama

**Windows:**
1. Download Ollama from https://ollama.ai/download
2. Run the installer
3. Ollama will start automatically as a service

**macOS:**
```bash
# Download from https://ollama.ai/download
# Or via Homebrew
brew install ollama
```

**Linux:**
```bash
curl -fsSL https://ollama.ai/install.sh | sh
```

**Download required models:**
```bash
# Chat model
ollama pull mistral

# Embedding model
ollama pull nomic-embed-text

# Verify installation
ollama list
curl http://localhost:11434/api/version
```

### 3. Configure Database
```bash
# Create PostgreSQL database
createdb creditrisk_db

# Or using psql
psql -U postgres
CREATE DATABASE creditrisk_db;
\q
```

### 4. Configure Application

Edit `src/main/resources/application.yml`:
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/creditrisk_db
    username: your_username
    password: your_password
  
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false

  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: mistral
      embedding:
        model: nomic-embed-text

app:
  scraping:
    enabled: true
    maxConcurrentRequests: 3
    delayBetweenRequests: 2000
    timeout: 30000
```

### 5. Start Backend
```bash
# Using Maven
./mvnw spring-boot:run

# Or build and run JAR
./mvnw clean package
java -jar target/creditrisk-analyzer-0.0.1-SNAPSHOT.jar
```

Backend will start on `http://localhost:8080`

### 6. Start Frontend
```bash
cd frontend
npm install
npm start
```

Frontend will start on `http://localhost:3000`

### 7. Test the System
```bash
# Health check
curl http://localhost:8080/api/test/health

# Test scraping
curl http://localhost:8080/api/scraping/test-selenium

# Test RAG chatbot
curl -X POST http://localhost:8080/api/scraping/chat \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the economic situation in Tunisia?"}'
```

---

## 📡 API Documentation

### Scraping Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/scraping/test-selenium` | Test basic scraping |
| GET | `/api/scraping/pipeline-full` | Full pipeline (scrape + classify + enrich) |
| POST | `/api/scraping/classify-all` | Classify all pending articles |
| GET | `/api/scraping/articles` | List all articles |
| GET | `/api/scraping/articles/pending` | List unprocessed articles |
| GET | `/api/scraping/stats` | Get statistics |

### Vector Store & RAG Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/scraping/index-all` | Index all processed articles |
| GET | `/api/scraping/search?query=Tunisia` | Vector similarity search |
| POST | `/api/scraping/chat` | RAG chatbot |
| DELETE | `/api/scraping/vector-store` | Clear vector store |

### Admin Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/scraping/sources` | List all configured sources |
| GET | `/api/admin/scraping/sources/enabled` | List enabled sources only |
| GET | `/api/admin/scraping/sources/{key}` | Get source details |
| GET | `/api/admin/scraping/stats` | Configuration statistics |

### Testing Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/test/chat?message=Hello` | Test chat model |
| GET | `/api/test/embedding?text=Test` | Test embeddings |
| GET | `/api/test/health` | Complete health check |

### Example Requests

**Full Pipeline:**
```bash
curl http://localhost:8080/api/scraping/pipeline-full
```

**Response:**
```json
{
  "status": "success",
  "articlesScraped": 45,
  "articlesProcessed": 38,
  "totalInDatabase": 412,
  "message": "✅ 38 articles treated and enriched"
}
```

**RAG Chatbot:**
```bash
curl -X POST http://localhost:8080/api/scraping/chat \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the economic situation in Tunisia?"
  }'
```

**Response:**
```json
{
  "status": "success",
  "question": "What is the economic situation in Tunisia?",
  "answer": "📊 EXECUTIVE SUMMARY\nTunisia presents a HIGH risk with 9.3% inflation and 88% public debt/GDP...\n\n📈 RISK ANALYSIS\n• Economy: Low growth (1.8%), high inflation (9.3%)\n• Debt: 88% of GDP, above 60% safety threshold\n• Politics: Fragile stability (score 45/100)\n• Reserves: Limited at $8.2 billion USD\n\n🎯 BANKING RECOMMENDATION\n⚠️ APPROVE WITH CONDITIONS\n\nFor corporate credit in Tunisia:\n- Require international bank guarantee (70% minimum)\n- Limit duration to 24 months maximum\n- Biannual review clause\n- Interest rate premium of +2-3% (country risk)\n- Monthly monitoring of macro indicators\n\n🔎 Sources: IMF World Economic Outlook 2024, Reuters, Al Jazeera"
}
```

---

## ⚙️ Configuration

### Scraping Sources Configuration

Edit `src/main/resources/application.yml`:
```yaml
app:
  scraping:
    sources:
      aljazeera:
        name: "Al Jazeera Economy"
        url: "https://www.aljazeera.com/economy/"
        type: "NEWS"
        enabled: true
        priority: 1  # HIGH
        timeout: 30000
        maxArticles: 100
        selectors:
          link: "a.article-card__link"
          content: "div.wysiwyg p"
          date: "time"
          title: "h1"
      
      reuters:
        name: "Reuters Business