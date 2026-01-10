package com.meotask.grpc;

import com.meotask.dto.*;
import com.meotask.model.Goal;
import com.meotask.model.Task;
import com.meotask.service.ArticleService;
import com.meotask.service.ArticleModelConfigService;
import com.meotask.service.ChunkService;
import com.meotask.service.GoalService;
import com.meotask.service.SemanticModelService;
import com.meotask.service.TaskService;
import com.meotask.service.UploadService;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Backend 侧 gRPC 服务实现，将现有 Service 层能力通过 gRPC 暴露给 Agent。
 */
@Service
@RequiredArgsConstructor
public class BackendKnowledgeGrpcService extends com.meotask.grpc.BackendKnowledgeServiceGrpc.BackendKnowledgeServiceImplBase {

    private final ArticleModelConfigService articleModelConfigService;
    private final ArticleService articleService;
    private final TaskService taskService;
    private final GoalService goalService;
    private final ChunkService chunkService;
    private final UploadService uploadService;
    private final SemanticModelService semanticModelService;

    @Override
    public void getArticleModelConfig(com.meotask.grpc.ArticleIdRequest request,
                                      StreamObserver<com.meotask.grpc.ArticleModelConfigMessage> responseObserver) {
        try {
            Long articleId = request.getId();
            ArticleModelConfigDTO configDTO = articleModelConfigService.getByArticleId(articleId);

            com.meotask.grpc.ArticleModelConfigMessage.Builder builder =
                    com.meotask.grpc.ArticleModelConfigMessage.newBuilder()
                            .setArticleId(articleId)
                            .setSegmentStrategy("")
                            .setFixedTokenSize(0);

            if (configDTO != null) {
                builder.setArticleId(configDTO.getArticleId() != null ? configDTO.getArticleId() : articleId)
                        .setSegmentStrategy(nullSafeString(configDTO.getSegmentStrategy()))
                        .setFixedTokenSize(nullSafeInt(configDTO.getFixedTokenSize()));

                // 组装语义分割模型信息
                if (configDTO.getSemanticModelId() != null) {
                    SemanticModelDTO semanticModel = semanticModelService.getModelById(configDTO.getSemanticModelId());
                    if (semanticModel != null) {
                        builder.setSemanticModelId(nullSafeLong(semanticModel.getId()))
                                .setSemanticModelType(nullSafeString(semanticModel.getModelType()))
                                .setSemanticModelName(nullSafeString(semanticModel.getModelName()))
                                .setSemanticModelEndpoint(nullSafeString(semanticModel.getEndpointUrl()))
                                .setSemanticModelApiKey(nullSafeString(semanticModel.getApiKey()))
                                .setSemanticModelDimensions(nullSafeInt(semanticModel.getDimensions()));
                    }
                }

                // 组装嵌入模型信息
                if (configDTO.getEmbeddingModelId() != null) {
                    SemanticModelDTO embeddingModel = semanticModelService.getModelById(configDTO.getEmbeddingModelId());
                    if (embeddingModel != null) {
                        builder.setEmbeddingModelId(nullSafeLong(embeddingModel.getId()))
                                .setEmbeddingModelType(nullSafeString(embeddingModel.getModelType()))
                                .setEmbeddingModelName(nullSafeString(embeddingModel.getModelName()))
                                .setEmbeddingModelEndpoint(nullSafeString(embeddingModel.getEndpointUrl()))
                                .setEmbeddingModelApiKey(nullSafeString(embeddingModel.getApiKey()))
                                .setEmbeddingModelDimensions(nullSafeInt(embeddingModel.getDimensions()));
                    }
                }
            }

            responseObserver.onNext(builder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void getArticle(com.meotask.grpc.ArticleIdRequest request, StreamObserver<com.meotask.grpc.ArticleMessage> responseObserver) {
        try {
            ArticleDTO dto = articleService.getArticleById(request.getId());
            if (dto == null) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("Article not found").asRuntimeException());
                return;
            }

            com.meotask.grpc.ArticleMessage response = com.meotask.grpc.ArticleMessage.newBuilder()
                    .setId(nullSafeLong(dto.getId()))
                    .setTitle(nullSafeString(dto.getTitle()))
                    .setContent(nullSafeString(dto.getContent()))
                    .setTaskId(nullSafeLong(dto.getTaskId()))
                    .setUserId(nullSafeLong(dto.getUserId()))
                    .setCreatedAt(formatDateTime(dto.getCreatedAt()))
                    .setUpdatedAt(formatDateTime(dto.getUpdatedAt()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void getTask(com.meotask.grpc.TaskIdRequest request, StreamObserver<com.meotask.grpc.TaskMessage> responseObserver) {
        try {
            Optional<Task> optionalTask = taskService.findById(request.getId());
            if (!optionalTask.isPresent()) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("Task not found").asRuntimeException());
                return;
            }

            Task task = optionalTask.get();
            com.meotask.grpc.TaskMessage response = com.meotask.grpc.TaskMessage.newBuilder()
                    .setId(nullSafeLong(task.getId()))
                    .setTitle(nullSafeString(task.getTitle()))
                    .setDescription(nullSafeString(task.getDescription()))
                    .setScheduledTime(formatDateTime(task.getScheduledTime()))
                    .setCompletedTime(formatDateTime(task.getCompletedTime()))
                    .setDeadline(formatDateTime(task.getDeadline()))
                    .setStatus(task.getStatus() != null ? task.getStatus().name() : "")
                    .setUserId(nullSafeLong(task.getUserId()))
                    .setGoalId(nullSafeLong(task.getGoalId()))
                    .setParentTaskIds(nullSafeString(task.getParentTaskIds()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void getGoal(com.meotask.grpc.GoalIdRequest request, StreamObserver<com.meotask.grpc.GoalMessage> responseObserver) {
        try {
            Optional<Goal> optionalGoal = goalService.findById(request.getId());
            if (!optionalGoal.isPresent()) {
                responseObserver.onError(Status.NOT_FOUND.withDescription("Goal not found").asRuntimeException());
                return;
            }

            Goal goal = optionalGoal.get();
            com.meotask.grpc.GoalMessage response = com.meotask.grpc.GoalMessage.newBuilder()
                    .setId(nullSafeLong(goal.getId()))
                    .setTitle(nullSafeString(goal.getTitle()))
                    .setDescription(nullSafeString(goal.getDescription()))
                    .setStartDate(formatDateTime(goal.getStartDate()))
                    .setEndDate(formatDateTime(goal.getEndDate()))
                    .setUserId(nullSafeLong(goal.getUserId()))
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void saveSegments(com.meotask.grpc.SaveSegmentsRequest request, StreamObserver<com.meotask.grpc.SaveSegmentsResponse> responseObserver) {
        try {
            ChunkSegmentRequest dtoRequest = new ChunkSegmentRequest();
            dtoRequest.setArticleId(request.getArticleId());

            List<ChunkDTO> dtoChunks = new ArrayList<>();
            for (com.meotask.grpc.ChunkMessage cm : request.getChunksList()) {
                ChunkDTO dto = new ChunkDTO();
                dto.setId(cm.getId() == 0L ? null : cm.getId());
                dto.setChunkIndex(cm.getChunkIndex());
                dto.setContent(cm.getContent());
                dto.setChunkHash(cm.getChunkHash());
                dto.setTotalChunks(cm.getTotalChunks());
                dto.setArticleId(cm.getArticleId() == 0L ? null : cm.getArticleId());
                dto.setSegmentStatus(cm.getSegmentStatus());
                dto.setVectorStatus(cm.getVectorStatus());
                dto.setKeywords(cm.getKeywords());
                dtoChunks.add(dto);
            }
            dtoRequest.setChunks(dtoChunks);

            List<ChunkDTO> saved = chunkService.saveSegments(dtoRequest);

            com.meotask.grpc.SaveSegmentsResponse.Builder respBuilder = com.meotask.grpc.SaveSegmentsResponse.newBuilder();
            for (ChunkDTO dto : saved) {
                com.meotask.grpc.ChunkMessage cm = com.meotask.grpc.ChunkMessage.newBuilder()
                        .setId(nullSafeLong(dto.getId()))
                        .setChunkIndex(dto.getChunkIndex() != null ? dto.getChunkIndex() : 0)
                        .setContent(nullSafeString(dto.getContent()))
                        .setChunkHash(nullSafeString(dto.getChunkHash()))
                        .setTotalChunks(dto.getTotalChunks() != null ? dto.getTotalChunks() : 0)
                        .setArticleId(nullSafeLong(dto.getArticleId()))
                        .setSegmentStatus(nullSafeString(dto.getSegmentStatus()))
                        .setVectorStatus(nullSafeString(dto.getVectorStatus()))
                        .setKeywords(nullSafeString(dto.getKeywords()))
                        .setCreatedAt(formatDateTime(dto.getCreatedAt()))
                        .setUpdatedAt(formatDateTime(dto.getUpdatedAt()))
                        .build();
                respBuilder.addChunks(cm);
            }

            responseObserver.onNext(respBuilder.build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void markChunksVectorized(com.meotask.grpc.MarkChunksVectorizedRequest request,
                                     StreamObserver<com.meotask.grpc.MarkChunksVectorizedResponse> responseObserver) {
        try {
            List<Long> ids = new ArrayList<>(request.getChunkIdsList());
            chunkService.markVectorized(ids);
            responseObserver.onNext(com.meotask.grpc.MarkChunksVectorizedResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    @Override
    public void updateVectorizationStatus(com.meotask.grpc.UpdateVectorizationStatusRequest request,
                                          StreamObserver<com.meotask.grpc.UpdateVectorizationStatusResponse> responseObserver) {
        try {
            uploadService.updateVectorizationStatusByArticleId(request.getArticleId(), request.getStatus());
            responseObserver.onNext(com.meotask.grpc.UpdateVectorizationStatusResponse.newBuilder().build());
            responseObserver.onCompleted();
        } catch (Exception e) {
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).withCause(e).asRuntimeException());
        }
    }

    private long nullSafeLong(Long value) {
        return value != null ? value : 0L;
    }

    private int nullSafeInt(Integer value) {
        return value != null ? value : 0;
    }

    private String nullSafeString(String value) {
        return value != null ? value : "";
    }

    private String formatDateTime(LocalDateTime time) {
        return time != null ? time.toString() : "";
    }
}


