package org.example;

import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {
        AbstractProgram program = new AbstractProgram();
        Supervisor supervisor = new Supervisor(program);
        supervisor.start();

        try {
            TimeUnit.SECONDS.sleep(20);
        } catch (InterruptedException e) {
            System.out.println("Главный поток прерван во время сна");
            Thread.currentThread().interrupt();
        } finally {
            supervisor.interrupt();
            program.stopDemon();

            try {
                supervisor.join(1000);
            } catch (InterruptedException e) {
                System.out.println("Главный поток прерван при ожидании завершения супервизора");
                Thread.currentThread().interrupt();
            }
        }
    }
}
