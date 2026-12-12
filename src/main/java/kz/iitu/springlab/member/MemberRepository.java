package kz.iitu.springlab.member;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

    /** Members whose membership is still valid on the given day (the expiry day itself counts). */
    List<Member> findByMembershipExpiresGreaterThanEqualOrderByNameAsc(LocalDate day);
}
