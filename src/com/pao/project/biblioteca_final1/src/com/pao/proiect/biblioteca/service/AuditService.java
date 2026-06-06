package com.pao.project.biblioteca_final1.src.com.pao.proiect.biblioteca.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantLock;

public class AuditService {

    private static final String AUDIT_FILE = "audit.csv";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private static AuditService instance;
    private final ReentrantLock lock = new ReentrantLock();

    private AuditService() {

        java.io.File f = new java.io.File(AUDIT_FILE);
        if (!f.exists() || f.length() == 0) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
                pw.println("nume_actiune,timestamp");
            } catch (IOException e) {
                System.err.println("[AUDIT] Nu s-a putut crea fisierul audit.csv: " + e.getMessage());
            }
        }
    }

    public static AuditService getInstance() {
        if (instance == null) {
            synchronized (AuditService.class) {
                if (instance == null) {
                    instance = new AuditService();
                }
            }
        }
        return instance;
    }

    public void log(String actionName) {
        lock.lock();
        try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
            String timestamp = LocalDateTime.now().format(FORMATTER);
            pw.println(actionName + "," + timestamp);
        } catch (IOException e) {
            System.err.println("[AUDIT] Eroare scriere audit: " + e.getMessage());
        } finally {
            lock.unlock();
        }
    }
}
