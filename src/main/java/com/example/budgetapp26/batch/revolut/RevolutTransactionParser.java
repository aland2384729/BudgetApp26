package com.example.budgetapp26.batch.revolut;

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
public class RevolutTransactionParser {

    private static final Logger log = LoggerFactory.getLogger(RevolutTransactionParser.class);

    private static final String REVOLUT_TXN_FILE_PATH = BudgetAppConstants.STATEMENTS_DIR + File.separator
            + BudgetAppConstants.REVOLUT_STATEMENT_FILE_NAME;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public FlatFileItemReader<TransactionData> revolutTxnReader() {
        log.debug("inside revolutTxnParser");

        FlatFileItemReader<TransactionData> itemReader = new FlatFileItemReaderBuilder<TransactionData>()
                .name("revolutTxnReader")
                .resource(new FileSystemResource(REVOLUT_TXN_FILE_PATH))
                .delimited()
                .names(new String[] { "txnDate", "description", "moneyOut", "moneyIn", "balance" })
                .fieldSetMapper(new RevolutTransactionDataFieldSetMapper())
                .build();

        log.debug("created itemReader");

        // skip header
        itemReader.setLinesToSkip(1);
        itemReader.setStrict(false);

        log.debug("returning itemReader");

        return itemReader;
    }

    @Bean
    public TransactionDataItemProcessor revolutTxnProcessor() {
        return new TransactionDataItemProcessor();
    };

    @Bean
    public JpaItemWriter<Transaction> revolutTxnWriter() {
        return TransactionParserUtils.transactionWriter(entityManagerFactory);
    }

}
