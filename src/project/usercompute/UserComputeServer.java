package project.usercompute;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.InsecureServerCredentials;
import io.grpc.ManagedChannel;
import io.grpc.Server;
import io.grpc.protobuf.services.ProtoReflectionService;
import project.api.ComputeEngineAPIImpl;
import project.api.MultiThreadedCoordinator;
import project.api.UserComputeAPI;
import project.datastore.DataStoreClient;
import project.datastore.DataStoreServer;


public class UserComputeServer {
    public static final int PORT = 50051;

    public static void main(String[] args) throws Exception {
        ManagedChannel dataStoreChannel = Grpc.newChannelBuilder("localhost:" + DataStoreServer.PORT, InsecureChannelCredentials.create()).build();
        try {
            UserComputeAPI coordinator = new MultiThreadedCoordinator(new DataStoreClient(dataStoreChannel), new ComputeEngineAPIImpl());
            Server server = Grpc.newServerBuilderForPort(PORT, InsecureServerCredentials.create()).addService(new UserComputeServiceImpl(coordinator)).addService(ProtoReflectionService.newInstance()).build().start();
            System.out.println("Compute server started on port " + PORT);
            server.awaitTermination();
        } finally {
            dataStoreChannel.shutdown();
        }
    }
}
