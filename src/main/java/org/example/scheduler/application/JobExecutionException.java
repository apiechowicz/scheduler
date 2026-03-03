package org.example.scheduler.application;

public class JobExecutionException extends RuntimeException{
    public JobExecutionException(String message) {
        super(message);
    }
}
