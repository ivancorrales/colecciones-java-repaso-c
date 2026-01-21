package es.fplumara.dam1.actividades.inventario;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Actividad {

    private static final Logger logger = LoggerFactory.getLogger(Actividad.class);

    public void procesarMovimientos(List<String> movimientos) {
        Map<String, Integer> movimientosMap = new TreeMap<>();
        for (String movimiento : movimientos) {
            String[] movimientoParts = movimiento.split(" ");
            String elemento = movimientoParts[0];
            Integer cantidad = Integer.parseInt(movimientoParts[1]);
            Integer cantidadActual = movimientosMap.getOrDefault(elemento, 0);
            Integer cantidadTotal = cantidad + cantidadActual;
            if (cantidadTotal >= 0) {
                movimientosMap.put(elemento, cantidadTotal);
            } else {
                logger.warn("AVISO: stock insuficiente de {}", elemento);
                movimientosMap.put(elemento, 0);
            }
        }
        movimientosMap.forEach((elemento, cantidad) -> {
            System.out.println(" - " +elemento + " -> " + cantidad);
        });

        Map.Entry<String, Integer> topStock = movimientosMap.entrySet().stream()
                .max(Map.Entry.comparingByValue()).get();
        logger.info("Hay {} {}", topStock.getValue(), topStock.getKey());

        System.out.printf("El producto con más stock es: %s", topStock.getKey());
        ;
    }
}
