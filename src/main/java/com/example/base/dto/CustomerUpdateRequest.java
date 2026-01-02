package com.example.base.dto;

import com.example.base.enums.IdentificationType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.lang.Nullable;
import org.springframework.web.multipart.MultipartFile;

/**
 * DTO for updating specialist profile details.
 * Includes designation and various optional or required certificate documents.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class CustomerUpdateRequest extends CustomerOrganizationUpdateRequest {

    private IdentificationType identificationType;

    private String identificationNumber;

    @Nullable
    private MultipartFile identificationDocument;

    @Nullable
    private MultipartFile identificationDocumentBack;
}

