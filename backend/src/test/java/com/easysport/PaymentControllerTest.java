package com.easysport;

import com.easysport.config.SepayConfig;
import com.easysport.controller.PaymentController;
import com.easysport.repository.BookingRepository;
import com.easysport.repository.CourtHoldRepository;
import com.easysport.repository.PaymentRepository;
import com.easysport.service.BookingRules;
import com.easysport.service.SepayService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.Clock;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class PaymentControllerTest {

    @Test
    void configuredGatewayDisablesMockConfirmation() {
        SepayConfig config = new SepayConfig();
        config.setMerchantId("sandbox");
        config.setSecretKey("test-key");
        config.setIpnSecret("test-ipn");
        PaymentRepository payments = mock(PaymentRepository.class);
        PaymentController controller = new PaymentController(payments, mock(BookingRepository.class),
                mock(SepayService.class), config, mock(CourtHoldRepository.class), Clock.systemUTC());
        assertEquals(HttpStatus.FORBIDDEN, controller.mockConfirmPayment("test").getStatusCode());
        org.mockito.Mockito.verifyNoInteractions(payments);
    }

    @Test
    void callbackPagesUseDeepLinkReturnUrlInsteadOfWindowClose() {
        PaymentController controller = new PaymentController(
                mock(PaymentRepository.class),
                mock(BookingRepository.class),
                mock(SepayService.class),
                new SepayConfig(),
                mock(CourtHoldRepository.class),
                Clock.fixed(Instant.parse("2026-11-28T05:00:00Z"), BookingRules.ZONE)
        );

        ResponseEntity<String> success = controller.callbackSuccess("INV-123");
        assertEquals(HttpStatus.OK, success.getStatusCode());
        assertNotNull(success.getBody());
        assertTrue(success.getBody().contains("href=\"easysport://payment-return?status=success&invoice=INV-123\""));
        assertFalse(success.getBody().contains("window.close()"));

        ResponseEntity<String> cancel = controller.callbackCancel("INV 456");
        assertNotNull(cancel.getBody());
        assertTrue(cancel.getBody().contains("href=\"easysport://payment-return?status=warning&invoice=INV+456\""));

        ResponseEntity<String> error = controller.callbackError(null);
        assertNotNull(error.getBody());
        assertTrue(error.getBody().contains("href=\"easysport://payment-return?status=error\""));
    }
}
