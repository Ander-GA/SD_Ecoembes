package es.deusto.sd.ecoembes.service;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.entity.PlantaDeReciclaje;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class PlantaDeReciclajeService {
	
	private final Map<Long, PlantaDeReciclaje> plantasDeReciclaje = new HashMap<>();
	private final AtomicLong idGenerator = new AtomicLong(0);
	
	public PlantaDeReciclajeService() {
		 // La carga de datos se mueve a DataInitializer
	}
	
	public List<PlantaDeReciclaje> getAllPlantasDeReciclaje() {
		return new ArrayList<>(plantasDeReciclaje.values());
	}
	
	public Optional<PlantaDeReciclaje> getPlantaDeReciclajeById(Long id) {
		return Optional.ofNullable(plantasDeReciclaje.get(id));
	}

	public PlantaDeReciclaje createPlantaDeReciclaje(PlantaDeReciclaje planta) {
		Long id = idGenerator.incrementAndGet(); // ¡Aquí se asigna el ID!
		planta.setId(id);
		plantasDeReciclaje.put(id, planta);
		return planta;
	}
	
	public Optional<PlantaDeReciclaje> updatePlantaDeReciclaje(Long id, PlantaDeReciclaje plantaActualizada) {
		if (plantasDeReciclaje.containsKey(id)) {
			plantaActualizada.setId(id);
			plantasDeReciclaje.put(id, plantaActualizada);
			return Optional.of(plantaActualizada);
		} else {
			return Optional.empty();
		}
	}
	
	public boolean deletePlantaDeReciclaje(Long id) {
		return plantasDeReciclaje.remove(id) != null;
	}

	/**
	 * Lógica de negocio simulada para encontrar una planta con capacidad.
	 * @return La primera planta que tenga menos del 90% de su capacidad llena.
	 */
	public Optional<PlantaDeReciclaje> getPlantaConCapacidad() {
		// Simulación: devuelve la primera planta que no esté "llena" (ej. < 90%)
		return plantasDeReciclaje.values().stream()
				.filter(planta -> planta.getNivelDeLlenado() < planta.getCapacidadMaxima() * 0.9)
				.findFirst();
	}
}