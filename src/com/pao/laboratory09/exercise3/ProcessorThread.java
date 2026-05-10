package com.pao.laboratory09.exercise3;

public class ProcessorThread implements Runnable {

    private CoadaTranzactii coada;

    public volatile boolean activ = true;

    public ProcessorThread(CoadaTranzactii coada) {
        this.coada = coada;
    }

    @Override
    public void run() {

        while (activ || !coada.esteGoala()) {

            try {

                Tranzactie t =
                        coada.extrage();

                if (t != null) {

                    Thread.sleep(80);

                    System.out.printf(
                            "[Processor] Factura #%d - %.2f RON | %s%n",
                            t.getId(),
                            t.getSuma(),
                            t.getData()
                    );
                }

            } catch (InterruptedException e) {
                break;
            }
        }
    }
}