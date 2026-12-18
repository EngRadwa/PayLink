package com.PayLink.notification;

import com.PayLink.notification.domain.*;
import com.PayLink.notification.repository.NotificationRepository;
import com.PayLink.notification.service.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotificationServiceTest {
    @Test void sendsAndMarksNotificationSent() {
        NotificationRepository repository = mock(NotificationRepository.class);
        NotificationGateway gateway = mock(NotificationGateway.class);
        when(gateway.channel()).thenReturn(NotificationChannel.SMS);
        when(repository.save(any(Notification.class))).thenAnswer(call -> call.getArgument(0));
        NotificationService service = new NotificationService(repository, List.of(gateway));
        Notification result = service.send("P-1", "+201000000000", NotificationChannel.SMS, "PAYMENT_COMPLETED", "Paid");
        assertEquals(NotificationStatus.SENT, result.getStatus());
        assertEquals(1, result.getAttempts());
        verify(gateway, times(1)).send("+201000000000", "Paid");
    }

    @Test void retriesFailedDeliveryThreeTimesThenMarksUndelivered() {
        NotificationRepository repository = mock(NotificationRepository.class);
        NotificationGateway gateway = mock(NotificationGateway.class);
        when(gateway.channel()).thenReturn(NotificationChannel.SMS);
        doThrow(new IllegalStateException("provider down")).when(gateway).send(anyString(), anyString());
        when(repository.save(any(Notification.class))).thenAnswer(call -> call.getArgument(0));
        NotificationService service = new NotificationService(repository, List.of(gateway));
        Notification result = service.send("P-2", "+201000000000", NotificationChannel.SMS, "PAYMENT_FAILED", "Failed");
        assertEquals(NotificationStatus.UNDELIVERED, result.getStatus());
        assertEquals(3, result.getAttempts());
        assertEquals("provider down", result.getLastError());
        verify(gateway, times(3)).send(anyString(), anyString());
    }

    @Test void refusesRetryAfterMaximumAttempts() {
        NotificationRepository repository = mock(NotificationRepository.class);
        NotificationGateway gateway = mock(NotificationGateway.class);
        when(gateway.channel()).thenReturn(NotificationChannel.SMS);
        doThrow(new IllegalStateException("offline")).when(gateway).send(anyString(), anyString());
        when(repository.save(any(Notification.class))).thenAnswer(call -> call.getArgument(0));
        NotificationService service = new NotificationService(repository, List.of(gateway));
        Notification failed = service.send("P-3", "+201000000000", NotificationChannel.SMS, "PAYMENT_FAILED", "Failed");
        when(repository.findById(failed.getId())).thenReturn(Optional.of(failed));
        assertThrows(IllegalStateException.class, () -> service.retry(failed.getId()));
    }
}
