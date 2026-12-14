package my.edu.uniklmiit.eventra.attendance;import java.time.Instant;
public record VisitorSubmissionView(String publicId,String eventName,Instant submittedAt,String label){}
