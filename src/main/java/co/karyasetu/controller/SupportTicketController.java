package co.karyasetu.controller;

import co.karyasetu.common.ApiResponse;
import co.karyasetu.model.SupportTicket;
import co.karyasetu.model.UserAccount;
import co.karyasetu.repository.SupportTicketRepository;
import co.karyasetu.repository.UserRepository;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/support")
@RequiredArgsConstructor
public class SupportTicketController {

    private final SupportTicketRepository ticketRepository;
    private final UserRepository userRepository;

    @GetMapping("/tickets")
    public ResponseEntity<ApiResponse<List<SupportTicket>>> getTickets(Principal principal) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        List<SupportTicket> list = ticketRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        return ResponseEntity.ok(ApiResponse.ok("Tickets fetched", list));
    }

    @PostMapping("/tickets")
    public ResponseEntity<ApiResponse<SupportTicket>> createTicket(
            Principal principal, @RequestBody SupportTicket ticket) {
        UserAccount user = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        ticket.setUser(user);
        ticket.setStatus("OPEN");
        SupportTicket saved = ticketRepository.save(ticket);
        return ResponseEntity.ok(ApiResponse.ok("Support ticket submitted successfully", saved));
    }

    @PatchMapping("/tickets/{id}/status")
    public ResponseEntity<ApiResponse<SupportTicket>> updateTicketStatus(
            @PathVariable Long id, @RequestBody Map<String, String> req) {
        SupportTicket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));
        if (req.containsKey("status")) ticket.setStatus(req.get("status"));
        if (req.containsKey("adminReply")) ticket.setAdminReply(req.get("adminReply"));
        SupportTicket saved = ticketRepository.save(ticket);
        return ResponseEntity.ok(ApiResponse.ok("Ticket updated", saved));
    }
}
