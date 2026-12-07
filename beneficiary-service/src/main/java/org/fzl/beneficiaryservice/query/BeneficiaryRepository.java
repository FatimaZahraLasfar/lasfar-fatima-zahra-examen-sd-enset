package org.fzl.beneficiaryservice.query;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {

    boolean existsByRib(String rib);

    @Query("""
           select b from BeneficiaryEntity b
           where lower(b.nom) like lower(concat('%', :kw, '%'))
              or lower(b.prenom) like lower(concat('%', :kw, '%'))
              or b.rib like concat('%', :kw, '%')
           """)
    List<BeneficiaryEntity> search(@Param("kw") String keyword);
}
