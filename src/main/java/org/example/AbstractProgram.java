package org.example;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class AbstractProgram implements Runnable {
    private volatile Status status = Status.UNKNOWN;
    private final Thread demonThread;
    private final Random random = new Random();
    private final List<Status> workingStatuses = Arrays.asList(Status.STOPPING, Status.RUNNING, Status.FATAL_ERROR);

    public AbstractProgram() {
        demonThread = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    TimeUnit.SECONDS.sleep(random.nextInt(3) + 1);
                    synchronized (this) {
                        Status newStatus = workingStatuses.get(random.nextInt(workingStatuses.size()));
                        setStatus(newStatus);
                        System.out.println("Поток-демон изменил состояние на: " + newStatus);
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        demonThread.setDaemon(true);
    }

    @Override
    public void run() {
        demonThread.start();
    }

    public synchronized Status getStatus() {
        return status;
    }

    public synchronized void setStatus(Status status) {
        this.status = status;
        notifyAll();
    }

    public void stopDemon() {
        demonThread.interrupt();
    }
}