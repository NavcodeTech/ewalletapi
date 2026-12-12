package org.wallet.service.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.wallet.service.dto.SettlementUploadResponse;
import org.wallet.service.helper.SettlementService;

@RestController
@RequestMapping("/wallet-service/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<SettlementUploadResponse> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadedBy") Long uploadedBy)
            throws Exception {

        SettlementUploadResponse response =
                settlementService.uploadFile(file, uploadedBy);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }
}
