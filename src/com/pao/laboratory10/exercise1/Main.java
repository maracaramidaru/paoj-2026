package com.pao.laboratory10.exercise1;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        LinkedList<Tranzactie> coada =
                new LinkedList<>();

        while (scanner.hasNextLine()) {

            String line = scanner.nextLine();

            if (line.isEmpty()) {
                continue;
            }

            String[] parts = line.split(" ");

            String command = parts[0];

            switch (command) {

                case "ENQUEUE": {

                    int id =
                            Integer.parseInt(parts[1]);

                    double suma =
                            Double.parseDouble(parts[2]);

                    String data = parts[3];

                    TipTranzactie tip =
                            TipTranzactie.valueOf(parts[4]);

                    coada.addLast(
                            new Tranzactie(
                                    id,
                                    suma,
                                    data,
                                    tip
                            )
                    );

                    break;
                }

                case "PUSH": {

                    int id =
                            Integer.parseInt(parts[1]);

                    double suma =
                            Double.parseDouble(parts[2]);

                    String data = parts[3];

                    TipTranzactie tip =
                            TipTranzactie.valueOf(parts[4]);

                    coada.addFirst(
                            new Tranzactie(
                                    id,
                                    suma,
                                    data,
                                    tip
                            )
                    );

                    break;
                }

                case "DEQUEUE": {

                    if (coada.isEmpty()) {

                        System.out.println(
                                "Coada goala."
                        );

                    } else {

                        Tranzactie t =
                                coada.removeFirst();

                        System.out.println(
                                "Procesat: " + t
                        );
                    }

                    break;
                }

                case "POP": {

                    if (coada.isEmpty()) {

                        System.out.println(
                                "Coada goala."
                        );

                    } else {

                        Tranzactie t =
                                coada.removeFirst();

                        System.out.println(
                                "Extras: " + t
                        );
                    }

                    break;
                }

                case "REMOVE_DEBIT": {

                    Iterator<Tranzactie> itr =
                            coada.iterator();

                    int count = 0;

                    while (itr.hasNext()) {

                        Tranzactie t = itr.next();

                        if (t.getTip()
                                == TipTranzactie.DEBIT) {

                            itr.remove();

                            count++;
                        }
                    }

                    System.out.println(
                            "Eliminat "
                                    + count
                                    + " tranzactii DEBIT."
                    );

                    break;
                }

                case "REMOVE_BELOW": {

                    double threshold =
                            Double.parseDouble(parts[1]);

                    Iterator<Tranzactie> itr =
                            coada.iterator();

                    int count = 0;

                    while (itr.hasNext()) {

                        Tranzactie t = itr.next();

                        if (t.getSuma() < threshold) {

                            itr.remove();

                            count++;
                        }
                    }

                    System.out.printf(
                            "Eliminat %d tranzactii sub %.2f RON.%n",
                            count,
                            threshold
                    );

                    break;
                }

                case "PRINT": {

                    for (Tranzactie t : coada) {
                        System.out.println(t);
                    }

                    break;
                }

                case "SIZE": {

                    System.out.println(
                            "Dimensiune coada: "
                                    + coada.size()
                    );

                    break;
                }
            }
        }

        scanner.close();
    }
}