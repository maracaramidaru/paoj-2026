package com.pao.laboratory09.exercise1;

import java.io.*;
import java.util.*;

public class Main {
    private static final String OUTPUT_FILE = "output/lab09_ex1.ser";

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        int n = Integer.parseInt(scanner.nextLine());

        List<Tranzactie> tranzactii = new ArrayList<>();

        for (int i = 0; i < n; i++) {

            int id = scanner.nextInt();
            double suma = scanner.nextDouble();
            String data = scanner.next();
            String contSursa = scanner.next();
            String contDestinatie = scanner.next();
            TipTranzactie tip = TipTranzactie.valueOf(scanner.next());

            Tranzactie t = new Tranzactie(
                    id,
                    suma,
                    data,
                    contSursa,
                    contDestinatie,
                    tip
            );

            t.note = "procesat";

            tranzactii.add(t);
        }

        File folder = new File("output");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        try (ObjectOutputStream out =
                     new ObjectOutputStream(
                             new FileOutputStream(OUTPUT_FILE))) {

            out.writeObject(tranzactii);
        }

        List<Tranzactie> listaDeserializata;

        try (ObjectInputStream in =
                     new ObjectInputStream(
                             new FileInputStream(OUTPUT_FILE))) {

            listaDeserializata =
                    (List<Tranzactie>) in.readObject();
        }

        scanner.nextLine();

        while (scanner.hasNextLine()) {

            String comanda = scanner.nextLine();

            if (comanda.equals("LIST")) {

                for (Tranzactie t : listaDeserializata) {
                    System.out.println(t);
                }

            } else if (comanda.startsWith("FILTER")) {

                String prefix = comanda.split(" ")[1];

                boolean gasit = false;

                for (Tranzactie t : listaDeserializata) {

                    if (t.getData().startsWith(prefix)) {
                        System.out.println(t);
                        gasit = true;
                    }
                }

                if (!gasit) {
                    System.out.println("Niciun rezultat.");
                }

            } else if (comanda.startsWith("NOTE")) {

                int id = Integer.parseInt(comanda.split(" ")[1]);

                boolean gasit = false;

                for (Tranzactie t : listaDeserializata) {

                    if (t.getId() == id) {

                        System.out.println(
                                "NOTE[" + id + "]: " + t.getNote()
                        );

                        gasit = true;
                        break;
                    }
                }

                if (!gasit) {
                    System.out.println(
                            "NOTE[" + id + "]: not found"
                    );
                }
            }
        }

        scanner.close();
    }
}