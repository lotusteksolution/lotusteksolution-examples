package com.example.sesmail;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.sesv2.model.Attachment;
import software.amazon.awssdk.services.sesv2.model.AttachmentContentDisposition;
import software.amazon.awssdk.services.sesv2.model.AttachmentContentTransferEncoding;

@Component
public class InvoiceMailer {

    private final EmailService emailService;

    public InvoiceMailer(EmailService emailService) {
        this.emailService = emailService;
    }

    public String sendInvoice(String to, String customerName, String invoiceNumber, byte[] pdf) {
        String text = "Hi %s, invoice %s is attached.".formatted(customerName, invoiceNumber);
        String html = "<p>Hi <strong>%s</strong>,</p><p>Invoice %s is attached.</p>"
                .formatted(HtmlUtils.htmlEscape(customerName), HtmlUtils.htmlEscape(invoiceNumber));

        Attachment attachment = Attachment.builder()
                .fileName("invoice-" + invoiceNumber + ".pdf")
                .contentType("application/pdf")
                .contentDisposition(AttachmentContentDisposition.ATTACHMENT)
                .contentTransferEncoding(AttachmentContentTransferEncoding.BASE64)
                .rawContent(SdkBytes.fromByteArray(pdf))
                .build();

        return emailService.send(
                new EmailRequest(to, "Your invoice " + invoiceNumber, text, html),
                List.of(attachment));
    }
}
