package yuxuan.webspringai.config;


import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.nio.charset.Charset;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Configuration
public class InitVectorDatabaseConfig {

    @Autowired
    private VectorStore vectorStore;

    @Value("classpath:/ragWork/rule.txt")
    private Resource opsFile;

    @PostConstruct
    public void init() {
        // 开启异步写入RedisStack ,不阻塞Bean的创建
        CompletableFuture.runAsync(this::initVector);
    }
    private void initVector() {
        //1、读取文件
        TextReader textReader = new TextReader(opsFile);
        textReader.setCharset(Charset.defaultCharset());
        //2、 文件转换为向量(开启Token分词)
        List<Document> list = new TokenTextSplitter().transform(textReader.read());
        //3、写入向量数据库RedisStack
        vectorStore.add(list);
    }

}
