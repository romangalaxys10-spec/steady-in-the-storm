package com.steadyinthestorm.app.ai

import java.util.Locale

enum class ProviderType(val label: String, val hint: String) {
    OPENAI(
        "OpenAI-compatible",
        "Works with OpenAI, OpenRouter, Groq, Together, DeepSeek, Mistral, xAI, LM Studio and most API providers."
    ),
    ANTHROPIC(
        "Anthropic",
        "Claude models through the Anthropic Messages API."
    ),
    GEMINI(
        "Google Gemini",
        "Gemini models through the Google AI Studio API."
    ),
    OLLAMA(
        "Ollama (local server)",
        "An Ollama server on your phone or on a computer in your local network."
    ),
    LOCAL(
        "On-device model",
        "Runs a downloaded model fully on this phone. No network call is made."
    )
}

data class AiProvider(
    val id: String,
    val name: String,
    val type: ProviderType,
    val baseUrl: String = "",
    val apiKey: String = "",
    val models: List<String> = emptyList(),
    val selectedModel: String = "",
    val createdAt: Long = 0L
)

data class ProviderPreset(
    val name: String,
    val type: ProviderType,
    val baseUrl: String,
    val note: String
)

// Provider presets imported from the ZCode provider templates and the OpenCode
// models.dev catalog, plus curated cloud and local presets.
// Only protocols supported by AiClient are included: OpenAI-compatible Chat
// Completions, Anthropic Messages and Google Gemini generateContent.
// Providers that need account-specific URLs, OAuth, or unsupported auth/protocols are omitted.
val providerPresets = listOf(
    ProviderPreset("OpenAI", ProviderType.OPENAI, "https://api.openai.com/v1", "Platform key from platform.openai.com"),
    ProviderPreset("OpenRouter", ProviderType.OPENAI, "https://openrouter.ai/api/v1", "One key for many models"),
    ProviderPreset("Groq", ProviderType.OPENAI, "https://api.groq.com/openai/v1", "Very fast open models"),
    ProviderPreset("Together AI", ProviderType.OPENAI, "https://api.together.xyz/v1", "Open models hosted by Together"),
    ProviderPreset("DeepSeek", ProviderType.OPENAI, "https://api.deepseek.com/v1", "DeepSeek chat models"),
    ProviderPreset("Mistral AI", ProviderType.OPENAI, "https://api.mistral.ai/v1", "Mistral platform key"),
    ProviderPreset("xAI (Grok)", ProviderType.OPENAI, "https://api.x.ai/v1", "xAI API key"),
    ProviderPreset("Fireworks AI", ProviderType.OPENAI, "https://api.fireworks.ai/inference/v1", "Fireworks model hosting"),
    ProviderPreset("Cerebras", ProviderType.OPENAI, "https://api.cerebras.ai/v1", "Fast inference cloud"),
    ProviderPreset("Anthropic", ProviderType.ANTHROPIC, "https://api.anthropic.com/v1", "Claude API key"),
    ProviderPreset("Google Gemini", ProviderType.GEMINI, "https://generativelanguage.googleapis.com/v1beta", "Google AI Studio key"),
    ProviderPreset("Ollama (this network)", ProviderType.OLLAMA, "http://localhost:11434", "Replace localhost with your server's IP"),
    ProviderPreset("LM Studio (this network)", ProviderType.OPENAI, "http://localhost:1234/v1", "Enable the local server in LM Studio"),
    ProviderPreset("302.AI", ProviderType.OPENAI, "https://api.302.ai/v1", "Chat Completions API · key: 302AI_API_KEY · https://doc.302.ai"),
    ProviderPreset("302.AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.302.ai/v1", "Anthropic Messages API · key: 302AI_API_KEY · https://doc.302.ai"),
    ProviderPreset("302.AI (Gemini)", ProviderType.GEMINI, "https://api.302.ai/v1beta", "Google Gemini API · key: 302AI_API_KEY · https://doc.302.ai"),
    ProviderPreset("50X", ProviderType.OPENAI, "https://api.ai.50x.energy/v1", "Chat Completions API · key: FIFTYX_API_KEY · https://ai.50x.energy/docs"),
    ProviderPreset("Abacus", ProviderType.OPENAI, "https://routellm.abacus.ai/v1", "Chat Completions API · key: ABACUS_API_KEY · https://abacus.ai/help/api"),
    ProviderPreset("AbliteratedLLM", ProviderType.OPENAI, "https://api.abliteratedllm.dev/v1", "Chat Completions API · key: ABLITERATEDLLM_API_KEY · https://abliteratedllm.dev/docs/models"),
    ProviderPreset("AbliteratedLLM (Anthropic)", ProviderType.ANTHROPIC, "https://api.abliteratedllm.dev/v1", "Anthropic Messages API · key: ABLITERATEDLLM_API_KEY · https://abliteratedllm.dev/docs/models"),
    ProviderPreset("abliteration.ai", ProviderType.OPENAI, "https://api.abliteration.ai/v1", "Chat Completions API · key: ABLIT_KEY · https://docs.abliteration.ai/models"),
    ProviderPreset("above.dev", ProviderType.OPENAI, "https://api.above.dev/v1", "Chat Completions API · key: ABOVE_API_KEY · https://above.dev/docs"),
    ProviderPreset("Adaption", ProviderType.OPENAI, "https://api.prod.adaptionlabs.ai/api/v1", "Chat Completions API · key: ADAPTION_API_KEY · https://docs.adaptionlabs.ai"),
    ProviderPreset("Adzuki AI", ProviderType.OPENAI, "https://adzukiai.com/v1", "Chat Completions API · key: ADZUKI_API_KEY · https://adzukiai.com/docs"),
    ProviderPreset("AgentRouter", ProviderType.OPENAI, "https://agentrouter.org/v1", "Chat Completions API · key: AGENTROUTER_API_KEY · https://agentrouter.org/docs/opencode.html"),
    ProviderPreset("AgentRouter (Anthropic)", ProviderType.ANTHROPIC, "https://agentrouter.org/v1", "Anthropic Messages API · key: AGENTROUTER_API_KEY · https://agentrouter.org/docs/opencode.html"),
    ProviderPreset("Agnes AI", ProviderType.OPENAI, "https://apihub.agnes-ai.com/v1", "Chat Completions API · key: AGNES_API_KEY · https://agnes-ai.com/en/docs/overview"),
    ProviderPreset("AI Power Grid", ProviderType.OPENAI, "https://api.aipowergrid.io/v1", "Chat Completions API · key: AIPG_API_KEY · https://aipowergrid.io/docs/integrations"),
    ProviderPreset("AI Stupid Level", ProviderType.OPENAI, "https://aistupidlevel.info/v1", "Chat Completions API · key: AISTUPIDLEVEL_API_KEY · https://aistupidlevel.info/router/docs"),
    ProviderPreset("ai&", ProviderType.OPENAI, "https://api.aiand.com/v1", "Chat Completions API · key: AIAND_API_KEY · https://docs.aiand.com/"),
    ProviderPreset("AI-ROUTER", ProviderType.OPENAI, "https://api.ai-router.dev/v1", "Chat Completions API · key: AI_ROUTER_API_KEY · https://ai-router.dev/openai-compatible-api-gateway/"),
    ProviderPreset("AI/ML API", ProviderType.OPENAI, "https://api.aimlapi.com/v1", "Chat Completions API · key: AIMLAPI_API_KEY · https://docs.aimlapi.com"),
    ProviderPreset("AIGROW", ProviderType.OPENAI, "https://aigrow.gg/v1", "Chat Completions API · key: AIGROW_API_KEY · https://aigrow.gg/ai-api/guide"),
    ProviderPreset("AIGROW (Anthropic)", ProviderType.ANTHROPIC, "https://aigrow.gg/v1", "Anthropic Messages API · key: AIGROW_API_KEY · https://aigrow.gg/ai-api/guide"),
    ProviderPreset("AIHubMix", ProviderType.OPENAI, "https://aihubmix.com/v1", "Chat Completions API · key: AIHUBMIX_API_KEY · https://docs.aihubmix.com"),
    ProviderPreset("AIHubMix (Anthropic)", ProviderType.ANTHROPIC, "https://aihubmix.com/v1", "Anthropic Messages API · key: AIHUBMIX_API_KEY · https://docs.aihubmix.com"),
    ProviderPreset("ainetcafe", ProviderType.OPENAI, "https://microquickjs.com/v1", "Chat Completions API · key: AINETCAFE_API_KEY · https://ainetcafe.com/k3/guides/"),
    ProviderPreset("Aixy", ProviderType.OPENAI, "https://api.aixy-gateway.com/v1", "Chat Completions API · key: AIXY_API_KEY · https://docs.aixy-gateway.com/integrations/overview"),
    ProviderPreset("Aixy (Anthropic)", ProviderType.ANTHROPIC, "https://api.aixy-gateway.com/v1", "Anthropic Messages API · key: AIXY_API_KEY · https://docs.aixy-gateway.com/integrations/overview"),
    ProviderPreset("AKI.IO", ProviderType.OPENAI, "https://aki.io/openai/v1", "Chat Completions API · key: AKI_IO_API_KEY · https://aki.io/docs/"),
    ProviderPreset("Alibaba", ProviderType.OPENAI, "https://dashscope-intl.aliyuncs.com/compatible-mode/v1", "Chat Completions API · key: DASHSCOPE_API_KEY · https://www.alibabacloud.com/help/en/model-studio/models · also: Alibaba Cloud (Global)"),
    ProviderPreset("Alibaba (Anthropic)", ProviderType.ANTHROPIC, "https://dashscope-intl.aliyuncs.com/apps/anthropic/v1", "Anthropic Messages API · key: DASHSCOPE_API_KEY · https://www.alibabacloud.com/help/en/model-studio/models"),
    ProviderPreset("Alibaba (China)", ProviderType.OPENAI, "https://dashscope.aliyuncs.com/compatible-mode/v1", "Chat Completions API · key: DASHSCOPE_API_KEY · https://www.alibabacloud.com/help/en/model-studio/models"),
    ProviderPreset("Alibaba (China, Anthropic)", ProviderType.ANTHROPIC, "https://dashscope.aliyuncs.com/apps/anthropic/v1", "Anthropic Messages API · key: DASHSCOPE_API_KEY · https://www.alibabacloud.com/help/en/model-studio/models · also: Alibaba Cloud (China)"),
    ProviderPreset("Alibaba Coding Plan", ProviderType.OPENAI, "https://coding-intl.dashscope.aliyuncs.com/v1", "Chat Completions API · key: ALIBABA_CODING_PLAN_API_KEY · https://www.alibabacloud.com/help/en/model-studio/coding-plan"),
    ProviderPreset("Alibaba Coding Plan (Anthropic)", ProviderType.ANTHROPIC, "https://coding-intl.dashscope.aliyuncs.com/apps/anthropic/v1", "Anthropic Messages API · key: ALIBABA_CODING_PLAN_API_KEY · https://www.alibabacloud.com/help/en/model-studio/coding-plan"),
    ProviderPreset("Alibaba Coding Plan (China)", ProviderType.OPENAI, "https://coding.dashscope.aliyuncs.com/v1", "Chat Completions API · key: ALIBABA_CODING_PLAN_API_KEY · https://help.aliyun.com/zh/model-studio/coding-plan"),
    ProviderPreset("Alibaba Coding Plan (China, Anthropic)", ProviderType.ANTHROPIC, "https://coding.dashscope.aliyuncs.com/apps/anthropic/v1", "Anthropic Messages API · key: ALIBABA_CODING_PLAN_API_KEY · https://help.aliyun.com/zh/model-studio/coding-plan"),
    ProviderPreset("Alibaba Token Plan", ProviderType.OPENAI, "https://token-plan.maas.qwencloudapi.com/compatible-mode/v1", "Chat Completions API · key: ALIBABA_TOKEN_PLAN_API_KEY · https://www.alibabacloud.com/help/en/model-studio/token-plan-overview"),
    ProviderPreset("Alibaba Token Plan (Anthropic)", ProviderType.ANTHROPIC, "https://token-plan.maas.qwencloudapi.com/apps/anthropic/v1", "Anthropic Messages API · key: ALIBABA_TOKEN_PLAN_API_KEY · https://www.alibabacloud.com/help/en/model-studio/token-plan-overview"),
    ProviderPreset("Alibaba Token Plan (China)", ProviderType.OPENAI, "https://token-plan.maas.qianwenaiapi.com/compatible-mode/v1", "Chat Completions API · key: ALIBABA_TOKEN_PLAN_API_KEY · https://www.alibabacloud.com/help/zh/model-studio/token-plan-overview"),
    ProviderPreset("Alibaba Token Plan (China, Anthropic)", ProviderType.ANTHROPIC, "https://token-plan.maas.qianwenaiapi.com/apps/anthropic/v1", "Anthropic Messages API · key: ALIBABA_TOKEN_PLAN_API_KEY · https://www.alibabacloud.com/help/zh/model-studio/token-plan-overview"),
    ProviderPreset("Alibaba Token Plan Team (China)", ProviderType.OPENAI, "https://token-plan.cn-beijing.maas.aliyuncs.com/compatible-mode/v1", "Chat Completions API · ZCode template · keys: https://bailian.console.aliyun.com/"),
    ProviderPreset("Ambient", ProviderType.OPENAI, "https://api.ambient.xyz/v1", "Chat Completions API · key: AMBIENT_API_KEY · https://ambient.xyz"),
    ProviderPreset("AMD Token Factory (China)", ProviderType.OPENAI, "https://developer.amd.com.cn/radeon/api/v1", "Chat Completions API · key: AMD_API_KEY · https://developer.amd.com.cn/radeon/tokenfactory"),
    ProviderPreset("AMD Token Lab (Global)", ProviderType.OPENAI, "https://api.tokenlab.amd.com/v1", "Chat Completions API · key: AMD_TOKENLAB_API_KEY · https://notebooks.amd.com/tokenlab"),
    ProviderPreset("AnonRouter", ProviderType.OPENAI, "https://api.anonrouter.ai/v1", "Chat Completions API · key: ANONROUTER_API_KEY · https://docs.anonrouter.ai/models"),
    ProviderPreset("Anthropic (Chat)", ProviderType.OPENAI, "https://api.anthropic.com/v1", "Chat Completions API · key: ANTHROPIC_API_KEY · https://docs.anthropic.com/en/docs/about-claude/models"),
    ProviderPreset("AnyAPI", ProviderType.OPENAI, "https://api.anyapi.ai/v1", "Chat Completions API · key: ANYAPI_API_KEY · https://docs.anyapi.ai"),
    ProviderPreset("APIKO", ProviderType.OPENAI, "https://api.apiko.app/v1", "Chat Completions API · key: APIKO_API_KEY · https://apiko.app/docs/introduction"),
    ProviderPreset("APIKO (Anthropic)", ProviderType.ANTHROPIC, "https://api.apiko.app/v1", "Anthropic Messages API · key: APIKO_API_KEY · https://apiko.app/docs/introduction"),
    ProviderPreset("Arcee", ProviderType.OPENAI, "https://api.arcee.ai/api/v1", "Chat Completions API · key: ARCEE_API_KEY · https://docs.arcee.ai"),
    ProviderPreset("Architect Inference", ProviderType.OPENAI, "https://router.inference.ai.exchange/v1", "Chat Completions API · key: LIQUID_API_KEY · https://liquidinference.ai/docs"),
    ProviderPreset("Atomic Chat", ProviderType.OPENAI, "http://127.0.0.1:1337/v1", "Chat Completions API · key: ATOMIC_CHAT_API_KEY · https://atomic.chat"),
    ProviderPreset("Augure", ProviderType.OPENAI, "https://api.augureai.ca/v1", "Chat Completions API · key: AUGURE_API_KEY · https://augureai.ca/docs/api"),
    ProviderPreset("Auriko", ProviderType.OPENAI, "https://api.auriko.ai/v1", "Chat Completions API · key: AURIKO_API_KEY · https://docs.auriko.ai"),
    ProviderPreset("Autarcho", ProviderType.OPENAI, "https://api.autarcho.com/v1", "Chat Completions API · key: AUTARCHO_API_KEY · https://autarcho.com/use/"),
    ProviderPreset("Bailing", ProviderType.OPENAI, "https://api.ant-ling.com/v1", "Chat Completions API · key: BAILING_API_TOKEN · https://developer.ant-ling.com/zh-CN/docs"),
    ProviderPreset("Bailing (Anthropic)", ProviderType.ANTHROPIC, "https://api.ant-ling.com/anthropic/v1", "Anthropic Messages API · key: BAILING_API_TOKEN · https://developer.ant-ling.com/zh-CN/docs"),
    ProviderPreset("Baseten", ProviderType.OPENAI, "https://inference.baseten.co/v1", "Chat Completions API · key: BASETEN_API_KEY · https://docs.baseten.co/inference/model-apis/overview"),
    ProviderPreset("Baseten (Anthropic)", ProviderType.ANTHROPIC, "https://inference.baseten.co/v1", "Anthropic Messages API · key: BASETEN_API_KEY · https://docs.baseten.co/inference/model-apis/overview"),
    ProviderPreset("Bee by HEOSSI", ProviderType.OPENAI, "https://api.bee.heossi.com/bee", "Chat Completions API · key: BEE_API_KEY · https://bee.heossi.com/docs/sdks"),
    ProviderPreset("Berget.AI", ProviderType.OPENAI, "https://api.berget.ai/v1", "Chat Completions API · key: BERGET_API_KEY · https://api.berget.ai"),
    ProviderPreset("Blue Claw", ProviderType.OPENAI, "https://openai.blueclaw.network/v1", "Chat Completions API · key: BLUECLAW_API_KEY · https://blueclaw.network"),
    ProviderPreset("Bothub", ProviderType.OPENAI, "https://openai.bothub.ru/v1", "Chat Completions API · key: BOTHUB_API_KEY · https://bothub.ru/models"),
    ProviderPreset("Boundless", ProviderType.OPENAI, "https://api.inference.boundless.network/v1", "Chat Completions API · key: BOUNDLESS_API_KEY · https://inference.boundless.network/models"),
    ProviderPreset("Bumo Router", ProviderType.OPENAI, "https://router.bumo.ai/v1", "Chat Completions API · key: BUMO_API_KEY · https://bumo.ai/docs/api"),
    ProviderPreset("BytePlus ModelArk", ProviderType.OPENAI, "https://ark.ap-southeast.bytepluses.com/api/v3", "Chat Completions API · key: BYTEPLUS_API_KEY · https://docs.byteplus.com/en/docs/ModelArk/1529329"),
    ProviderPreset("CedarLLM", ProviderType.OPENAI, "https://api.cedarllm.com/v1", "Chat Completions API · key: CEDARLLM_API_KEY · https://cedarllm.com/docs"),
    ProviderPreset("Charm Hyper", ProviderType.OPENAI, "https://hyper.charm.land/v1", "Chat Completions API · key: HYPER_API_KEY · https://hyper.charm.land"),
    ProviderPreset("cheapaimodel", ProviderType.OPENAI, "https://api.cheapaimodel.ai/v1", "Chat Completions API · key: CHEAPAIMODEL_API_KEY · https://cheapaimodel.ai/docs"),
    ProviderPreset("CheapestToken", ProviderType.OPENAI, "https://api.cheapest-token.com/v1", "Chat Completions API · key: CHEAPEST_TOKEN_API_KEY · https://cheapest-token.com/docs/opencode"),
    ProviderPreset("cheapllm.shop", ProviderType.OPENAI, "https://cheapllm.shop/v1", "Chat Completions API · key: CHEAPLLM_API_KEY · https://cheapllm.shop/docs"),
    ProviderPreset("cheapllm.shop (Anthropic)", ProviderType.ANTHROPIC, "https://cheapllm.shop/v1", "Anthropic Messages API · key: CHEAPLLM_API_KEY · https://cheapllm.shop/docs"),
    ProviderPreset("Chutes", ProviderType.OPENAI, "https://llm.chutes.ai/v1", "Chat Completions API · key: CHUTES_API_KEY · https://llm.chutes.ai/v1/models"),
    ProviderPreset("Claudinio", ProviderType.OPENAI, "https://api.claudin.io/v1", "Chat Completions API · key: CLAUDINIO_API_KEY · https://claudin.io"),
    ProviderPreset("Claudinio (Anthropic)", ProviderType.ANTHROPIC, "https://api.claudin.io/v1", "Anthropic Messages API · key: CLAUDINIO_API_KEY · https://claudin.io"),
    ProviderPreset("ClinePass", ProviderType.OPENAI, "https://api.cline.bot/api/v1", "Chat Completions API · key: CLINE_API_KEY · https://docs.cline.bot/getting-started/clinepass"),
    ProviderPreset("CloudCode.ONE", ProviderType.OPENAI, "https://api.cloudcode.one/v1", "Chat Completions API · key: CLOUDCODE_API_KEY · https://cloudcode.one"),
    ProviderPreset("CloudFerro Sherlock", ProviderType.OPENAI, "https://api-sherlock.cloudferro.com/openai/v1", "Chat Completions API · key: CLOUDFERRO_SHERLOCK_API_KEY · https://docs.cloudferro.com/en/latest/sherlock/sherlock.html"),
    ProviderPreset("Cohere", ProviderType.OPENAI, "https://api.cohere.ai/compatibility/v1", "Chat Completions API · key: COHERE_API_KEY · https://docs.cohere.com/docs/models"),
    ProviderPreset("CommandCode", ProviderType.OPENAI, "https://api.commandcode.ai/provider/v1", "Chat Completions API · key: CMD_API_KEY · https://commandcode.ai/docs/provider"),
    ProviderPreset("CommandCode (Anthropic)", ProviderType.ANTHROPIC, "https://api.commandcode.ai/provider/v1", "Anthropic Messages API · key: CMD_API_KEY · https://commandcode.ai/docs/provider"),
    ProviderPreset("Concentrate", ProviderType.ANTHROPIC, "https://api.concentrate.ai/v1", "Anthropic Messages API · key: CONCENTRATE_API_KEY · https://concentrate.ai/docs"),
    ProviderPreset("Confidential AI", ProviderType.OPENAI, "https://api.confidential.ai/v1", "Chat Completions API · key: CONFIDENTIAL_API_KEY · https://confidential.ai/docs/inference-api/get-started"),
    ProviderPreset("CoralBricks", ProviderType.OPENAI, "https://inference.coralbricks.ai/v1", "Chat Completions API · key: CORAL_API_KEY · https://www.coralbricks.ai/docs"),
    ProviderPreset("CoreWeave", ProviderType.OPENAI, "https://api.inference.wandb.ai/v1", "Chat Completions API · key: WANDB_API_KEY · https://docs.coreweave.com/products/inference/serverless"),
    ProviderPreset("Cortecs", ProviderType.OPENAI, "https://api.cortecs.ai/v1", "Chat Completions API · key: CORTECS_API_KEY · https://api.cortecs.ai/v1/models"),
    ProviderPreset("CrossModel", ProviderType.OPENAI, "https://api.crossmodel.ai/v1", "Chat Completions API · key: CROSSMODEL_API_KEY · https://www.crossmodel.ai/docs"),
    ProviderPreset("Crusoe", ProviderType.OPENAI, "https://api.inference.crusoecloud.com/v1", "Chat Completions API · key: CRUSOE_API_KEY · https://docs.crusoe.ai/serverless-inference/overview/index.html"),
    ProviderPreset("D.Run (China)", ProviderType.OPENAI, "https://chat.d.run/v1", "Chat Completions API · key: DRUN_API_KEY · https://www.d.run"),
    ProviderPreset("DaoXE", ProviderType.OPENAI, "https://daoxe.com/v1", "Chat Completions API · key: DAOXE_API_KEY · https://daoxe.com/pricing"),
    ProviderPreset("Deep Infra", ProviderType.OPENAI, "https://api.deepinfra.com/v1/openai", "Chat Completions API · key: DEEPINFRA_API_KEY · https://deepinfra.com/models"),
    ProviderPreset("DeepSeek (Anthropic)", ProviderType.ANTHROPIC, "https://api.deepseek.com/anthropic/v1", "Anthropic Messages API · key: DEEPSEEK_API_KEY · https://api-docs.deepseek.com/quick_start/pricing"),
    ProviderPreset("DigitalOcean", ProviderType.OPENAI, "https://inference.do-ai.run/v1", "Chat Completions API · key: DIGITALOCEAN_ACCESS_TOKEN · https://docs.digitalocean.com/products/gradient-ai-platform/details/models/"),
    ProviderPreset("DigitalOcean (Anthropic)", ProviderType.ANTHROPIC, "https://inference.do-ai.run/v1", "Anthropic Messages API · key: DIGITALOCEAN_ACCESS_TOKEN · https://docs.digitalocean.com/products/gradient-ai-platform/details/models/"),
    ProviderPreset("DInference", ProviderType.OPENAI, "https://api.dinference.com/v1", "Chat Completions API · key: DINFERENCE_API_KEY · https://dinference.com"),
    ProviderPreset("DotHoosh", ProviderType.OPENAI, "https://gateway.dothoosh.com/v1", "Chat Completions API · key: DOTHOOSH_API_KEY · https://gateway.dothoosh.com/docs"),
    ProviderPreset("DotHoosh (Anthropic)", ProviderType.ANTHROPIC, "https://gateway.dothoosh.com/anthropic/v1", "Anthropic Messages API · key: DOTHOOSH_API_KEY · https://gateway.dothoosh.com/docs"),
    ProviderPreset("Doubleword", ProviderType.OPENAI, "https://api.doubleword.ai/v1", "Chat Completions API · key: DOUBLEWORD_API_KEY · https://docs.doubleword.ai/inference-api/models"),
    ProviderPreset("EBCloud", ProviderType.OPENAI, "https://maas-api.ebcloud.com/v1", "Chat Completions API · key: EBCLOUD_API_KEY · https://docs.ebtech.com/ai/model-api.html"),
    ProviderPreset("Echo", ProviderType.OPENAI, "https://echo.tracerml.ai/v1", "Chat Completions API · key: ECHO_API_KEY · https://app.tracerml.ai/docs"),
    ProviderPreset("Eden AI", ProviderType.OPENAI, "https://api.edenai.run/v3", "Chat Completions API · key: EDENAI_API_KEY · https://docs.edenai.co"),
    ProviderPreset("EmpirioLabs AI", ProviderType.OPENAI, "https://api.empiriolabs.ai/v1", "Chat Completions API · key: EMPIRIOLABS_API_KEY · https://docs.empiriolabs.ai"),
    ProviderPreset("engy", ProviderType.OPENAI, "https://api.engy.ai/v1", "Chat Completions API · key: ENGY_API_KEY · https://engy.ai/pricing"),
    ProviderPreset("Entrim", ProviderType.OPENAI, "https://api.entrim.ai/v1", "Chat Completions API · key: ENTRIM_API_KEY · https://docs.entrim.ai/model-api/"),
    ProviderPreset("evroc", ProviderType.OPENAI, "https://models.think.evroc.com/v1", "Chat Completions API · key: EVROC_API_KEY · https://docs.evroc.com/products/think/think.html"),
    ProviderPreset("Ezkielyna", ProviderType.OPENAI, "https://api.ezkielyna.store/v1", "Chat Completions API · key: EZKIELYNA_API_KEY · https://ezkielyna.store/models"),
    ProviderPreset("FastRouter", ProviderType.OPENAI, "https://go.fastrouter.ai/api/v1", "Chat Completions API · key: FASTROUTER_API_KEY · https://fastrouter.ai/models"),
    ProviderPreset("Fireworks AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.fireworks.ai/inference/v1", "Anthropic Messages API · key: FIREWORKS_API_KEY · https://fireworks.ai/docs/"),
    ProviderPreset("Fireworks AI (US)", ProviderType.OPENAI, "https://us.api.fireworks.ai/inference/v1", "Chat Completions API · key: FIREWORKS_API_KEY · https://fireworks.ai/docs/"),
    ProviderPreset("Fireworks AI (US, Anthropic)", ProviderType.ANTHROPIC, "https://us.api.fireworks.ai/inference/v1", "Anthropic Messages API · key: FIREWORKS_API_KEY · https://fireworks.ai/docs/"),
    ProviderPreset("Fortytwo", ProviderType.OPENAI, "https://api.fortytwo.network/v1", "Chat Completions API · key: FORTYTWO_API_KEY · https://docs.fortytwo.network/docs/models"),
    ProviderPreset("FreeModel", ProviderType.ANTHROPIC, "https://cc.freemodel.dev/v1", "Anthropic Messages API · key: FREEMODEL_API_KEY · https://freemodel.dev"),
    ProviderPreset("Frequency", ProviderType.OPENAI, "https://llm.scalefrequency.com/v2", "Chat Completions API · key: FREQUENCY_API_KEY · https://docs.miraiminds.co/v2/llm"),
    ProviderPreset("Friendli", ProviderType.OPENAI, "https://api.friendli.ai/serverless/v1", "Chat Completions API · key: FRIENDLI_TOKEN · https://friendli.ai/docs/guides/serverless_endpoints/introduction"),
    ProviderPreset("FrogBot", ProviderType.OPENAI, "https://app.frogbot.ai/api/v1", "Chat Completions API · key: FROGBOT_API_KEY · https://docs.frogbot.ai"),
    ProviderPreset("Gisoo", ProviderType.OPENAI, "https://gisoo.pro/api/v1", "Chat Completions API · key: GISOO_API_KEY · https://gisoo.pro/docs/models"),
    ProviderPreset("GMI Cloud", ProviderType.OPENAI, "https://api.gmi-serving.com/v1", "Chat Completions API · key: GMICLOUD_API_KEY · https://docs.gmicloud.ai/inference-engine/api-reference/llm-api-reference"),
    ProviderPreset("Gnani AI", ProviderType.OPENAI, "https://api.vachana.ai/v1", "Chat Completions API · key: GNANI_API_KEY · https://docs.gnani.ai/api/LLM/overview"),
    ProviderPreset("Google Gemini (Chat)", ProviderType.OPENAI, "https://generativelanguage.googleapis.com/v1beta/openai", "Chat Completions API · key: GOOGLE_API_KEY · https://ai.google.dev/gemini-api/docs/models"),
    ProviderPreset("GraphN", ProviderType.OPENAI, "https://model.graphn.ai/v1", "Chat Completions API · key: GRAPHN_API_KEY · https://graphn.ai/docs/getting-started"),
    ProviderPreset("GreenPT", ProviderType.OPENAI, "https://api.greenpt.ai/v1", "Chat Completions API · key: GREENPT_API_KEY · https://docs.greenpt.ai"),
    ProviderPreset("Helicone", ProviderType.OPENAI, "https://ai-gateway.helicone.ai/v1", "Chat Completions API · key: HELICONE_API_KEY · https://helicone.ai/models"),
    ProviderPreset("Hetzner", ProviderType.OPENAI, "https://inference.hetzner.com/v1", "Chat Completions API · key: HETZNER_API_KEY · https://docs.hetzner.com/ai/inference-api/overview"),
    ProviderPreset("Hetzner (Anthropic)", ProviderType.ANTHROPIC, "https://inference.hetzner.com/v1", "Anthropic Messages API · key: HETZNER_API_KEY · https://docs.hetzner.com/ai/inference-api/overview"),
    ProviderPreset("Hopper", ProviderType.OPENAI, "https://api.withhopper.com/v1", "Chat Completions API · key: HOPPER_API_KEY · https://withhopper.com/agents/deepseek-v4.1-flash-1017"),
    ProviderPreset("Hopper (Anthropic)", ProviderType.ANTHROPIC, "https://api.withhopper.com/v1", "Anthropic Messages API · key: HOPPER_API_KEY · https://withhopper.com/agents/deepseek-v4.1-flash-1017"),
    ProviderPreset("Hostinger Router", ProviderType.OPENAI, "https://router.hostinger.com/v1", "Chat Completions API · key: HOSTINGER_ROUTER_API_KEY · https://www.hostinger.com/ai-router"),
    ProviderPreset("HPC-AI", ProviderType.OPENAI, "https://api.hpc-ai.com/inference/v1", "Chat Completions API · key: HPC_AI_API_KEY · https://www.hpc-ai.com/doc/docs/quickstart/"),
    ProviderPreset("Huawei Cloud MAAS", ProviderType.OPENAI, "https://api.modelarts-maas.com/openai/v1", "Chat Completions API · key: MAAS_API_KEY · https://support.huaweicloud.com/model-call-maas/model-call-021.html"),
    ProviderPreset("Hubris", ProviderType.OPENAI, "https://api.hubris.pw/v1", "Chat Completions API · key: HUBRIS_API_KEY · https://hubris.pro/models"),
    ProviderPreset("Hugging Face", ProviderType.OPENAI, "https://router.huggingface.co/v1", "Chat Completions API · key: HF_TOKEN · https://huggingface.co/docs/inference-providers"),
    ProviderPreset("HUMAIN", ProviderType.OPENAI, "https://api.node.humainaic.com/v1", "Chat Completions API · key: HUMAIN_API_KEY · https://platform.node.humain.com"),
    ProviderPreset("Impossibl", ProviderType.OPENAI, "https://api.impossibl.com/v1", "Chat Completions API · key: IMPOSSIBL_API_KEY · https://impossibl.com/docs/models"),
    ProviderPreset("Inception", ProviderType.OPENAI, "https://api.inceptionlabs.ai/v1", "Chat Completions API · key: INCEPTION_API_KEY · https://docs.inceptionlabs.ai/get-started/models"),
    ProviderPreset("Inceptron", ProviderType.OPENAI, "https://api.inceptron.io/v1", "Chat Completions API · key: INCEPTRON_API_KEY · https://docs.inceptron.io"),
    ProviderPreset("Inco", ProviderType.OPENAI, "https://api.inco.ai/v1", "Chat Completions API · key: INCO_API_KEY · https://platform.inco.ai/docs"),
    ProviderPreset("InferAll", ProviderType.OPENAI, "https://api.inferall.ai/v1", "Chat Completions API · key: INFERALL_API_KEY · https://inferall.ai/docs"),
    ProviderPreset("Inference", ProviderType.OPENAI, "https://api.inference.net/v1", "Chat Completions API · key: INFERENCE_API_KEY · https://inference.net/models/"),
    ProviderPreset("Inference APIs", ProviderType.OPENAI, "https://api.inferenceapis.com/v1", "Chat Completions API · key: INFERENCEAPIS_API_KEY · https://inferenceapis.com/models"),
    ProviderPreset("Inference Cooperative", ProviderType.OPENAI, "https://gateway.inference.coop/v1", "Chat Completions API · key: INFERENCE_COOP_API_KEY · https://inference.coop"),
    ProviderPreset("Inferris", ProviderType.OPENAI, "https://api.inferris.ai/v1", "Chat Completions API · key: INFERRIS_API_KEY · https://inferris.ai/developers.md"),
    ProviderPreset("Infersia", ProviderType.OPENAI, "https://api.infersia.com/v1", "Chat Completions API · key: INFERSIA_API_KEY · https://infersia.com/models"),
    ProviderPreset("InferX", ProviderType.OPENAI, "https://model.inferx.net/endpoints/v1", "Chat Completions API · key: INFERX_API_KEY · https://model.inferx.net/catalog/endpoints"),
    ProviderPreset("IO.NET", ProviderType.OPENAI, "https://api.intelligence.io.solutions/api/v1", "Chat Completions API · key: IOINTELLIGENCE_API_KEY · https://io.net/docs/guides/intelligence/io-intelligence"),
    ProviderPreset("Isoquant", ProviderType.OPENAI, "https://api.isoquant.ai/v1", "Chat Completions API · key: ISOQUANT_API_KEY · https://isoquant.ai/docs"),
    ProviderPreset("Isoquant (Anthropic)", ProviderType.ANTHROPIC, "https://api.isoquant.ai/v1", "Anthropic Messages API · key: ISOQUANT_API_KEY · https://isoquant.ai/docs"),
    ProviderPreset("IteraCompute", ProviderType.OPENAI, "https://api.iteracompute.com/v1", "Chat Completions API · key: ITERACOMPUTE_API_KEY · https://iteracompute.com/docs.html"),
    ProviderPreset("Jalapeno Cloud", ProviderType.OPENAI, "https://api.jalapeno-cloud.ai/v1", "Chat Completions API · key: JALAPENO_API_KEY · https://www.jalapeno-cloud.ai/docs/"),
    ProviderPreset("Jiekou.AI", ProviderType.OPENAI, "https://api.jiekou.ai/openai", "Chat Completions API · key: JIEKOU_API_KEY · https://docs.jiekou.ai/docs/support/quickstart?utm_source=github_models.dev"),
    ProviderPreset("JoinGonka", ProviderType.OPENAI, "https://gate.joingonka.ai/v1", "Chat Completions API · key: JOINGONKA_API_KEY · https://gate.joingonka.ai/docs/models"),
    ProviderPreset("JZSTOKEN", ProviderType.OPENAI, "https://jzstoken.com/api/v1", "Chat Completions API · key: JZSTOKEN_API_KEY · https://jzstoken.com"),
    ProviderPreset("Keln", ProviderType.OPENAI, "https://api.keln.ai/v1", "Chat Completions API · key: KELN_API_KEY · https://docs.keln.ai/models-pricing/"),
    ProviderPreset("Kenari", ProviderType.OPENAI, "https://kenari.id/v1", "Chat Completions API · key: KENARI_API_KEY · https://kenari.id/docs"),
    ProviderPreset("Kilo Gateway", ProviderType.OPENAI, "https://api.kilo.ai/api/gateway", "Chat Completions API · key: KILO_API_KEY · https://kilo.ai"),
    ProviderPreset("Kimchi Inference", ProviderType.OPENAI, "https://llm.kimchi.dev/openai/v1", "Chat Completions API · key: KIMCHI_API_KEY · https://docs.kimchi.dev/docs/model-apis-pricing"),
    ProviderPreset("Kimi For Coding (kimi.ai)", ProviderType.OPENAI, "https://api.kimi.ai/coding/v1", "Chat Completions API · key: KIMI_API_KEY · https://www.kimi.com/code/docs/en/kimi-code/models.html · also: Kimi Code (International)"),
    ProviderPreset("Kimi For Coding (kimi.ai, Anthropic)", ProviderType.ANTHROPIC, "https://api.kimi.ai/coding/v1", "Anthropic Messages API · key: KIMI_API_KEY · https://www.kimi.com/code/docs/en/kimi-code/models.html"),
    ProviderPreset("Kimi For Coding (kimi.com)", ProviderType.OPENAI, "https://api.kimi.com/coding/v1", "Chat Completions API · key: KIMI_API_KEY · https://www.kimi.com/code/docs/en/kimi-code/models.html · also: Kimi Code (China)"),
    ProviderPreset("Kimi For Coding (kimi.com, Anthropic)", ProviderType.ANTHROPIC, "https://api.kimi.com/coding/v1", "Anthropic Messages API · key: KIMI_API_KEY · https://www.kimi.com/code/docs/en/kimi-code/models.html"),
    ProviderPreset("Kitani", ProviderType.OPENAI, "https://api.kitani.ai/v1", "Chat Completions API · key: KITANI_API_KEY · https://kitani.ai/docs"),
    ProviderPreset("Klavo AI", ProviderType.OPENAI, "https://api.klavo.ru/v1", "Chat Completions API · key: KLAVO_API_KEY · https://ai.klavo.ru/docs"),
    ProviderPreset("klokintegration.se", ProviderType.OPENAI, "https://api-gw.klok.ipaas.se/proxy/kloker-key/v1", "Chat Completions API · key: KLOKINTEGRATION_API_KEY · https://klokintegration.se/docs/ai-api"),
    ProviderPreset("KoRouter", ProviderType.OPENAI, "https://korouter.ai/v1", "Chat Completions API · key: KOROUTER_API_KEY · https://korouter.ai/docs"),
    ProviderPreset("Kosmik Compute", ProviderType.OPENAI, "https://api.koscompute.com/v1", "Chat Completions API · key: KOSMIK_API_KEY · https://api.koscompute.com/docs/"),
    ProviderPreset("KUAE Cloud Coding Plan", ProviderType.OPENAI, "https://coding-plan-endpoint.kuaecloud.net/v1", "Chat Completions API · key: KUAE_API_KEY · https://docs.mthreads.com/kuaecloud/kuaecloud-doc-online/coding_plan/"),
    ProviderPreset("Kunavo", ProviderType.OPENAI, "https://api.kunavo.com/v1", "Chat Completions API · key: KUNAVO_API_KEY · https://kunavo.com/docs/quickstart?utm_source=models.dev&utm_medium=directory"),
    ProviderPreset("Kunavo (Anthropic)", ProviderType.ANTHROPIC, "https://api.kunavo.com/v1", "Anthropic Messages API · key: KUNAVO_API_KEY · https://kunavo.com/docs/quickstart?utm_source=models.dev&utm_medium=directory"),
    ProviderPreset("LithosAI", ProviderType.OPENAI, "https://api.lithosai.cloud/v1", "Chat Completions API · key: LITHOSAI_API_KEY · https://docs.lithosai.com"),
    ProviderPreset("LLM Gateway", ProviderType.OPENAI, "https://api.llmgateway.io/v1", "Chat Completions API · key: LLMGATEWAY_API_KEY · https://llmgateway.io/docs · also: DevPass (LLM Gateway)"),
    ProviderPreset("LLMTR", ProviderType.OPENAI, "https://llmtr.com/v1", "Chat Completions API · key: LLMTR_API_KEY · https://llmtr.com/docs"),
    ProviderPreset("Logits", ProviderType.OPENAI, "https://api.logits.com/v1", "Chat Completions API · key: LOGITS_API_KEY · https://logits.com/docs"),
    ProviderPreset("LongCat", ProviderType.OPENAI, "https://api.longcat.chat/openai", "Chat Completions API · key: LONGCAT_API_KEY · https://longcat.chat/platform/docs/"),
    ProviderPreset("LongCat (Anthropic)", ProviderType.ANTHROPIC, "https://api.longcat.chat/anthropic/v1", "Anthropic Messages API · key: LONGCAT_API_KEY · https://longcat.chat/platform/docs/"),
    ProviderPreset("LowRouter", ProviderType.OPENAI, "https://api.lowrouter.ai/v1", "Chat Completions API · key: LOWROUTER_API_KEY · https://lowrouter.ai/docs/models/available"),
    ProviderPreset("LucidQuery", ProviderType.OPENAI, "https://api.lucidquery.com/v1", "Chat Completions API · key: LUCIDQUERY_API_KEY · https://lucidquery.com/docs"),
    ProviderPreset("Lyceum", ProviderType.OPENAI, "https://api.lyceum.technology/openai/v1", "Chat Completions API · key: LYCEUM_API_KEY · https://docs.lyceum.technology/docs/inference/serverless"),
    ProviderPreset("Lynkr", ProviderType.OPENAI, "http://127.0.0.1:8081/v1", "Chat Completions API · key: LYNKR_API_KEY · https://github.com/Fast-Editor/Lynkr"),
    ProviderPreset("Mallard AI", ProviderType.OPENAI, "https://api.mallardai.co.uk/v1", "Chat Completions API · key: MALLARD_API_KEY · https://mallardai.co.uk/docs/"),
    ProviderPreset("Meganova", ProviderType.OPENAI, "https://api.meganova.ai/v1", "Chat Completions API · key: MEGANOVA_API_KEY · https://docs.meganova.ai"),
    ProviderPreset("Melious", ProviderType.OPENAI, "https://api.melious.ai/v1", "Chat Completions API · key: MELIOUS_API_KEY · https://melious.ai/docs/reference/models"),
    ProviderPreset("meraGPT", ProviderType.OPENAI, "https://meragpt.com/v1", "Chat Completions API · key: MERAGPT_API_KEY · https://meragpt.com/docs/models"),
    ProviderPreset("Merge Gateway", ProviderType.OPENAI, "https://api-gateway.merge.dev/v1/ai-sdk", "Chat Completions API · key: MERGE_GATEWAY_API_KEY · https://docs.merge.dev/merge-gateway"),
    ProviderPreset("Meta", ProviderType.OPENAI, "https://api.meta.ai/v1", "Chat Completions API · key: META_MODEL_API_KEY · https://dev.meta.ai/docs"),
    ProviderPreset("Meta (Anthropic)", ProviderType.ANTHROPIC, "https://api.meta.ai/v1", "Anthropic Messages API · key: META_MODEL_API_KEY · https://dev.meta.ai/docs"),
    ProviderPreset("MiniMax", ProviderType.ANTHROPIC, "https://api.minimaxi.com/anthropic/v1", "Anthropic Messages API · ZCode template · keys: https://platform.minimaxi.com/console/access?tab=api-keys"),
    ProviderPreset("MiniMax (minimax.cn)", ProviderType.ANTHROPIC, "https://api.minimax.cn/anthropic/v1", "Anthropic Messages API · key: MINIMAX_API_KEY · https://platform.minimax.cn/docs/guides/quickstart-preparation · also: MiniMax Token Plan (minimax.cn), MiniMax M Plan (China)"),
    ProviderPreset("MiniMax (minimax.cn, Chat)", ProviderType.OPENAI, "https://api.minimax.cn/v1", "Chat Completions API · key: MINIMAX_API_KEY · https://platform.minimax.cn/docs/guides/quickstart-preparation · also: MiniMax Token Plan (minimax.cn)"),
    ProviderPreset("MiniMax (minimax.io)", ProviderType.ANTHROPIC, "https://api.minimax.io/anthropic/v1", "Anthropic Messages API · key: MINIMAX_API_KEY · https://platform.minimax.io/docs/guides/quickstart · also: MiniMax Token Plan (minimax.io)"),
    ProviderPreset("MiniMax (minimax.io, Chat)", ProviderType.OPENAI, "https://api.minimax.io/v1", "Chat Completions API · key: MINIMAX_API_KEY · https://platform.minimax.io/docs/guides/quickstart · also: MiniMax Token Plan (minimax.io)"),
    ProviderPreset("Mixlayer", ProviderType.OPENAI, "https://models.mixlayer.ai/v1", "Chat Completions API · key: MIXLAYER_API_KEY · https://docs.mixlayer.com"),
    ProviderPreset("Moark", ProviderType.OPENAI, "https://moark.com/v1", "Chat Completions API · key: MOARK_API_KEY · https://moark.com/docs/openapi/v1#tag/%E6%96%87%E6%9C%AC%E7%94%9F%E6%88%90"),
    ProviderPreset("Modal", ProviderType.OPENAI, "https://inference.us-west.modal.direct/v1", "Chat Completions API · key: MODAL_PROXY_TOKEN · https://modal.com/docs/guide/endpoints"),
    ProviderPreset("Modal (Anthropic)", ProviderType.ANTHROPIC, "https://inference.us-west.modal.direct/v1", "Anthropic Messages API · key: MODAL_PROXY_TOKEN · https://modal.com/docs/guide/endpoints"),
    ProviderPreset("Model Oracle AI", ProviderType.OPENAI, "https://api.modeloracle.com/api/v1", "Chat Completions API · key: MODEL_ORACLE_API_KEY · https://modeloracle.com/setup/"),
    ProviderPreset("Modelis", ProviderType.OPENAI, "https://modelishub.com/v1", "Chat Completions API · key: MODELIS_API_KEY · https://modelishub.com/pricing"),
    ProviderPreset("ModelScope", ProviderType.OPENAI, "https://api-inference.modelscope.cn/v1", "Chat Completions API · key: MODELSCOPE_API_KEY · https://modelscope.cn/docs/model-service/API-Inference/intro"),
    ProviderPreset("Modular", ProviderType.OPENAI, "https://api.modular.com/v1", "Chat Completions API · key: MODULAR_API_KEY · https://docs.modular.com/models"),
    ProviderPreset("Moneo", ProviderType.OPENAI, "https://api.moneo.one/v1", "Chat Completions API · key: MONEO_API_KEY · https://moneo.one/api.html"),
    ProviderPreset("Moonshot AI", ProviderType.OPENAI, "https://api.moonshot.ai/v1", "Chat Completions API · key: MOONSHOT_API_KEY · https://platform.kimi.ai/docs/api/chat"),
    ProviderPreset("Moonshot AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.moonshot.ai/anthropic/v1", "Anthropic Messages API · key: MOONSHOT_API_KEY · https://platform.kimi.ai/docs/api/chat"),
    ProviderPreset("Moonshot AI (China)", ProviderType.OPENAI, "https://api.moonshot.cn/v1", "Chat Completions API · key: MOONSHOT_API_KEY · https://platform.kimi.com/docs/api/chat"),
    ProviderPreset("Moonshot AI (China, Anthropic)", ProviderType.ANTHROPIC, "https://api.moonshot.cn/anthropic/v1", "Anthropic Messages API · key: MOONSHOT_API_KEY · https://platform.kimi.com/docs/api/chat · also: Kimi"),
    ProviderPreset("Morph", ProviderType.OPENAI, "https://api.morphllm.com/v1", "Chat Completions API · key: MORPH_API_KEY · https://docs.morphllm.com/introduction"),
    ProviderPreset("Morph (Anthropic)", ProviderType.ANTHROPIC, "https://api.morphllm.com/v1", "Anthropic Messages API · key: MORPH_API_KEY · https://docs.morphllm.com/introduction"),
    ProviderPreset("Munito AI", ProviderType.OPENAI, "https://api.munito.ai/inference/v1", "Chat Completions API · key: MUNITO_API_KEY · https://docs.munito.ai/models"),
    ProviderPreset("Munito AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.munito.ai/inference/v1", "Anthropic Messages API · key: MUNITO_API_KEY · https://docs.munito.ai/models"),
    ProviderPreset("Munito AI (EU)", ProviderType.OPENAI, "https://api.eu.munito.ai/inference/v1", "Chat Completions API · key: MUNITO_API_KEY · https://docs.munito.ai/regions"),
    ProviderPreset("Munito AI (EU, Anthropic)", ProviderType.ANTHROPIC, "https://api.eu.munito.ai/inference/v1", "Anthropic Messages API · key: MUNITO_API_KEY · https://docs.munito.ai/regions"),
    ProviderPreset("NaN", ProviderType.OPENAI, "https://api.nan.builders/v1", "Chat Completions API · key: NAN_API_KEY · https://nan.builders/docs/models"),
    ProviderPreset("NanoGPT", ProviderType.OPENAI, "https://nano-gpt.com/api/v1", "Chat Completions API · key: NANO_GPT_API_KEY · https://docs.nano-gpt.com"),
    ProviderPreset("NEAR AI Cloud", ProviderType.OPENAI, "https://cloud-api.near.ai/v1", "Chat Completions API · key: NEARAI_API_KEY · https://docs.near.ai/"),
    ProviderPreset("Nebius Token Factory", ProviderType.OPENAI, "https://api.tokenfactory.nebius.com/v1", "Chat Completions API · key: NEBIUS_API_KEY · https://docs.tokenfactory.nebius.com/"),
    ProviderPreset("Neuralwatt", ProviderType.OPENAI, "https://api.neuralwatt.com/v1", "Chat Completions API · key: NEURALWATT_API_KEY · https://portal.neuralwatt.com/docs"),
    ProviderPreset("Nodecode", ProviderType.OPENAI, "https://api.nodecode.ai/v1", "Chat Completions API · key: NODECODE_API_KEY · https://nodecode.ai/docs/cyber"),
    ProviderPreset("Nodecode (Anthropic)", ProviderType.ANTHROPIC, "https://api.nodecode.ai/v1", "Anthropic Messages API · key: NODECODE_API_KEY · https://nodecode.ai/docs/cyber"),
    ProviderPreset("nokeep", ProviderType.OPENAI, "https://nokeep.ai/v1", "Chat Completions API · key: NOKEEP_API_KEY · https://nokeep.ai/docs"),
    ProviderPreset("Nova", ProviderType.OPENAI, "https://api.nova.amazon.com/v1", "Chat Completions API · key: NOVA_API_KEY · https://nova.amazon.com/dev/documentation"),
    ProviderPreset("Novita AI", ProviderType.OPENAI, "https://api.novita.ai/openai", "Chat Completions API · key: NOVITA_API_KEY · https://novita.ai/docs/guides/introduction"),
    ProviderPreset("Novita AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.novita.ai/anthropic/v1", "Anthropic Messages API · key: NOVITA_API_KEY · https://novita.ai/docs/guides/introduction"),
    ProviderPreset("Nvidia", ProviderType.OPENAI, "https://integrate.api.nvidia.com/v1", "Chat Completions API · key: NVIDIA_API_KEY · https://docs.api.nvidia.com/nim/"),
    ProviderPreset("Oathbreaker AI", ProviderType.OPENAI, "https://oathbreaker.ai/v1", "Chat Completions API · key: OATHBREAKER_API_KEY · https://oathbreaker.ai/docs"),
    ProviderPreset("Obscurify.ai", ProviderType.OPENAI, "https://obscurify.ai/v1", "Chat Completions API · key: OBSCURIFY_API_KEY · https://obscurify.ai/api-docs"),
    ProviderPreset("OCI Generative AI", ProviderType.OPENAI, "https://inference.generativeai.us-chicago-1.oci.oraclecloud.com/openai/v1", "Chat Completions API · key: OCI_GENAI_API_KEY · https://docs.oracle.com/en-us/iaas/Content/generative-ai/pretrained-models.htm"),
    ProviderPreset("Ofox", ProviderType.OPENAI, "https://api.ofox.ai/v1", "Chat Completions API · key: OFOX_API_KEY · https://ofox.ai/docs"),
    ProviderPreset("Ofox (Anthropic)", ProviderType.ANTHROPIC, "https://api.ofox.ai/anthropic/v1", "Anthropic Messages API · key: OFOX_API_KEY · https://ofox.ai/docs"),
    ProviderPreset("Ofox (Gemini)", ProviderType.GEMINI, "https://api.ofox.ai/gemini/v1beta", "Google Gemini API · key: OFOX_API_KEY · https://ofox.ai/docs"),
    ProviderPreset("Ollama Cloud", ProviderType.OPENAI, "https://ollama.com/v1", "Chat Completions API · key: OLLAMA_API_KEY · https://docs.ollama.com/cloud"),
    ProviderPreset("Ollama Cloud (Anthropic)", ProviderType.ANTHROPIC, "https://ollama.com/v1", "Anthropic Messages API · key: OLLAMA_API_KEY · https://docs.ollama.com/cloud"),
    ProviderPreset("OpenCode", ProviderType.OPENAI, "https://opencode.ai/inference/openai/v1", "Chat Completions API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/models/"),
    ProviderPreset("OpenCode (Anthropic)", ProviderType.ANTHROPIC, "https://opencode.ai/inference/anthropic/v1", "Anthropic Messages API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/models/"),
    ProviderPreset("OpenCode (Gemini)", ProviderType.GEMINI, "https://opencode.ai/inference/google/v1beta", "Google Gemini API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/models/ · also: OpenCode Zen (Google)"),
    ProviderPreset("OpenCode Go", ProviderType.OPENAI, "https://opencode.ai/inference/go/openai/v1", "Chat Completions API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/go/"),
    ProviderPreset("OpenCode Go (Anthropic)", ProviderType.ANTHROPIC, "https://opencode.ai/inference/go/anthropic/v1", "Anthropic Messages API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/go/"),
    ProviderPreset("OpenCode Go (Anthropic, zen/go)", ProviderType.ANTHROPIC, "https://opencode.ai/zen/go/v1", "Anthropic Messages API · ZCode template · keys: https://opencode.ai/auth"),
    ProviderPreset("OpenCode Go (Chat)", ProviderType.OPENAI, "https://opencode.ai/zen/go/v1", "Chat Completions API · ZCode template · keys: https://opencode.ai/auth"),
    ProviderPreset("OpenCode Go (Gemini)", ProviderType.GEMINI, "https://opencode.ai/inference/go/google/v1beta", "Google Gemini API · key: OPENCODE_API_KEY · https://opencode.ai/v2/docs/console/go/"),
    ProviderPreset("OpenCode Zen (Anthropic)", ProviderType.ANTHROPIC, "https://opencode.ai/zen/v1", "Anthropic Messages API · ZCode template · keys: https://opencode.ai/auth"),
    ProviderPreset("OpenCode Zen (Chat)", ProviderType.OPENAI, "https://opencode.ai/zen/v1", "Chat Completions API · ZCode template · keys: https://opencode.ai/auth"),
    ProviderPreset("OpenReason", ProviderType.OPENAI, "https://api.openreason.app/v1", "Chat Completions API · key: OPENREASON_API_KEY · https://openreason.app/docs"),
    ProviderPreset("OpenRouter (Anthropic)", ProviderType.ANTHROPIC, "https://openrouter.ai/api/v1", "Anthropic Messages API · key: OPENROUTER_API_KEY · https://openrouter.ai/models"),
    ProviderPreset("Opper", ProviderType.OPENAI, "https://api.opper.ai/v3/compat", "Chat Completions API · key: OPPER_API_KEY · https://opper.ai/models"),
    ProviderPreset("OrcaRouter", ProviderType.OPENAI, "https://api.orcarouter.ai/v1", "Chat Completions API · key: ORCAROUTER_API_KEY · https://docs.orcarouter.ai"),
    ProviderPreset("Outer Labs", ProviderType.OPENAI, "https://api.outerlabs.ai/v1", "Chat Completions API · key: OUTERLABS_API_KEY · https://outerlabs.ai/docs"),
    ProviderPreset("Outer Labs (Anthropic)", ProviderType.ANTHROPIC, "https://api.outerlabs.ai/v1", "Anthropic Messages API · key: OUTERLABS_API_KEY · https://outerlabs.ai/docs"),
    ProviderPreset("OVHcloud AI Endpoints", ProviderType.OPENAI, "https://oai.endpoints.kepler.ai.cloud.ovh.net/v1", "Chat Completions API · key: OVHCLOUD_API_KEY · https://www.ovhcloud.com/en/public-cloud/ai-endpoints/catalog//"),
    ProviderPreset("ParalonCloud", ProviderType.OPENAI, "https://paraloncloud.com/v1", "Chat Completions API · key: PARALONCLOUD_API_KEY · https://paraloncloud.com/docs/inference-api"),
    ProviderPreset("Pareto by Unbiased", ProviderType.OPENAI, "https://api.unbiased.ai/v1", "Chat Completions API · key: UNBIASED_API_KEY · https://unbiased.ai/developers/"),
    ProviderPreset("Pareto Inference", ProviderType.OPENAI, "https://api.paretoinference.com/v1", "Chat Completions API · key: PARETO_API_KEY · https://docs.paretoinference.com/"),
    ProviderPreset("Pendra", ProviderType.OPENAI, "https://api.pendra.ai/api/v1", "Chat Completions API · key: PENDRA_API_KEY · https://pendra.ai/docs/integrations/opencode"),
    ProviderPreset("Perplexity", ProviderType.OPENAI, "https://api.perplexity.ai", "Chat Completions API · key: PERPLEXITY_API_KEY · https://docs.perplexity.ai"),
    ProviderPreset("Phala", ProviderType.OPENAI, "https://inference.phala.com/v1", "Chat Completions API · key: PHALA_AI_API_KEY · https://docs.phala.com/phala-cloud/confidential-ai/confidential-model/confidential-ai-api"),
    ProviderPreset("Phase Router", ProviderType.OPENAI, "https://router.phase.xyz/v1", "Chat Completions API · key: PHASE_API_KEY · https://router.phase.xyz/models"),
    ProviderPreset("Pioneer", ProviderType.OPENAI, "https://api.fastino.ai/v1", "Chat Completions API · key: PIONEER_API_KEY · https://agent.fastino.ai/llms.txt"),
    ProviderPreset("Poe", ProviderType.OPENAI, "https://api.poe.com/v1", "Chat Completions API · key: POE_API_KEY · https://creator.poe.com/docs/external-applications/openai-compatible-api"),
    ProviderPreset("Poolside", ProviderType.OPENAI, "https://inference.poolside.ai/v1", "Chat Completions API · key: POOLSIDE_API_KEY · https://platform.poolside.ai"),
    ProviderPreset("Powerspring", ProviderType.OPENAI, "https://api.powerspring.eu/v1", "Chat Completions API · key: POWERSPRING_API_KEY · https://powerspring.eu/models"),
    ProviderPreset("Powerspring (Anthropic)", ProviderType.ANTHROPIC, "https://api.powerspring.eu/v1", "Anthropic Messages API · key: POWERSPRING_API_KEY · https://powerspring.eu/models"),
    ProviderPreset("PrimaLabs", ProviderType.OPENAI, "https://api.primalabs.ai/v1", "Chat Completions API · key: PRIMALABS_API_KEY · https://docs.primalabs.ai/inference/models"),
    ProviderPreset("PrimaLabs (Anthropic)", ProviderType.ANTHROPIC, "https://api.primalabs.ai/v1", "Anthropic Messages API · key: PRIMALABS_API_KEY · https://docs.primalabs.ai/inference/models"),
    ProviderPreset("Prime Inference", ProviderType.OPENAI, "https://api.pinference.ai/api/v1", "Chat Completions API · key: PRIME_API_KEY · https://docs.primeintellect.ai/inference/overview"),
    ProviderPreset("Privatemode", ProviderType.OPENAI, "http://localhost:8080/v1", "Chat Completions API · key: PRIVATEMODE_API_KEY · https://docs.privatemode.ai/models/overview/"),
    ProviderPreset("ProxyStacks Relay", ProviderType.OPENAI, "https://proxystacks.com/v1", "Chat Completions API · key: RELAY_API_KEY · https://proxystacks.com/en/docs/opencode"),
    ProviderPreset("QiHang", ProviderType.OPENAI, "https://api.qhaigc.net/v1", "Chat Completions API · key: QIHANG_API_KEY · https://www.qhaigc.net/docs"),
    ProviderPreset("Qiniu", ProviderType.OPENAI, "https://api.qnaigc.com/v1", "Chat Completions API · key: QINIU_API_KEY · https://developer.qiniu.com/aitokenapi"),
    ProviderPreset("QVAC", ProviderType.OPENAI, "http://127.0.0.1:11434/v1", "Chat Completions API · key: QVAC_API_KEY · https://docs.qvac.tether.io/cli/http-server/connection"),
    ProviderPreset("Rayline", ProviderType.ANTHROPIC, "https://api.rayline.ai/v1", "Anthropic Messages API · key: RAYLINE_API_KEY · https://docs.rayline.ai/tools/opencode"),
    ProviderPreset("Reflection", ProviderType.OPENAI, "https://api.reflection.ai/openai/v1", "Chat Completions API · key: REFLECTION_API_KEY · https://developers.reflection.ai/models"),
    ProviderPreset("Refuseless", ProviderType.OPENAI, "https://api.refuseless.com/v1", "Chat Completions API · key: REFUSELESS_API_KEY · https://docs.refuseless.com/models"),
    ProviderPreset("Regolo AI", ProviderType.OPENAI, "https://api.regolo.ai/v1", "Chat Completions API · key: REGOLO_API_KEY · https://docs.regolo.ai/"),
    ProviderPreset("Requesty", ProviderType.OPENAI, "https://router.requesty.ai/v1", "Chat Completions API · key: REQUESTY_API_KEY · https://requesty.ai/solution/llm-routing/models"),
    ProviderPreset("Respan", ProviderType.OPENAI, "https://gateway.respan.ai/v1", "Chat Completions API · key: RESPAN_API_KEY · https://respan.ai/docs/gateway/overview"),
    ProviderPreset("routing.run", ProviderType.OPENAI, "https://api.routing.run/v1", "Chat Completions API · key: ROUTING_RUN_API_KEY · https://app.routing.run/docs"),
    ProviderPreset("RuAPI", ProviderType.OPENAI, "https://www.ruapi.ai/v1", "Chat Completions API · key: RUAPI_API_KEY · https://www.ruapi.ai/pricing?lng=en"),
    ProviderPreset("RuAPI (Anthropic)", ProviderType.ANTHROPIC, "https://www.ruapi.ai/v1", "Anthropic Messages API · key: RUAPI_API_KEY · https://www.ruapi.ai/pricing?lng=en"),
    ProviderPreset("Runcrate", ProviderType.OPENAI, "https://api.runcrate.ai/v1", "Chat Completions API · key: RUNCRATE_API_KEY · https://www.runcrate.ai/docs/models/overview"),
    ProviderPreset("RunInfra", ProviderType.OPENAI, "https://api.runinfra.ai/v1", "Chat Completions API · key: RUNINFRA_GATEWAY_KEY · https://www.rightnowai.co/docs/open-models"),
    ProviderPreset("SAGG", ProviderType.OPENAI, "https://api.privatedeskai.com/v1", "Chat Completions API · key: SAGG_API_KEY · https://api.privatedeskai.com/docs"),
    ProviderPreset("Sakana AI", ProviderType.OPENAI, "https://api.sakana.ai/v1", "Chat Completions API · key: SAKANA_API_KEY · https://console.sakana.ai/models"),
    ProviderPreset("SaladCloud AI Gateway", ProviderType.OPENAI, "https://ai.salad.cloud/v1", "Chat Completions API · key: SALAD_CLOUD_API_KEY · https://docs.salad.com/ai-gateway/explanation/overview"),
    ProviderPreset("SambaNova", ProviderType.OPENAI, "https://api.sambanova.ai/v1", "Chat Completions API · key: SAMBANOVA_API_KEY · https://docs.sambanova.ai/cloud/docs/get-started/supported-models"),
    ProviderPreset("SandBase", ProviderType.OPENAI, "https://api.sandbase.ai/v1", "Chat Completions API · key: SANDBASE_API_KEY · https://www.sandbase.ai/docs/model-api-reference/llm-models"),
    ProviderPreset("Sarvam AI", ProviderType.OPENAI, "https://api.sarvam.ai/v2", "Chat Completions API · key: SARVAM_API_KEY · https://docs.sarvam.ai/api/token-factory/models"),
    ProviderPreset("SayGM", ProviderType.OPENAI, "https://api.saygm.com/v1", "Chat Completions API · key: SAYGM_API_KEY · https://saygm.com"),
    ProviderPreset("SayGM (Anthropic)", ProviderType.ANTHROPIC, "https://api.saygm.com/v1", "Anthropic Messages API · key: SAYGM_API_KEY · https://saygm.com"),
    ProviderPreset("SayGM (Gemini)", ProviderType.GEMINI, "https://api.saygm.com/v1beta", "Google Gemini API · key: SAYGM_API_KEY · https://saygm.com"),
    ProviderPreset("Scaleway", ProviderType.OPENAI, "https://api.scaleway.ai/v1", "Chat Completions API · key: SCALEWAY_API_KEY · https://www.scaleway.com/en/docs/generative-apis/"),
    ProviderPreset("SCNet Token Plan", ProviderType.OPENAI, "https://api.scnet.cn/api/llm/v1", "Chat Completions API · key: SCNET_API_KEY · https://www.scnet.cn/ac/openapi/doc/2.0/moduleapi/plans/token-plan.html"),
    ProviderPreset("SCX.ai", ProviderType.OPENAI, "https://api.scx.ai/v1", "Chat Completions API · key: SCX_API_KEY · https://platform.scx.ai/docs"),
    ProviderPreset("SenseNova (China)", ProviderType.OPENAI, "https://token.sensenova.cn/v1", "Chat Completions API · key: SENSENOVA_API_KEY · https://platform.sensenova.cn/docs"),
    ProviderPreset("SiliconFlow", ProviderType.OPENAI, "https://api.siliconflow.com/v1", "Chat Completions API · key: SILICONFLOW_API_KEY · https://cloud.siliconflow.com/models"),
    ProviderPreset("SiliconFlow (China)", ProviderType.OPENAI, "https://api.siliconflow.cn/v1", "Chat Completions API · key: SILICONFLOW_CN_API_KEY · https://cloud.siliconflow.com/models · also: SiliconFlow API (China)"),
    ProviderPreset("SOKKAN Router", ProviderType.OPENAI, "https://router.sokkan.ch/v1", "Chat Completions API · key: SOKKAN_API_KEY · https://router.sokkan.ch/docs"),
    ProviderPreset("SparrowCodes", ProviderType.OPENAI, "https://api.sparrowcodes.com/v1", "Chat Completions API · key: SPARROWCODES_API_KEY · https://sparrowcodes.com/models"),
    ProviderPreset("STACKIT", ProviderType.OPENAI, "https://api.openai-compat.model-serving.eu01.onstackit.cloud/v1", "Chat Completions API · key: STACKIT_API_KEY · https://docs.stackit.cloud/products/data-and-ai/ai-model-serving/basics/available-shared-models"),
    ProviderPreset("Standard Compute", ProviderType.OPENAI, "https://api.stdcmpt.com/v1", "Chat Completions API · key: STANDARDCOMPUTE_API_KEY · https://docs.standardcompute.com/models"),
    ProviderPreset("SteadyRouter", ProviderType.OPENAI, "https://api.steadyrouter.com/v1", "Chat Completions API · key: STEADYROUTER_API_KEY · https://www.steadyrouter.com/site/docs.html?utm_source=models.dev"),
    ProviderPreset("StepFun (China)", ProviderType.OPENAI, "https://api.stepfun.com/v1", "Chat Completions API · key: STEPFUN_API_KEY · https://platform.stepfun.com/docs/zh/overview/concept"),
    ProviderPreset("StepFun (China, Anthropic)", ProviderType.ANTHROPIC, "https://api.stepfun.com/v1", "Anthropic Messages API · key: STEPFUN_API_KEY · https://platform.stepfun.com/docs/zh/overview/concept · also: StepFun API"),
    ProviderPreset("StepFun (Global)", ProviderType.OPENAI, "https://api.stepfun.ai/v1", "Chat Completions API · key: STEPFUN_API_KEY · https://platform.stepfun.ai/docs/en/overview/concept"),
    ProviderPreset("StepFun (Global, Anthropic)", ProviderType.ANTHROPIC, "https://api.stepfun.ai/v1", "Anthropic Messages API · key: STEPFUN_API_KEY · https://platform.stepfun.ai/docs/en/overview/concept"),
    ProviderPreset("StepFun Step Plan (China)", ProviderType.OPENAI, "https://api.stepfun.com/step_plan/v1", "Chat Completions API · key: STEPFUN_API_KEY · https://platform.stepfun.com/docs/zh/step-plan/integrations/reasoning-api"),
    ProviderPreset("StepFun Step Plan (China, Anthropic)", ProviderType.ANTHROPIC, "https://api.stepfun.com/step_plan/v1", "Anthropic Messages API · key: STEPFUN_API_KEY · https://platform.stepfun.com/docs/zh/step-plan/integrations/reasoning-api"),
    ProviderPreset("StepFun Step Plan (Global)", ProviderType.OPENAI, "https://api.stepfun.ai/step_plan/v1", "Chat Completions API · key: STEPFUN_API_KEY · https://platform.stepfun.ai/docs/en/step-plan/integrations/reasoning-api"),
    ProviderPreset("StepFun Step Plan (Global, Anthropic)", ProviderType.ANTHROPIC, "https://api.stepfun.ai/step_plan/v1", "Anthropic Messages API · key: STEPFUN_API_KEY · https://platform.stepfun.ai/docs/en/step-plan/integrations/reasoning-api"),
    ProviderPreset("stepping stone AG", ProviderType.OPENAI, "https://llm.stoney-cloud.com/v1", "Chat Completions API · key: STONEY_API_KEY · https://www.stepping-stone.ch/en/products/artificial-intelligence"),
    ProviderPreset("Subconscious", ProviderType.ANTHROPIC, "https://api.subconscious.dev/v1", "Anthropic Messages API · key: SUBCONSCIOUS_API_KEY · https://docs.subconscious.dev"),
    ProviderPreset("submodel", ProviderType.OPENAI, "https://llm.submodel.ai/v1", "Chat Completions API · key: SUBMODEL_INSTAGEN_ACCESS_KEY · https://submodel.gitbook.io"),
    ProviderPreset("SubQ", ProviderType.OPENAI, "https://api.subq.ai/v1", "Chat Completions API · key: SUBQ_API_KEY · https://docs.subq.ai/"),
    ProviderPreset("superbot", ProviderType.OPENAI, "https://api.superbot.gg/v1", "Chat Completions API · key: SUPERBOT_API_KEY · https://superbot.gg/api"),
    ProviderPreset("Synthetic", ProviderType.OPENAI, "https://api.synthetic.new/openai/v1", "Chat Completions API · key: SYNTHETIC_API_KEY · https://synthetic.new/pricing"),
    ProviderPreset("Synthorai", ProviderType.OPENAI, "https://synthorai.io/v1", "Chat Completions API · key: SYNTHORAI_API_KEY · https://synthorai.io/docs/"),
    ProviderPreset("TeamoRouter", ProviderType.OPENAI, "https://api.teamorouter.com/v1", "Chat Completions API · key: TEAMOROUTER_API_KEY · https://teamorouter.com/docs/api-integration"),
    ProviderPreset("TeamoRouter (Anthropic)", ProviderType.ANTHROPIC, "https://api.teamorouter.com/v1", "Anthropic Messages API · key: TEAMOROUTER_API_KEY · https://teamorouter.com/docs/api-integration"),
    ProviderPreset("Teapot Router", ProviderType.ANTHROPIC, "https://api.teapotrouter.com/v1", "Anthropic Messages API · key: TEAPOT_ROUTER_API_KEY · https://teapotrouter.com/docs"),
    ProviderPreset("Teapot Router (Chat)", ProviderType.OPENAI, "https://api.teapotrouter.com/v1", "Chat Completions API · key: TEAPOT_ROUTER_API_KEY · https://teapotrouter.com/docs"),
    ProviderPreset("Tencent Coding Plan (China)", ProviderType.OPENAI, "https://api.lkeap.cloud.tencent.com/coding/v3", "Chat Completions API · key: TENCENT_CODING_PLAN_API_KEY · https://cloud.tencent.com/document/product/1772/128947"),
    ProviderPreset("Tencent Token Plan", ProviderType.OPENAI, "https://tokenhub.tencentmaas.com/plan/v3", "Chat Completions API · key: TENCENT_TOKEN_PLAN_API_KEY · https://cloud.tencent.com/document/product/1823/130060"),
    ProviderPreset("Tencent Token Plan (International)", ProviderType.OPENAI, "https://tokenhub-intl.tencentcloudmaas.com/plan/v3", "Chat Completions API · key: TENCENT_TOKEN_PLAN_API_KEY · https://intl.cloud.tencent.com/document/product/1300/81315"),
    ProviderPreset("Tencent TokenHub", ProviderType.OPENAI, "https://tokenhub.tencentmaas.com/v1", "Chat Completions API · key: TENCENT_TOKENHUB_API_KEY · https://cloud.tencent.com/document/product/1823/130050 · also: Tencent TokenHub Guangzhou API (China account)"),
    ProviderPreset("Tencent TokenHub Singapore API (China account)", ProviderType.OPENAI, "https://tokenhub-intl.tencentmaas.com/v1", "Chat Completions API · ZCode template · keys: https://console.cloud.tencent.com/tokenhub"),
    ProviderPreset("TensorX", ProviderType.OPENAI, "https://api.tensorx.ai/v1", "Chat Completions API · key: TENSORX_API_KEY · https://docs.tensorx.ai/"),
    ProviderPreset("Tenstorrent", ProviderType.OPENAI, "https://console.tenstorrent.com/v1", "Chat Completions API · key: TENSTORRENT_API_KEY · https://console.tenstorrent.com"),
    ProviderPreset("The Grid AI", ProviderType.OPENAI, "https://api.thegrid.ai/v1", "Chat Completions API · key: THEGRID_API_KEY · https://thegrid.ai/docs"),
    ProviderPreset("TheRouter", ProviderType.OPENAI, "https://api.therouter.ai/v1", "Chat Completions API · key: THEROUTER_API_KEY · https://therouter.ai/docs/quickstart/"),
    ProviderPreset("Thinking Machines", ProviderType.ANTHROPIC, "https://tinker.thinkingmachines.dev/services/tinker-prod/anthropic/api/v1", "Anthropic Messages API · key: TINKER_API_KEY · https://tinker-docs.thinkingmachines.ai/tinker/compatible-apis/anthropic/"),
    ProviderPreset("Thinking Machines (Serving)", ProviderType.ANTHROPIC, "https://serving.thinkingmachines.dev/prod/anthropic/api/v1", "Anthropic Messages API · key: TINKER_API_KEY · https://tinker-docs.thinkingmachines.ai/tinker/compatible-apis/anthropic/"),
    ProviderPreset("Thinking Machines (Serving, Chat)", ProviderType.OPENAI, "https://serving.thinkingmachines.dev/prod/oai/api/v1", "Chat Completions API · key: TINKER_API_KEY · https://tinker-docs.thinkingmachines.ai/tinker/compatible-apis/anthropic/"),
    ProviderPreset("Tinfoil", ProviderType.OPENAI, "https://inference.tinfoil.sh/v1", "Chat Completions API · key: TINFOIL_API_KEY · https://docs.tinfoil.sh"),
    ProviderPreset("ToAPIs", ProviderType.OPENAI, "https://toapis.com/v1", "Chat Completions API · key: TOAPIS_API_KEY · https://docs.toapis.com"),
    ProviderPreset("Together AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.together.xyz/v1", "Anthropic Messages API · key: TOGETHER_API_KEY · https://docs.together.ai/docs/serverless-models"),
    ProviderPreset("Token Harbor", ProviderType.OPENAI, "https://tokenharbor.ai/v1", "Chat Completions API · key: TOKENHARBOR_API_KEY · https://tokenharbor.ai/docs"),
    ProviderPreset("TokenGo", ProviderType.OPENAI, "https://api.tokengo.com/v1", "Chat Completions API · key: TOKENGO_API_KEY · https://www.tokengo.com/docs"),
    ProviderPreset("Tokenify", ProviderType.OPENAI, "https://api.tokenify.dev/v1", "Chat Completions API · key: TOKENIFY_API_KEY · https://www.tokenify.dev/docs/"),
    ProviderPreset("TokenLab", ProviderType.OPENAI, "https://api.tokenlab.sh/v1", "Chat Completions API · key: TOKENLAB_API_KEY · https://tokenlab.sh/docs"),
    ProviderPreset("TokenRouter", ProviderType.OPENAI, "https://api.tokenrouter.com/v1", "Chat Completions API · key: TOKENROUTER_API_KEY · https://www.tokenrouter.com/docs/tokenrouter-feature-guide/"),
    ProviderPreset("TokenRouter (Anthropic)", ProviderType.ANTHROPIC, "https://api.tokenrouter.com/v1", "Anthropic Messages API · key: TOKENROUTER_API_KEY · https://www.tokenrouter.com/docs/tokenrouter-feature-guide/"),
    ProviderPreset("TokenWatt", ProviderType.OPENAI, "https://api.tokenwatt.io/v1", "Chat Completions API · key: TOKENWATT_API_KEY · https://www.tokenwatt.io/api.html"),
    ProviderPreset("TrustedRouter", ProviderType.OPENAI, "https://api.trustedrouter.com/v1", "Chat Completions API · key: TRUSTEDROUTER_API_KEY · https://trustedrouter.com/docs"),
    ProviderPreset("TrustedTokens", ProviderType.OPENAI, "https://api.trustedtokens.eu/v1", "Chat Completions API · key: TRUSTEDTOKENS_API_KEY · https://trustedtokens.eu/docs"),
    ProviderPreset("Umans AI Coding Plan", ProviderType.OPENAI, "https://api.code.umans.ai/v1", "Chat Completions API · key: UMANS_AI_CODING_PLAN_API_KEY · https://app.umans.ai/offers/code/docs"),
    ProviderPreset("UncensuredAI", ProviderType.OPENAI, "https://uncensuredai.com/v1", "Chat Completions API · key: UNCENSURED_API_KEY · https://uncensuredai.com/en/api/reference"),
    ProviderPreset("UnoRouter", ProviderType.OPENAI, "https://api.unorouter.com/v1", "Chat Completions API · key: UNOROUTER_API_KEY · https://unorouter.com/models"),
    ProviderPreset("Unrestricted", ProviderType.OPENAI, "https://api.unrestricted.sh/v1", "Chat Completions API · key: UNRESTRICTED_API_KEY · https://unrestricted.sh/reference"),
    ProviderPreset("UplinkSwitch", ProviderType.OPENAI, "https://api.uplinkswitch.com/v1", "Chat Completions API · key: UPLINKSWITCH_API_KEY · https://uplinkswitch.ai/models"),
    ProviderPreset("Upstage", ProviderType.OPENAI, "https://api.upstage.ai/v1/solar", "Chat Completions API · key: UPSTAGE_API_KEY · https://developers.upstage.ai/docs/apis/chat"),
    ProviderPreset("Vancine", ProviderType.OPENAI, "https://vancine.com/v1", "Chat Completions API · key: VANCINE_API_KEY · https://vancine.com/docs"),
    ProviderPreset("Venice AI", ProviderType.OPENAI, "https://api.venice.ai/api/v1", "Chat Completions API · key: VENICE_API_KEY · https://docs.venice.ai"),
    ProviderPreset("Vercel AI Gateway", ProviderType.OPENAI, "https://ai-gateway.vercel.sh/v1", "Chat Completions API · key: AI_GATEWAY_API_KEY · https://github.com/vercel/ai/tree/5eb85cc45a259553501f535b8ac79a77d0e79223/packages/gateway"),
    ProviderPreset("Vercel AI Gateway (Anthropic)", ProviderType.ANTHROPIC, "https://ai-gateway.vercel.sh/v1", "Anthropic Messages API · key: AI_GATEWAY_API_KEY · https://github.com/vercel/ai/tree/5eb85cc45a259553501f535b8ac79a77d0e79223/packages/gateway"),
    ProviderPreset("Verda", ProviderType.OPENAI, "https://inference.verda.com/v1", "Chat Completions API · key: VERDA_INFERENCE_API_KEY · https://docs.verda.com/inference/quickstart/"),
    ProviderPreset("Vispark", ProviderType.OPENAI, "https://api.lab.vispark.in/v1", "Chat Completions API · key: VISPARK_LAB_API_KEY · https://lab.vispark.in/#vision"),
    ProviderPreset("Vivgrid", ProviderType.OPENAI, "https://api.vivgrid.com/v1", "Chat Completions API · key: VIVGRID_API_KEY · https://docs.vivgrid.com/models"),
    ProviderPreset("Vivgrid (Anthropic)", ProviderType.ANTHROPIC, "https://api.vivgrid.com/v1", "Anthropic Messages API · key: VIVGRID_API_KEY · https://docs.vivgrid.com/models"),
    ProviderPreset("Volcano Ark Agent Plan", ProviderType.ANTHROPIC, "https://ark.cn-beijing.volces.com/api/plan/v1", "Anthropic Messages API · ZCode template · keys: https://ark.volcengine.com/region:cn-beijing"),
    ProviderPreset("Volcano Ark API", ProviderType.ANTHROPIC, "https://ark.cn-beijing.volces.com/api/compatible/v1", "Anthropic Messages API · ZCode template · keys: https://ark.volcengine.com/region:cn-beijing/apikey"),
    ProviderPreset("Volcano Ark Coding Plan", ProviderType.ANTHROPIC, "https://ark.cn-beijing.volces.com/api/coding/v1", "Anthropic Messages API · ZCode template · keys: https://ark.volcengine.com/region:cn-beijing"),
    ProviderPreset("Volcengine Ark", ProviderType.OPENAI, "https://ark.cn-beijing.volces.com/api/v3", "Chat Completions API · key: ARK_API_KEY · https://www.volcengine.com/docs/82379/1330310"),
    ProviderPreset("Volcengine Ark Coding Plan", ProviderType.OPENAI, "https://ark.cn-beijing.volces.com/api/coding/v3", "Chat Completions API · key: ARK_CODING_PLAN_API_KEY · https://www.volcengine.com/docs/82379/1928261"),
    ProviderPreset("Vultr", ProviderType.OPENAI, "https://api.vultrinference.com/v1", "Chat Completions API · key: VULTR_API_KEY · https://api.vultrinference.com/"),
    ProviderPreset("Wafer", ProviderType.OPENAI, "https://pass.wafer.ai/v1", "Chat Completions API · key: WAFER_API_KEY · https://docs.wafer.ai/serverless/models"),
    ProviderPreset("Wallaby", ProviderType.OPENAI, "https://api.wallabytoken.com/v1", "Chat Completions API · key: WALLABY_API_KEY · https://wallabytoken.com/docs"),
    ProviderPreset("Wally", ProviderType.OPENAI, "https://inference.runanywhere.ai/v1", "Chat Completions API · key: WALLY_API_KEY · https://docs.runanywhere.ai/wally-cloud/api"),
    ProviderPreset("Watt Cloud", ProviderType.OPENAI, "https://api.watt-cloud.com/v1", "Chat Completions API · key: WATT_API_KEY · https://www.watt-cloud.com/docs/"),
    ProviderPreset("Xiaomi", ProviderType.OPENAI, "https://api.xiaomimimo.com/v1", "Chat Completions API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xiaomi (Anthropic)", ProviderType.ANTHROPIC, "https://api.xiaomimimo.com/anthropic/v1", "Anthropic Messages API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs · also: Xiaomi MiMo API"),
    ProviderPreset("Xiaomi Token Plan (China)", ProviderType.OPENAI, "https://token-plan-cn.xiaomimimo.com/v1", "Chat Completions API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xiaomi Token Plan (China, Anthropic)", ProviderType.ANTHROPIC, "https://token-plan-cn.xiaomimimo.com/anthropic/v1", "Anthropic Messages API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs · also: Xiaomi MiMo Token Plan"),
    ProviderPreset("Xiaomi Token Plan (Europe)", ProviderType.OPENAI, "https://token-plan-ams.xiaomimimo.com/v1", "Chat Completions API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xiaomi Token Plan (Europe, Anthropic)", ProviderType.ANTHROPIC, "https://token-plan-ams.xiaomimimo.com/anthropic/v1", "Anthropic Messages API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xiaomi Token Plan (Singapore)", ProviderType.OPENAI, "https://token-plan-sgp.xiaomimimo.com/v1", "Chat Completions API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xiaomi Token Plan (Singapore, Anthropic)", ProviderType.ANTHROPIC, "https://token-plan-sgp.xiaomimimo.com/anthropic/v1", "Anthropic Messages API · key: XIAOMI_API_KEY · https://platform.xiaomimimo.com/#/docs"),
    ProviderPreset("Xpersona", ProviderType.OPENAI, "https://www.xpersona.co/v1", "Chat Completions API · key: XPERSONA_API_KEY · https://www.xpersona.co/docs"),
    ProviderPreset("xxapi", ProviderType.ANTHROPIC, "https://xxapi.ai/v1", "Anthropic Messages API · key: XXAPI_API_KEY · https://docs.xxapi.ai/opencode"),
    ProviderPreset("Z.AI", ProviderType.OPENAI, "https://api.z.ai/api/paas/v4", "Chat Completions API · key: ZHIPU_API_KEY · https://docs.z.ai/guides/overview/pricing · also: Z.ai API"),
    ProviderPreset("Z.AI (Anthropic)", ProviderType.ANTHROPIC, "https://api.z.ai/api/anthropic/v1", "Anthropic Messages API · key: ZHIPU_API_KEY · https://docs.z.ai/guides/overview/pricing · also: Z.AI Coding Plan"),
    ProviderPreset("Z.AI Coding Plan", ProviderType.OPENAI, "https://api.z.ai/api/coding/paas/v4", "Chat Completions API · key: ZHIPU_API_KEY · https://docs.z.ai/devpack/overview"),
    ProviderPreset("Zeldoc", ProviderType.OPENAI, "https://api.zeldoc.ai/v1", "Chat Completions API · key: ZELDOC_API_KEY · https://docs.zeldoc.ai"),
    ProviderPreset("Zenifra", ProviderType.OPENAI, "https://ai.zenifra.com/v1", "Chat Completions API · key: ZENIFRA_AI_API_KEY · https://docs.zenifra.com"),
    ProviderPreset("ZenMux", ProviderType.OPENAI, "https://zenmux.ai/api/v1", "Chat Completions API · key: ZENMUX_API_KEY · https://docs.zenmux.ai"),
    ProviderPreset("ZenMux (Anthropic)", ProviderType.ANTHROPIC, "https://zenmux.ai/api/anthropic/v1", "Anthropic Messages API · key: ZENMUX_API_KEY · https://docs.zenmux.ai"),
    ProviderPreset("ZeroGPU", ProviderType.OPENAI, "https://api.zerogpu.ai/v1", "Chat Completions API · key: ZEROGPU_API_KEY · https://docs.zerogpu.ai/docs/model-catalog"),
    ProviderPreset("Zhipu AI", ProviderType.OPENAI, "https://open.bigmodel.cn/api/paas/v4", "Chat Completions API · key: ZHIPU_API_KEY · https://docs.bigmodel.cn/cn/guide/start/pricing · also: BigModel API"),
    ProviderPreset("Zhipu AI (Anthropic)", ProviderType.ANTHROPIC, "https://open.bigmodel.cn/api/anthropic/v1", "Anthropic Messages API · key: ZHIPU_API_KEY · https://docs.bigmodel.cn/cn/guide/start/pricing · also: Zhipu AI Coding Plan, BigModel Coding Plan"),
    ProviderPreset("Zhipu AI Coding Plan", ProviderType.OPENAI, "https://open.bigmodel.cn/api/coding/paas/v4", "Chat Completions API · key: ZHIPU_API_KEY · https://docs.bigmodel.cn/cn/coding-plan/overview"),
    ProviderPreset("Zro", ProviderType.OPENAI, "https://zro.moonmath.ai/v1", "Chat Completions API · key: ZRO_API_KEY · https://zro.moonmath.ai/")
)

