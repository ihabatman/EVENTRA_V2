package my.edu.uniklmiit.eventra.knowledge;
import java.util.List;
import my.edu.uniklmiit.eventra.identity.*;import my.edu.uniklmiit.eventra.reporting.DepartmentReportService;import my.edu.uniklmiit.eventra.security.CurrentUser;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
@Service public class GuideChangeProposalService{
 private final GuideChangeProposalRepository proposals;private final DepartmentReportService reports;private final AccountRepository accounts;
 public GuideChangeProposalService(GuideChangeProposalRepository p,DepartmentReportService r,AccountRepository a){proposals=p;reports=r;accounts=a;}
 @Transactional public GuideChangeProposalView propose(String eventId,String reportId,String content,String reason,CurrentUser user){if(content==null||content.isBlank()||reason==null||reason.isBlank())throw new IllegalArgumentException("Proposed content and evidence-based reason are required.");var report=reports.requireOwnedReport(eventId,reportId,user);var actor=accounts.findByPublicId(user.publicId()).orElseThrow();return GuideChangeProposalView.from(proposals.save(new GuideChangeProposal(report,content,reason,actor)));}
 @Transactional(readOnly=true)public List<GuideChangeProposalView> list(String eventId,CurrentUser user){reports.list(eventId,user);return proposals.findBySourceReportEventPublicIdOrderByIdDesc(eventId).stream().filter(p->user.roles().contains(AccountRole.PROGRAM_DIRECTOR)||p.getCreatedBy().getPublicId().equals(user.publicId())).map(GuideChangeProposalView::from).toList();}
}
