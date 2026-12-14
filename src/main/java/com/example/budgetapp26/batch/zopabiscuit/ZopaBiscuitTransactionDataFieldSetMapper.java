package com.example.budgetapp26.batch.zopabiscuit;

import com.example.budgetapp26.batch.TransactionData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class ZopaBiscuitTransactionDataFieldSetMapper implements FieldSetMapper<TransactionData> {

    private static final Logger log = LoggerFactory.getLogger(ZopaBiscuitTransactionDataFieldSetMapper.class);

    private SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.UK);

    @Override
    public TransactionData mapFieldSet(FieldSet fieldSet) {
        log.debug("inside mapFieldSet");

        TransactionData txnData = new ZopaBiscuitTransactionData();

        try {
            txnData.setTxnDate(formatter.parse(fieldSet.readString("txnDate")));
        } catch (ParseException e) {
            String msg = "ParseException occurred unexpectedly when processing Date";
            log.error(msg);
            throw new RuntimeException(msg, e);
        }

        txnData.setDescription(fieldSet.readString("type"));

        String direction = fieldSet.readString("direction");
        if (direction != null) {
            if (direction.equalsIgnoreCase("Credit")) {
                txnData.setValue(Double.parseDouble(fieldSet.readString("amount")));
            } else if (direction.equalsIgnoreCase("Debit")) {
                txnData.setValue(-Double.parseDouble(fieldSet.readString("amount")));
            }
        }

        return txnData;
    }

}
