package kz.iitu.springlab.member;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MemberService {

    private final MemberRepository repository;
    private final Clock clock;

    public MemberService(MemberRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Member byId(long id) {
        return repository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    public List<Member> all() {
        return repository.findAll();
    }

    /** A membership is active through its expiry day; "expired yesterday" means inactive. */
    public boolean isActive(long id) {
        Member member = byId(id);
        return !member.getMembershipExpires().isBefore(LocalDate.now(clock));
    }

    /** If expiresOn is null, the member gets one year from today. */
    public Member create(String name, LocalDate expiresOn) {
        LocalDate today = LocalDate.now(clock);
        LocalDate expires = expiresOn != null ? expiresOn : today.plusYears(1);
        return repository.save(new Member(name, expires));
    }

    /** Renewal counts from the old expiry if still active, otherwise from today. */
    public Member renew(long id, int months) {
        Member member = byId(id);
        LocalDate today = LocalDate.now(clock);
        LocalDate old = member.getMembershipExpires();
        LocalDate base = old.isBefore(today) ? today : old;
        member.setMembershipExpires(base.plusMonths(months));
        return repository.save(member);
    }
}
