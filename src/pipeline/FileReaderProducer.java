package pipeline;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.concurrent.BlockingQueue;

public class FileReaderProducer implements Runnable {
    private final BlockingQueue<String> queue;
    private final String filePath;
    private final String poisonPill;
    private final int consumerCount;

    public FileReaderProducer(BlockingQueue<String> queue, String filePath, String poisonPill, int consumerCount) {
        this.queue = queue;
        this.filePath = filePath;
        this.poisonPill = poisonPill;
        this.consumerCount = consumerCount;
    }

    @Override
    public void run() {
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                queue.put(line); // Blocks if the queue is full
            }
            // After finishing the file, we must signal the consumers to stop.
            // We send one "poison pill" for each consumer.
            for (int i = 0; i < consumerCount; i++) {
                queue.put(poisonPill);
            }
            System.out.println("Producer: Finished reading file.");
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Producer was interrupted: " + e.getMessage());
        }
    }
}
