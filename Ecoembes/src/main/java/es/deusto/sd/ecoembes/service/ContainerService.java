package es.deusto.sd.ecoembes.service;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.entity.Container;
import es.deusto.sd.ecoembes.entity.PlantaDeReciclaje;
// Importar el Enum anidado
import es.deusto.sd.ecoembes.entity.Container.EstadoContainer; 

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors; 

@Service
public class ContainerService {
	
	private final Map<Long, Container> containers = new HashMap<>();
	private final AtomicLong idGenerator = new AtomicLong(0);

	// Inyección de dependencia para la lógica de negocio
	private final PlantaDeReciclajeService plantaDeReciclajeService;
	
	public ContainerService(PlantaDeReciclajeService plantaDeReciclajeService) {
		this.plantaDeReciclajeService = plantaDeReciclajeService;
		// La carga de datos se mueve a DataInitializer
	}
	
	public List<Container> getAllContainers() {
		return new ArrayList<>(containers.values());
	}

	public Optional<Container> getContainerById(Long id) {
		return Optional.ofNullable(containers.get(id));
	}
	
	public Container createContainer(Container container) {
		Long id = idGenerator.incrementAndGet(); // ¡Aquí se asigna el ID!
		container.setId(id);
		// Asegurarse de que el estado por defecto está puesto
		if (container.getEstado() == null) { 
			container.setEstado(EstadoContainer.DISPONIBLE);
		}
		containers.put(id, container);
		return container;
	}

	public Optional<Container> updateContainer(Long id, Container updatedContainer) {
		if (containers.containsKey(id)) {
			// Preservar ID y estado lógico, solo actualizar datos físicos
			Container existingContainer = containers.get(id);
			updatedContainer.setId(id);
			updatedContainer.setEstado(existingContainer.getEstado()); 
			updatedContainer.setPlantaAsignada(existingContainer.getPlantaAsignada());
			
			containers.put(id, updatedContainer);
			return Optional.of(updatedContainer);
		}
		return Optional.empty();
	}

	public boolean deleteContainer(Long id) {
		return containers.remove(id) != null;
	}

	/**
	* Busca contenedores por código postal.
	*/
	public List<Container> getContainersByCodigoPostal(String codigoPostal) {
		return containers.values().stream()
				.filter(container -> container.getCodigoPostal().equals(codigoPostal))
				.collect(Collectors.toList());
	}

	/**
	 * Lógica de negocio para asignar un contenedor a una planta.
	 */
	public Optional<Container> asignarPlantaAContenedor(Long containerId) {
		Optional<Container> containerOpt = getContainerById(containerId);
		if (!containerOpt.isPresent()) {
			return Optional.empty(); // No se encontró el contenedor
		}
		
		Container container = containerOpt.get();

		// Si ya está asignado, no hacer nada y devolverlo
		if (container.getEstado() == EstadoContainer.ASIGNADO) {
			return Optional.of(container);
		}
		
		// 1. Buscar planta con capacidad (usa el servicio inyectado)
		Optional<PlantaDeReciclaje> plantaOpt = plantaDeReciclajeService.getPlantaConCapacidad();

		if (!plantaOpt.isPresent()) {
			// No hay plantas disponibles
			throw new IllegalStateException("No se encontró planta con capacidad");
		}
		
		PlantaDeReciclaje planta = plantaOpt.get();

		// 2. Asignar (simulación)
		container.setPlantaAsignada(planta);
		container.setEstado(EstadoContainer.ASIGNADO);
		
		return Optional.of(container);
	}
}