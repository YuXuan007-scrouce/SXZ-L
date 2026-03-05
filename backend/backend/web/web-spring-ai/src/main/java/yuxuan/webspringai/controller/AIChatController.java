package yuxuan.webspringai.controller;


import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import yuxuan.webspringai.service.AIChatService;


@RestController
@RequestMapping("/chat")
public class AIChatController {

    @Resource(name = "qwen")
    private ChatModel qwenModel;

    @Resource
    private AIChatService aiChatService;


    @GetMapping("/chatflux2")
    public Flux<String> chatflux2(@RequestParam(name = "question",defaultValue = "9加18等于多少") String question){
        return qwenModel.stream(question);
    }


    /**
     * 统一 AI 客服对话接口
     * 融合：对话记忆(Redis) + RAG知识库检索(RedisStack向量库)
     *
     * @param message        用户消息内容
     * @param conversationId 会话唯一ID（前端生成，如 UUID 或用户ID）
     *
     * 返回 text/event-stream 流式响应
     */
    @GetMapping(value = "/customer-service", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> customerServiceChat(
            @RequestParam String message,
            @RequestParam String conversationId) {

        if (!StringUtils.hasText(message)) {
            return Flux.just("请输入您的问题");
        }
        if (!StringUtils.hasText(conversationId)) {
            return Flux.just("会话ID不能为空");
        }

        return aiChatService.chatWithMemoryAndRag(message, conversationId);
    }


}
