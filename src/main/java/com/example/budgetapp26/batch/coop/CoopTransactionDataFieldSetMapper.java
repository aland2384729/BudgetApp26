package com.example.budgetapp26.batch.coop;

import com.example.budgetapp26.batch.TransactionData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class CoopTransactionDataFieldSetMapper implements FieldSetMapper<TransactionData> {

    private static final Logger log = LoggerFactory.getLogger(CoopTransactionDataFieldSetMapper.class);

    private SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy", Locale.UK);

    @Override
    public TransactionData mapFieldSet(FieldSet fieldSet) {
        TransactionData txnData = new CoopTransactionData();

        try {
            txnData.setTxnDate(formatter.parse(fieldSet.readString("txnDate")));
        } catch (ParseException e) {
            String msg = "ParseException occurred unexpectedly when processing Date";
            log.error(msg);
            throw new RuntimeException(msg, e);
        }

        txnData.setDescription(fieldSet.readString("description"));

        String moneyOut = fieldSet.readString("moneyOut");
        String moneyIn = fieldSet.readString("moneyIn");
        if (moneyOut != null && !moneyOut.isEmpty()) {
            txnData.setValue(-Double.parseDouble(moneyOut));
        } else if (moneyIn != null && !moneyIn.isEmpty()) {
            txnData.setValue(Double.parseDouble(moneyIn));
        } else {
            String msg = "Unexpected transaction found when processing Money In/Out";
            log.error(msg);
            throw new RuntimeException(msg);
        }

        return txnData;
    }

}
