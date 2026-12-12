package org.wallet.service.entity;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface SettlementFileParser {
    List<SettlementInstruction> parse(
            MultipartFile file
    ) throws Exception;
}
