package org.cuatrovientos.SimulacionTaquilla;

public class Taquilla implements Runnable {

	private int numTaquilla;
	
	public Taquilla(int numTaquilla) {
		this.setNumTaquilla(numTaquilla);
	}
	
	@Override
	public void run() {
		// TODO Auto-generated method stub
		
	}

	public int getNumTaquilla() {
		return numTaquilla;
	}

	public void setNumTaquilla(int numTaquilla) {
		this.numTaquilla = numTaquilla;
	}

}
