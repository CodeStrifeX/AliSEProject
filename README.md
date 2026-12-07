# Software Engineering Project Starter Code

[Part 1]:

The computation my system will be running is finding all of the prime integers from the
user's given input. (ex: an input of 20 will return 2, 3, 5, 7, 11, 13, 17, and 19)

[Part 2]:
![API Diagram](APIDiagram.jpg)

[Multi-Threading]:

The multi-threaded coordinator (MultiThreadedCoordinator) uses a maximum of 4 threads, as the vast majority of modern computers are quad-core or higher. A thread can only use one core at a time, more threads than cores will not improve performance.