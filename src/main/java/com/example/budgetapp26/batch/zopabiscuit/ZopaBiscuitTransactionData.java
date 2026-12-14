package com.example.budgetapp26.batch.zopabiscuit;

import com.example.budgetapp26.batch.TransactionData;
import com.example.budgetapp26.batch.TransactionProps;
import com.example.budgetapp26.batch.revolut.RevolutTransactionData;
import com.example.budgetapp26.entities.Transaction;
import com.example.budgetapp26.util.BudgetAppConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZopaBiscuitTransactionData extends TransactionData {

    private static final Logger log = LoggerFactory.getLogger(RevolutTransactionData.class);

    @Override
    public Transaction createTransaction(Transaction transaction, TransactionProps props) {
        if (this.getDescription().contains(BudgetAppConstants.AMAZON_CREDIT_CARD_TXN_ID)
                && props.isSkipAmazonPayments()) {
            log.debug("Skipping transaction: Payment to Amazon credit card detected");
            return null;
        } else if (this.getDescription().contains(BudgetAppConstants.AMEX_CREDIT_CARD_TXN_ID)
                && props.isSkipAmexPayments()) {
            log.debug("Skipping transaction: Payment to Amex credit card detected");
            return null;
        }

        return transaction;
    }

}
