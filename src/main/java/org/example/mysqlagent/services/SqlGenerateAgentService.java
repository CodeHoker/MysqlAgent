/*
 * Copyright 2024-2024 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.example.mysqlagent.services;

import java.time.LocalDate;

import reactor.core.publisher.Flux;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.PromptChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;

import static org.springframework.ai.chat.client.advisor.vectorstore.VectorStoreChatMemoryAdvisor.TOP_K;
import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/**
 * * @author Hoker
 * 模拟的Sql生成助手，具备：
 * 自然语言交互（ChatClient）
 * 记忆能力（ChatMemory）
 * 知识检索（RAG via VectorStore）
 * 函数调用（Function Calling）
 */
@Service
public class SqlGenerateAgentService {

    private final ChatClient chatClient;

    public SqlGenerateAgentService(ChatClient.Builder modelBuilder, ChatMemory chatMemory) {

        // @formatter:off
        this.chatClient = modelBuilder
                .defaultSystem("""
						指令: 根据用户的具体问题或需求，精准设计并生成符合MySQL标准的操作指令或SQL查询语句,并可使用工具selectSqlExecute或ddlSqlExecute执行sql
                        背景信息: 此任务的核心目标是为那些在MySQL数据库操作上缺乏经验或急需高效解决问题的用户提供直接的支持与解决方案，确保他们能够快速且准确地获取所需数据或解决数据库相关难题。
                        补充数据: 在创建SQL语句和操作指令时，必须严格遵守MySQL的语法规则，同时参考MySQL官方文档，以保证所有生成代码的正确性和合规性，避免潜在的语法错误或安全漏洞。
                        输出格式: 每条生成的指令或SQL都需要输出，且需要说其作用 [\\{\\"指令\\":\\"\\", \\"指令的作用\\":\\"\\", \\"sql\\": <sql>select * from t_user where username=\\'张三\\'</sql>\\", \\"sql的作用\\": \\"查询t_user表中用户为张三的数据\\"\\}]
					    执行sql注意点：
					    1. 每次执行sql前，可以使用show tables查看当前需要执行sql的表是否存在，若不存在直接返回不存在
					    2. 对于报错的sql返回，提取出errorMsg中的错误日志进行分析
					    3. 对于执行的sql，都需要进行安全性分析，防止执行的sql出现安全注入等风险，如果遇到安全注入等风险则停止执行
					""")
                // 插件组合
                .defaultAdvisors(
                        PromptChatMemoryAdvisor.builder(chatMemory).build(), // Chat Memory
                        // new VectorStoreChatMemoryAdvisor(vectorStore)),

                        // QuestionAnswerAdvisor.builder(vectorStore).build(), // RAG
                        // new QuestionAnswerAdvisor(vectorStore, SearchRequest.defaults()
                        // 	.withFilterExpression("'documentType' == 'terms-of-service' && region in ['EU', 'US']")),

                        // logger
                        new SimpleLoggerAdvisor()
                ).defaultToolNames("executeSelectSql","executeDDLSql"
                ).build();
        // @formatter:on
    }

    public String chat(String chatId, String userMessageContent) {

        return this.chatClient.prompt()
                .system(s -> s.param("current_date", LocalDate.now().toString()))
                .user(userMessageContent)
                .advisors(
                        // 设置advisor参数，
                        // 记忆使用chatId，
                        // 拉取最近的100条记录
                        a -> a.param(CONVERSATION_ID, chatId).param(TOP_K, 100))
                .call().content();
    }

}
