package com.neat.sgcbackofficebackend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "beneficiaries")
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Beneficiary {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_id", nullable = false)
    private Plan plan;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @Column(name = "card_number", nullable = false, length = 50)
    private String cardNumber;

    @Column(name = "card_validity_date", nullable = false)
    private LocalDate cardValidityDate;

    @OneToOne
    @JoinColumn(name = "address_id", nullable = false, referencedColumnName = "id")
    private Address address;

    @Column(name = "home_phone", length = 20)
    private String homePhone;

    @Column(name = "mobile_phone", nullable = false, length = 20)
    private String mobilePhone;

    @Column(name = "rg", length = 20)
    private String rg;

    @Column(name = "cpf", nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "responsible_name", length = 255)
    private String responsibleName;

    @Column(name = "responsible_cpf", length = 11)
    private String responsibleCpf;

    @Column(name = "responsible_rg", length = 20)
    private String responsibleRg;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Plan getPlan() { return plan; }
    public Boolean getActive() { return active; }
    public String getCardNumber() { return cardNumber; }
    public LocalDate getCardValidityDate() { return cardValidityDate; }
    public Address getAddress() { return address; }
    public String getHomePhone() { return homePhone; }
    public String getMobilePhone() { return mobilePhone; }
    public String getRg() { return rg; }
    public String getCpf() { return cpf; }
    public String getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getResponsibleName() { return responsibleName; }
    public String getResponsibleCpf() { return responsibleCpf; }
    public String getResponsibleRg() { return responsibleRg; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
