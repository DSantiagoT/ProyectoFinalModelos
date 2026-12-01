package edu.modelos.nodocowork;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Esta clase REEMPLAZA al App.java de consola cuando corremos la version web.
//
// @SpringBootApplication le dice a Spring:
//   "esta es la clase principal. Busca mis clases con anotaciones (@Configuration,
//    @RestController...) en ESTE paquete y en todos los que cuelgan de el".
// Por eso todo nuestro codigo va dentro de edu.modelos.nodocowork (dominio, config y web).
// (El paquete dominio no tiene anotaciones: Spring no lo toca, lo arma CoworkConfig.)
@SpringBootApplication
public class NodocoworkApplication {

    public static void main(String[] args) {
        // Arranca Spring y el servidor web (Tomcat) incluido. Desde aqui Spring "se hace cargo":
        // crea los objetos de la configuracion, registra las rutas y se queda esperando peticiones.
        SpringApplication.run(NodocoworkApplication.class, args);
    }
}
