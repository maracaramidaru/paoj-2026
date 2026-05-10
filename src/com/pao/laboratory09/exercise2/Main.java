package com.pao.laboratory09.exercise2;

import com.pao.laboratory09.exercise1.TipTranzactie;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;

public class Main {

    private static final String OUTPUT_FILE = "output/lab09_ex2.bin";
    private static final int RECORD_SIZE = 32;

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        int n = Integer.parseInt(scanner.nextLine());

        File folder = new File("output");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        try (DataOutputStream out =
                     new DataOutputStream(
                             new FileOutputStream(OUTPUT_FILE))) {

            for (int i = 0; i < n; i++) {

                int id = scanner.nextInt();
                double suma = scanner.nextDouble();
                String data = scanner.next();
                TipTranzactie tip =
                        TipTranzactie.valueOf(scanner.next());

                out.write(
                        ByteBuffer.allocate(4)
                                .order(ByteOrder.LITTLE_ENDIAN)
                                .putInt(id)
                                .array()
                );

                out.write(
                        ByteBuffer.allocate(8)
                                .order(ByteOrder.LITTLE_ENDIAN)
                                .putDouble(suma)
                                .array()
                );

                byte[] dataBytes = data.getBytes();

                out.write(dataBytes);

                for (int j = dataBytes.length; j < 10; j++) {
                    out.writeByte(' ');
                }

                if (tip == TipTranzactie.CREDIT) {
                    out.writeByte(0);
                } else {
                    out.writeByte(1);
                }

                out.writeByte(0);

                for (int j = 0; j < 8; j++) {
                    out.writeByte(0);
                }
            }
        }

        scanner.nextLine();

        while (scanner.hasNextLine()) {

            String command = scanner.nextLine();

            if (command.startsWith("READ")) {

                int idx =
                        Integer.parseInt(command.split(" ")[1]);

                printRecord(idx);

            } else if (command.startsWith("UPDATE")) {

                String[] parts = command.split(" ");

                int idx = Integer.parseInt(parts[1]);
                String status = parts[2];

                byte statusByte = getStatusByte(status);

                try (RandomAccessFile raf =
                             new RandomAccessFile(
                                     OUTPUT_FILE, "rw")) {

                    raf.seek(idx * RECORD_SIZE + 23);

                    raf.writeByte(statusByte);
                }

                System.out.println(
                        "Updated [" + idx + "]: " + status
                );

            } else if (command.equals("PRINT_ALL")) {

                for (int i = 0; i < n; i++) {
                    printRecord(i);
                }
            }
        }

        scanner.close();
    }

    private static byte getStatusByte(String status) {

        switch (status) {

            case "PROCESSED":
                return 1;

            case "REJECTED":
                return 2;

            default:
                return 0;
        }
    }

    private static String getStatusName(byte status) {

        switch (status) {

            case 1:
                return "PROCESSED";

            case 2:
                return "REJECTED";

            default:
                return "PENDING";
        }
    }

    private static void printRecord(int idx)
            throws IOException {

        try (RandomAccessFile raf =
                     new RandomAccessFile(
                             OUTPUT_FILE, "r")) {

            raf.seek(idx * RECORD_SIZE);

            byte[] intBytes = new byte[4];
            raf.readFully(intBytes);

            int id =
                    ByteBuffer.wrap(intBytes)
                            .order(ByteOrder.LITTLE_ENDIAN)
                            .getInt();

            byte[] doubleBytes = new byte[8];
            raf.readFully(doubleBytes);

            double suma =
                    ByteBuffer.wrap(doubleBytes)
                            .order(ByteOrder.LITTLE_ENDIAN)
                            .getDouble();

            byte[] dataBytes = new byte[10];
            raf.readFully(dataBytes);

            String data =
                    new String(dataBytes).trim();

            byte tipByte = raf.readByte();

            TipTranzactie tip;

            if (tipByte == 0) {
                tip = TipTranzactie.CREDIT;
            } else {
                tip = TipTranzactie.DEBIT;
            }

            byte statusByte = raf.readByte();

            System.out.printf(
                    "[%d] id=%d data=%s tip=%s suma=%.2f RON status=%s%n",
                    idx,
                    id,
                    data,
                    tip,
                    suma,
                    getStatusName(statusByte)
            );
        }
    }
}