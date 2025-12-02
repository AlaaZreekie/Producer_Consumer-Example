import pipeline.FileReaderProducer;
import pipeline.ProcessingConsumer;
import pipeline.FileWriterConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class Main {
    private static final int NUM_PROCESSING_CONSUMERS = 3;
    private static final String POISON_PILL = "--EOF--";
    private static final String INPUT_FILE = "data/input.txt";
    private static final String OUTPUT_FILE = "data/output.txt";

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Starting the processing pipeline...");

        // Create the two concurrent queues
        BlockingQueue<String> queue1 = new LinkedBlockingQueue<>(10); // From Producer to Processors
        BlockingQueue<String> queue2 = new LinkedBlockingQueue<>(10); // From Processors to Writer

        // 1. Create the Producer thread
        Thread producerThread = new Thread(new FileReaderProducer(queue1, INPUT_FILE, POISON_PILL, NUM_PROCESSING_CONSUMERS));

        // 2. Create the list of Processing Consumer threads
        List<Thread> processingThreads = new ArrayList<>();
        for (int i = 0; i < NUM_PROCESSING_CONSUMERS; i++) {
            Thread consumer = new Thread(new ProcessingConsumer(queue1, queue2, POISON_PILL));
            processingThreads.add(consumer);
        }

        // 3. Create the Writer thread
        Thread writerThread = new Thread(new FileWriterConsumer(queue2, OUTPUT_FILE, POISON_PILL, NUM_PROCESSING_CONSUMERS));

        // Start all threads
        producerThread.start();
        for (Thread consumer : processingThreads) {
            consumer.start();
        }
        writerThread.start();

        // Wait for all threads to complete their work
        producerThread.join();
        for (Thread consumer : processingThreads) {
            consumer.join();
        }
        writerThread.join();

        System.out.println("Pipeline finished successfully.");
    }
}
