package org.cuatrovientos.SimulacionTaquilla;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Cine {
	
	private static int asientosDisp = 200;
	
    public static void main(String[] args) {
        
    	Scanner readFromConsole = new Scanner(System.in);
    	Map<Thread, Taquilla> hilosEjecutandose = new HashMap<Thread, Taquilla>();
    	boolean error;
    	String leer;
    	int numTaquillas = 0;
    	int numColas = 0;
        
    	do {
    		error = true;
    		System.out.print("¿Cuantas taquillas quieres abrir?: ");
    		try {
    			leer = readFromConsole.nextLine();
	       		numTaquillas = Integer.parseInt(leer);
	       		if (numTaquillas <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
    	
    	do {
    		error = true;
    		System.out.print("¿Cuantas colas quieres permitir?: ");
    		try {
    			leer = readFromConsole.nextLine();
	       		numColas = Integer.parseInt(leer);
	       		if (numColas <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
    	
    	
    	Thread[] hilos = new Thread[numTaquillas];
    	ColaTaquilla colaClientes = new ColaTaquilla(numTaquillas, numColas);
    	for (int i = 0; i < hilos.length; i++) {
            Taquilla taquillaNueva = new Taquilla(i + 1, colaClientes);
            hilos[i] = new Thread(taquillaNueva);
            hilosEjecutandose.put(hilos[i], taquillaNueva);
        }
    	
    	for (int i = 0; i < hilos.length; i++) {
            hilos[i].start();
        }
    	System.out.println(hilos.length + " taquillas abiertas.");
    	
    	Thread llegadaClientes = new Thread(colaClientes);
    	llegadaClientes.start();
    	
    	// Esperar 30 minutos, cambiar por 1800000
    	try {
			Thread.sleep(700000);
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

    	// Cancelar toda la simulación
    	colaClientes.cancelarSimulacion();
    	//llegadaClientes.interrupt();
    	try {
			llegadaClientes.join();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

    	for (Thread hilo : hilos) {
    	    hilo.interrupt();
    	}

    	// Esperar a que terminen
    	//try {
		//	llegadaClientes.join();
		//} catch (InterruptedException e) {
			// TODO Auto-generated catch block
		//	e.printStackTrace();
		//}
    	
    	for (Thread t : hilos) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    	
    	System.out.println("Empieza la peli. Taquillas Cerradas.");
    	System.out.println(colaClientes.clientesAtendidos());
    	for (Taquilla taquilla : hilosEjecutandose.values()) {
    	    System.out.println(taquilla.getMediaVenta());
    	}
    	readFromConsole.close();
        
    }
    
    
    public static synchronized boolean venderAsiento() {
        if (asientosDisp > 0) {
        	asientosDisp--;
            return true;
        }
        return false;
    }
}
