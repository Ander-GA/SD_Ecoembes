package es.deusto.sd.ecoembes;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Importar Entidades
import es.deusto.sd.ecoembes.entity.Container;
import es.deusto.sd.ecoembes.entity.PlantaDeReciclaje;
import es.deusto.sd.ecoembes.entity.Empleado;

// Importar Servicios
import es.deusto.sd.ecoembes.service.PlantaDeReciclajeService;
import es.deusto.sd.ecoembes.service.AuthService;
import es.deusto.sd.ecoembes.service.ContainerService;

@Configuration
public class DataInitializer {
	
	private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

	@Bean
    CommandLineRunner initData(
    		AuthService authService, 
    		PlantaDeReciclajeService plantaDeReciclajeService, 
    		ContainerService containerService) {
		
		 return args -> {
			 logger.info("Inicializando datos de prueba...");
			 
			 // 1. Cargar Empleados
			 Empleado ander = new Empleado(1, "Ander","Gonzalez Alonso", "pass1", "ander.gonzalez.a@opendeusto.es");
			 Empleado iñigo = new Empleado(2, "Iñigo","Melchisidor Urquijo", "pass2", "i.melchisidor@opendeusto.es");
			 Empleado emilio = new Empleado(3, "Emilio","Gil del Rio Perez", "pass3", "emilio.gildelrio@opendeusto.es");
			 
			 authService.addempleado(ander);
			 authService.addempleado(iñigo);
			 authService.addempleado(emilio);
			 logger.info("Empleados cargados.");

			 // 2. Cargar Plantas de Reciclaje
			 // Usamos el constructor sin ID
			 PlantaDeReciclaje planta1 = new PlantaDeReciclaje("PlasSB Ltd.", "Calle Verde 123", "28090", 75.0f, 1000.0f);
			 PlantaDeReciclaje planta2 = new PlantaDeReciclaje("ContSocket Ltd", "Avenida Azul 456", "28091", 60.0f, 1500.0f);
			 
			 plantaDeReciclajeService.createPlantaDeReciclaje(planta1);
			 plantaDeReciclajeService.createPlantaDeReciclaje(planta2);
			 logger.info("Plantas de reciclaje cargadas.");

			 // 3. Cargar Contenedores
			 // Usamos el constructor simple de la entidad
			 Container c1 = new Container("Calle Falsa 123", "28080", 1000.0f, 0.0f);
			 Container c2 = new Container("Avenida Siempre Viva 742", "28081", 1500.0f, 0.0f);
			 Container c3 = new Container("Plaza Mayor 1", "28080", 2000.0f, 1950.0f); // Contenedor casi lleno
			 Container c4 = new Container("Paseo de la Castellana 30", "28087", 2200.0f, 500.0f);
			 
			 containerService.createContainer(c1);
			 containerService.createContainer(c2);
			 containerService.createContainer(c3);
			 containerService.createContainer(c4);
			 logger.info("Contenedores cargados.");
			 
			 logger.info("Datos de prueba inicializados con éxito.");
		 };
	}
}