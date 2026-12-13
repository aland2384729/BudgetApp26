package com.example.budgetapp26.batch.coop;

import com.example.budgetapp26.batch.TransactionData;
import com.example.budgetapp26.batch.TransactionDataItemProcessor;
import com.example.budgetapp26.batch.util.TransactionParserUtils;
import com.example.budgetapp26.entities.Transaction;
import com.example.budgetapp26.util.BudgetAppConstants;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.core.io.FileSystemResource;

import java.io.File;

@Configuration
public class CoopTransactionParser {

    private static final Logger log = LoggerFactory.getLogger(CoopTransactionParser.class);

    private static final String COOP_TXN_FILE_PATH = BudgetAppConstants.STATEMENTS_DIR
            + File.separator + BudgetAppConstants.COOP_STATEMENT_FILE_NAME;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public FlatFileItemReader<TransactionData> coopTxnReader() {
        log.debug("inside coopTxnParser");

        FlatFileItemReader<TransactionData> itemReader = new FlatFileItemReaderBuilder<TransactionData>()
                .name("coopTxnReader")
                .resource(new FileSystemResource(COOP_TXN_FILE_PATH))
                .delimited()
                .names(new String[] { "txnDate", "description", "type", "moneyIn", "moneyOut", "balance" })
                .fieldSetMapper(new CoopTransactionDataFieldSetMapper())
                .build();

        log.debug("created itemReader");

        // skip header
        itemReader.setLinesToSkip(1);
        itemReader.setStrict(false);

        log.debug("returning itemReader");

        return itemReader;
    }

    @Bean
    public TransactionDataItemProcessor coopTxnProcessor() {
        return new TransactionDataItemProcessor();
    };

    @Bean
    public JpaItemWriter<Transaction> coopTxnWriter() {
        return TransactionParserUtils.transactionWriter(entityManagerFactory);
    }

}
