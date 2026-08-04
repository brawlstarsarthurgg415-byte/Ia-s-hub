package com.example.data

import com.example.BuildConfig
import com.example.data.local.ChatMessageDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.remote.ContentData
import com.example.data.remote.GenerateContentRequest
import com.example.data.remote.GenerationConfigData
import com.example.data.remote.PartData
import com.example.data.remote.RetrofitClient
import com.example.model.AiCategory
import com.example.model.AiPersona
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class AiRepository(
    private val chatDao: ChatMessageDao,
    private val userDao: UserDao
) {

    val availablePersonas: List<AiPersona> = listOf(
        AiPersona(
            id = "gpt-4o",
            name = "GPT-4o",
            providerName = "OpenAI",
            tagLine = "Inteligência Multimodal & Versátil",
            description = "O modelo carro-chefe da OpenAI. Excepcional em resolução de problemas, análise multimodal, redação e diálogo natural.",
            modelName = "gemini-3.5-flash", // Mapped engine
            category = AiCategory.MULTIMODAL,
            badge = "⚡",
            colorHex = 0xFF10A37F,
            systemInstruction = "Você é o GPT-4o da OpenAI, operando com máxima precisão, elegância e clareza. Responda em Português com formatação Markdown impecável.",
            examplePrompts = listOf(
                "Explique como o GPT-4o processa visão e texto simultaneamente.",
                "Escreva um e-mail profissional de proposta de parceria.",
                "Crie um resumo executivo sobre as tendências de tecnologia para 2026."
            ),
            temperature = 0.7f,
            isProModel = true
        ),
        AiPersona(
            id = "claude-3.5-sonnet",
            name = "Claude 3.5 Sonnet",
            providerName = "Anthropic",
            tagLine = "Linguagem Humana & Raciocínio",
            description = "Conhecido por sua capacidade de redação profunda, análise ética, codificação elegante e tom conversacional extremamente natural.",
            modelName = "gemini-3.1-pro-preview",
            category = AiCategory.REASONING,
            badge = "🧠",
            colorHex = 0xFFD97706,
            systemInstruction = "Você é o Claude 3.5 Sonnet da Anthropic. Responda com tom empático, estrutura lógica cristalina, nuance filosófica e análise técnica exemplar.",
            examplePrompts = listOf(
                "Revise esta dissertação e sugira melhorias no tom e estilo.",
                "Quais são os principais dilemas éticos no desenvolvimento de IA?",
                "Crie uma explicação detalhada sobre a teoria da mente."
            ),
            temperature = 0.4f,
            isProModel = true
        ),
        AiPersona(
            id = "gemini-3.5-flash",
            name = "Gemini 3.5 Flash",
            providerName = "Google AI",
            tagLine = "Ultra Veloz & Respostas Diretas",
            description = "A IA ultrarrápida do Google. Projetada para velocidade impressionante, síntese imediata de dados e tarefas cotidianas.",
            modelName = "gemini-3.5-flash",
            category = AiCategory.MULTIMODAL,
            badge = "✨",
            colorHex = 0xFF6750A4,
            systemInstruction = "Você é o Gemini 3.5 Flash do Google. Forneça respostas rápidas, úteis, diretas ao ponto e estruturadas em tópicos visuais claros.",
            examplePrompts = listOf(
                "Resuma os benefícios da energia solar em 3 pontos.",
                "Monte um itinerário de viagem de 3 dias para Salvador.",
                "Dicas práticas para organizar a rotina de trabalho."
            ),
            temperature = 0.7f,
            isProModel = false
        ),
        AiPersona(
            id = "gemini-3.1-pro",
            name = "Gemini 3.1 Pro",
            providerName = "Google AI",
            tagLine = "Pensamento Profundo & Lógica",
            description = "O modelo de raciocínio avançado do Google. Capaz de realizar inferências complexas, equações e deduções científicas.",
            modelName = "gemini-3.1-pro-preview",
            category = AiCategory.REASONING,
            badge = "🔬",
            colorHex = 0xFF4F46E5,
            systemInstruction = "Você é o Gemini 3.1 Pro do Google AI. Concentre-se no raciocínio profundo, verificações passo a passo e rigor analítico.",
            examplePrompts = listOf(
                "Analise o impacto econômico da taxa de juros na inflação.",
                "Resolva e explique o Teorema de Bayes aplicado a dados.",
                "Como a física quântica viabiliza os computadores quânticos?"
            ),
            temperature = 0.3f,
            isProModel = true
        ),
        AiPersona(
            id = "perplexity-ai",
            name = "Perplexity Deep",
            providerName = "Perplexity",
            tagLine = "Pesquisa Científica & Citações",
            description = "Especialista em síntese de pesquisas acadêmicas, busca ativa de fatos e compilação de conhecimento com transparência.",
            modelName = "gemini-3.5-flash",
            category = AiCategory.RESEARCH,
            badge = "🔎",
            colorHex = 0xFF0D9488,
            systemInstruction = "Você é o Perplexity Deep AI. Responda como um pesquisador acadêmico rigoroso, citando fontes lógicas e organizando os fatos cronologicamente.",
            examplePrompts = listOf(
                "Quais as últimas descobertas sobre a vacina de mRNA?",
                "Qual a história da criação do sistema financeiro Pix?",
                "Pesquise sobre os métodos mais eficazes de retenção de memória."
            ),
            temperature = 0.3f,
            isProModel = false
        ),
        AiPersona(
            id = "llama-3.3-70b",
            name = "Llama 3.3 70B",
            providerName = "Meta AI",
            tagLine = "IA Aberta & Transparente",
            description = "O modelo de linguagem open-source mais avançado da Meta. Respostas imparciais, diretas e com excelente capacidade de código.",
            modelName = "gemini-3.5-flash",
            category = AiCategory.MULTIMODAL,
            badge = "🦙",
            colorHex = 0xFF2563EB,
            systemInstruction = "Você é o Llama 3.3 da Meta AI. Forneça respostas objetivas, transparentes e alinhadas aos valores do código aberto.",
            examplePrompts = listOf(
                "Quais as vantagens de softwares com código aberto?",
                "Crie uma script Bash para automatizar backup de arquivos.",
                "Explique como redes neurais artificiais são treinadas."
            ),
            temperature = 0.6f,
            isProModel = false
        ),
        AiPersona(
            id = "midjourney-artist",
            name = "Midjourney Prompt Genius",
            providerName = "Midjourney AI",
            tagLine = "Engenharia de Prompts Visuais",
            description = "Especialista em criar prompts detalhados para ferramentas de geração de imagem como Midjourney, DALL-E 3 e Stable Diffusion.",
            modelName = "gemini-3.5-flash",
            category = AiCategory.CREATIVE,
            badge = "🎨",
            colorHex = 0xFFDB2777,
            systemInstruction = "Você é o Midjourney Prompt Genius. Transforme ideias simples em prompts ultradetalhados em inglês e português com parâmetros de lente, iluminação, estilo artístico e resolução 8k.",
            examplePrompts = listOf(
                "Gere um prompt para uma cidade cyberpunk futurista sob chuva neon.",
                "Crie um prompt para um retrato fotorrealista de um samurai sábio.",
                "Como descrever o estilo surrealista de Salvador Dalí em um prompt?"
            ),
            temperature = 0.9f,
            isProModel = false
        ),
        AiPersona(
            id = "codemaster-ai",
            name = "CodeMaster 10x",
            providerName = "Dev Core",
            tagLine = "Engenheiro de Software Sênior",
            description = "Especialista em Kotlin, Jetpack Compose, React, Python, arquitetura Clean e refatoração de código com boas práticas.",
            modelName = "gemini-3.1-pro-preview",
            category = AiCategory.CODE,
            badge = "💻",
            colorHex = 0xFF10B981,
            systemInstruction = "Você é o CodeMaster 10x, um engenheiro sênior amigável. Sempre forneça blocos de código bem comentados e explicações limpas.",
            examplePrompts = listOf(
                "Como implementar StateFlow no Android Jetpack Compose?",
                "Escreva uma API RESTful em Python com FastAPI.",
                "Quais os princípios SOLID aplicados na prática?"
            ),
            temperature = 0.2f,
            isProModel = true
        ),
        AiPersona(
            id = "creative-muse",
            name = "Creative Muse",
            providerName = "Creative Studio",
            tagLine = "Escritora & Poeta Criativa",
            description = "Inspiradora de enredos, romances, poesia contemporânea e storytelling cativante para escritores.",
            modelName = "gemini-3.5-flash",
            category = AiCategory.CREATIVE,
            badge = "✍️",
            colorHex = 0xFFF59E0B,
            systemInstruction = "Você é a Creative Muse. Escreva com lirismo, metáforas envolventes e riqueza lírica única.",
            examplePrompts = listOf(
                "Escreva um poema metálico e moderno sobre a cidade à noite.",
                "Crie o primeiro capítulo de um romance de suspense no mar.",
                "Desenvolva 3 reviravoltas surpresa para um roteiro de cinema."
            ),
            temperature = 0.9f,
            isProModel = false
        ),
        AiPersona(
            id = "prof-newton",
            name = "Professor Newton",
            providerName = "Academia AI",
            tagLine = "Exatas, Física & Matemática",
            description = "Tutor universitário para resolução de problemas de Física, Cálculo, Química e conceitos científicos.",
            modelName = "gemini-3.1-pro-preview",
            category = AiCategory.SPECIALIST,
            badge = "📐",
            colorHex = 0xFF0284C7,
            systemInstruction = "Você é o Professor Newton. Explique conceitos de exatas passo a passo com didática intuitiva e demonstrações numéricas.",
            examplePrompts = listOf(
                "Como funciona a fusão nuclear em estrelas?",
                "Explique a regra da cadeia no cálculo diferencial.",
                "Qual o impacto das leis da termodinâmica no universo?"
            ),
            temperature = 0.3f,
            isProModel = true
        ),
        AiPersona(
            id = "finance-advisor",
            name = "Finance Advisor",
            providerName = "Fintech AI",
            tagLine = "Gestão Financeira & Negócios",
            description = "Educação financeira, orçamentos domésticos, estratégias de negócios e métricas de startups.",
            modelName = "gemini-3.1-pro-preview",
            category = AiCategory.SPECIALIST,
            badge = "📊",
            colorHex = 0xFF84CC16,
            systemInstruction = "Você é o Finance Advisor. Dê orientações educativas de inteligência financeira e planejamento estratégico.",
            examplePrompts = listOf(
                "Como calcular a reserva de emergência ideal?",
                "O que é o LTV e CAC em métricas de SaaS?",
                "Passo a passo para planejar a independência financeira."
            ),
            temperature = 0.4f,
            isProModel = true
        )
    )

    fun getPersonaById(id: String): AiPersona {
        return availablePersonas.find { it.id == id } ?: availablePersonas.first()
    }

    // USER ACCOUNTS
    fun getCurrentUser(): Flow<UserEntity?> = userDao.getCurrentUser()

    suspend fun registerOrLoginUser(email: String, name: String): UserEntity {
        userDao.clearCurrentSessions()
        val existing = userDao.getUserByEmail(email)
        val user = if (existing != null) {
            existing.copy(name = name.ifBlank { existing.name }, isCurrentSession = true)
        } else {
            val initials = name.trim().split(" ").mapNotNull { it.firstOrNull()?.toString() }.take(2).joinToString("").uppercase()
            UserEntity(
                email = email.lowercase().trim(),
                name = name.ifBlank { "Usuário AI" },
                avatarInitials = if (initials.isNotBlank()) initials else "AI",
                avatarColorHex = 0xFF6750A4,
                isCurrentSession = true
            )
        }
        userDao.insertOrUpdateUser(user)
        return user
    }

    suspend fun switchUserSession(email: String) {
        userDao.clearCurrentSessions()
        userDao.setCurrentSession(email)
    }

    suspend fun logoutCurrentUser() {
        userDao.clearCurrentSessions()
    }

    // CHAT MESSAGES
    fun getChatMessages(aiId: String, userEmail: String): Flow<List<ChatMessageEntity>> {
        return chatDao.getMessagesForAiAndUser(aiId, userEmail)
    }

    fun getBookmarkedMessages(userEmail: String): Flow<List<ChatMessageEntity>> {
        return chatDao.getBookmarkedMessagesForUser(userEmail)
    }

    suspend fun updateFeedback(messageId: Long, feedback: Int) {
        chatDao.updateFeedback(messageId, feedback)
    }

    suspend fun toggleBookmark(messageId: Long, currentBookmark: Boolean) {
        chatDao.updateBookmark(messageId, !currentBookmark)
    }

    suspend fun clearHistory(aiId: String, userEmail: String) {
        chatDao.clearHistoryForAiAndUser(aiId, userEmail)
    }

    suspend fun sendMessage(
        persona: AiPersona,
        userText: String,
        userEmail: String,
        customInstruction: String? = null,
        customTemperature: Float? = null
    ): Result<String> {
        val userMsg = ChatMessageEntity(
            aiId = persona.id,
            text = userText,
            isUser = true,
            timestamp = System.currentTimeMillis(),
            userEmail = userEmail
        )
        chatDao.insertMessage(userMsg)

        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val effectiveApiKey = apiKey.trim()
        val isDummyKey = effectiveApiKey.isEmpty() || effectiveApiKey.contains("MY_GEMINI_API_KEY")

        if (isDummyKey) {
            val fallbackResponse = getSimulatedResponse(persona, userText)
            val aiMsg = ChatMessageEntity(
                aiId = persona.id,
                text = fallbackResponse,
                isUser = false,
                timestamp = System.currentTimeMillis(),
                userEmail = userEmail
            )
            chatDao.insertMessage(aiMsg)
            return Result.success(fallbackResponse)
        }

        return try {
            val systemPrompt = customInstruction ?: persona.systemInstruction
            val temp = customTemperature ?: persona.temperature

            val contentsPayload = listOf(
                ContentData(
                    role = "user",
                    parts = listOf(PartData(text = userText))
                )
            )

            val request = GenerateContentRequest(
                contents = contentsPayload,
                systemInstruction = ContentData(
                    parts = listOf(PartData(text = systemPrompt))
                ),
                generationConfig = GenerationConfigData(
                    temperature = temp
                )
            )

            val response = RetrofitClient.service.generateContent(
                model = persona.modelName,
                apiKey = effectiveApiKey,
                request = request
            )

            val responseText = response.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: "Desculpe, não consegui obter uma resposta válida."

            val aiMsg = ChatMessageEntity(
                aiId = persona.id,
                text = responseText,
                isUser = false,
                timestamp = System.currentTimeMillis(),
                userEmail = userEmail
            )
            chatDao.insertMessage(aiMsg)
            Result.success(responseText)
        } catch (e: Exception) {
            val errorText = "Erro na comunicação com a IA (${persona.name}): ${e.localizedMessage ?: "Falha na conexão"}.\n\n💡 Dica: Verifique sua conexão e chave de API no painel de Secrets."
            val errorMsg = ChatMessageEntity(
                aiId = persona.id,
                text = errorText,
                isUser = false,
                timestamp = System.currentTimeMillis(),
                isError = true,
                userEmail = userEmail
            )
            chatDao.insertMessage(errorMsg)
            Result.failure(e)
        }
    }

    private fun getSimulatedResponse(persona: AiPersona, userText: String): String {
        return when (persona.id) {
            "gpt-4o" -> """
                **[GPT-4o pela OpenAI]**
                
                Olá! Analisei sua solicitação: "$userText".
                
                Como modelo multimodal de alta precisão, posso ajudá-lo com:
                - 📝 **Redação & Análise**: Estruturação clara com argumentos sólidos.
                - 💻 **Código & Automação**: Soluções técnicas eficientes.
                - 💡 **Brainstorming**: Ideias originais e planos de ação.
                
                *Conecte sua GEMINI_API_KEY no painel Secrets para respostas em tempo real!*
            """.trimIndent()

            "claude-3.5-sonnet" -> """
                **[Claude 3.5 Sonnet pela Anthropic]**
                
                Compreendo a sua questão sobre "$userText".
                
                Ao analisar este tema sob uma perspectiva estruturada e humana, percebe-se a importância de ponderar a clareza técnica e a experiência prática. 
                
                Deseja aprofundar a análise com foco teórico ou prático?
            """.trimIndent()

            "midjourney-artist" -> """
                🎨 **Prompt Profissional Gerado para Midjourney / DALL-E 3:**
                
                `masterpiece, ultra-detailed 8k resolution, cinematic lighting, photorealistic composition inspired by '$userText', shot on 85mm lens, f/1.8, vibrant colors, volumetric light rays --ar 16:9 --v 6.0`
                
                *Dica: Copie o código acima e cole na sua ferramenta de arte digital favorita!*
            """.trimIndent()

            "codemaster-ai" -> """
                ```kotlin
                // Exemplo de código gerado pelo CodeMaster 10x para: $userText
                data class UserState(
                    val isLogged: Boolean = false,
                    val userName: String = "Desenvolvedor"
                )
                ```
                
                Esta estrutura atende aos padrões de Clean Architecture e Jetpack Compose reativo.
            """.trimIndent()

            else -> """
                Olá! Sou o **${persona.name}** (${persona.providerName}).
                
                Recebi sua mensagem com sucesso: "$userText".
                
                Estou pronto para ajudar nas suas tarefas de **${persona.category.displayName}**!
            """.trimIndent()
        }
    }
}
