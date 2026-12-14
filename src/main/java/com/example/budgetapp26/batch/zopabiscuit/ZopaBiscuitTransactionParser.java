package com.example.budgetapp26.batch.zopabiscuit;

import com.example.budgetapp26.batch.TransactionData;
import com.example.budgetapp26.batch.TransactionDataItemProcessor;
import com.example.budgetapp26.batch.util.TransactionParserUtils;
import com.example.budgetapp26.entities.Transaction;
import com.example.budgetapp26.util.BudgetAppConstants;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

import java.io.File;

@Configuration
public class ZopaBiscuitTransactionParser {

    private static final Logger log = LoggerFactory.getLogger(ZopaBiscuitTransactionParser.class);

    private static final String ZOPA_BISCUIT_TXN_FILE_PATH = BudgetAppConstants.STATEMENTS_DIR
            + File.separator + BudgetAppConstants.ZOPA_BISCUIT_STATEMENT_FILE_NAME;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public FlatFileItemReader<TransactionData> zopaBiscuitTxnReader() {
        log.debug("inside zopaBiscuitTxnReader");

        FlatFileItemReader<TransactionData> itemReader = new FlatFileItemReaderBuilder<TransactionData>()
                .name("zopaBiscuitTxnReader")
                .resource(new FileSystemResource(ZOPA_BISCUIT_TXN_FILE_PATH))
                .delimited()
                .names(new String[] { "txnId", "txnDate", "time", "type", "direction",
                        "amount", "currency", "local_amount", "local_currency",
                        "counterparty_name", "reference" })
                .fieldSetMapper(new ZopaBiscuitTransactionDataFieldSetMapper())
                .build();

        log.debug("created itemReader");

        // skip header
        itemReader.setLinesToSkip(1);

        // allow no files
        itemReader.setStrict(false);

        log.debug("returning itemReader");

        return itemReader;
    }

    @Bean
    public TransactionDataItemProcessor zopaBiscuitTxnProcessor() {
        return new TransactionDataItemProcessor();
    }

    @Bean
    public JpaItemWriter<Transaction> zopaBiscuitTxnWriter() {
        return TransactionParserUtils.transactionWriter(entityManagerFactory);
    }

}
