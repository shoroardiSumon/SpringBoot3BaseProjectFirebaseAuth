package com.example.base.entity;

import java.time.OffsetDateTime;

public interface SoftDeletableEntity {
    OffsetDateTime getDeletedAt();
    void setDeletedAt(OffsetDateTime deletedAt);
}

