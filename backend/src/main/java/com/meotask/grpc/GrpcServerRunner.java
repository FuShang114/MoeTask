package com.meotask.grpc;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingFactory;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.meotask.service.MiddlewareConfigService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.InetAddress;

/**
 * gRPC Server 启动器 + Nacos 注册：
 * - 在 Spring Boot 启动完成后自动启动 gRPC 服务，监听 9090 端口
 * - 将 gRPC 服务以 serviceName=backend-grpc 注册到 Nacos
 */
@Component
@RequiredArgsConstructor
public class GrpcServerRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(GrpcServerRunner.class);

    private static final String DEFAULT_NACOS_SERVER_ADDR = "127.0.0.1:8848";
    private static final String NACOS_CONFIG_KEY = "nacos.server-addr";
    private static final String GRPC_SERVICE_NAME = "backend-grpc";

    private final BackendKnowledgeGrpcService backendKnowledgeGrpcService;
    private final MiddlewareConfigService middlewareConfigService;

    private Server server;
    private NamingService namingService;
    private Instance registeredInstance;

    @Override
    public void run(String... args) throws Exception {
        int grpcPort = 9090;

        // 1. 启动 gRPC Server
        server = ServerBuilder
                .forPort(grpcPort)
                .addService(backendKnowledgeGrpcService)
                .build()
                .start();

        log.info("gRPC Server started, listening on port {}", grpcPort);

        // 2. 注册到 Nacos（如果可用）
        registerToNacos(grpcPort);

        // 3. 优雅关闭
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutting down gRPC Server...");
            if (server != null) {
                server.shutdown();
            }
            deregisterFromNacos();
            log.info("gRPC Server shut down");
        }));
    }

    private void registerToNacos(int grpcPort) {
        try {
            String serverAddr = middlewareConfigService.getConfigValue(NACOS_CONFIG_KEY);
            if (serverAddr == null || serverAddr.trim().isEmpty()) {
                serverAddr = DEFAULT_NACOS_SERVER_ADDR;
            }

            namingService = NamingFactory.createNamingService(serverAddr);

            Instance instance = new Instance();
            instance.setIp(InetAddress.getLocalHost().getHostAddress());
            instance.setPort(grpcPort);
            instance.setHealthy(true);
            instance.setEnabled(true);

            namingService.registerInstance(GRPC_SERVICE_NAME, instance);
            registeredInstance = instance;

            log.info("Registered gRPC service to Nacos: serviceName={}, ip={}, port={}, serverAddr={}",
                    GRPC_SERVICE_NAME, instance.getIp(), instance.getPort(), serverAddr);
        } catch (NacosException e) {
            log.warn("Failed to register gRPC service to Nacos, will continue without registry: {}", e.getMessage());
        } catch (Exception e) {
            log.warn("Unexpected error when registering gRPC service to Nacos: {}", e.getMessage());
        }
    }

    private void deregisterFromNacos() {
        if (namingService == null || registeredInstance == null) {
            return;
        }
        try {
            namingService.deregisterInstance(GRPC_SERVICE_NAME,
                    registeredInstance.getIp(), registeredInstance.getPort());
            log.info("Deregistered gRPC service from Nacos: serviceName={}, ip={}, port={}",
                    GRPC_SERVICE_NAME, registeredInstance.getIp(), registeredInstance.getPort());
        } catch (NacosException e) {
            log.warn("Failed to deregister gRPC service from Nacos: {}", e.getMessage());
        }
    }
}



