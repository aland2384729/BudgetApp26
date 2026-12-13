package com.example.budgetapp26.batch.revolut;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.budgetapp26.batch.TransactionData;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class RevolutTransactionDataFieldSetMapper implements FieldSetMapper<TransactionData> {

    private static final Logger log = LoggerFactory.getLogger(RevolutTransactionDataFieldSetMapper.class);

    private SimpleDateFormat formatter = new SimpleDateFormat("dd MMM yyyy", Locale.UK);

    @Override
    public TransactionData mapFieldSet(FieldSet fieldSet) {
        log.debug("inside mapFieldSet");

        TransactionData txnData = new RevolutTransactionData();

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
            txnData.setValue(-parseCurrency(moneyOut));
        } else if (moneyIn != null && !moneyIn.isEmpty()) {
            txnData.setValue(parseCurrency(moneyIn));
        } else {
            String msg = "Unexpected transaction found when processing Money In/Out";
            log.error(msg);
            throw new RuntimeException(msg);
        }

        return txnData;
    }

    private double parseCurrency(String currencyString) {
        try {
            NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.UK);
            return formatter.parse(currencyString).doubleValue();
        } catch (ParseException e) {
            String msg = "ParseException occurred unexpected when parsing currency: " + currencyString;
            log.error(msg);
            throw new RuntimeException(msg, e);
        }
    }

}
