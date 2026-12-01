package com.senox.ott.support;

import com.senox.ott.common.ApiException;
import com.senox.ott.common.ApiResponse;
import com.senox.ott.common.AuditLogService;
import com.senox.ott.config.SecurityUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SupportController {

    private final SupportTicketRepository ticketRepository;
    private final TicketMessageRepository messageRepository;
    private final AuditLogService auditLogService;

    public SupportController(SupportTicketRepository ticketRepository,
                             TicketMessageRepository messageRepository,
                             AuditLogService auditLogService) {
        this.ticketRepository = ticketRepository;
        this.messageRepository = messageRepository;
        this.auditLogService = auditLogService;
    }

    public record CreateTicketRequest(@NotBlank String category, @NotBlank String subject,
                                      @NotBlank String description, String priority) {}
    public record ReplyRequest(@NotBlank String message) {}
    public record UpdateTicketRequest(@NotBlank String status, Long assignedAdminId, String resolutionNotes) {}

    @PostMapping("/support/tickets")
    public ApiResponse<SupportTicket> createTicket(@AuthenticationPrincipal SecurityUser principal,
                                                   @Valid @RequestBody CreateTicketRequest req) {
        SupportTicket ticket = new SupportTicket();
        ticket.setUserId(principal.userId());
        ticket.setCategory(req.category().toUpperCase());
        ticket.setSubject(req.subject().trim());
        ticket.setDescription(req.description().trim());
        ticket.setPriority(req.priority() == null ? "MEDIUM" : req.priority().toUpperCase());
        ticket.setStatus("OPEN");
        // IT Rules 2021 grievance redressal SLA: 24h acknowledgment / 15-day resolution
        int slaHours = "GRIEVANCE".equalsIgnoreCase(ticket.getCategory()) ? 24 : 48;
        ticket.setSlaDueAt(Instant.now().plus(slaHours, ChronoUnit.HOURS));
        return ApiResponse.ok("Ticket created", ticketRepository.save(ticket));
    }

    @GetMapping("/support/tickets/my")
    public ApiResponse<List<SupportTicket>> myTickets(@AuthenticationPrincipal SecurityUser principal) {
        return ApiResponse.ok(ticketRepository.findByUserIdOrderByCreatedAtDesc(principal.userId()));
    }

    @GetMapping("/support/tickets/{ticketId}")
    public ApiResponse<Map<String, Object>> ticketDetail(@PathVariable Long ticketId) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        return ApiResponse.ok(Map.of(
                "ticket", ticket,
                "messages", messageRepository.findByTicketIdOrderByCreatedAtAsc(ticketId)
        ));
    }

    @PostMapping("/support/tickets/{ticketId}/messages")
    public ApiResponse<TicketMessage> addMessage(@AuthenticationPrincipal SecurityUser principal,
                                                 @PathVariable Long ticketId,
                                                 @Valid @RequestBody ReplyRequest req) {
        ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        TicketMessage msg = new TicketMessage();
        msg.setTicketId(ticketId);
        msg.setSenderUserId(principal.userId());
        msg.setMessage(req.message().trim());
        return ApiResponse.ok("Message sent", messageRepository.save(msg));
    }

    @GetMapping("/admin/support/tickets")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT')")
    public ApiResponse<List<SupportTicket>> allTickets() {
        return ApiResponse.ok(ticketRepository.findAllByOrderByCreatedAtDesc());
    }

    @PutMapping("/admin/support/tickets/{ticketId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','SUPPORT_AGENT')")
    public ApiResponse<SupportTicket> updateTicket(@AuthenticationPrincipal SecurityUser admin,
                                                   @PathVariable Long ticketId,
                                                   @Valid @RequestBody UpdateTicketRequest req) {
        SupportTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        ticket.setStatus(req.status().toUpperCase());
        ticket.setAssignedAdminId(req.assignedAdminId() == null ? admin.userId() : req.assignedAdminId());
        ticket.setResolutionNotes(req.resolutionNotes());
        auditLogService.log("SUPPORT_TICKET_UPDATE", "SUPPORT_TICKET", ticketId, "Status: " + ticket.getStatus());
        return ApiResponse.ok("Ticket updated", ticketRepository.save(ticket));
    }
}