data class LocalModelSpec(
    val id: String,
    val name: String,
    val description: String,
    val url: String,
    val fileName: String,
    val sizeBytes: Long,
    val minRamGb: Int,
    val speed: String,
    val maxTokens: Int = 1024,
    val promptFormat: String = "chatml",
    val isCustom: Boolean = false
)

data class AiMessage(
    val role: String,
    val content: String
)

data class AiFilePart(
    val mime: String,
    val base64: String,
    val name: String
)

data class ChatMessage(
    val id: Long,
    val conversationId: Long,
    val role: String,
    val content: String,
    val createdAt: Long,
    val therapistId: String = "",
    val therapistName: String = ""
)

data class Conversation(
    val id: Long,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val mode: String = "single",
    val therapistIds: String = ""
)

data class MemoryEntry(
    val id: Long,
    val category: String,
    val content: String,
    val source: String,
    val createdAt: Long,
    val updatedAt: Long,
    val pinned: Boolean
)

data class AiInsight(
    val id: Long,
    val kind: String,
    val title: String,
    val situation: String,
    val content: String,
    val createdAt: Long
)

class AiException(message: String) : Exception(message)

fun guessModel(type: ProviderType, models: List<String>): String {
    if (models.isEmpty()) return ""
    val preferred = when (type) {
        ProviderType.OPENAI -> listOf(
            "gpt-4o-mini", "gpt-4.1-mini", "gpt-5-mini", "gpt-5.1-mini", "gpt-4o", "gpt-4.1", "gpt-5"
        )
        ProviderType.ANTHROPIC -> listOf(
            "claude-3-5-haiku", "claude-haiku-4-5", "claude-3-5-sonnet", "claude-sonnet-4", "claude-3-7-sonnet"
        )
        ProviderType.GEMINI -> listOf(
            "gemini-2.0-flash", "gemini-2.5-flash", "gemini-2.5-flash-lite", "gemini-2.0-flash-lite", "gemini-1.5-flash"
        )
        ProviderType.OLLAMA -> listOf("qwen2.5", "llama3.1", "llama3", "mistral", "gemma")
        ProviderType.LOCAL -> emptyList()
    }
    val sorted = models.sorted()
    for (want in preferred) {
        sorted.firstOrNull { it.lowercase(Locale.US).contains(want) }?.let { return it }
    }
    sorted.firstOrNull { id ->
        val lower = id.lowercase(Locale.US)
        !lower.contains("embed") && !lower.contains("audio") && !lower.contains("tts") &&
            !lower.contains("image") && !lower.contains("vision-only")
    }?.let { return it }
    return sorted.first()
}

