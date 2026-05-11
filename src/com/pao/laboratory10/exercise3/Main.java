package com.pao.laboratory10.exercise3;

import java.util.*;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {

        List<Tranzactie> tranzactii =
                Arrays.asList(

                        new Tranzactie(
                                1,
                                1500,
                                "2024-01-10",
                                TipTranzactie.CREDIT,
                                "CONT_A"
                        ),

                        new Tranzactie(
                                2,
                                500,
                                "2024-01-15",
                                TipTranzactie.DEBIT,
                                "CONT_B"
                        ),

                        new Tranzactie(
                                3,
                                800,
                                "2024-02-01",
                                TipTranzactie.CREDIT,
                                "CONT_A"
                        ),

                        new Tranzactie(
                                4,
                                1200,
                                "2024-02-11",
                                TipTranzactie.DEBIT,
                                "CONT_C"
                        ),

                        new Tranzactie(
                                5,
                                300,
                                "2024-03-05",
                                TipTranzactie.CREDIT,
                                "CONT_D"
                        ),

                        new Tranzactie(
                                6,
                                950,
                                "2024-03-15",
                                TipTranzactie.DEBIT,
                                "CONT_A"
                        ),

                        new Tranzactie(
                                7,
                                400,
                                "2024-01-20",
                                TipTranzactie.CREDIT,
                                "CONT_B"
                        ),

                        new Tranzactie(
                                8,
                                2000,
                                "2024-02-25",
                                TipTranzactie.CREDIT,
                                "CONT_E"
                        ),

                        new Tranzactie(
                                9,
                                100,
                                "2024-03-18",
                                TipTranzactie.DEBIT,
                                "CONT_C"
                        ),

                        new Tranzactie(
                                10,
                                700,
                                "2024-01-28",
                                TipTranzactie.CREDIT,
                                "CONT_F"
                        )
                );

        System.out.println(
                "=== TRANZACTII CREDIT ==="
        );

        tranzactii.stream()
                .filter(t ->
                        t.getTip()
                                == TipTranzactie.CREDIT)
                .forEach(System.out::println);

        System.out.println();

        System.out.println(
                "=== TOTAL PROCESAT ==="
        );

        double total =
                tranzactii.stream()
                        .mapToDouble(
                                Tranzactie::getSuma
                        )
                        .sum();

        System.out.printf(
                "Total procesat: %.2f RON%n",
                total
        );

        System.out.println();

        System.out.println(
                "=== RAPORT LUNAR ==="
        );

        Map<String, Double> raport =
                tranzactii.stream()
                        .collect(
                                Collectors.groupingBy(
                                        t -> t.getData()
                                                .substring(0, 7),
                                        TreeMap::new,
                                        Collectors.summingDouble(
                                                Tranzactie::getSuma
                                        )
                                )
                        );

        raport.forEach(
                (luna, suma) ->
                        System.out.printf(
                                "%s: %.2f RON%n",
                                luna,
                                suma
                        )
        );

        System.out.println();

        System.out.println(
                "=== TOP 3 TRANZACTII ==="
        );

        tranzactii.stream()
                .sorted(
                        Comparator.comparingDouble(
                                Tranzactie::getSuma
                        ).reversed()
                )
                .limit(3)
                .forEach(System.out::println);

        System.out.println();

        System.out.println(
                "=== CONTURI SURSA UNICE ==="
        );

        List<String> conturi =
                tranzactii.stream()
                        .map(
                                Tranzactie::getContSursa
                        )
                        .distinct()
                        .collect(Collectors.toList());

        System.out.println(
                "Conturi sursa unice: "
                        + conturi
        );

        System.out.println();

        System.out.println(
                "=== SUMA MEDIE ==="
        );

        double medie =
                tranzactii.stream()
                        .mapToDouble(
                                Tranzactie::getSuma
                        )
                        .average()
                        .orElse(0.0);

        System.out.printf(
                "Suma medie: %.2f RON%n",
                medie
        );

        System.out.println();

        System.out.println(
                "=== EXTRASE DE CONT ==="
        );

        Map<String, List<Tranzactie>> extrase =
                tranzactii.stream()
                        .collect(
                                Collectors.groupingBy(
                                        t -> t.getData()
                                                .substring(0, 7),
                                        TreeMap::new,
                                        Collectors.toList()
                                )
                        );

        extrase.forEach((luna, lista) -> {

            double suma =
                    lista.stream()
                            .mapToDouble(
                                    Tranzactie::getSuma
                            )
                            .sum();

            System.out.printf(
                    "EXTRAS DE CONT - %s: %d tranzactii, total: %.2f RON%n",
                    luna,
                    lista.size(),
                    suma
            );
        });
    }
}