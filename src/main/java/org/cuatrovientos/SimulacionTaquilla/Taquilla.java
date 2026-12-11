package org.cuatrovientos.SimulacionTaquilla;

import java.util.Random;

public class Taquilla implements Runnable {

	private int numTaquilla;
	
	public Taquilla(int numTaquilla) {
		this.setNumTaquilla(numTaquilla);
	}
	
	@Override
	public void run() {
		// TODO Auto-generated method stub
		
		Random randomNum = new Random();
		
		while (Cine.venderAsiento()) {

            int tiempoVenta = randomNum.nextInt(20000, 30001);

            try {
            	//Tarda entre 20-30 segundos
                Thread.sleep(tiempoVenta);
                System.out.println("La taquilla nº" + this.numTaquilla + " ha vendido una entrada.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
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
