package pipeline;

import java.util.concurrent.BlockingQueue;

public class ProcessingConsumer implements Runnable {
    private final BlockingQueue<String> inputQueue;
    private final BlockingQueue<String> outputQueue;
    private final String poisonPill;

    public ProcessingConsumer(BlockingQueue<String> inputQueue, BlockingQueue<String> outputQueue, String poisonPill) {
        this.inputQueue = inputQueue;
        this.outputQueue = outputQueue;
        this.poisonPill = poisonPill;
    }

    @Override
    public void run() {
        try {
            while (true) {
                String line = inputQueue.take(); // Blocks if the input queue is empty

                // Check for the poison pill to stop
                if (line.equals(poisonPill)) {
                    // Propagate the poison pill to the next stage (the writer) and then exit
                    outputQueue.put(poisonPill);
                    break;
                }

                // The "in-memory processing"
                String processedLine = line.toUpperCase() + " [PROCESSED]";

                outputQueue.put(processedLine); // Blocks if the output queue is full
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Processing Consumer was interrupted: " + e.getMessage());
        }
        System.out.println("Processing consumer shutting down.");
    }
}
