package project.datastore;

import io.grpc.Channel;
import java.util.ArrayList;
import java.util.List;
import project.api.DataStorageAPI;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.InMemoryInputSource;
import project.api.InputData;
import project.api.InputSource;
import project.api.OutputData;
import project.api.OutputDestination;
import project.api.ReturnStatus;
import project.datastore.DataStore.ReadInputRequest;
import project.datastore.DataStore.ReadInputResponse;
import project.datastore.DataStore.ResultCode;
import project.datastore.DataStore.StoreResultsRequest;
import project.datastore.DataStore.StoreResultsResponse;
import project.datastore.DataStoreServiceGrpc.DataStoreServiceBlockingStub;


public class DataStoreClient implements DataStorageAPI {
    private final DataStoreServiceBlockingStub blockingStub;

    public DataStoreClient(Channel channel) {
        blockingStub = DataStoreServiceGrpc.newBlockingStub(channel);
    }

    @Override
    public InputData readInput(InputSource inputSource) {
        try {
            ReadInputRequest.Builder request = ReadInputRequest.newBuilder();
            if (inputSource instanceof FileInputSource) {
                request.setFilePath(((FileInputSource) inputSource).getFilePath());
            } else if (inputSource instanceof InMemoryInputSource) {
                request.addAllNumbers(((InMemoryInputSource) inputSource).getNumbers());
            } else {
                return new InputData(List.of(), ReturnStatus.FAIL);
            }
            ReadInputResponse response = blockingStub.readInput(request.build());
            if (response.getResultCode() != ResultCode.PASS) {
                return new InputData(List.of(), ReturnStatus.FAIL);
            }
            return new InputData(new ArrayList<>(response.getNumbersList()));
        } catch (Exception e) {
            e.printStackTrace();
            return new InputData(List.of(), ReturnStatus.FAIL);
        }
    }

    @Override
    public ReturnStatus storeResults(OutputDestination destination, OutputData data) {
        if (!(destination instanceof FileOutputDestination) || data == null || data.getResults() == null) {
            return ReturnStatus.FAIL;
        }
        try {
            StoreResultsRequest request = StoreResultsRequest.newBuilder().setFilePath(((FileOutputDestination) destination).getFilePath()).setResults(data.getResults()).build();
            StoreResultsResponse response = blockingStub.storeResults(request);
            if (response.getResultCode() != ResultCode.PASS) {
                return ReturnStatus.FAIL;
            }
            return ReturnStatus.PASS;
        } catch (Exception e) {
            e.printStackTrace();
            return ReturnStatus.FAIL;
        }
    }
}
