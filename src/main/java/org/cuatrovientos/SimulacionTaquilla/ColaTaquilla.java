package org.cuatrovientos.SimulacionTaquilla;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class ColaTaquilla implements Runnable {
	
	private List<Integer> clientesRecibidos;
    private List<Integer> clientesCola;
    private List<Integer> clientesAtendidos;

    private Semaphore semaforoCola = new Semaphore(1);
    private Semaphore clientesDisponibles = new Semaphore(0);
    private int numTaquillas;
    private volatile boolean simulacionActiva = true;

    private boolean cerrada = false;

    public ColaTaquilla(int numTaquillas) {
    	this.numTaquillas = numTaquillas;
        clientesRecibidos = new ArrayList<>();
        clientesCola = new ArrayList<>();
        clientesAtendidos = new ArrayList<>();
    }
    
    @Override
	public void run() {
		// TODO Auto-generated method stub
		int numeroCliente = 1;
		Random randomNum = new Random();

        try {
        	//Cambiar a 31, puse 10 de prueba
            for (int min = 0; min < 10; min++) {

                int cantidad = randomNum.nextInt(10, 14);

                for (int i = 0; i < cantidad; i++) {
                    agregarCliente(numeroCliente);
                    numeroCliente++;
                }

                //Cambiar a 30
                if (min < 9) {
                    Thread.sleep(60_000);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } finally {
        	cancelarSimulacion();
        	//cerrar(numTaquillas);
            System.out.println("Han terminado los 30 minutos.");
        }
    }

    public void agregarCliente(int cliente) throws InterruptedException {

    	semaforoCola.acquire();
        try {
            if (cerrada) {
                return;
            }
            clientesRecibidos.add(cliente);
            clientesCola.add(cliente);

        } finally {
        	semaforoCola.release();
        }
        clientesDisponibles.release();
    }

    public Integer recuperarSiguienteCliente() throws InterruptedException {

        clientesDisponibles.acquire();
        semaforoCola.acquire();

        try {
            if (!simulacionActiva) {
                return null;
            }

            if (clientesCola.isEmpty()) {
                return null;
            }

            Integer cliente = clientesCola.remove(0);
            clientesAtendidos.add(cliente);
            return cliente;

        } finally {
            semaforoCola.release();
        }
    }

    public void cerrar(int numeroTaquillas) {

    	semaforoCola.acquireUninterruptibly();
        try {
            if (!cerrada) {
                cerrada = true;
                clientesDisponibles.release(numeroTaquillas);
            }
        } finally {
        	semaforoCola.release();
        }
    }

    @Override
    public String toString() {
        return "Recibidos: " + clientesRecibidos.size()
                + " | En cola: " + clientesCola.size()
                + " | Atendidos: " + clientesAtendidos.size();
    }
    
    public String clientesAtendidos() {
    	return "Han entrado a ver la peli " + clientesAtendidos.size() + " personas.";
    }
    
    public boolean isSimulacionActiva() {
        return simulacionActiva;
    }

    public void cancelarSimulacion() {
        simulacionActiva = false;
        cerrar(numTaquillas);
    }

}
