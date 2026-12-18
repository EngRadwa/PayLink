package com.PayLink.notification.api;

import com.PayLink.notification.domain.*;
import com.PayLink.notification.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @PostMapping public Notification create(@Valid @RequestBody CreateNotificationRequest request) {
        return service.send(request.paymentId(), request.recipient(), request.channel(), request.templateKey(), request.message());
    }
    @GetMapping("/payment/{paymentId}") public List<Notification> byPayment(@PathVariable String paymentId) { return service.findByPayment(paymentId); }
    @PostMapping("/{id}/retry") public Notification retry(@PathVariable UUID id) { return service.retry(id); }
    public record CreateNotificationRequest(@NotBlank String paymentId, @NotBlank String recipient,
            @NotNull NotificationChannel channel, @NotBlank String templateKey, @NotBlank String message) { }
}
