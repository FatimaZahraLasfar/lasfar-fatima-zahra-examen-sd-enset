package org.fzl.transferservice.query;

import java.util.List;
import org.fzl.transferservice.api.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransferRepository extends JpaRepository<TransferEntity, String> {

    @Query("""
           select t from TransferEntity t
           where (:beneficiaryId is null or t.beneficiaryId = :beneficiaryId)
             and (:status is null or t.status = :status)
           order by t.date desc
           """)
    List<TransferEntity> search(@Param("beneficiaryId") String beneficiaryId,
                                @Param("status") TransferStatus status);
}
