package com.paylink.reconciliation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SettlementCsvReader {

    public List<SettlementRecord> read(Reader reader) throws IOException {
        List<SettlementRecord> records = new ArrayList<>();

        try (BufferedReader bufferedReader = new BufferedReader(reader)) {
            String header = bufferedReader.readLine();

            if (header == null || !header.trim().equalsIgnoreCase(
                    "paymentReference,biller,amount,status,settlementDate")) {
                throw new IllegalArgumentException("Invalid CSV header");
            }

            String line;
            int lineNumber = 1;

            while ((line = bufferedReader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != 5) {
                    throw new IllegalArgumentException(
                            "Invalid CSV row at line " + lineNumber);
                }

                try {
                    String reference = fields[0].trim();
                    String biller = fields[1].trim();
                    BigDecimal amount = new BigDecimal(fields[2].trim());
                    String status = fields[3].trim();
                    LocalDate date = LocalDate.parse(fields[4].trim());

                    if (reference.isEmpty() || biller.isEmpty()
                            || status.isEmpty() || amount.signum() <= 0) {
                        throw new IllegalArgumentException(
                                "Invalid data at line " + lineNumber);
                    }

                    records.add(new SettlementRecord(
                            reference, biller, amount, status, date));

                } catch (RuntimeException exception) {
                    throw new IllegalArgumentException(
                            "Invalid data at line " + lineNumber, exception);
                }
            }
        }

        return records;
    }
}