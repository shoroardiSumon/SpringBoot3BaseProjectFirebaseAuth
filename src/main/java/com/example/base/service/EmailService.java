package com.example.base.service;

public interface EmailService {
    /**
     * Sends a plain text email to the specified recipient.
     *
     * @param to      the recipient email address
     * @param subject the email subject
     * @param text    the plain text content of the email
     * @return status message indicating the result of the email sending operation
     */
    String sendPlainTextEmail(String to, String subject, String text);

    /**
     * Sends an HTML formatted email to the specified recipient.
     *
     * @param to          the recipient email address
     * @param subject     the email subject
     * @param htmlContent the HTML content of the email
     * @return status message indicating the result of the email sending operation
     */
    String sendHtmlEmail(String to, String subject, String htmlContent);

    /**
     * Sends an email with an attachment to the specified recipient.
     *
     * @param to          the recipient email address
     * @param subject     email subject
     * @param text        the text content of the email
     * @param fileName    the original filename of the attachment
     * @param fileContent the attachment file content as bytes
     * @return status message indicating the result of the email sending operation
     */
    String sendEmailWithAttachment(String to, String subject, String text, String fileName, byte[] fileContent);
}
