package com.example.sesmail;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sesv2.SesV2Client;
import software.amazon.awssdk.services.sesv2.model.Attachment;
import software.amazon.awssdk.services.sesv2.model.Body;
import software.amazon.awssdk.services.sesv2.model.Content;
import software.amazon.awssdk.services.sesv2.model.Message;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final SesV2Client ses;
    private final SesProperties properties;

    public EmailService(SesV2Client ses, SesProperties properties) {
        this.ses = ses;
        this.properties = properties;
    }

    public String send(EmailRequest email) {
        return send(email, List.of());
    }

    /** Returns the SES message ID. Throws if SES does not accept the email. */
    public String send(EmailRequest email, List<Attachment> attachments) {
        Body.Builder body = Body.builder().text(utf8(email.text()));
        if (email.html() != null) {
            body.html(utf8(email.html()));
        }

        Message message = Message.builder()
                .subject(utf8(email.subject()))
                .body(body.build())
                .attachments(attachments)
                .build();

        String messageId = ses.sendEmail(request -> request
                .fromEmailAddress(properties.sender())
                .destination(to -> to.toAddresses(email.to()))
                .configurationSetName(properties.configurationSet())
                .content(content -> content.simple(message)))
                .messageId();

        log.info("SES accepted email, messageId={}", messageId);
        return messageId;
    }

    private static Content utf8(String data) {
        return Content.builder().data(data).charset("UTF-8").build();
    }
}
