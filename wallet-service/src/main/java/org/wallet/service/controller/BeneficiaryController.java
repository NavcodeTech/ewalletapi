package org.wallet.service.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import org.wallet.service.dto.BeneficiaryResponse;
import org.wallet.service.dto.CreateBeneficiaryRequest;
import org.wallet.service.dto.UpdateBeneficiaryRequest;
import org.wallet.service.helper.BeneficiaryService;

@RestController
@RequestMapping("/wallet-service/beneficiaries")
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    public BeneficiaryController(
            BeneficiaryService beneficiaryService) {
        this.beneficiaryService = beneficiaryService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficiaryResponse addBeneficiary(
            @Valid @RequestBody CreateBeneficiaryRequest request) {

        return beneficiaryService.addBeneficiary(request);
    }

    @GetMapping
    public List<BeneficiaryResponse> getMyBeneficiaries() {

        return beneficiaryService.getMyBeneficiaries();
    }

    @PutMapping("/{id}")
    public BeneficiaryResponse updateBeneficiary(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBeneficiaryRequest request) {

        return beneficiaryService.updateBeneficiary(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeBeneficiary(@PathVariable Long id) {

        beneficiaryService.removeBeneficiary(id);
    }
}
