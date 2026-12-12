package kz.iitu.springlab.member;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService service;

    public MemberController(MemberService service) {
        this.service = service;
    }

    @GetMapping
    List<MemberResponse> all() {
        return service.all().stream().map(MemberResponse::of).toList();
    }

    @GetMapping("/{id}")
    MemberResponse byId(@PathVariable long id) {
        return MemberResponse.of(service.byId(id));
    }

    @PostMapping
    ResponseEntity<MemberResponse> create(@Valid @RequestBody CreateMemberRequest request) {
        Member saved = service.create(request.name(), request.membershipExpires());
        return ResponseEntity.created(URI.create("/api/members/" + saved.getId()))
                .body(MemberResponse.of(saved));
    }

    @PostMapping("/{id}/renew")
    MemberResponse renew(@PathVariable long id, @RequestParam(defaultValue = "12") int months) {
        return MemberResponse.of(service.renew(id, months));
    }
}
