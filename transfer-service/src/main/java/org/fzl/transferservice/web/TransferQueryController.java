package org.fzl.transferservice.web;

import static org.fzl.transferservice.api.TransferQueries.*;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.fzl.transferservice.api.TransferStatus;
import org.fzl.transferservice.query.TransferEntity;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public List<TransferEntity> find(@RequestParam(required = false) String beneficiaryId,
                                     @RequestParam(required = false) TransferStatus status) {
        return queryGateway.query(new FindTransfersQuery(beneficiaryId, status),
                ResponseTypes.multipleInstancesOf(TransferEntity.class)).join();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransferEntity> findById(@PathVariable String id) {
        return queryGateway.query(new FindTransferByIdQuery(id),
                        ResponseTypes.optionalInstanceOf(TransferEntity.class)).join()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
