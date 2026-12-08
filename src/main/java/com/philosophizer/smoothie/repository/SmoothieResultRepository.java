package com.philosophizer.smoothie.repository;

import com.philosophizer.smoothie.model.Smoothie.SmoothieResult;
import com.philosophizer.smoothie.model.SmoothieResultHistory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Repository
public class SmoothieResultRepository {

    private final DynamoDbTable<SmoothieResultHistory> smoothieTable;

    public SmoothieResultRepository(DynamoDbEnhancedClient client, @Value("${smoothie.dynamodb.smoothie-result-table}") String table) {
        this.smoothieTable = client.table(table, TableSchema.fromBean(SmoothieResultHistory.class));
    }

    public void save(SmoothieResultHistory item) { //insert or fully replace

        smoothieTable.putItem(item);
    }

    public void delete(Long jobId) {
        smoothieTable.deleteItem(Key.builder().partitionValue(jobId).build());
    }

}
