package project.datastore;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.protobuf.services.ProtoReflectionService;

public class DataStoreServer {
    public static final int PORT = 50052;

    public static void main(String[] args) throws Exception {
        Server server = Grpc.newServerBuilderForPort(PORT, InsecureServerCredentials.create()).addService(new DataStoreServiceImpl()).addService(ProtoReflectionService.newInstance()).build().start();
        System.out.println("Data store server started on port " + PORT);
        server.awaitTermination();
    }
}
