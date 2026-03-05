package yuxuan.webspringai.service.impl;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import yuxuan.webspringai.service.AIChatService;
import reactor.core.publisher.Flux;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;


@Service
@Slf4j
public class AIChatServiceImpl implements AIChatService {
    @Resource(name = "qwenChatClient")
    private ChatClient qwenChatClient;

    @Resource
    private VectorStore vectorStore;

    /**
     * 构建 RAG 检索 Advisor
     * 抽成方法方便复用和后续调整检索参数
     */
    private RetrievalAugmentationAdvisor buildRagAdvisor() {
        return RetrievalAugmentationAdvisor.builder()
                .documentRetriever(
                        VectorStoreDocumentRetriever.builder()
                                .vectorStore(vectorStore)
                                .similarityThreshold(0.5)   // 相似度阈值，过滤低质量检索结果
                                .topK(3)                    // 返回最相关的3条文档片段
                                .build()
                )
                .order(2)  // 在 Memory Advisor 之后执行，用检索到的知识增强 prompt
                .build();
    }

    /**
     * 核心对话方法：Memory（对话记忆）+ RAG（知识库检索）融合
     *
     * Advisor 执行顺序（order 值越小越先执行）：
     *   请求阶段: Memory(1) → RAG(2) → LLM
     *   响应阶段: LLM → RAG(2) → Memory(1)  其中 Memory 在响应阶段负责保存本轮对话
     * @param userMessage 用户消息
     * @param conversationId 会话ID（对应前端用户唯一标识）
     */
    public Flux<String> chatWithMemoryAndRag(String userMessage, String conversationId) {
        log.info("[AI Chat] conversationId={}, question={}", conversationId, userMessage);

        return qwenChatClient.prompt()
                .user(userMessage)
                .advisors(spec -> spec
                        // 1. 绑定会话ID，Memory Advisor 根据此 ID 读取/写入对话历史
                        .param(CONVERSATION_ID, conversationId)
                        // 2. 动态添加 RAG Advisor（在默认 Memory Advisor 基础上叠加）
                        .advisors(buildRagAdvisor())
                )
                .stream()
                .content()
                .doOnError(e -> log.error("[AI Chat] 对话异常, conversationId={}", conversationId, e));
    }

    /**
     * 预留扩展：后续加入 Function Calling / MCP 工具调用时在此方法中叠加
     *
     * public Flux<String> chatWithTools(String userMessage, String conversationId) {
     *     return qwenChatClient.prompt()
     *             .user(userMessage)
     *             .tools(myFunctionCallingTool)    // ← 叠加工具调用
     *             .advisors(spec -> spec
     *                     .param(CONVERSATION_ID, conversationId)
     *                     .advisors(buildRagAdvisor())
     *             )
     *             .stream()
     *             .content();
     * }
     */
}
