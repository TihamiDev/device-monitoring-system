package com.iskcon.monitor.monitoring;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class PingChecker {

    private static final int TIMEOUT_MS = 3000;

    public PingResult check(String ipAddress) {

        long startTime = System.nanoTime();

        ProcessBuilder processBuilder = new ProcessBuilder(
                "ping",
                "-n", "1",
                "-w", String.valueOf(TIMEOUT_MS),
                ipAddress
        );

        processBuilder.redirectErrorStream(true);
        processBuilder.redirectOutput(ProcessBuilder.Redirect.DISCARD);

        try {
            Process process = processBuilder.start();

            boolean completed = process.waitFor(
                    TIMEOUT_MS + 1000L,
                    TimeUnit.MILLISECONDS
            );

            if (!completed) {
                process.destroyForcibly();
                return new PingResult(false, null);
            }

            long responseTime = TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - startTime
            );

            return new PingResult(
                    process.exitValue() == 0,
                    responseTime
            );

        } catch (IOException e) {
            throw new IllegalStateException("Unable to execute ping command", e);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new PingResult(false, null);
        }
    }
}