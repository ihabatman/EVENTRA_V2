package my.edu.uniklmiit.eventra.knowledge;

import java.time.Instant;
import java.util.UUID;
import jakarta.persistence.*;
import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.reporting.DepartmentReport;

@Entity
@Table(name = "guide_change_proposals")
public class GuideChangeProposal {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "public_id", nullable = false, unique = true, length = 36) private String publicId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "source_report_id") private DepartmentReport sourceReport;
    @Column(name = "proposed_content", nullable = false, columnDefinition = "text") private String proposedContent;
    @Column(nullable = false, columnDefinition = "text") private String reason;
    @Column(name = "proposal_status", nullable = false, length = 30) private String status;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "created_by") private Account createdBy;
    @Column(name = "created_at", insertable = false, updatable = false) private Instant createdAt;
    protected GuideChangeProposal() {}
    public GuideChangeProposal(DepartmentReport sourceReport, String content, String reason, Account creator) {
        publicId = UUID.randomUUID().toString(); this.sourceReport = sourceReport;
        proposedContent = content.trim(); this.reason = reason.trim(); status = "SUBMITTED"; createdBy = creator;
    }
    public String getPublicId(){return publicId;} public DepartmentReport getSourceReport(){return sourceReport;}
    public String getProposedContent(){return proposedContent;} public String getReason(){return reason;}
    public String getStatus(){return status;} public Account getCreatedBy(){return createdBy;} public Instant getCreatedAt(){return createdAt;}
}
