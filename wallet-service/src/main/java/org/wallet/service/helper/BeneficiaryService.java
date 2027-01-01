package org.wallet.service.helper;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.wallet.service.dto.BeneficiaryResponse;
import org.wallet.service.dto.CreateBeneficiaryRequest;
import org.wallet.service.dto.UpdateBeneficiaryRequest;
import org.wallet.service.entity.Beneficiary;
import org.wallet.service.repository.BeneficiaryRepository;
import org.wallet.service.repository.WalletRepository;

@Service
public class BeneficiaryService {

    private final BeneficiaryRepository beneficiaryRepository;
    private final WalletRepository walletRepository;
    private final SecurityUtil securityUtil;

    public BeneficiaryService(
            BeneficiaryRepository beneficiaryRepository,
            WalletRepository walletRepository,
            SecurityUtil securityUtil) {

        this.beneficiaryRepository = beneficiaryRepository;
        this.walletRepository = walletRepository;
        this.securityUtil = securityUtil;
    }

    @Transactional
    public BeneficiaryResponse addBeneficiary(
            CreateBeneficiaryRequest request) {

        Long currentUserId = securityUtil.getCurrentUserId();
        Long recipientId = request.beneficiaryUserId();

        if (currentUserId.equals(recipientId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "You cannot add yourself as a beneficiary"
            );
        }

        // Recipient must have an existing NavTech wallet.
        walletRepository.findByUserId(recipientId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "NavTech user or wallet not found"
                ));

        if (beneficiaryRepository.existsByUserIdAndBeneficiaryUserId(
                currentUserId, recipientId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This beneficiary has already been added"
            );
        }

        Beneficiary beneficiary = new Beneficiary();
        beneficiary.setUserId(currentUserId);
        beneficiary.setBeneficiaryUserId(recipientId);
        beneficiary.setNickname(request.nickname().trim());

        Beneficiary saved = beneficiaryRepository.save(beneficiary);

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<BeneficiaryResponse> getMyBeneficiaries() {

        Long currentUserId = securityUtil.getCurrentUserId();

        return beneficiaryRepository
                .findAllByUserIdOrderByCreatedAtDesc(currentUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BeneficiaryResponse updateBeneficiary(
            Long beneficiaryId,
            UpdateBeneficiaryRequest request) {

        Long currentUserId = securityUtil.getCurrentUserId();

        Beneficiary beneficiary = getOwnedBeneficiary(
                beneficiaryId, currentUserId
        );

        beneficiary.setNickname(request.nickname().trim());

        return toResponse(beneficiaryRepository.save(beneficiary));
    }

    @Transactional
    public void removeBeneficiary(Long beneficiaryId) {

        Long currentUserId = securityUtil.getCurrentUserId();

        Beneficiary beneficiary = getOwnedBeneficiary(
                beneficiaryId, currentUserId
        );

        beneficiaryRepository.delete(beneficiary);
    }

    private Beneficiary getOwnedBeneficiary(
            Long beneficiaryId,
            Long currentUserId) {

        return beneficiaryRepository
                .findByIdAndUserId(beneficiaryId, currentUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Beneficiary not found"
                ));
    }

    private BeneficiaryResponse toResponse(Beneficiary beneficiary) {

        return new BeneficiaryResponse(
                beneficiary.getId(),
                beneficiary.getBeneficiaryUserId(),
                beneficiary.getNickname(),
                beneficiary.getCreatedAt()
        );
    }
}
