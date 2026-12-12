package kz.iitu.springlab.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Task 5: the extra test. Before it, the line in MemberService.create()
 *   LocalDate expires = expiresOn != null ? expiresOn : today.plusYears(1);
 * was YELLOW: MemberServiceTest only took the "date given" way.
 * This test takes the other way ("date not given"), and the line turns GREEN.
 */
@ExtendWith(MockitoExtension.class)
class MemberServiceCoverageTest {

    static final Clock FIXED = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC);

    @Mock MemberRepository repository;

    @Test
    void newMemberWithoutAnExpiryDateGetsOneYearFromToday() {
        given(repository.save(any(Member.class))).willAnswer(i -> i.getArgument(0));

        var created = new MemberService(repository, FIXED).create("Dana", null);

        assertThat(created.getMembershipExpires()).isEqualTo(LocalDate.of(2027, 12, 11));
    }
}
