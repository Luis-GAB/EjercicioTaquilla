package org.cuatrovientos.SimulacionTaquilla;

import java.util.Random;

public class Taquilla implements Runnable {

	private int numTaquilla;
	private long tiempoTotalVentas = 0;
	private int numVentas = 0;
	private ColaTaquilla colaClientes;
	
	private int tiempoVentaMin;
	private int tiempoVentaMax;
	
	public Taquilla(int numTaquilla, ColaTaquilla colaClientes, int tiempoVentaMin, int tiempoVentaMax) {
		this.setNumTaquilla(numTaquilla);
		this.colaClientes = colaClientes;
		this.tiempoVentaMin = tiempoVentaMin * 1000;
		this.tiempoVentaMax = tiempoVentaMax * 1000;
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
            	int tiempoVenta = randomNum.nextInt(tiempoVentaMin, tiempoVentaMax + 1);
            	Thread.sleep(tiempoVenta);
            	numVentas++;
            	
            	if (!colaClientes.isSimulacionActiva()) {
                    break;
                }
            	
                if (Cine.venderAsiento()) {
                    System.out.println("La taquilla nº" + this.numTaquilla + " ha vendido una entrada.");
                    tiempoTotalVentas += tiempoVenta;
                    
                    if (Cine.getAsientosDisponibles() == 0) {
                        System.out.println("¡Se han vendido todos los asientos!");
                        colaClientes.cancelarSimulacion();
                    }

                } else {
                    System.out.println("Taquilla " + numTaquilla + ": Cine completo. Cliente rechazado: " + cliente);
                }
                
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

		System.out.println("Se cerro la taquilla nº" + numTaquilla);
    }

	public int getNumTaquilla() {
		return numTaquilla;
	}

	public void setNumTaquilla(int numTaquilla) {
		this.numTaquilla = numTaquilla;
	}
	
	public String getMediaVenta() {

	    if (numVentas == 0) {
	        return "Taquilla nº" + numTaquilla + " no ha vendido ninguna entrada.";
	    }
	    return "Taquilla nº" + numTaquilla + " tiene como tiempo medio de venta " + (tiempoTotalVentas / 1000) / numVentas + " segundos";
	}

}
