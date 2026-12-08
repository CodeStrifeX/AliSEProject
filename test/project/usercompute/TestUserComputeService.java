package project.usercompute;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;
import io.grpc.stub.StreamObserver;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import project.api.ComputationRequest;
import project.api.ReturnStatus;
import project.api.UserComputeAPI;
import project.usercompute.UserCompute.ResultCode;
import project.usercompute.UserCompute.UserComputeRequest;
import project.usercompute.UserCompute.UserComputeResponse;

public class TestUserComputeService {
    @Test

    public void passStatusIsSentToUser() {
        Assertions.assertEquals(ResultCode.PASS, sendRequest(ReturnStatus.PASS));
    }

    @Test

    public void failStatusIsSentToUser() {
        Assertions.assertEquals(ResultCode.FAIL, sendRequest(ReturnStatus.FAIL));
    }

    private ResultCode sendRequest(ReturnStatus coordinatorStatus) {
        UserComputeAPI mockCoordinator = Mockito.mock(UserComputeAPI.class);
        when(mockCoordinator.userComputation(any(ComputationRequest.class))).thenReturn(coordinatorStatus);
        UserComputeServiceImpl service = new UserComputeServiceImpl(mockCoordinator);

        List<UserComputeResponse> responses = new ArrayList<>();
        StreamObserver<UserComputeResponse> responseObserver = new StreamObserver<>() {
            @Override
            public void onNext(UserComputeResponse response) {
                responses.add(response);
            }

            @Override
            public void onError(Throwable t) {
                Assertions.fail("onError should not be used for normal errors.");
            }

            @Override
            public void onCompleted() {
                //nothing! response already saved in onNext
            }
        };

        UserComputeRequest request = UserComputeRequest.newBuilder().addNumbers(10).setOutputFile("output.txt").build();
        service.userComputation(request, responseObserver);
        Assertions.assertEquals(1, responses.size());
        return responses.get(0).getResultCode();
    }
}