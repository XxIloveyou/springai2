package org.example.springai2.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.springai2.entity.SysHistory;
import org.example.springai2.service.SysHistoryService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class ChatController {

    private final DeepSeekChatModel chatModel;
    @Autowired
    public ChatController(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @Autowired
    private ChatClient chatClient;
    @Autowired
    private SysHistoryService historyService;


    @GetMapping("/ai/generate")
    public Map generate(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
    public Flux<ChatResponse> generateStream(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt);
    }

    @GetMapping(value = "/ai/generateStream2",produces = "text/html;charset=UTF-8")
    public Flux<String> generateStream2(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        var prompt = new Prompt(new UserMessage(message));
        return chatModel.stream(prompt).map(chatResponse -> chatResponse.getResult().getOutput().getText());
    }


    @GetMapping(value = "/ai/generateStream3",produces = "text/html;charset=UTF-8")
    public Flux<String> generateStream3(@RequestParam(value = "message", defaultValue = "Tell me a joke") String message
    ,@RequestParam(value = "sessionId",defaultValue = "1") Long sessionId) {
        SysHistory userHistory = new SysHistory();
        userHistory.setRole("user");
        userHistory.setContent(message);
        userHistory.setDatetime(LocalDateTime.now());
        userHistory.setSessionid(sessionId);
        historyService.save(userHistory);

        //构造所有的历史记录  这块可以设置历史记录长度，超过某个阈值就不调用大模型
        List<SysHistory> histories = historyService.list(new LambdaQueryWrapper<SysHistory>().eq(SysHistory::getSessionid,sessionId)
                .ne(SysHistory::getId,userHistory.getId()));
        List<Message> messages = histories.stream().map(sysHistory -> "user".equals(sysHistory.getRole())?
                new UserMessage(sysHistory.getContent()):new AssistantMessage(sysHistory.getContent())).collect(Collectors.toUnmodifiableList());

        //大模型返回的流的数据
        StringBuilder[] sbArr = {new StringBuilder()};

        Flux<String> respFlux = chatClient.prompt("你好 你是ai小紅").user(message).messages(messages).stream().content();

        return respFlux.doOnNext(s -> sbArr[0].append(s))
                .doOnComplete(()->{
                    SysHistory aiHistory = new SysHistory();
                    aiHistory.setRole("assistant");
                    aiHistory.setContent(sbArr[0].toString());
                    aiHistory.setDatetime(LocalDateTime.now());
                    aiHistory.setSessionid(sessionId);
                    historyService.save(aiHistory);
                }).doOnError(throwable -> {
                    SysHistory aiHistory = new SysHistory();
                    aiHistory.setRole("assistant");
                    String contentSub = throwable.getLocalizedMessage().chars().limit(60).mapToObj(c -> String.valueOf((char) c)).collect(Collectors.joining());
                    aiHistory.setContent(contentSub);
                    aiHistory.setDatetime(LocalDateTime.now());
                    aiHistory.setSessionid(sessionId);
                    historyService.save(aiHistory);
                });
    }
}
