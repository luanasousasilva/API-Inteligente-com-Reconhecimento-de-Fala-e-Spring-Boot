# API Inteligente com Reconhecimento de Fala e Spring Boot

Evolução de uma **API de orçamento com IA** que processa comandos de voz para gerenciar transações financeiras.

## 📋 O que é

Uma aplicação Spring Boot que:
1. ✅ Recebe áudio (POST /api/audio com arquivo)
2. ✅ Transcreve para texto (usando OpenAI Whisper)
3. ✅ Interpreta a intenção do comando (ChatClient + IA)
4. ✅ Executa funções reais (criar/listar transações)
5. ✅ Retorna resposta em texto (e opcionalmente áudio)

## 🚀 Quick Start

### Pré-requisitos
- Java 21+
- Gradle 9.5+
- OpenAI API Key (opcional, modo fallback disponível)

### Setup

```bash
# 1. Clone e entre no diretório
cd API-Inteligente-com-Reconhecimento-de-Fala-e-Spring-Boot

# 2. Configure a chave OpenAI (opcional)
export OPENAI_API_KEY="sk-..."

# 3. Compile e rode testes
./gradlew build

# 4. Inicie a aplicação
./gradlew bootRun
```

A aplicação estará disponível em `http://localhost:8080`.

### Teste com curl

```bash
# Upload de áudio (transcrição + processamento)
curl -X POST -F "file=@audio.wav" http://localhost:8080/api/audio

# Listar transações
curl http://localhost:8080/api/transactions

# Buscar uma transação
curl http://localhost:8080/api/transactions/1
```

## 📚 Endpoints

### POST /api/audio
Faz upload de um arquivo de áudio, transcreve e processa o comando.

**Request:**
```
Content-Type: multipart/form-data
file: <binary audio file>
```

**Response (200 OK):**
```json
{
  "transcription": "add expense 12.50 coffee",
  "ai_response": "Created expense of 12.50 for: coffee",
  "transaction": {
    "id": 1,
    "description": "coffee",
    "amount": 12.50,
    "type": "EXPENSE",
    "createdAt": "2026-08-04T..."
  }
}
```

### GET /api/transactions
Lista todas as transações.

**Response:**
```json
[
  {
    "id": 1,
    "description": "coffee",
    "amount": 12.50,
    "type": "EXPENSE",
    "createdAt": "2026-08-04T..."
  }
]
```

### GET /api/transactions/{id}
Retorna uma transação específica.

## 🏗️ Arquitetura

```
Controller (AudioController)
    ↓
SpeechService (transcrição)
    ↓
AiCommandService (IA + interpretação)
    ↓
TransactionService (persistência)
    ↓
H2 Database
```

### Camadas

- **Controller**: REST endpoints (`/api/audio`, `/api/transactions`)
- **Service**:
  - `SpeechService`: Transcrição de áudio (OpenAI Whisper ou fallback)
  - `AiCommandService`: Processamento com ChatClient (IA)
  - `OpenAiIntentService`: Interpretação de intenção (ChatGPT)
  - `TransactionService`: Lógica de negócio
  - `BudgetingTools`: Ferramentas para Tool Calling
- **Repository**: Acesso a dados (Spring Data JPA)
- **Model**: `Transaction`, `TransactionType`
- **Config**: `SpeechConfig` para beans customizados

## 🔧 Configuração

**application.properties:**
```properties
# OpenAI
spring.ai.openai.api-key=${OPENAI_API_KEY:DUMMY}

# H2 (in-memory database)
spring.datasource.url=jdbc:h2:mem:budgetdb
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```

### Modo Desenvolvimento (sem OPENAI_API_KEY)
- ✅ Transcrição: fallback com comando pré-definido
- ✅ Parser: parsing local do comando
- ✅ Persistência: H2 em memória
- ⚠️ IA: usa fallback simples (sem ChatClient real)

### Modo Produção (com OPENAI_API_KEY)
- ✅ Transcrição: OpenAI Whisper real
- ✅ Parser: parsing local
- ✅ IA: ChatClient com modelo OpenAI
- ✅ Persistência: H2 (ou banco customizado)

## 🧪 Testes

```bash
# Rodar testes
./gradlew test

# Testes de integração (requer OPENAI_API_KEY)
OPENAI_API_KEY="sk-..." ./gradlew test
```

## 📦 Tecnologias

- **Spring Boot 4.1.0**
- **Spring Data JPA** (persistência)
- **Spring AI 2.0.0-M4** (ChatClient, integração com OpenAI)
- **H2 Database** (desenvolvimento)
- **Jackson** (JSON)
- **JUnit 5 + Mockito** (testes)

## 🎯 Recursos Futuros

- [ ] Geração de voz (TTS) — texto → áudio
- [ ] Tool Calling avançado — IA executando funções via schema
- [ ] Autenticação e autorização
- [ ] Relatórios e analytics
- [ ] Persistência em banco de dados real (PostgreSQL, MySQL)
- [ ] Auditoria de comandos e mudanças
- [ ] Suporte a múltiplas moedas

## 📝 Exemplo de Fluxo

1. **Usuário fala:** "Add expense 12.50 coffee"
2. **Transcrição** → `"add expense 12.50 coffee"`
3. **IA interpreta** → Action: `create`, Amount: `12.50`, Type: `EXPENSE`
4. **Executa** → Cria transaction no banco
5. **Responde** → `"Created expense of 12.50 for: coffee"`
6. **Opcional**: Gera áudio da resposta (TTS)

## 🛠️ Troubleshooting

### "OpenAI API key must be set"
- **Solução**: Configure `OPENAI_API_KEY` ou use em modo desenvolvimento

### Teste contextLoads falha
- **Causa**: Spring AI autoconfig desabilitado localmente
- **Solução**: Use OPENAI_API_KEY ou modo fallback (já funciona)

### Arquivo audio não encontrado
- **Solução**: Use `curl -F "file=@/caminho/para/audio.wav" ...`

## 📖 Referências

- [Spring AI Docs](https://spring.io/projects/spring-ai)
- [OpenAI API](https://platform.openai.com/docs)
- [Spring Boot](https://spring.io/projects/spring-boot)

## 📄 Licença

MIT

---

**Desenvolvido com** ❤️ **e** 🤖 **IA**
