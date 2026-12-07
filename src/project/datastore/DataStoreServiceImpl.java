package project.datastore;

import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import project.api.DataStorageAPI;
import project.api.DataStorageAPIImpl;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.InMemoryInputSource;
import project.api.InputData;
import project.api.InputSource;
import project.api.OutputData;
import project.api.ReturnStatus;
import project.datastore.DataStore.ReadInputRequest;
import project.datastore.DataStore.ReadInputResponse;
import project.datastore.DataStore.ResultCode;
import project.datastore.DataStore.StoreResultsRequest;
import project.datastore.DataStore.StoreResultsResponse;
import project.datastore.DataStoreServiceGrpc.DataStoreServiceImplBase;

public class DataStoreServiceImpl extends DataStoreServiceImplBase {
    private final DataStorageAPI dataStorage = new DataStorageAPIImpl();

    @Override
    public void readInput(ReadInputRequest request, StreamObserver<ReadInputResponse> responseObserver) {
        ReadInputResponse response;
        try {
            InputSource inputSource;
            if (request.hasFilePath()) {
                inputSource = new FileInputSource(request.getFilePath());
            } else {
                inputSource = new InMemoryInputSource(new ArrayList<>(request.getNumbersList()));
            }
            InputData input = dataStorage.readInput(inputSource);
            response = ReadInputResponse.newBuilder().addAllNumbers(input.getNumbers()).setResultCode(toResultCode(input.getStatus())).build();
        } catch (Exception e) {
            e.printStackTrace();
            response = ReadInputResponse.newBuilder().setResultCode(ResultCode.FAIL).build();
        }
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void storeResults(StoreResultsRequest request, StreamObserver<StoreResultsResponse> responseObserver) {
        StoreResultsResponse response;
        try {
            ReturnStatus status = dataStorage.storeResults(new FileOutputDestination(request.getFilePath()), new OutputData(request.getResults()));
            response = StoreResultsResponse.newBuilder().setResultCode(toResultCode(status)).build();
        } catch (Exception e) {
            e.printStackTrace();
            response = StoreResultsResponse.newBuilder().setResultCode(ResultCode.FAIL).build();
        }
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private ResultCode toResultCode(ReturnStatus status) {
        if (status == ReturnStatus.PASS) {
            return ResultCode.PASS;
        }
        return ResultCode.FAIL;
    }
}