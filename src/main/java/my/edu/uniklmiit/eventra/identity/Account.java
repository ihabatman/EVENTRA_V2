package my.edu.uniklmiit.eventra.identity;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "public_id", nullable = false, unique = true, length = 36)
    private String publicId;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "display_name", nullable = false, length = 120)
    private String displayName;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_status", nullable = false, length = 30)
    private AccountStatus status;

    @Column(name = "force_password_change", nullable = false)
    private boolean forcePasswordChange;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "account_roles", joinColumns = @JoinColumn(name = "account_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", nullable = false, length = 40)
    private Set<AccountRole> roles = new LinkedHashSet<>();

    @Column(name = "created_at", nullable = false, insertable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private Instant updatedAt;

    protected Account() {}

    private Account(String email, String displayName, String passwordHash, AccountStatus status,
                    boolean forcePasswordChange, AccountRole role) {
        this.publicId = UUID.randomUUID().toString();
        this.email = email.trim().toLowerCase();
        this.displayName = displayName.trim();
        this.passwordHash = passwordHash;
        this.status = status;
        this.forcePasswordChange = forcePasswordChange;
        this.roles.add(role);
    }

    public static Account active(String email, String displayName, String passwordHash,
                                 boolean forcePasswordChange, AccountRole role) {
        return new Account(email, displayName, passwordHash, AccountStatus.ACTIVE, forcePasswordChange, role);
    }

    public static Account inactive(String email, String displayName, String passwordHash, AccountRole role) {
        return new Account(email, displayName, passwordHash, AccountStatus.INACTIVE, false, role);
    }

    public String getPublicId() { return publicId; }
    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public String getPasswordHash() { return passwordHash; }
    public AccountStatus getStatus() { return status; }
    public boolean isForcePasswordChange() { return forcePasswordChange; }
    public Set<AccountRole> getRoles() { return Set.copyOf(roles); }
    public boolean isActive() { return status == AccountStatus.ACTIVE; }
    public void changePassword(String encodedPassword) { this.passwordHash = encodedPassword; this.forcePasswordChange = false; }
    public void deactivate() { this.status = AccountStatus.INACTIVE; }
}
