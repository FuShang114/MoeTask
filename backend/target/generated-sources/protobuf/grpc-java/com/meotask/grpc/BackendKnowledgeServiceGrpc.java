package com.meotask.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.64.0)",
    comments = "Source: backend_knowledge.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class BackendKnowledgeServiceGrpc {

  private BackendKnowledgeServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "meotask.backend.BackendKnowledgeService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest,
      com.meotask.grpc.ArticleModelConfigMessage> getGetArticleModelConfigMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetArticleModelConfig",
      requestType = com.meotask.grpc.ArticleIdRequest.class,
      responseType = com.meotask.grpc.ArticleModelConfigMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest,
      com.meotask.grpc.ArticleModelConfigMessage> getGetArticleModelConfigMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest, com.meotask.grpc.ArticleModelConfigMessage> getGetArticleModelConfigMethod;
    if ((getGetArticleModelConfigMethod = BackendKnowledgeServiceGrpc.getGetArticleModelConfigMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getGetArticleModelConfigMethod = BackendKnowledgeServiceGrpc.getGetArticleModelConfigMethod) == null) {
          BackendKnowledgeServiceGrpc.getGetArticleModelConfigMethod = getGetArticleModelConfigMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.ArticleIdRequest, com.meotask.grpc.ArticleModelConfigMessage>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetArticleModelConfig"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ArticleIdRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ArticleModelConfigMessage.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("GetArticleModelConfig"))
              .build();
        }
      }
    }
    return getGetArticleModelConfigMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest,
      com.meotask.grpc.ArticleMessage> getGetArticleMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetArticle",
      requestType = com.meotask.grpc.ArticleIdRequest.class,
      responseType = com.meotask.grpc.ArticleMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest,
      com.meotask.grpc.ArticleMessage> getGetArticleMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.ArticleIdRequest, com.meotask.grpc.ArticleMessage> getGetArticleMethod;
    if ((getGetArticleMethod = BackendKnowledgeServiceGrpc.getGetArticleMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getGetArticleMethod = BackendKnowledgeServiceGrpc.getGetArticleMethod) == null) {
          BackendKnowledgeServiceGrpc.getGetArticleMethod = getGetArticleMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.ArticleIdRequest, com.meotask.grpc.ArticleMessage>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetArticle"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ArticleIdRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.ArticleMessage.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("GetArticle"))
              .build();
        }
      }
    }
    return getGetArticleMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.TaskIdRequest,
      com.meotask.grpc.TaskMessage> getGetTaskMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetTask",
      requestType = com.meotask.grpc.TaskIdRequest.class,
      responseType = com.meotask.grpc.TaskMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.TaskIdRequest,
      com.meotask.grpc.TaskMessage> getGetTaskMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.TaskIdRequest, com.meotask.grpc.TaskMessage> getGetTaskMethod;
    if ((getGetTaskMethod = BackendKnowledgeServiceGrpc.getGetTaskMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getGetTaskMethod = BackendKnowledgeServiceGrpc.getGetTaskMethod) == null) {
          BackendKnowledgeServiceGrpc.getGetTaskMethod = getGetTaskMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.TaskIdRequest, com.meotask.grpc.TaskMessage>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetTask"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.TaskIdRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.TaskMessage.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("GetTask"))
              .build();
        }
      }
    }
    return getGetTaskMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.GoalIdRequest,
      com.meotask.grpc.GoalMessage> getGetGoalMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GetGoal",
      requestType = com.meotask.grpc.GoalIdRequest.class,
      responseType = com.meotask.grpc.GoalMessage.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.GoalIdRequest,
      com.meotask.grpc.GoalMessage> getGetGoalMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.GoalIdRequest, com.meotask.grpc.GoalMessage> getGetGoalMethod;
    if ((getGetGoalMethod = BackendKnowledgeServiceGrpc.getGetGoalMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getGetGoalMethod = BackendKnowledgeServiceGrpc.getGetGoalMethod) == null) {
          BackendKnowledgeServiceGrpc.getGetGoalMethod = getGetGoalMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.GoalIdRequest, com.meotask.grpc.GoalMessage>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GetGoal"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.GoalIdRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.GoalMessage.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("GetGoal"))
              .build();
        }
      }
    }
    return getGetGoalMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.SaveSegmentsRequest,
      com.meotask.grpc.SaveSegmentsResponse> getSaveSegmentsMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "SaveSegments",
      requestType = com.meotask.grpc.SaveSegmentsRequest.class,
      responseType = com.meotask.grpc.SaveSegmentsResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.SaveSegmentsRequest,
      com.meotask.grpc.SaveSegmentsResponse> getSaveSegmentsMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.SaveSegmentsRequest, com.meotask.grpc.SaveSegmentsResponse> getSaveSegmentsMethod;
    if ((getSaveSegmentsMethod = BackendKnowledgeServiceGrpc.getSaveSegmentsMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getSaveSegmentsMethod = BackendKnowledgeServiceGrpc.getSaveSegmentsMethod) == null) {
          BackendKnowledgeServiceGrpc.getSaveSegmentsMethod = getSaveSegmentsMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.SaveSegmentsRequest, com.meotask.grpc.SaveSegmentsResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "SaveSegments"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.SaveSegmentsRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.SaveSegmentsResponse.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("SaveSegments"))
              .build();
        }
      }
    }
    return getSaveSegmentsMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.MarkChunksVectorizedRequest,
      com.meotask.grpc.MarkChunksVectorizedResponse> getMarkChunksVectorizedMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "MarkChunksVectorized",
      requestType = com.meotask.grpc.MarkChunksVectorizedRequest.class,
      responseType = com.meotask.grpc.MarkChunksVectorizedResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.MarkChunksVectorizedRequest,
      com.meotask.grpc.MarkChunksVectorizedResponse> getMarkChunksVectorizedMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.MarkChunksVectorizedRequest, com.meotask.grpc.MarkChunksVectorizedResponse> getMarkChunksVectorizedMethod;
    if ((getMarkChunksVectorizedMethod = BackendKnowledgeServiceGrpc.getMarkChunksVectorizedMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getMarkChunksVectorizedMethod = BackendKnowledgeServiceGrpc.getMarkChunksVectorizedMethod) == null) {
          BackendKnowledgeServiceGrpc.getMarkChunksVectorizedMethod = getMarkChunksVectorizedMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.MarkChunksVectorizedRequest, com.meotask.grpc.MarkChunksVectorizedResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "MarkChunksVectorized"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.MarkChunksVectorizedRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.MarkChunksVectorizedResponse.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("MarkChunksVectorized"))
              .build();
        }
      }
    }
    return getMarkChunksVectorizedMethod;
  }

  private static volatile io.grpc.MethodDescriptor<com.meotask.grpc.UpdateVectorizationStatusRequest,
      com.meotask.grpc.UpdateVectorizationStatusResponse> getUpdateVectorizationStatusMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "UpdateVectorizationStatus",
      requestType = com.meotask.grpc.UpdateVectorizationStatusRequest.class,
      responseType = com.meotask.grpc.UpdateVectorizationStatusResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.meotask.grpc.UpdateVectorizationStatusRequest,
      com.meotask.grpc.UpdateVectorizationStatusResponse> getUpdateVectorizationStatusMethod() {
    io.grpc.MethodDescriptor<com.meotask.grpc.UpdateVectorizationStatusRequest, com.meotask.grpc.UpdateVectorizationStatusResponse> getUpdateVectorizationStatusMethod;
    if ((getUpdateVectorizationStatusMethod = BackendKnowledgeServiceGrpc.getUpdateVectorizationStatusMethod) == null) {
      synchronized (BackendKnowledgeServiceGrpc.class) {
        if ((getUpdateVectorizationStatusMethod = BackendKnowledgeServiceGrpc.getUpdateVectorizationStatusMethod) == null) {
          BackendKnowledgeServiceGrpc.getUpdateVectorizationStatusMethod = getUpdateVectorizationStatusMethod =
              io.grpc.MethodDescriptor.<com.meotask.grpc.UpdateVectorizationStatusRequest, com.meotask.grpc.UpdateVectorizationStatusResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "UpdateVectorizationStatus"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.UpdateVectorizationStatusRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.meotask.grpc.UpdateVectorizationStatusResponse.getDefaultInstance()))
              .setSchemaDescriptor(new BackendKnowledgeServiceMethodDescriptorSupplier("UpdateVectorizationStatus"))
              .build();
        }
      }
    }
    return getUpdateVectorizationStatusMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static BackendKnowledgeServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceStub>() {
        @java.lang.Override
        public BackendKnowledgeServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new BackendKnowledgeServiceStub(channel, callOptions);
        }
      };
    return BackendKnowledgeServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static BackendKnowledgeServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceBlockingStub>() {
        @java.lang.Override
        public BackendKnowledgeServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new BackendKnowledgeServiceBlockingStub(channel, callOptions);
        }
      };
    return BackendKnowledgeServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static BackendKnowledgeServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<BackendKnowledgeServiceFutureStub>() {
        @java.lang.Override
        public BackendKnowledgeServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new BackendKnowledgeServiceFutureStub(channel, callOptions);
        }
      };
    return BackendKnowledgeServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     * <pre>
     * 获取某篇文章的模型配置（分块策略 + 语义分割/嵌入模型）
     * </pre>
     */
    default void getArticleModelConfig(com.meotask.grpc.ArticleIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleModelConfigMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetArticleModelConfigMethod(), responseObserver);
    }

    /**
     * <pre>
     * 获取文章详情
     * </pre>
     */
    default void getArticle(com.meotask.grpc.ArticleIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetArticleMethod(), responseObserver);
    }

    /**
     * <pre>
     * 获取任务详情
     * </pre>
     */
    default void getTask(com.meotask.grpc.TaskIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.TaskMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetTaskMethod(), responseObserver);
    }

    /**
     * <pre>
     * 获取目标详情
     * </pre>
     */
    default void getGoal(com.meotask.grpc.GoalIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.GoalMessage> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGetGoalMethod(), responseObserver);
    }

    /**
     * <pre>
     * Agent 回传分块
     * </pre>
     */
    default void saveSegments(com.meotask.grpc.SaveSegmentsRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.SaveSegmentsResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getSaveSegmentsMethod(), responseObserver);
    }

    /**
     * <pre>
     * 标记一批分块已完成向量化
     * </pre>
     */
    default void markChunksVectorized(com.meotask.grpc.MarkChunksVectorizedRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.MarkChunksVectorizedResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getMarkChunksVectorizedMethod(), responseObserver);
    }

    /**
     * <pre>
     * 更新上传文件的向量化状态（通过文章ID关联）
     * </pre>
     */
    default void updateVectorizationStatus(com.meotask.grpc.UpdateVectorizationStatusRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.UpdateVectorizationStatusResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getUpdateVectorizationStatusMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service BackendKnowledgeService.
   */
  public static abstract class BackendKnowledgeServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return BackendKnowledgeServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service BackendKnowledgeService.
   */
  public static final class BackendKnowledgeServiceStub
      extends io.grpc.stub.AbstractAsyncStub<BackendKnowledgeServiceStub> {
    private BackendKnowledgeServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BackendKnowledgeServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BackendKnowledgeServiceStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取某篇文章的模型配置（分块策略 + 语义分割/嵌入模型）
     * </pre>
     */
    public void getArticleModelConfig(com.meotask.grpc.ArticleIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleModelConfigMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetArticleModelConfigMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 获取文章详情
     * </pre>
     */
    public void getArticle(com.meotask.grpc.ArticleIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetArticleMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 获取任务详情
     * </pre>
     */
    public void getTask(com.meotask.grpc.TaskIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.TaskMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetTaskMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 获取目标详情
     * </pre>
     */
    public void getGoal(com.meotask.grpc.GoalIdRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.GoalMessage> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGetGoalMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * Agent 回传分块
     * </pre>
     */
    public void saveSegments(com.meotask.grpc.SaveSegmentsRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.SaveSegmentsResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getSaveSegmentsMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 标记一批分块已完成向量化
     * </pre>
     */
    public void markChunksVectorized(com.meotask.grpc.MarkChunksVectorizedRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.MarkChunksVectorizedResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getMarkChunksVectorizedMethod(), getCallOptions()), request, responseObserver);
    }

    /**
     * <pre>
     * 更新上传文件的向量化状态（通过文章ID关联）
     * </pre>
     */
    public void updateVectorizationStatus(com.meotask.grpc.UpdateVectorizationStatusRequest request,
        io.grpc.stub.StreamObserver<com.meotask.grpc.UpdateVectorizationStatusResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getUpdateVectorizationStatusMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service BackendKnowledgeService.
   */
  public static final class BackendKnowledgeServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<BackendKnowledgeServiceBlockingStub> {
    private BackendKnowledgeServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BackendKnowledgeServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BackendKnowledgeServiceBlockingStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取某篇文章的模型配置（分块策略 + 语义分割/嵌入模型）
     * </pre>
     */
    public com.meotask.grpc.ArticleModelConfigMessage getArticleModelConfig(com.meotask.grpc.ArticleIdRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetArticleModelConfigMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 获取文章详情
     * </pre>
     */
    public com.meotask.grpc.ArticleMessage getArticle(com.meotask.grpc.ArticleIdRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetArticleMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 获取任务详情
     * </pre>
     */
    public com.meotask.grpc.TaskMessage getTask(com.meotask.grpc.TaskIdRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetTaskMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 获取目标详情
     * </pre>
     */
    public com.meotask.grpc.GoalMessage getGoal(com.meotask.grpc.GoalIdRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGetGoalMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * Agent 回传分块
     * </pre>
     */
    public com.meotask.grpc.SaveSegmentsResponse saveSegments(com.meotask.grpc.SaveSegmentsRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getSaveSegmentsMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 标记一批分块已完成向量化
     * </pre>
     */
    public com.meotask.grpc.MarkChunksVectorizedResponse markChunksVectorized(com.meotask.grpc.MarkChunksVectorizedRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getMarkChunksVectorizedMethod(), getCallOptions(), request);
    }

    /**
     * <pre>
     * 更新上传文件的向量化状态（通过文章ID关联）
     * </pre>
     */
    public com.meotask.grpc.UpdateVectorizationStatusResponse updateVectorizationStatus(com.meotask.grpc.UpdateVectorizationStatusRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getUpdateVectorizationStatusMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service BackendKnowledgeService.
   */
  public static final class BackendKnowledgeServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<BackendKnowledgeServiceFutureStub> {
    private BackendKnowledgeServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected BackendKnowledgeServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new BackendKnowledgeServiceFutureStub(channel, callOptions);
    }

    /**
     * <pre>
     * 获取某篇文章的模型配置（分块策略 + 语义分割/嵌入模型）
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.ArticleModelConfigMessage> getArticleModelConfig(
        com.meotask.grpc.ArticleIdRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetArticleModelConfigMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 获取文章详情
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.ArticleMessage> getArticle(
        com.meotask.grpc.ArticleIdRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetArticleMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 获取任务详情
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.TaskMessage> getTask(
        com.meotask.grpc.TaskIdRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetTaskMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 获取目标详情
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.GoalMessage> getGoal(
        com.meotask.grpc.GoalIdRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGetGoalMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * Agent 回传分块
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.SaveSegmentsResponse> saveSegments(
        com.meotask.grpc.SaveSegmentsRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getSaveSegmentsMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 标记一批分块已完成向量化
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.MarkChunksVectorizedResponse> markChunksVectorized(
        com.meotask.grpc.MarkChunksVectorizedRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getMarkChunksVectorizedMethod(), getCallOptions()), request);
    }

    /**
     * <pre>
     * 更新上传文件的向量化状态（通过文章ID关联）
     * </pre>
     */
    public com.google.common.util.concurrent.ListenableFuture<com.meotask.grpc.UpdateVectorizationStatusResponse> updateVectorizationStatus(
        com.meotask.grpc.UpdateVectorizationStatusRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getUpdateVectorizationStatusMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GET_ARTICLE_MODEL_CONFIG = 0;
  private static final int METHODID_GET_ARTICLE = 1;
  private static final int METHODID_GET_TASK = 2;
  private static final int METHODID_GET_GOAL = 3;
  private static final int METHODID_SAVE_SEGMENTS = 4;
  private static final int METHODID_MARK_CHUNKS_VECTORIZED = 5;
  private static final int METHODID_UPDATE_VECTORIZATION_STATUS = 6;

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
        case METHODID_GET_ARTICLE_MODEL_CONFIG:
          serviceImpl.getArticleModelConfig((com.meotask.grpc.ArticleIdRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleModelConfigMessage>) responseObserver);
          break;
        case METHODID_GET_ARTICLE:
          serviceImpl.getArticle((com.meotask.grpc.ArticleIdRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.ArticleMessage>) responseObserver);
          break;
        case METHODID_GET_TASK:
          serviceImpl.getTask((com.meotask.grpc.TaskIdRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.TaskMessage>) responseObserver);
          break;
        case METHODID_GET_GOAL:
          serviceImpl.getGoal((com.meotask.grpc.GoalIdRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.GoalMessage>) responseObserver);
          break;
        case METHODID_SAVE_SEGMENTS:
          serviceImpl.saveSegments((com.meotask.grpc.SaveSegmentsRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.SaveSegmentsResponse>) responseObserver);
          break;
        case METHODID_MARK_CHUNKS_VECTORIZED:
          serviceImpl.markChunksVectorized((com.meotask.grpc.MarkChunksVectorizedRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.MarkChunksVectorizedResponse>) responseObserver);
          break;
        case METHODID_UPDATE_VECTORIZATION_STATUS:
          serviceImpl.updateVectorizationStatus((com.meotask.grpc.UpdateVectorizationStatusRequest) request,
              (io.grpc.stub.StreamObserver<com.meotask.grpc.UpdateVectorizationStatusResponse>) responseObserver);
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
          getGetArticleModelConfigMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.ArticleIdRequest,
              com.meotask.grpc.ArticleModelConfigMessage>(
                service, METHODID_GET_ARTICLE_MODEL_CONFIG)))
        .addMethod(
          getGetArticleMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.ArticleIdRequest,
              com.meotask.grpc.ArticleMessage>(
                service, METHODID_GET_ARTICLE)))
        .addMethod(
          getGetTaskMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.TaskIdRequest,
              com.meotask.grpc.TaskMessage>(
                service, METHODID_GET_TASK)))
        .addMethod(
          getGetGoalMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.GoalIdRequest,
              com.meotask.grpc.GoalMessage>(
                service, METHODID_GET_GOAL)))
        .addMethod(
          getSaveSegmentsMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.SaveSegmentsRequest,
              com.meotask.grpc.SaveSegmentsResponse>(
                service, METHODID_SAVE_SEGMENTS)))
        .addMethod(
          getMarkChunksVectorizedMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.MarkChunksVectorizedRequest,
              com.meotask.grpc.MarkChunksVectorizedResponse>(
                service, METHODID_MARK_CHUNKS_VECTORIZED)))
        .addMethod(
          getUpdateVectorizationStatusMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.meotask.grpc.UpdateVectorizationStatusRequest,
              com.meotask.grpc.UpdateVectorizationStatusResponse>(
                service, METHODID_UPDATE_VECTORIZATION_STATUS)))
        .build();
  }

  private static abstract class BackendKnowledgeServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    BackendKnowledgeServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.meotask.grpc.BackendKnowledgeProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("BackendKnowledgeService");
    }
  }

  private static final class BackendKnowledgeServiceFileDescriptorSupplier
      extends BackendKnowledgeServiceBaseDescriptorSupplier {
    BackendKnowledgeServiceFileDescriptorSupplier() {}
  }

  private static final class BackendKnowledgeServiceMethodDescriptorSupplier
      extends BackendKnowledgeServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    BackendKnowledgeServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (BackendKnowledgeServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new BackendKnowledgeServiceFileDescriptorSupplier())
              .addMethod(getGetArticleModelConfigMethod())
              .addMethod(getGetArticleMethod())
              .addMethod(getGetTaskMethod())
              .addMethod(getGetGoalMethod())
              .addMethod(getSaveSegmentsMethod())
              .addMethod(getMarkChunksVectorizedMethod())
              .addMethod(getUpdateVectorizationStatusMethod())
              .build();
        }
      }
    }
    return result;
  }
}