fun isReasoningModel(modelId: String): Boolean {
    val base = modelId.substringAfterLast('/').lowercase(Locale.US)
    val reasoningPrefixes = listOf(
        "o1", "o3", "o4", "gpt-5", "glm-4.5", "glm-4.6", "glm-4.7", "glm-5",
        "deepseek-r1", "qwq", "qwen3", "kimi-k2", "gemini-2.5",
        "claude-3.7", "claude-sonnet-4", "claude-opus-4", "claude-haiku-4"
    )
    return reasoningPrefixes.any { base.startsWith(it) } ||
        base.contains("-thinking") || base.contains("-reasoner") || base.contains("-reasoning")
}

val memoryCategories = listOf(
    "About me",
    "Partner patterns",
    "Triggers",
    "What helps",
    "Boundaries & values",
    "Important events"
)

fun normalizeCategory(raw: String): String {
    val value = raw.trim().lowercase(Locale.US)
    return memoryCategories.firstOrNull { it.lowercase(Locale.US) == value }
        ?: when {
            value.contains("bound") || value.contains("value") -> "Boundaries & values"
            value.contains("trigger") -> "Triggers"
            value.contains("partner") || value.contains("pattern") -> "Partner patterns"
            value.contains("help") || value.contains("cope") || value.contains("calm") -> "What helps"
            value.contains("event") || value.contains("incident") -> "Important events"
            else -> "About me"
        }
}

