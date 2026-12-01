import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Phaser;

class DynamicPhaser {

    class Task implements Runnable {
        private int taskId;
        private Phaser phase;

        Task(int taskId, Phaser phase) {
            this.taskId = taskId;
            this.phase = phase;
            registerPhaser();
        }

        private void registerPhaser() {
            phase.register();
            IO.println("Task " + taskId + " registered. Parties: " + phase.getRegisteredParties());
        }

        @Override
        public void run() {
            IO.println("Task " + taskId + " in phase: " + phase.getPhase());
            phase.arriveAndAwaitAdvance(); // awaiting others

            // segregating tasks to go to next phase
            if (taskId % 2 == 0) {
                IO.println("Task " + taskId + " is going to next phase " + phase.getPhase());
                phase.arriveAndAwaitAdvance();

                IO.println("Task " + taskId + " concluded all phases");
                phase.arriveAndDeregister(); // concludes and deregister
            } else {
                IO.println("Task " + taskId + " is being concluded and deregisted");
                phase.arriveAndDeregister(); // conclude and deregister without awaiting
            }
        }
    }

    void main() {
        usingPhaser();
    }

    void usingPhaser() {
        Phaser phaser = new Phaser(1); // 1 for principal thread

        try (ExecutorService executor = Executors.newCachedThreadPool()) {
            for (int i = 0; i < 4; i++) {
                executor.submit(new Task(i, phaser));
            }

            IO.println("Awaiting all tasks to conclude phase 0");
            phaser.arriveAndAwaitAdvance();
            IO.println("Phase 0 concluded. Parties left: " + phaser.getRegisteredParties());

            IO.println("Awaiting all tasks to conclude phase 1");
            phaser.arriveAndAwaitAdvance();
            IO.println("Phase 1 concluded. Parties left: " + phaser.getRegisteredParties());

            phaser.arriveAndAwaitAdvance(); // unregistration of principal thread
            IO.println("Phaser finished: " + phaser.isTerminated());
        }
    }
}
