package pipeline;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.concurrent.BlockingQueue;

public class FileWriterConsumer implements Runnable {
    private final BlockingQueue<String> queue;
    private final String filePath;
    private final String poisonPill;
    private final int consumerCount;

    public FileWriterConsumer(BlockingQueue<String> queue, String filePath, String poisonPill, int consumerCount) {
        this.queue = queue;
        this.filePath = filePath;
        this.poisonPill = poisonPill;
        this.consumerCount = consumerCount;
    }

    @Override
    public void run() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            int pillsReceived = 0;
            while (pillsReceived < consumerCount) {
                String line = queue.take(); // Blocks if the queue is empty

                // This is the final stage, so when we see the pill, we just stop.
                if (line.equals(poisonPill)) {
                    pillsReceived++;
                    continue; // Continue to consume all pills
                }

                writer.write(line);
                writer.newLine();
            }
            System.out.println("Writer: Finished writing to file.");
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Writer was interrupted: " + e.getMessage());
        }
    }
}
