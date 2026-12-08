# Software Engineering Project Starter Code

[Part 1]:

The computation my system will be running is finding all of the prime integers from the
user's given input. (ex: an input of 20 will return 2, 3, 5, 7, 11, 13, 17, and 19)

[Part 2]:
![API Diagram](APIDiagram.jpg)

[Multi-Threading]:

The multi-threaded coordinator (MultiThreadedCoordinator) uses a maximum of 4 threads, as the vast majority of modern computers are quad-core or higher. A thread can only use one core at a time, more threads than cores will not improve performance.

[Networking]:

The system will run three processes that communicate with each other with gRPC and protocol buffers

1. DataStoreServer (port 50052): reads input and writes output files.
2. UserComputeServer (port 50051): runs the MultiThreadedCoordinator and the compute engine and talks to DataStoreClient.
3. UserComputeClient: Asks the user for an input file or direct number input, an output file and a delimiter. The process will report back whether the computation succeeded or failed.

To run it, start them in that order in their own terminal. The paths are read and written by the data store so use full paths or start every process from the project folder.