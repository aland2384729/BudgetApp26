package com.example.budgetapp26.batch.cahoot;

import com.example.budgetapp26.batch.TransactionData;
import com.example.budgetapp26.batch.TransactionDataItemProcessor;
import com.example.budgetapp26.batch.util.TransactionParserUtils;
import com.example.budgetapp26.entities.Transaction;
import com.example.budgetapp26.util.BudgetAppConstants;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.infrastructure.item.database.JpaItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.infrastructure.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineTokenizer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.FileSystemResource;

import java.io.File;

@Configuration
public class CahootTransactionParser {

    private static final Logger log = LoggerFactory.getLogger(CahootTransactionParser.class);

    private static final String CAHOOT_TXN_FILE_PATH = BudgetAppConstants.STATEMENTS_DIR
            + File.separator + BudgetAppConstants.CAHOOT_STATEMENT_FILE_NAME;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Bean
    public FlatFileItemReader<TransactionData> cahootTxnReader() {
        log.debug("inside cahootTxnParser");

        DefaultLineMapper<TransactionData> lineMapper = new DefaultLineMapper<>();
        //DelimitedLineTokenizer defaults to comma as its delimiter
        lineMapper.setLineTokenizer(new DelimitedLineTokenizer(":"));
        lineMapper.setFieldSetMapper(new CahootTransactionDataFieldSetMapper());

        FlatFileItemReader<TransactionData> itemReader = new FlatFileItemReaderBuilder<TransactionData>()
                .name("cahootTxnReader")
                .resource(new FileSystemResource(CAHOOT_TXN_FILE_PATH))
                .lineMapper(lineMapper)
                .build();

        // Allow no files
        itemReader.setStrict(false);

        // Skip header and white space lines
        itemReader.setLinesToSkip(4);

        log.debug("returning itemReader");

        return itemReader;
    }

    @Bean
    public TransactionDataItemProcessor cahootTxnProcessor() {
        return new TransactionDataItemProcessor();
    }

    @Bean
    public JpaItemWriter<Transaction> cahootTxnWriter() {
        return TransactionParserUtils.transactionWriter(entityManagerFactory);
    }

}
