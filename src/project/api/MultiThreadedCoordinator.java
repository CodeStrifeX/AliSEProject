package project.api;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MultiThreadedCoordinator extends AbstractCoordinator implements UserComputeAPI {
    private static final int MAX_THREADS = 4;

    public MultiThreadedCoordinator(DataStorageAPI dataStorageAPI, ComputeEngineAPI computeEngineAPI) {
        super(dataStorageAPI, computeEngineAPI);
    }

    @Override
    protected List<ReturnComputation> computeAll(List<Integer> numbers) throws Exception {
        ExecutorService threadPool = Executors.newFixedThreadPool(MAX_THREADS);
        try {
            List<Future<ReturnComputation>> futures = new ArrayList<>();
            for (int number : numbers) {
                Callable<ReturnComputation> task = () -> getComputeEngineAPI().searchPrimes(new SendComputation(number));
                futures.add(threadPool.submit(task));
            }
            List<ReturnComputation> results = new ArrayList<>();
            for (Future<ReturnComputation> future : futures) {
                results.add(future.get());
            }
            return results;
        } finally {
            threadPool.shutdown();
        }
    }
}
