package kz.iitu.springlab.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Task 5: the extra test. Before it, the line in MemberService.isActive()
 *   return !member.getMembershipExpires().isBefore(LocalDate.now(clock));
 * was YELLOW: MemberServiceTest only took the "inactive" way (expired yesterday).
 * This test takes the other way ("active": expires today, the boundary), and the line turns GREEN.
 */
@ExtendWith(MockitoExtension.class)
class MemberServiceActiveTest {

    static final Clock FIXED = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC);

    @Mock MemberRepository repository;

    @Test
    void membershipExpiringTodayIsStillActive() {
        var member = new Member("Aigerim", LocalDate.of(2026, 12, 11));
        given(repository.findById(1L)).willReturn(Optional.of(member));

        assertThat(new MemberService(repository, FIXED).isActive(1L)).isTrue();
    }
}
