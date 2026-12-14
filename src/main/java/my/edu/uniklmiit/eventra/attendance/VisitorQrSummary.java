package my.edu.uniklmiit.eventra.attendance;import java.time.Instant;
public record VisitorQrSummary(String publicId,String eventName,Instant opensAt,Instant closesAt,VisitorQrStatus status,long submissionCount,String label){}
