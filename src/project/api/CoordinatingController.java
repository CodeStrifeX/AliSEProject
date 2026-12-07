package project.api;

import java.util.ArrayList;
import java.util.List;

public class CoordinatingController extends AbstractCoordinator implements UserComputeAPI {
    public CoordinatingController(DataStorageAPI dataStorageAPI, ComputeEngineAPI computeEngineAPI) {
        super(dataStorageAPI, computeEngineAPI);
    }

    @Override
    protected List<ReturnComputation> computeAll(List<Integer> numbers) {
        List<ReturnComputation> results = new ArrayList<>();
        for (int number : numbers) {
            results.add(getComputeEngineAPI().searchPrimes(new SendComputation(number)));
        }
        return results;
    }
}