package my.edu.uniklmiit.eventra.knowledge;
import java.time.Instant;
public record GuideChangeProposalView(String publicId,String sourceReportId,String proposedContent,String reason,String status,String createdByName,Instant createdAt){
    static GuideChangeProposalView from(GuideChangeProposal p){return new GuideChangeProposalView(p.getPublicId(),p.getSourceReport().getPublicId(),p.getProposedContent(),p.getReason(),p.getStatus(),p.getCreatedBy().getDisplayName(),p.getCreatedAt());}
}
