package org.cuatrovientos.SimulacionTaquilla;

import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class Cine {
	
	private static int asientosDisp;
	
    public static void main(String[] args) {
        
    	Scanner readFromConsole = new Scanner(System.in);
    	Map<Thread, Taquilla> hilosEjecutandose = new HashMap<Thread, Taquilla>();
    	boolean error;
    	String leer;
    	String tasaClientes = "";
    	int numTaquillas = 0;
    	int numColas = 0;
    	int persCola = 0;
    	int tiempoVentaMin = 0;
    	int tiempoVentaMax = 0;
        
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
    	
    	do {
    		error = true;
    		System.out.print("¿Cuantas personas por cola quieres permitir?: ");
    		try {
    			leer = readFromConsole.nextLine();
	       		persCola = Integer.parseInt(leer);
	       		if (persCola <= 0) {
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
    		System.out.print("¿Tiempo minimo para vender una entrada (segundos)?: ");
    		try {
    			leer = readFromConsole.nextLine();
    			tiempoVentaMin = Integer.parseInt(leer);
	       		if (tiempoVentaMin <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
    	
    	do {
    		System.out.print("¿Tiempo maximo para vender una entrada?: ");
    		try {
    			leer = readFromConsole.nextLine();
    			tiempoVentaMax = Integer.parseInt(leer);
	       		if (tiempoVentaMax <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else if (tiempoVentaMax <= tiempoVentaMin) {
	       			System.out.println("¡Error! El maximo debe ser mayor al mínimo");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    	} while(error);
    	
    	do {
    		error = true;
    		System.out.print("¿Tasa de clientes por minuto?(baja/media/alta): ");
    		try {
    			tasaClientes = readFromConsole.nextLine();
	       		if (tasaClientes.equalsIgnoreCase("baja") || tasaClientes.equalsIgnoreCase("media") || tasaClientes.equalsIgnoreCase("alta")) {
	       			error = false;
	       		} else {
	       			System.out.println("¡Error! No has introducido una opcion valida");
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
    	
    	do {
    		error = true;
    		System.out.print("¿Número de asientos?: ");
    		try {
    			leer = readFromConsole.nextLine();
    			asientosDisp = Integer.parseInt(leer);
	       		if (asientosDisp <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
    	
    	Thread[] hilos = new Thread[numTaquillas];
    	ColaTaquilla colaClientes = new ColaTaquilla(numTaquillas, numColas, tasaClientes, persCola);
    	for (int i = 0; i < hilos.length; i++) {
            Taquilla taquillaNueva = new Taquilla(i + 1, colaClientes, tiempoVentaMin, tiempoVentaMax);
            hilos[i] = new Thread(taquillaNueva);
            hilosEjecutandose.put(hilos[i], taquillaNueva);
        }
    	
    	for (int i = 0; i < hilos.length; i++) {
            hilos[i].start();
        }
    	System.out.println(hilos.length + " taquillas abiertas.");
    	
    	Thread llegadaClientes = new Thread(colaClientes);
    	llegadaClientes.start();
    	
    	// Esperar 30 minutos
    	long inicio = System.currentTimeMillis();
    	long duracionMaxima = 1800000;

    	//Cada segundo comprueba si quedan asientos
    	try {
    	    while (Cine.getAsientosDisponibles() > 0 && System.currentTimeMillis() - inicio < duracionMaxima) {
    	        Thread.sleep(1000);
    	    }
    	} catch (InterruptedException e) {
    	    Thread.currentThread().interrupt();
    	}

    	// Cancelar toda la simulación
    	colaClientes.cancelarSimulacion();
    	llegadaClientes.interrupt();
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
    
    public static synchronized int getAsientosDisponibles() {
        return asientosDisp;
    }
}
