# Concurrent File Processing Pipeline

This project demonstrates a concurrent file processing pipeline in Java using the producer-consumer pattern. It reads a text file, processes each line in parallel, and writes the results to an output file.

This approach is highly efficient for I/O-bound or CPU-bound tasks that can be parallelized, as it keeps the CPU busy with processing while waiting for file operations to complete.

## How to Run

1.  **Compile the source code:**
    Open a terminal in the project's root directory and run the following command to compile all the Java files into the `out` directory. The `--release 8` flag ensures compatibility with Java 8 JREs.

    ```bash
    javac -d out --release 8 src/Main.java src/pipeline/*.java
    ```

2.  **Execute the application:**
    Run the compiled application with the following command. This will start the pipeline, process `data/input.txt`, and write the results to `data/output.txt`.

    ```bash
    java -cp out Main
    ```

## Project Structure

-   **`src/Main.java`**: The main entry point of the application. It sets up and coordinates the entire pipeline, including creating threads and queues.

-   **`src/pipeline/`**: This package contains the core components of the processing pipeline.
    -   **`FileReaderProducer.java`**: Reads the input file line by line and places them into a queue for the processors.
    -   **`ProcessingConsumer.java`**: Takes lines from the queue, performs a transformation (e.g., converting to uppercase), and places the result in a second queue. Multiple instances of this run in parallel.
    -   **`FileWriterConsumer.java`**: Takes the final processed lines from the second queue and writes them to the output file.

-   **`data/`**: Contains the input and output files.
    -   **`input.txt`**: The source file to be processed.
    -   **`output.txt`**: The destination for the processed data.
