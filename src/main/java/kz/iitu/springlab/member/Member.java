package kz.iitu.springlab.member;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "membership_expires", nullable = false)
    private LocalDate membershipExpires;

    protected Member() { }

    public Member(String name, LocalDate membershipExpires) {
        this.name = name;
        this.membershipExpires = membershipExpires;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public LocalDate getMembershipExpires() { return membershipExpires; }
    public void setMembershipExpires(LocalDate membershipExpires) { this.membershipExpires = membershipExpires; }
}
