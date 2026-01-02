package com.example.base.entity;

import java.time.OffsetDateTime;

public interface UpdatableEntity {
    OffsetDateTime getUpdatedAt();
    void setUpdatedAt(OffsetDateTime updatedAt);
}

