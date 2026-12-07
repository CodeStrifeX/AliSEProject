package project.datastore;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.OutputData;
import project.api.ReturnStatus;

public class TestDataStoreClient {
    @Test

    public void unreachableDataStoreReturnsFail() {
        ManagedChannel channel = Grpc.newChannelBuilder("localhost:1", InsecureChannelCredentials.create()).build();
        try {
            DataStoreClient dataStore = new DataStoreClient(channel);
            Assertions.assertEquals(ReturnStatus.FAIL, dataStore.readInput(new FileInputSource("input.txt")).getStatus());
            Assertions.assertEquals(ReturnStatus.FAIL, dataStore.storeResults(new FileOutputDestination("output.txt"), new OutputData("10:[2 3 5 7];")));
        } finally {
            channel.shutdown();
        }
    }

    @Test

    public void nullInputSourceReturnsFail() {
        ManagedChannel channel = Grpc.newChannelBuilder("localhost:1", InsecureChannelCredentials.create()).build();
        try {
            DataStoreClient dataStore = new DataStoreClient(channel);
            Assertions.assertEquals(ReturnStatus.FAIL, dataStore.readInput(null).getStatus());
        } finally {
            channel.shutdown();
        }
    }
}
