package project.api;
import java.util.List;

public abstract class AbstractCoordinator {
    private final DataStorageAPI dataStorageAPI;
    private final ComputeEngineAPI computeEngineAPI;

    protected AbstractCoordinator(DataStorageAPI dataStorageAPI, ComputeEngineAPI computeEngineAPI) {
        this.dataStorageAPI = dataStorageAPI;
        this.computeEngineAPI = computeEngineAPI;
    }

    public ReturnStatus userComputation(ComputationRequest request) {
        // delimiters do not need validation because any character can be used as a delimiter
        if (request == null || request.getInputSource() == null || request.getOutputDestination() == null) {
            return ReturnStatus.FAIL;
        }
        try {
            InputData input = dataStorageAPI.readInput(request.getInputSource());
            if (input.getStatus() == ReturnStatus.FAIL) {
                return ReturnStatus.FAIL;
            }
            List<ReturnComputation> results = computeAll(input.getNumbers());
            String output = formatResults(input.getNumbers(), results, request.getDelimiter());
            ReturnStatus storeStatus = dataStorageAPI.storeResults(request.getOutputDestination(), new OutputData(output));
            if (storeStatus == ReturnStatus.FAIL) {
                return ReturnStatus.FAIL;
            }
            return ReturnStatus.PASS;
        } catch (Exception e) {
            e.printStackTrace();
            return ReturnStatus.FAIL;
        }
    }
    protected abstract List<ReturnComputation> computeAll(List<Integer> numbers) throws Exception;
    protected ComputeEngineAPI getComputeEngineAPI() {
        return computeEngineAPI;
    }
    
    private String formatResults(List<Integer> numbers, List<ReturnComputation> results, char delimiter) {
        String output = "";
        for (int i = 0; i < numbers.size(); i++) {
            output += numbers.get(i) + ":" + results.get(i).getPrimes().toString().replace(", ", " ") + delimiter;
        }
        return output;
    }
}
