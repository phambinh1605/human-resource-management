package com.rm.profile_service.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.LocalDateTime;

@Setter
@Getter
@MappedSuperclass
public abstract class BaseEntity {

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Basic
    @Column(name = "CreateTime")
    protected LocalDateTime createTime;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    @Basic
    @Column(name = "ModifyTime")
    protected LocalDateTime modifyTime;
    @Basic
    @Column(name = "CreateUserID")
    protected String createUserId;
    @Basic
    @Column(name = "ModifyUserID")
    protected String modifyUserId;
    @Basic
    @Column(name = "Used", nullable = false)
    private Integer used;

    public BaseEntity() {
        this.createTime = LocalDateTime.now();
    }

    @PrePersist
    void prePersist() {
        this.createUserId = getCurrentUserId();
        this.createTime = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        this.modifyUserId = getCurrentUserId();
        this.modifyTime = LocalDateTime.now();
    }

    private String getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return getUserLogin(authentication);
    }
    public static String getUserLogin(Authentication authentication) {
        try {
            if (authentication instanceof JwtAuthenticationToken) {
                Jwt jwt = ((JwtAuthenticationToken) authentication).getToken();
                return jwt.getClaim("id");
            }
            return null;
        } catch (Exception e) {
           e.getMessage();
            return null;
        }
    }

}
