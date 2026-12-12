package org.wallet.service.config;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import org.wallet.service.entity.InstructionStatus;
import org.wallet.service.entity.SettlementFileParser;
import org.wallet.service.entity.SettlementInstruction;
import org.wallet.service.entity.SettlementType;

import java.io.InputStreamReader;
import java.io.Reader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class CsvSettlementParser
        implements SettlementFileParser {

    @Override
    public List<SettlementInstruction> parse(
            MultipartFile file) throws Exception {

        List<SettlementInstruction> instructions =
                new ArrayList<>();

        try (
                Reader reader = new InputStreamReader(
                        file.getInputStream(),
                        StandardCharsets.UTF_8);

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setHeader()
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .get()
                        .parse(reader)
        ) {

            for (CSVRecord record : parser) {

                if (record.get("referenceId").isBlank()) {
                    continue;
                }

                SettlementInstruction instruction =
                        new SettlementInstruction();

                instruction.setInstructionId(
                        UUID.randomUUID().toString());

                instruction.setReferenceId(
                        record.get("referenceId"));

                instruction.setSenderUserId(
                        Long.valueOf(record.get("senderUserId")));

                instruction.setReceiverUserId(
                        Long.valueOf(record.get("receiverUserId")));

                instruction.setAmount(
                        new BigDecimal(record.get("amount")));

                instruction.setCurrency(
                        record.get("currency"));

                instruction.setType(
                        SettlementType.valueOf(
                                record.get("type").toUpperCase()));

                instruction.setRowNumber(
                        Math.toIntExact(record.getRecordNumber() + 1));

                instruction.setStatus(
                        InstructionStatus.RECEIVED);

                instructions.add(instruction);
            }
        }

        return instructions;
    }
}
