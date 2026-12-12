package org.cuatrovientos.SimulacionTaquilla;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Semaphore;

public class ColaTaquilla implements Runnable {
	
	private List<Integer> clientesRecibidos;
    private List<List<Integer>> clientesCola;
    private List<Integer> clientesAtendidos;

    private Semaphore semaforoCola = new Semaphore(1);
    private Semaphore clientesDisp = new Semaphore(0);
    private Semaphore espaciosDisp = new Semaphore(10);
    private int numTaquillas;
    private int numColas;
    private int siguienteCola = 0;
    private int tasaMin = 0;
    private int tasaMax = 0;
    private int persCola = 0;
    private volatile boolean simulacionActiva = true;

    private boolean cerrada = false;

    public ColaTaquilla(int numTaquillas, int numColas, String tasaClientes, int persCola) {
    	this.numTaquillas = numTaquillas;
    	this.numColas = numColas;
    	this.persCola = persCola;
        clientesRecibidos = new ArrayList<>();
        clientesCola = new ArrayList<>();
        clientesAtendidos = new ArrayList<>();
        
        //Tasa
        switch (tasaClientes) {
            case "baja":
            	this.tasaMin = 20;
            	this.tasaMax = 26;
            	break;
            case "media":
            	this.tasaMin = 10;
            	this.tasaMax = 16;
            	break;
            case "alta":
            	this.tasaMin = 5;
            	this.tasaMax = 11;
            	break;
            default:
            	this.tasaMin = 10;
            	this.tasaMax = 16;
            	break;
        }
        
        //Creamos las colas
        for (int i = 0; i < numColas; i++) {
        	clientesCola.add(new ArrayList<>());
        }
        espaciosDisp = new Semaphore(numColas * persCola);
    }
    
    @Override
	public void run() {
		// TODO Auto-generated method stub
		int numeroCliente = 1;
		Random randomNum = new Random();

        try {
        	//Esperar 30 min
            for (int min = 0; min < 31; min++) {

                int cantidad = randomNum.nextInt(tasaMin, tasaMax);

                for (int i = 0; i < cantidad && simulacionActiva; i++) {
                    agregarCliente(numeroCliente);
                    numeroCliente++;
                }

                if (min < 30 && simulacionActiva) {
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

    	espaciosDisp.acquire();
    	boolean agregado = false;
    	
    	try {
    		semaforoCola.acquire();
    		
    		try {
                if (!simulacionActiva) {
                	espaciosDisp.release();
                    return;
                }
                
                // Buscar una cola con espacio, por turnos
                for (int i = 0; i < numColas; i++) {

                    int indice = (siguienteCola + i) % numColas;
                    List<Integer> cola = clientesCola.get(indice);

                    if (cola.size() < persCola) {

                        cola.add(cliente);
                        clientesRecibidos.add(cliente);
                        siguienteCola = (indice + 1) % numColas;
                        agregado = true;
                        break;
                    }
                }

            } finally {
            	semaforoCola.release();
            }
    		
    	} finally {
    		if (!agregado) {
                espaciosDisp.release();
            }
    	}
    	
    	if (agregado) {
            clientesDisp.release();
        }
    }

    public Integer recuperarSiguienteCliente() throws InterruptedException {

        clientesDisp.acquire();
        semaforoCola.acquire();

        try {
            
        	if (!simulacionActiva) {
                return null;
            }
            
            // Buscar las colas que tienen clientes
            List<Integer> colasConClientes = new ArrayList<>();

            for (int i = 0; i < numColas; i++) {

                if (!clientesCola.get(i).isEmpty()) {
                    colasConClientes.add(i);
                }
            }
            
            if (colasConClientes.isEmpty()) {
                return null;
            }

            // Elegir aleatoriamente una de las colas no vacías
            Random randomNum = new Random();
            int posicion = randomNum.nextInt(colasConClientes.size());
            int indiceCola = colasConClientes.get(posicion);

            // Sacar el primer cliente de esa cola
            Integer cliente = clientesCola.get(indiceCola).remove(0);
            clientesAtendidos.add(cliente);

            // Liberar un espacio para otro cliente
            espaciosDisp.release();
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
                clientesDisp.release(numeroTaquillas);
            }
        } finally {
        	semaforoCola.release();
        }
    }
    
    public String clientesAtendidos() {
    	return "Han entrado a ver la peli " + clientesAtendidos.size() + " personas.";
    }
    
    public boolean isSimulacionActiva() {
        return simulacionActiva;
    }

    public synchronized void cancelarSimulacion() {
    	if (simulacionActiva) {
            simulacionActiva = false;

            // Despertar a todas las taquillas
            clientesDisp.release(numTaquillas);
            espaciosDisp.release();
        }
    }

}
