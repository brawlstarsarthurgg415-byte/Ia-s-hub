package com.example.model

enum class AiCategory(val displayName: String) {
    ALL("Todas"),
    MULTIMODAL("Chat & Multimodal"),
    REASONING("Raciocínio Avançado"),
    CODE("Código & Programação"),
    CREATIVE("Criatividade & Arte"),
    RESEARCH("Pesquisa & Busca Ativa"),
    SPECIALIST("Especialistas & Estilo")
}

data class AiPersona(
    val id: String,
    val name: String,
    val providerName: String, // OpenAI, Anthropic, Google AI, Meta AI, Perplexity, Midjourney, etc.
    val tagLine: String,
    val description: String,
    val modelName: String,
    val category: AiCategory,
    val badge: String,
    val colorHex: Long,
    val systemInstruction: String,
    val examplePrompts: List<String>,
    val temperature: Float = 0.7f,
    val isProModel: Boolean = false
)
