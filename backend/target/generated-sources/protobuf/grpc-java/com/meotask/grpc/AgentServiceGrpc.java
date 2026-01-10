package com.meotask.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 * <pre>
 * Java 侧调用的 Agent 主模型服务
 * </pre>
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.64.0)",
    comments = "Source: agent_service.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class AgentServiceGrpc {

  private AgentServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "meotask.agent.AgentService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.ChatRequest,
      com.meotask.grpc.ChatResponse> getChatMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Chat",
      requestType = com.meotask.grpc.ChatRequest.class,
      responseType = com.meotask.grpc.ChatResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.ChatRequest,
      com.meotask.grpc.ChatResponse> getChatMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.ChatRequest, com.meotask.grpc.ChatResponse> getChatMethod;
    if ((getChatMethod = AgentServiceGrpc.getChatMethod) == null) {
      synchronized (AgentServiceGrpc.class) {
        if ((getChatMethod = AgentServiceGrpc.getChatMethod) == null) {
          AgentServiceGrpc.getChatMethod = getChatMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.ChatRequest, com.meotask.grpc.ChatResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Chat"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ChatRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ChatResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AgentServiceMethodDescriptorSupplier("Chat"))
              .build();
        }
      }
    }
    return getChatMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.RagRetrieveRequest,
      com.meotask.grpc.RagRetrieveResponse> getRagRetrieveMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RagRetrieve",
      requestType = com.meotask.grpc.RagRetrieveRequest.class,
      responseType = com.meotask.grpc.RagRetrieveResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.RagRetrieveRequest,
      com.meotask.grpc.RagRetrieveResponse> getRagRetrieveMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.RagRetrieveRequest, com.meotask.grpc.RagRetrieveResponse> getRagRetrieveMethod;
    if ((getRagRetrieveMethod = AgentServiceGrpc.getRagRetrieveMethod) == null) {
      synchronized (AgentServiceGrpc.class) {
        if ((getRagRetrieveMethod = AgentServiceGrpc.getRagRetrieveMethod) == null) {
          AgentServiceGrpc.getRagRetrieveMethod = getRagRetrieveMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.RagRetrieveRequest, com.meotask.grpc.RagRetrieveResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RagRetrieve"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.RagRetrieveRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.RagRetrieveResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AgentServiceMethodDescriptorSupplier("RagRetrieve"))
              .build();
        }
      }
    }
    return getRagRetrieveMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.RagGenerateRequest,
      com.meotask.grpc.RagGenerateResponse> getRagGenerateMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "RagGenerate",
      requestType = com.meotask.grpc.RagGenerateRequest.class,
      responseType = com.meotask.grpc.RagGenerateResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.RagGenerateRequest,
      com.meotask.grpc.RagGenerateResponse> getRagGenerateMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.RagGenerateRequest, com.meotask.grpc.RagGenerateResponse> getRagGenerateMethod;
    if ((getRagGenerateMethod = AgentServiceGrpc.getRagGenerateMethod) == null) {
      synchronized (AgentServiceGrpc.class) {
        if ((getRagGenerateMethod = AgentServiceGrpc.getRagGenerateMethod) == null) {
          AgentServiceGrpc.getRagGenerateMethod = getRagGenerateMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.RagGenerateRequest, com.meotask.grpc.RagGenerateResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "RagGenerate"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.RagGenerateRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.RagGenerateResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AgentServiceMethodDescriptorSupplier("RagGenerate"))
              .build();
        }
      }
    }
    return getRagGenerateMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.HeartbeatRequest,
      com.meotask.grpc.HeartbeatResponse> getHeartbeatMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "Heartbeat",
      requestType = com.meotask.grpc.HeartbeatRequest.class,
      responseType = com.meotask.grpc.HeartbeatResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.HeartbeatRequest,
      com.meotask.grpc.HeartbeatResponse> getHeartbeatMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.HeartbeatRequest, com.meotask.grpc.HeartbeatResponse> getHeartbeatMethod;
    if ((getHeartbeatMethod = AgentServiceGrpc.getHeartbeatMethod) == null) {
      synchronized (AgentServiceGrpc.class) {
        if ((getHeartbeatMethod = AgentServiceGrpc.getHeartbeatMethod) == null) {
          AgentServiceGrpc.getHeartbeatMethod = getHeartbeatMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.HeartbeatRequest, com.meotask.grpc.HeartbeatResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "Heartbeat"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.HeartbeatRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.HeartbeatResponse.getDefaultInstance()))
              .setSchemaDescriptor(new AgentServiceMethodDescriptorSupplier("Heartbeat"))
              .build();
        }
      }
    }
    return getHeartbeatMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static AgentServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentServiceStub>() {
        @java.lang.Override
        public AgentServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentServiceStub(channel, callOptions);
        }
      };
    return AgentServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static AgentServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentServiceBlockingStub>() {
        @java.lang.Override
        public AgentServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentServiceBlockingStub(channel, callOptions);
        }
      };
    return AgentServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static AgentServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<AgentServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<AgentServiceFutureStub>() {
        @java.lang.Override
        public AgentServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new AgentServiceFutureStub(channel, callOptions);
        }
      };
    return AgentServiceFutureStub.newStub(factory, channel);
  }

  /**
   * <pre>
   * Java 侧调用的 Agent 主模型服务
   * </pre>
   */
  public interface AsyncService {

    /**
     * <pre>
     * 主动/被动对话入口
     * </pre>
     */
    default void chat(com.meotask.grpc.ChatRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ChatResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getChatMethod(), responseObserver);
    }

    /**
     * <pre>
     * RAG检索接口 - 仅返回检索结果
     * </pre>
     */
    default void ragRetrieve(com.meotask.grpc.RagRetrieveRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.RagRetrieveResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRagRetrieveMethod(), responseObserver);
    }

    /**
     * <pre>
     * RAG生成接口 - 检索并生成答案
     * </pre>
     */
    default void ragGenerate(com.meotask.grpc.RagGenerateRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.RagGenerateResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getRagGenerateMethod(), responseObserver);
    }

    /**
     * <pre>
     * 心跳，用于后期由 Java 侧定期触发 Agent 进行主动对话
     * </pre>
     */
    default void heartbeat(com.meotask.grpc.HeartbeatRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.HeartbeatResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getHeartbeatMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service AgentService.
   * <pre>
   * Java 侧调用的 Agent 主模型服务
   * </pre>
   */
  public static abstract class AgentServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return AgentServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service AgentService.
   * <pre>
   * Java 侧调用的 Agent 主模型服务
   * </pre>
   */
  public static final class AgentServiceStub
      extends io.grpc.stub.AbstractAsyncStub<AgentServiceStub> {
    private AgentServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * 主动/被动对话入口
     * </pre>
     */
    public void chat(com.meotask.grpc.ChatRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ChatResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getChatMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * RAG检索接口 - 仅返回检索结果
     * </pre>
     */
    public void ragRetrieve(com.meotask.grpc.RagRetrieveRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.RagRetrieveResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRagRetrieveMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * RAG生成接口 - 检索并生成答案
     * </pre>
     */
    public void ragGenerate(com.meotask.grpc.RagGenerateRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.RagGenerateResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getRagGenerateMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 心跳，用于后期由 Java 侧定期触发 Agent 进行主动对话
     * </pre>
     */
    public void heartbeat(com.meotask.grpc.HeartbeatRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.HeartbeatResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getHeartbeatMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service AgentService.
   * <pre>
   * Java 侧调用的 Agent 主模型服务
   * </pre>
   */
  public static final class AgentServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<AgentServiceBlockingStub> {
    private AgentServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 主动/被动对话入口
     * </pre>
     */
    public com.meotask.grpc.ChatResponse chat(com.meotask.grpc.ChatRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getChatMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * RAG检索接口 - 仅返回检索结果
     * </pre>
     */
    public com.meotask.grpc.RagRetrieveResponse ragRetrieve(com.meotask.grpc.RagRetrieveRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRagRetrieveMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * RAG生成接口 - 检索并生成答案
     * </pre>
     */
    public com.meotask.grpc.RagGenerateResponse ragGenerate(com.meotask.grpc.RagGenerateRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getRagGenerateMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 心跳，用于后期由 Java 侧定期触发 Agent 进行主动对话
     * </pre>
     */
    public com.meotask.grpc.HeartbeatResponse heartbeat(com.meotask.grpc.HeartbeatRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getHeartbeatMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service AgentService.
   * <pre>
   * Java 侧调用的 Agent 主模型服务
   * </pre>
   */
  public static final class AgentServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<AgentServiceFutureStub> {
    private AgentServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected AgentServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new AgentServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 主动/被动对话入口
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.ChatResponse> chat(
        com.meotask.grpc.ChatRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getChatMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * RAG检索接口 - 仅返回检索结果
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.RagRetrieveResponse> ragRetrieve(
        com.meotask.grpc.RagRetrieveRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRagRetrieveMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * RAG生成接口 - 检索并生成答案
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.RagGenerateResponse> ragGenerate(
        com.meotask.grpc.RagGenerateRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getRagGenerateMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 心跳，用于后期由 Java 侧定期触发 Agent 进行主动对话
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.HeartbeatResponse> heartbeat(
        com.meotask.grpc.HeartbeatRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getHeartbeatMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_CHAT = 0;
  private static final int METHODID_RAG_RETRIEVE = 1;
  private static final int METHODID_RAG_GENERATE = 2;
  private static final int METHODID_HEARTBEAT = 3;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_CHAT:
          serviceImpl.chat((com.meotask.grpc.ChatRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.ChatResponse>) responseObserver);
          break;
        case METHODID_RAG_RETRIEVE:
          serviceImpl.ragRetrieve((com.meotask.grpc.RagRetrieveRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.RagRetrieveResponse>) responseObserver);
          break;
        case METHODID_RAG_GENERATE:
          serviceImpl.ragGenerate((com.meotask.grpc.RagGenerateRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.RagGenerateResponse>) responseObserver);
          break;
        case METHODID_HEARTBEAT:
          serviceImpl.heartbeat((com.meotask.grpc.HeartbeatRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.HeartbeatResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getChatMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.ChatRequest,
              com.meotask.grpc.ChatResponse>(
                service, METHODID_CHAT)))
        .addMethod(
          getRagRetrieveMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.RagRetrieveRequest,
              com.meotask.grpc.RagRetrieveResponse>(
                service, METHODID_RAG_RETRIEVE)))
        .addMethod(
          getRagGenerateMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.RagGenerateRequest,
              com.meotask.grpc.RagGenerateResponse>(
                service, METHODID_RAG_GENERATE)))
        .addMethod(
          getHeartbeatMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.HeartbeatRequest,
              com.meotask.grpc.HeartbeatResponse>(
                service, METHODID_HEARTBEAT)))
        .build();
  }

  private static abstract class AgentServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    AgentServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.meotask.grpc.AgentServiceProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("AgentService");
    }
  }

  private static final class AgentServiceFileDescriptorSupplier
      extends AgentServiceBaseDescriptorSupplier {
    AgentServiceFileDescriptorSupplier() {}
  }

  private static final class AgentServiceMethodDescriptorSupplier
      extends AgentServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    AgentServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (AgentServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new AgentServiceFileDescriptorSupplier())
              .addMethod(getChatMethod())
              .addMethod(getRagRetrieveMethod())
              .addMethod(getRagGenerateMethod())
              .addMethod(getHeartbeatMethod())
              .build();
        }
      }
    }
    return result;
  }
}
