package kz.iitu.springlab.member;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;

/** Note: @DataJpaTest swaps in an embedded H2 by default. This is NOT the integration test. */
@DataJpaTest
class MemberRepositoryTest {

    static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    @Autowired MemberRepository repository;
    @Autowired TestEntityManager em;

    @Test
    void findsMembersWhoseMembershipIsStillValidInNameOrder() {
        em.persist(new Member("Zhanar", TODAY.plusDays(30)));
        em.persist(new Member("Aigerim", TODAY));            // expires today: still valid
        em.flush();
        em.clear();                                          // force the query to hit the database

        var found = repository.findByMembershipExpiresGreaterThanEqualOrderByNameAsc(TODAY);

        assertThat(found).extracting(Member::getName).containsExactly("Aigerim", "Zhanar");
    }

    @Test
    void excludesMembersWhoseMembershipExpiredYesterday() {
        em.persist(new Member("Dana", TODAY.minusDays(1)));
        em.persist(new Member("Aigerim", TODAY.plusDays(1)));
        em.flush();
        em.clear();

        var found = repository.findByMembershipExpiresGreaterThanEqualOrderByNameAsc(TODAY);

        assertThat(found).extracting(Member::getName).containsExactly("Aigerim");
    }
}
