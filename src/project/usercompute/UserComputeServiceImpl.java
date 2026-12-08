package project.usercompute;

import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import project.api.ComputationRequest;
import project.api.FileInputSource;
import project.api.FileOutputDestination;
import project.api.InMemoryInputSource;
import project.api.InputSource;
import project.api.OutputDestination;
import project.api.ReturnStatus;
import project.api.UserComputeAPI;
import project.usercompute.UserCompute.ResultCode;
import project.usercompute.UserCompute.UserComputeRequest;
import project.usercompute.UserCompute.UserComputeResponse;
import project.usercompute.UserComputeServiceGrpc.UserComputeServiceImplBase;

public class UserComputeServiceImpl extends UserComputeServiceImplBase {
    private final UserComputeAPI coordinator;

    public UserComputeServiceImpl(UserComputeAPI coordinator) {
        this.coordinator = coordinator;
    }

    @Override
    public void userComputation(UserComputeRequest request, StreamObserver<UserComputeResponse> responseObserver) {
        ResultCode resultCode;
        try {
            InputSource inputSource;
            if (request.hasInputFile()) {
                inputSource = new FileInputSource(request.getInputFile());
            } else {
                inputSource = new InMemoryInputSource(new ArrayList<>(request.getNumbersList()));
            }
            OutputDestination outputDestination = new FileOutputDestination(request.getOutputFile());
            ComputationRequest computationRequest;
            if (request.hasDelimiter() && !request.getDelimiter().isEmpty()) {
                computationRequest = new ComputationRequest(inputSource, outputDestination, request.getDelimiter().charAt(0));
            } else {
                computationRequest = new ComputationRequest(inputSource, outputDestination);
            }
            ReturnStatus status = coordinator.userComputation(computationRequest);
            if (status == ReturnStatus.PASS) {
                resultCode = ResultCode.PASS;
            } else {
                resultCode = ResultCode.FAIL;
            }
        } catch (Exception e) {
            e.printStackTrace();
            resultCode = ResultCode.FAIL;
        }
        UserComputeResponse response = UserComputeResponse.newBuilder().setResultCode(resultCode).build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
