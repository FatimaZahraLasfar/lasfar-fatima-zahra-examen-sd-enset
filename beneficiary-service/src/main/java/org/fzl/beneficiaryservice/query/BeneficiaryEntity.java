package org.fzl.beneficiaryservice.query;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.fzl.beneficiaryservice.api.PersonType;

@Entity
@Table(name = "beneficiaries")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryEntity {
    @Id
    private String id;
    private String nom;
    private String prenom;
    @Column(unique = true)
    private String rib;
    @Enumerated(EnumType.STRING)
    private PersonType type;
}
