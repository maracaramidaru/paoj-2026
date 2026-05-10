package com.pao.laboratory09.exercise3;

import java.util.Random;

public class ATMThread extends Thread {

    private CoadaTranzactii coada;

    private int atmId;

    private static int generatorId = 1;

    public ATMThread(int atmId,
                     CoadaTranzactii coada) {

        this.atmId = atmId;
        this.coada = coada;

        setName("ATM-" + atmId);
    }

    @Override
    public void run() {

        Random random = new Random();

        for (int i = 0; i < 4; i++) {

            try {

                int id;

                synchronized (ATMThread.class) {
                    id = generatorId++;
                }

                double suma =
                        100 + random.nextInt(900);

                Tranzactie t =
                        new Tranzactie(
                                id,
                                suma,
                                "2024-01-15"
                        );

                System.out.printf(
                        "[ATM-%d] trimite: Tranzactie #%d %.2f RON%n",
                        atmId,
                        t.getId(),
                        t.getSuma()
                );

                coada.adauga(t);

                Thread.sleep(50);

            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}