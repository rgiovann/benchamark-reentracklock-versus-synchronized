package com.example.pizzaria;

import java.util.Random;

public class Pizzaria {
    static volatile long lastProgress = System.currentTimeMillis();

    public static void main(String[] args) {
        BoundedBuffer balcao = new BoundedBuffer(2); // balcão com 5 espaços
        Random rnd = new Random();

        // Thread produtora (cozinheiro)
        Runnable cozinheiro =  () -> {
            for (int i = 1; i <= 10000; i++) {
                try {
                    String pizza = "Pizza #" + i;
                    System.out.println( "[" + Thread.currentThread().getName() +"] Cozinheiro preparando " + pizza);
                    Thread.sleep(rnd.nextInt(3));
                    lastProgress = System.currentTimeMillis();
                    balcao.put(pizza);
                    System.out.println("[" + Thread.currentThread().getName() +"] Cozinheiro colocou " + pizza + " no balcão");
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };

        // Thread consumidora (entregador)
        Runnable entregador =  () -> {
            for (int i = 1; i <= 10000; i++) {
                try {
                    Thread.sleep(rnd.nextInt(3));
                    lastProgress = System.currentTimeMillis();
                    Object pizza = balcao.take();
                    System.out.println("[" + Thread.currentThread().getName() +"] Entregador pegou " + pizza);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        };



        // vários cozinheiros
        for (int i = 0; i < 25; i++) {
            new Thread(cozinheiro, "Cozinheiro-" + i).start();
        }

        // vários entregadores
        for (int i = 0; i < 25; i++) {
            new Thread(entregador, "Entregador-" + i).start();
        }


    }
}