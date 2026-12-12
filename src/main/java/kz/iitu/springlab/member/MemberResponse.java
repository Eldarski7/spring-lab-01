package kz.iitu.springlab.member;

import java.time.LocalDate;

public record MemberResponse(Long id, String name, LocalDate membershipExpires) {
    static MemberResponse of(Member m) {
        return new MemberResponse(m.getId(), m.getName(), m.getMembershipExpires());
    }
}
