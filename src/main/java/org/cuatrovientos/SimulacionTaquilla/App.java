package org.cuatrovientos.SimulacionTaquilla;

import java.util.Scanner;

public class App {
    public static void main(String[] args) {
        
    	Scanner readFromConsole = new Scanner(System.in);
    	boolean error;
    	String leer;
    	int numero = 0;
        
    	do {
    		error = true;
    		System.out.print("¿Cuantas taquillas quieres abrir?: ");
    		try {
    			leer = readFromConsole.nextLine();
	       		numero = Integer.parseInt(leer);
	       		if (numero <= 0) {
	       			System.out.println("¡Error! El número debe ser mayor a 0");
	       		} else {
	       			error = false;
	       		}
    		} catch (Exception e) {
    			System.out.println("Ha habido un error en la ejecución: " + e.getMessage());
    		}
    		
    	} while(error);
        
        
    }
}
