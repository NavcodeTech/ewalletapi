package org.wallet.service.helper;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.wallet.service.config.CsvSettlementParser;
import org.wallet.service.dto.SettlementUploadResponse;
import org.wallet.service.entity.BatchStatus;
import org.wallet.service.entity.SettlementBatch;
import org.wallet.service.entity.SettlementFileParser;
import org.wallet.service.entity.SettlementInstruction;
import org.wallet.service.repository.SettlementBatchRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class SettlementService {

    private final SettlementBatchRepository batchRepository;

    private final SettlementFileParser excelSettlementParser;

    private final CsvSettlementParser csvSettlementParser;

    private static final String UPLOAD_DIR =
            "uploads/settlements";

    public SettlementService(SettlementBatchRepository batchRepository, SettlementFileParser excelSettlementParser, CsvSettlementParser csvSettlementParser) {
        this.batchRepository = batchRepository;
        this.excelSettlementParser = excelSettlementParser;
        this.csvSettlementParser = csvSettlementParser;
    }

    @Transactional
    public SettlementUploadResponse uploadFile(
            MultipartFile file,
            Long uploadedBy) throws Exception {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Uploaded file is empty");
        }

        String originalFileName =
                StringUtils.cleanPath(
                        Objects.requireNonNull(
                                file.getOriginalFilename()));

        String extension = originalFileName
                .substring(originalFileName.lastIndexOf('.') + 1)
                .toLowerCase();

        if (!extension.equals("xlsx")
                && !extension.equals("csv")) {
            throw new IllegalArgumentException(
                    "Only XLSX and CSV files are supported");
        }

        String batchId = "SET-" + UUID.randomUUID();

        Path uploadPath = Paths.get(UPLOAD_DIR);

        Files.createDirectories(uploadPath);

        String storedFileName = batchId + "." + extension;

        Path destination = uploadPath.resolve(storedFileName)
                .normalize();

        Files.copy(
                file.getInputStream(),
                destination,
                StandardCopyOption.REPLACE_EXISTING);

        List<SettlementInstruction> instructions;

        try {
            if (extension.equals("xlsx")) {
                instructions = excelSettlementParser.parse(file);
            } else {
                instructions = csvSettlementParser.parse(file);
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException(
                    "Failed to parse settlement file: " + exception.getMessage(),
                    exception);
        }

        SettlementBatch batch = new SettlementBatch();

        batch.setBatchId(batchId);
        batch.setOriginalFileName(originalFileName);
        batch.setStoredFilePath(destination.toString());
        batch.setFileType(extension);
        batch.setUploadedBy(uploadedBy);
        batch.setTotalRecords(instructions.size());
        batch.setStatus(BatchStatus.UPLOADED);

        for (SettlementInstruction instruction : instructions) {
            instruction.setBatch(batch);
        }

        batch.setInstructions(instructions);

        batchRepository.save(batch);

        return new SettlementUploadResponse(
                batchId,
                originalFileName,
                instructions.size(),
                BatchStatus.UPLOADED,
                "Settlement file uploaded successfully"
        );
    }
}
