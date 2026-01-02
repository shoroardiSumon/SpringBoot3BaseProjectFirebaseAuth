package com.example.base.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

@Getter
@Setter
@Entity
@DynamicInsert
@DynamicUpdate
@NoArgsConstructor
@Table(schema = "nexadoc", name = "otp")
public class OTP extends BaseEntityWithUpdateAndDelete {

    @Column(name = "otp_code")
    private String otpCode;

    @Column(name = "otp_expiration")
    private Long otpExpiration;

    @Column(name = "opt_count")
    private Integer otpCount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, referencedColumnName = "id")
    private User user;
}

