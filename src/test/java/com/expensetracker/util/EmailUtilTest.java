package com.expensetracker.util;

import org.junit.jupiter.api.Test;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailUtilTest {

    @Test
    void skipsBlankRecipientsAndStripsCrlfFromSubject() {
        JavaMailSender sender = mock(JavaMailSender.class);
        EmailUtil util = new EmailUtil(sender);
        ReflectionTestUtils.setField(util, "fromEmail", "noreply@example.com");

        util.sendEmail("   ", "Hi", "Body");
        verify(sender, never()).send(any(SimpleMailMessage.class));

        util.sendEmail(" alice@example.com ", "Alert\r\nBcc: evil@attacker.test", "Details");
        verify(sender).send(argThat((SimpleMailMessage msg) ->
                "alice@example.com".equals(msg.getTo()[0])
                        && "Alert Bcc: evil@attacker.test".equals(msg.getSubject())));
        assertEquals(1, mockingDetails(sender).getInvocations().size());
    }
}
