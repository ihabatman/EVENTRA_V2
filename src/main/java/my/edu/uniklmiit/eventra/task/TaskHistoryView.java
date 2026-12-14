package my.edu.uniklmiit.eventra.task; import java.time.Instant;
public record TaskHistoryView(String publicId,String actionType,TaskStatus fromStatus,TaskStatus toStatus,Instant occurredAt){static TaskHistoryView from(TaskHistory h){return new TaskHistoryView(h.getPublicId(),h.getActionType(),h.getFromStatus(),h.getToStatus(),h.getOccurredAt());}}
