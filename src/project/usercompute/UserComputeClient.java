package project.usercompute;

import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;
import io.grpc.ManagedChannel;
import java.util.Scanner;
import project.usercompute.UserCompute.ResultCode;
import project.usercompute.UserCompute.UserComputeRequest;
import project.usercompute.UserCompute.UserComputeResponse;
import project.usercompute.UserComputeServiceGrpc.UserComputeServiceBlockingStub;

public class UserComputeClient {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner (System.in);
        UserComputeRequest.Builder request = UserComputeRequest.newBuilder();
        System.out.print("Type 1 to use an input file, or 2 to type in numbers: ");
        String choice = scanner.nextLine().trim();
        if (choice.equals("1")) {
            System.out.print("Input file path: ");
            request.setInputFile(scanner.nextLine().trim());
        } else if (choice.equals("2")) {
            System.out.print("Numbers separated by commas (ex: 10,25,7): ");
            try {
                for (String number : scanner.nextLine().split(",")) {
                    if (!number.isBlank()) {
                        request.addNumbers(Integer.parseInt(number.trim()));
                    }
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number: " + e.getMessage());
                return;
            }
        } else {
            System.out.println("Invalid choice, please type 1 or 2.");
            return;
        }

        System.out.print("Output file path: ");
        request.setOutputFile(scanner.nextLine().trim());
        System.out.print("Delimiter (one character, or press Enter for the default ';'): ");
        String delimiter = scanner.nextLine();
        if (!delimiter.isEmpty()) {
            request.setDelimiter(delimiter);
        }

        ManagedChannel channel = Grpc.newChannelBuilder("localhost:" + UserComputeServer.PORT, InsecureChannelCredentials.create()).build();
        try {
            UserComputeServiceBlockingStub blockingStub = UserComputeServiceGrpc.newBlockingStub(channel);
            UserComputeResponse response = blockingStub.userComputation(request.build());
            if (response.getResultCode() == ResultCode.PASS) {
                System.out.println("Computation success! Results written to: " + request.getOutputFile());
            } else {
                System.out.println("Computation failed! Check the input and output file paths and try again.");
            }
        } catch (Exception e) {
            System.out.println("Could not reach the compute server: " + e.getMessage());
        } finally {
            channel.shutdown();
        }
    }
}
