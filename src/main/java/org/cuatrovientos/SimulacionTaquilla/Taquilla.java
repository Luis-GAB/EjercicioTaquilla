package org.cuatrovientos.SimulacionTaquilla;

import java.util.Random;

public class Taquilla implements Runnable {

	private int numTaquilla;
	private ColaTaquilla colaClientes;
	
	public Taquilla(int numTaquilla, ColaTaquilla colaClientes) {
		this.setNumTaquilla(numTaquilla);
		this.colaClientes = colaClientes;
	}
	
	@Override
	public void run() {
		// TODO Auto-generated method stub
		
		Random randomNum = new Random();
		
		try {

            Integer cliente;

            while (colaClientes.isSimulacionActiva()
                    && (cliente = colaClientes.recuperarSiguienteCliente()) != null) {

            	//Tarda entre 20-30 segundos
            	int tiempoVenta = randomNum.nextInt(20000, 30001);
            	Thread.sleep(tiempoVenta);
            	
            	if (!colaClientes.isSimulacionActiva()) {
                    break;
                }
            	
                if (Cine.venderAsiento()) {
                    System.out.println("La taquilla nº" + this.numTaquilla + " ha vendido una entrada.");

                } else {
                    System.out.println("Taquilla " + numTaquilla + ": Cine completo. Cliente rechazado: " + cliente);
                }
                
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

		System.out.println("Ya no quedan entradas.");
    }

	public int getNumTaquilla() {
		return numTaquilla;
	}

	public void setNumTaquilla(int numTaquilla) {
		this.numTaquilla = numTaquilla;
	}

}
