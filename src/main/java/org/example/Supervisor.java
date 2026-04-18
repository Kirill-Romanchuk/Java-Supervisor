package org.example;

public class Supervisor extends Thread {
    private final AbstractProgram program;

    public Supervisor(AbstractProgram program) {
        this.program = program;
    }

    @Override
    public void run() {
        Status previousStatus = Status.UNKNOWN;
        synchronized (program) {
            previousStatus = program.getStatus();
            System.out.println("Текущее состояние " + previousStatus);
        }

        program.run();

        while (true) {
            synchronized (program) {
                try {
                    while (program.getStatus() == previousStatus) {
                        program.wait();
                    }
                    Status status = program.getStatus();
                    System.out.println("Текущее состояние " + status);

                    if (status == Status.STOPPING) {
                        System.out.println("Перезапуск программы");
                        program.setStatus(Status.RUNNING);
                    } else if (status == Status.FATAL_ERROR) {
                        System.out.println("Критическая ошибка!");
                        program.stopDemon();
                        break;
                    }
                    previousStatus = status;
                } catch (InterruptedException e) {
                    System.out.println("Прерван InterruptedException");
                    break;
                }
            }
        }
    }
}
