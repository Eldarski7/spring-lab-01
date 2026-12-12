package kz.iitu.springlab.member;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pure unit test: no Spring context. "Today" is frozen at 2026-12-11 by a fixed Clock. */
@ExtendWith(MockitoExtension.class)
class MemberServiceTest {

    static final Clock FIXED = Clock.fixed(Instant.parse("2026-12-11T10:00:00Z"), ZoneOffset.UTC);
    static final LocalDate TODAY = LocalDate.of(2026, 12, 11);

    @Mock MemberRepository repository;
    MemberService service;

    @BeforeEach
    void setUp() {
        // @InjectMocks would pass null for the Clock (it is not a mock), so build the service by hand.
        service = new MemberService(repository, FIXED);
    }

    // 1. Happy path
    @Test
    void activeMembershipIsRenewedFromItsCurrentExpiryDate() {
        var member = new Member("Aigerim", LocalDate.of(2027, 3, 1));
        given(repository.findById(1L)).willReturn(Optional.of(member));
        given(repository.save(member)).willReturn(member);

        var result = service.renew(1L, 6);

        assertThat(result.getMembershipExpires()).isEqualTo(LocalDate.of(2027, 9, 1));
    }

    // 2. Not found
    @Test
    void renewingAnUnknownMemberThrowsNotFound() {
        given(repository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.renew(99L, 12))
                .isInstanceOf(MemberNotFoundException.class)
                .hasMessageContaining("99");
    }

    // 3. Interaction check with ArgumentCaptor
    @Test
    void renewalSavesTheMemberWithTheNewExpiryDate() {
        var member = new Member("Aigerim", LocalDate.of(2027, 1, 15));
        given(repository.findById(1L)).willReturn(Optional.of(member));
        given(repository.save(member)).willReturn(member);

        service.renew(1L, 1);

        var saved = ArgumentCaptor.forClass(Member.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getMembershipExpires()).isEqualTo(LocalDate.of(2027, 2, 15));
    }

    // 4. The variant branch: a membership that expired yesterday
    @Test
    void membershipThatExpiredYesterdayIsInactiveAndRenewalCountsFromToday() {
        var member = new Member("Dana", TODAY.minusDays(1));
        given(repository.findById(5L)).willReturn(Optional.of(member));
        given(repository.save(member)).willReturn(member);

        assertThat(service.isActive(5L)).isFalse();

        var renewed = service.renew(5L, 12);

        // counted from today (2026-12-11), not from the stale date (2026-12-10)
        assertThat(renewed.getMembershipExpires()).isEqualTo(LocalDate.of(2027, 12, 11));
    }

    // Baseline for task 5 (a fifth test beyond the four required): create() with a given date.
    // It takes only ONE way through the ternary in create(), so that line is YELLOW in JaCoCo.
    @Test
    void newMemberKeepsTheExpiryDateItWasGiven() {
        given(repository.save(any(Member.class))).willAnswer(i -> i.getArgument(0));

        var created = service.create("Dana", LocalDate.of(2027, 5, 5));

        assertThat(created.getMembershipExpires()).isEqualTo(LocalDate.of(2027, 5, 5));
    }
}
