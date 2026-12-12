package org.wallet.service.config;

import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.wallet.service.entity.InstructionStatus;
import org.wallet.service.entity.SettlementFileParser;
import org.wallet.service.entity.SettlementInstruction;
import org.wallet.service.entity.SettlementType;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class ExcelSettlementParser
        implements SettlementFileParser {

    @Override
    public List<SettlementInstruction> parse(
            MultipartFile file) throws Exception {

        List<SettlementInstruction> instructions =
                new ArrayList<>();

        try (Workbook workbook =
                     WorkbookFactory.create(file.getInputStream())) {

            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String referenceId =
                        formatter.formatCellValue(row.getCell(0));

                if (referenceId.isBlank()) {
                    continue;
                }

                SettlementInstruction instruction =
                        new SettlementInstruction();

                instruction.setInstructionId(
                        UUID.randomUUID().toString());

                instruction.setReferenceId(referenceId);

                instruction.setSenderUserId(
                        Long.valueOf(formatter.formatCellValue(
                                row.getCell(1))));

                instruction.setReceiverUserId(
                        Long.valueOf(formatter.formatCellValue(
                                row.getCell(2))));

                instruction.setAmount(
                        new BigDecimal(formatter.formatCellValue(
                                row.getCell(3))));

                instruction.setCurrency("USD");

                instruction.setType(
                        SettlementType.valueOf(
                                formatter.formatCellValue(
                                                row.getCell(4))
                                        .trim().toUpperCase()));

                instruction.setRowNumber(i + 1);

                instruction.setStatus(
                        InstructionStatus.RECEIVED);

                instructions.add(instruction);
            }
        }

        return instructions;
    }
}
