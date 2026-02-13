package com.example.pizzaria;

public class BoundedBufferSynchronized {
    private final Object[] items;
    private int count, putIndex, takeIndex;

    public BoundedBufferSynchronized(int capacity) {
        items = new Object[capacity];
    }

    public synchronized void put(Object x) throws InterruptedException {
        while (count == items.length) {
            //System.out.println("[" + Thread.currentThread().getName() +
            //        "] Balcão CHEIO! Cozinheiro esperando...");
            wait(); // todos esperam aqui: produtores E consumidores
        }
        items[putIndex] = x;
        putIndex = (putIndex + 1) % items.length;
        count++;
        notifyAll(); // acorda TODOS
        //notify(); // acorda TODOS

    }

    public synchronized Object take() throws InterruptedException {
        while (count == 0) {
            //System.out.println("[" + Thread.currentThread().getName() +
            //        "] Balcão VAZIO! Entregador esperando...");
            wait(); // todos esperam aqui: produtores E consumidores
        }
        Object x = items[takeIndex];
        takeIndex = (takeIndex + 1) % items.length;
        count--;
        notifyAll(); // acorda TODOS
//        notify(); // acorda

        return x;
    }
}

