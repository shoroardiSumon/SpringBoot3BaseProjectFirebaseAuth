package com.example.base.service.impl;

import com.example.base.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Base64;

import java.util.HashMap;
import java.util.Map;

/**
 * Service implementation for Email management operations.
 * Handles Email send, Receive.
 */
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final RestTemplate restTemplate;

    @Value("${resend.api.key}")
    private String apiKey;

    @Value("${resend.api.url}")
    private String apiUrl;

    @Value("${resend.from.email}")
    private String fromEmail;

    /**
     * {@inheritDoc}
     */
    @Override
    public String sendPlainTextEmail(String to, String subject, String text) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("from", fromEmail);
        requestBody.put("to", to);
        requestBody.put("subject", subject);
        requestBody.put("text", text);

        return sendEmail(requestBody);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String sendHtmlEmail(String to, String subject, String htmlContent) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("from", fromEmail);
        requestBody.put("to", to);
        requestBody.put("subject", subject);
        requestBody.put("html", htmlContent);

        return sendEmail(requestBody);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String sendEmailWithAttachment(String to, String subject, String text, String fileName, byte[] fileContent) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("from", fromEmail);
        requestBody.put("to", to);
        requestBody.put("subject", subject);
        requestBody.put("text", text);

        Map<String, String> attachment = new HashMap<>();
        attachment.put("filename", fileName);
        attachment.put("content", Base64.getEncoder().encodeToString(fileContent));
        requestBody.put("attachments", new Map[]{attachment});

        return sendEmail(requestBody);
    }

    private String sendEmail(Map<String, Object> requestBody) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        try {
            return restTemplate.exchange(apiUrl, HttpMethod.POST, entity, String.class).getBody();
        } catch (Exception e) {
            return "Error sending email: " + e.getMessage();
        }
    }
}

