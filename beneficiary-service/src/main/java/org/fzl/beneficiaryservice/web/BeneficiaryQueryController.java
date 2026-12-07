package org.fzl.beneficiaryservice.web;

import static org.fzl.beneficiaryservice.api.BeneficiaryQueries.*;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.fzl.beneficiaryservice.query.BeneficiaryEntity;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public List<BeneficiaryEntity> findAll(@RequestParam(required = false) String keyword) {
        return queryGateway.query(new FindBeneficiariesQuery(keyword),
                ResponseTypes.multipleInstancesOf(BeneficiaryEntity.class)).join();
    }

    @GetMapping("/{id}")
    public ResponseEntity<BeneficiaryEntity> findById(@PathVariable String id) {
        return queryGateway.query(new FindBeneficiaryByIdQuery(id),
                        ResponseTypes.optionalInstanceOf(BeneficiaryEntity.class)).join()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