fun normalizeMemoryText(text: String): String {
    return text.lowercase(Locale.US)
        .replace(Regex("[^a-z0-9а-яё\\s]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

fun isDuplicateMemory(existing: List<MemoryEntry>, candidate: String): Boolean {
    val norm = normalizeMemoryText(candidate)
    if (norm.length < 6) return true
    return existing.any { entry ->
        val old = normalizeMemoryText(entry.content)
        old == norm || (norm.length > 14 && old.contains(norm)) || (old.length > 14 && norm.contains(old))
    }
}

fun parseMemoryCandidate(raw: String): Pair<String, String>? {
    val lines = raw.lines().map { it.trim() }.filter { it.isNotEmpty() }
    if (lines.isEmpty()) return null
    if (lines.any { it.equals("NONE", ignoreCase = true) || it.startsWith("NONE ", ignoreCase = true) }) return null
    for (line in lines) {
        val cleaned = line.removePrefix("-").removePrefix("*").trim()
            .removePrefix("CATEGORY:").trim()
        val match = Regex("^([A-Za-z &]+):\\s*(.+)$").find(cleaned) ?: continue
        val category = normalizeCategory(match.groupValues[1])
        val content = match.groupValues[2].trim().trim('"')
        if (content.equals("none", ignoreCase = true) || content.length < 8) continue
        return category to content.take(280)
    }
    return null
}

fun extractSection(markdown: String, headingContains: String): String? {
    val lines = markdown.lines()
    var collecting = false
    val collected = mutableListOf<String>()
    for (line in lines) {
        val trimmed = line.trim()
        val isHeading = trimmed.startsWith("#")
        if (isHeading) {
            if (collecting) break
            if (trimmed.trimStart('#').trim().contains(headingContains, ignoreCase = true)) {
                collecting = true
            }
            continue
        }
        if (collecting) collected.add(line)
    }
    return collected.joinToString("\n").trim().ifBlank { null }
}
