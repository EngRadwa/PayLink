
package com.paylink.reconciliation;

import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SettlementCsvReaderTest {

    private final SettlementCsvReader reader =
            new SettlementCsvReader();

    @Test
    void shouldReadValidCsvFile() throws Exception {
        String csv = """
                paymentReference,biller,amount,status,settlementDate
                PAY001,ElectroCo,100.00,RECEIVED,2026-12-18
                PAY002,AquaCo,250.50,RECEIVED,2026-12-18
                """;

        List<SettlementRecord> records =
                reader.read(new StringReader(csv));

        assertEquals(2, records.size());
        assertEquals("PAY001", records.get(0).getPaymentReference());
        assertEquals("ElectroCo", records.get(0).getBiller());
        assertEquals(0, new BigDecimal("100.00").compareTo(
                records.get(0).getAmount()));
        assertEquals("RECEIVED", records.get(0).getStatus());
        assertEquals(LocalDate.of(2026, 12, 18),
                records.get(0).getSettlementDate());
    }

    @Test
    void shouldReturnEmptyListWhenCsvHasOnlyHeader() throws Exception {
        String csv =
                "paymentReference,biller,amount,status,settlementDate\n";

        List<SettlementRecord> records =
                reader.read(new StringReader(csv));

        assertTrue(records.isEmpty());
    }

    @Test
    void shouldRejectInvalidCsvHeader() {
        String csv = """
                reference,biller,amount,status,date
                PAY001,ElectroCo,100.00,RECEIVED,2026-12-18
                """;

        assertThrows(IllegalArgumentException.class,
                () -> reader.read(new StringReader(csv)));
    }

    @Test
    void shouldRejectRowWithMissingFields() {
        String csv = """
                paymentReference,biller,amount,status,settlementDate
                PAY001,ElectroCo,100.00,RECEIVED
                """;

        assertThrows(IllegalArgumentException.class,
                () -> reader.read(new StringReader(csv)));
    }

    @Test
    void shouldRejectInvalidAmount() {
        String csv = """
                paymentReference,biller,amount,status,settlementDate
                PAY001,ElectroCo,invalid,RECEIVED,2026-12-18
                """;

        assertThrows(IllegalArgumentException.class,
                () -> reader.read(new StringReader(csv)));
    }

    @Test
    void shouldRejectZeroOrNegativeAmount() {
        String csv = """
                paymentReference,biller,amount,status,settlementDate
                PAY001,ElectroCo,0,RECEIVED,2026-12-18
                """;

        assertThrows(IllegalArgumentException.class,
                () -> reader.read(new StringReader(csv)));
    }

    @Test
    void shouldRejectInvalidDate() {
        String csv = """
                paymentReference,biller,amount,status,settlementDate
                PAY001,ElectroCo,100.00,RECEIVED,invalid-date
                """;

        assertThrows(IllegalArgumentException.class,
                () -> reader.read(new StringReader(csv)));
    }

    @Test
    void shouldSkipBlankLines() throws Exception {
        String csv = """
                paymentReference,biller,amount,status,settlementDate

                PAY001,ElectroCo,100.00,RECEIVED,2026-12-18

                """;

        List<SettlementRecord> records =
                reader.read(new StringReader(csv));

        assertEquals(1, records.size());
    }
}
