package my.edu.uniklmiit.eventra.attendance;import java.time.Instant;
public record VisitorQrCreated(String publicId,String token,String eventName,Instant opensAt,Instant closesAt){}
