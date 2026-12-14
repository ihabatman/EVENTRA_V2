package my.edu.uniklmiit.eventra.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import my.edu.uniklmiit.eventra.committee.CommitteeService;
import my.edu.uniklmiit.eventra.event.CreateEventCommand;
import my.edu.uniklmiit.eventra.event.EventService;
import my.edu.uniklmiit.eventra.identity.Account;
import my.edu.uniklmiit.eventra.identity.AccountRepository;
import my.edu.uniklmiit.eventra.identity.AccountRole;
import my.edu.uniklmiit.eventra.security.CurrentUser;
import my.edu.uniklmiit.eventra.shared.api.ApiProblemException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest @ActiveProfiles("test") @TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class InventoryServiceTest {
 @Autowired InventoryService inventory; @Autowired EventService events; @Autowired CommitteeService committees;
 @Autowired AccountRepository accounts; @Autowired PasswordEncoder passwords;
 private CurrentUser director,leader,member; private String eventId,departmentId,itemId;
 @BeforeAll void setup(){
  var d=accounts.save(Account.active("inventory.director@example.test","Inventory Director",passwords.encode("password"),false,AccountRole.PROGRAM_DIRECTOR));
  var l=accounts.save(Account.active("inventory.leader@example.test","Inventory Leader",passwords.encode("password"),false,AccountRole.DEPARTMENT_LEADER));
  var m=accounts.save(Account.active("inventory.member@example.test","Inventory Member",passwords.encode("password"),false,AccountRole.COMMITTEE_MEMBER));director=current(d);leader=current(l);member=current(m);
  eventId=events.createDraft(new CreateEventCommand("Inventory Event","Hall",LocalDate.now().plusMonths(1)),director).publicId();
  departmentId=committees.applyDefaultTemplate(eventId,director).stream().filter(x->x.name().equals("Logistics")).findFirst().orElseThrow().publicId();
  committees.appointDepartmentLeader(eventId,departmentId,l.getPublicId(),director);committees.assignCommitteeMember(eventId,departmentId,m.getPublicId(),leader);
  itemId=inventory.createItem("MIIT Facilities","Projector",4,"QR-PROJECTOR",director).publicId();
 }
 @Test void memberRequestsAndAssignedLeaderApprovesWithImmutableDecision(){
  var request=inventory.request(eventId,departmentId,itemId,2,"Event presentation",member);
  var decided=inventory.decide(eventId,request.publicId(),BorrowDecision.APPROVED,"Available for the date",leader);
  assertThat(decided.status()).isEqualTo(BorrowStatus.APPROVED);assertThat(inventory.decisions(eventId,request.publicId(),leader)).hasSize(1);
  assertThatThrownBy(()->inventory.decide(eventId,request.publicId(),BorrowDecision.REJECTED,"Changed mind",leader)).isInstanceOf(ApiProblemException.class);
 }
 @Test void requesterCannotSelfApproveAndInvalidQuantityIsRejected(){
  assertThatThrownBy(()->inventory.request(eventId,departmentId,itemId,0,"Invalid",member)).isInstanceOf(IllegalArgumentException.class);
  var own=inventory.request(eventId,departmentId,itemId,1,"Leader request",leader);
  assertThatThrownBy(()->inventory.decide(eventId,own.publicId(),BorrowDecision.APPROVED,"Self",leader)).isInstanceOf(ApiProblemException.class).hasMessage("You cannot approve your own borrowing request.");
 }
 private CurrentUser current(Account a){return new CurrentUser(a.getPublicId(),a.getEmail(),a.getDisplayName(),a.getRoles(),a.isForcePasswordChange());}
}
