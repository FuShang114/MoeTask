package com.meotask.grpc;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingFactory;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.meotask.service.MiddlewareConfigService;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Java 侧调用 Python Agent gRPC 的客户端封装。
 * 通过 Nacos 发现 serviceName=agent-grpc 的实例，再使用 gRPC 调用 AgentService.Chat。
 */
@Component
@RequiredArgsConstructor
public class AgentGrpcClient {

    private static final Logger log = LoggerFactory.getLogger(AgentGrpcClient.class);

    private static final String DEFAULT_NACOS_SERVER_ADDR = "127.0.0.1:8848";
    private static final String NACOS_CONFIG_KEY = "nacos.server-addr";
    private static final String AGENT_SERVICE_NAME = "agent-grpc";

    private final MiddlewareConfigService middlewareConfigService;

    /**
     * 调用 Agent 的 Chat 接口，返回模型回复文本。
     */
    public String chat(String message, String userId) {
        ManagedChannel channel = null;
        try {
            Instance instance = selectOneHealthyInstance();
            if (instance == null) {
                throw new IllegalStateException("Nacos 中未找到可用的 agent-grpc 实例");
            }

            channel = ManagedChannelBuilder
                    .forAddress(instance.getIp(), instance.getPort())
                    .usePlaintext()
                    .build();

            AgentServiceGrpc.AgentServiceBlockingStub stub =
                    AgentServiceGrpc.newBlockingStub(channel);

            ChatRequest request = ChatRequest.newBuilder()
                    .setMessage(message == null ? "" : message)
                    .setUserId(userId == null ? "" : userId)
                    .build();

            ChatResponse response = stub.chat(request);
            return response.getResponse();
        } catch (Exception e) {
            log.error("调用 Agent gRPC Chat 接口失败: {}", e.getMessage(), e);
            throw new RuntimeException("调用 Agent 服务失败: " + e.getMessage(), e);
        } finally {
            if (channel != null) {
                channel.shutdown();
            }
        }
    }

    /**
     * 调用 Agent 的 RAG 检索接口，返回检索结果。
     */
    public String ragRetrieve(String query, Integer userId, Integer topK) {
        ManagedChannel channel = null;
        try {
            Instance instance = selectOneHealthyInstance();
            if (instance == null) {
                throw new IllegalStateException("Nacos 中未找到可用的 agent-grpc 实例");
            }

            channel = ManagedChannelBuilder
                    .forAddress(instance.getIp(), instance.getPort())
                    .usePlaintext()
                    .build();

            AgentServiceGrpc.AgentServiceBlockingStub stub =
                    AgentServiceGrpc.newBlockingStub(channel);

            RagRetrieveRequest request = RagRetrieveRequest.newBuilder()
                    .setQuery(query == null ? "" : query)
                    .setUserId(userId == null ? 0 : userId)
                    .setTopK(topK == null ? 5 : topK)
                    .build();

            RagRetrieveResponse response = stub.ragRetrieve(request);
            return response.getData();
        } catch (Exception e) {
            log.error("调用 Agent gRPC RAG 检索接口失败: {}", e.getMessage(), e);
            throw new RuntimeException("调用 Agent RAG 服务失败: " + e.getMessage(), e);
        } finally {
            if (channel != null) {
                channel.shutdown();
            }
        }
    }

    /**
     * 调用 Agent 的 RAG 生成接口，返回生成结果。
     */
    public String ragGenerate(String query, Integer userId, Integer topK) {
        ManagedChannel channel = null;
        try {
            Instance instance = selectOneHealthyInstance();
            if (instance == null) {
                throw new IllegalStateException("Nacos 中未找到可用的 agent-grpc 实例");
            }

            channel = ManagedChannelBuilder
                    .forAddress(instance.getIp(), instance.getPort())
                    .usePlaintext()
                    .build();

            AgentServiceGrpc.AgentServiceBlockingStub stub =
                    AgentServiceGrpc.newBlockingStub(channel);

            RagGenerateRequest request = RagGenerateRequest.newBuilder()
                    .setQuery(query == null ? "" : query)
                    .setUserId(userId == null ? 0 : userId)
                    .setTopK(topK == null ? 5 : topK)
                    .build();

            RagGenerateResponse response = stub.ragGenerate(request);
            return response.getData();
        } catch (Exception e) {
            log.error("调用 Agent gRPC RAG 生成接口失败: {}", e.getMessage(), e);
            throw new RuntimeException("调用 Agent RAG 服务失败: " + e.getMessage(), e);
        } finally {
            if (channel != null) {
                channel.shutdown();
            }
        }
    }

    private Instance selectOneHealthyInstance() throws NacosException {
        String serverAddr = middlewareConfigService.getConfigValue(NACOS_CONFIG_KEY);
        if (serverAddr == null || serverAddr.trim().isEmpty()) {
            serverAddr = DEFAULT_NACOS_SERVER_ADDR;
        }
        NamingService namingService = NamingFactory.createNamingService(serverAddr);
        Instance instance = namingService.selectOneHealthyInstance(AGENT_SERVICE_NAME);
        if (instance != null) {
            log.debug("从 Nacos 选取到 agent-grpc 实例: ip={}, port={}", instance.getIp(), instance.getPort());
        }
        return instance;
    }
}


