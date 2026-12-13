package com.example.budgetapp26.batch.cahoot;

import com.example.budgetapp26.batch.TransactionData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.file.mapping.FieldSetMapper;
import org.springframework.batch.infrastructure.item.file.transform.FieldSet;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class CahootTransactionDataFieldSetMapper implements FieldSetMapper<TransactionData> {

    private static final Logger log = LoggerFactory.getLogger(CahootTransactionDataFieldSetMapper.class);

    private SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy", Locale.UK);

    private static Map<String, String> txnValues = new HashMap<>();

    @Override
    public TransactionData mapFieldSet(FieldSet fieldSet) {
        log.debug("inside mapFieldSet");

        TransactionData txnData = new CahootTransactionData();

        if (fieldSet.getFieldCount() > 0) {
            String colName = fieldSet.readString(0);
            String colValue = fieldSet.readString(1);

            if (colName != null && colName.equals("Date")) {
                txnValues.put(colName, colValue);
            } else if (colName != null && colName.equals("Description")) {
                txnValues.put(colName, colValue);
            } else if (colName != null && colName.equals("Amount")) {
                try {
                    txnData.setTxnDate(formatter.parse(txnValues.get("Date")));
                } catch (ParseException e) {
                    String msg = "ParseException occurred unexpectedly when processing Date";
                    log.error(msg);
                    throw new RuntimeException(msg, e);
                }

                txnData.setDescription(txnValues.get("Description"));
                txnData.setValue(Double.parseDouble(colValue));

                txnValues.clear();
            }
        }

        return txnData;
    }

}
