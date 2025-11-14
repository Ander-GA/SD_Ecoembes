package es.deusto.sd.ecoembes.facade;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// DTOs
import es.deusto.sd.ecoembes.dto.ContainerDTO;
import es.deusto.sd.ecoembes.dto.PlantaDeReciclajeDTO;

// Entities
import es.deusto.sd.ecoembes.entity.Container;
import es.deusto.sd.ecoembes.entity.Empleado;
import es.deusto.sd.ecoembes.entity.PlantaDeReciclaje;

// Services
import es.deusto.sd.ecoembes.service.AuthService;
import es.deusto.sd.ecoembes.service.ContainerService;
import es.deusto.sd.ecoembes.service.PlantaDeReciclajeService;

// Swagger
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/") 
@Tag(name = "Ecoembes Controller", description = "Operaciones principales para contenedores y plantas")
public class EcoembesController {

	private final AuthService authService;
	private final ContainerService containerService;
	private final PlantaDeReciclajeService plantaDeReciclajeService;

	public EcoembesController(AuthService authService, ContainerService containerService,
			PlantaDeReciclajeService plantaDeReciclajeService) {
		this.authService = authService;
		this.containerService = containerService;
		this.plantaDeReciclajeService = plantaDeReciclajeService;
	}

	// ====================================================================
	// 1. Gestión de Contenedores (CRUD Básico)
	// ====================================================================

	@Operation(
		summary = "Listar todos los Contenedores", 
		description = "Devuelve una lista de todos los contenedores registrados.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Lista de contenedores recuperada"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido")
		}
	)
	@GetMapping("/Containers")
	public ResponseEntity<List<ContainerDTO>> getAllContainers(
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {
		
		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		List<Container> containers = containerService.getAllContainers();
		List<ContainerDTO> containerDTOs = containers.stream()
				.map(this::convertContainerToDTO)
				.collect(Collectors.toList());
		
		return new ResponseEntity<>(containerDTOs, HttpStatus.OK);
	}

	@Operation(
		summary = "Crear un Contenedor", 
		description = "Permite crear un nuevo contenedor en el sistema.", 
		responses = {
			@ApiResponse(responseCode = "201", description = "Created: Contenedor creado correctamente"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido")
		}
	)
	@PostMapping("/Containers")
	public ResponseEntity<ContainerDTO> createContainer(
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos del contenedor a crear", required = true) 
			@RequestBody ContainerDTO containerDTO) {
		
		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		Container container = convertDTOToContainer(containerDTO);
		Container createdContainer = containerService.createContainer(container);
		
		return new ResponseEntity<>(convertContainerToDTO(createdContainer), HttpStatus.CREATED);
	}

	@Operation(
		summary = "Obtener Contenedor por ID", 
		description = "Recupera un contenedor específico utilizando su ID.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Contenedor recuperado"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido"),
			@ApiResponse(responseCode = "404", description = "Not Found: Contenedor no encontrado")
		}
	)
	@GetMapping("/Containers/{id}")
	public ResponseEntity<ContainerDTO> getContainerById(
			@Parameter(description = "ID del contenedor", required = true) @PathVariable Long id,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		Optional<Container> containerOpt = containerService.getContainerById(id);
		
		return containerOpt
				.map(container -> new ResponseEntity<>(convertContainerToDTO(container), HttpStatus.OK))
				.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@Operation(
		summary = "Actualizar Contenedor", 
		description = "Actualiza los datos físicos (ej. nivel de llenado) de un contenedor existente.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Contenedor actualizado"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido"),
			@ApiResponse(responseCode = "404", description = "Not Found: Contenedor no encontrado")
		}
	)
	@PutMapping("/Containers/{id}")
	public ResponseEntity<ContainerDTO> updateContainer(
			@Parameter(description = "ID del contenedor", required = true) @PathVariable Long id,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token,
			@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Datos actualizados del contenedor. NOTA: El estado lógico (ASIGNADO) no se puede cambiar por aquí.", required = true) 
			@RequestBody ContainerDTO containerDTO) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		Container containerToUpdate = convertDTOToContainer(containerDTO);
		Optional<Container> updatedContainerOpt = containerService.updateContainer(id, containerToUpdate);

		return updatedContainerOpt
				.map(container -> new ResponseEntity<>(convertContainerToDTO(container), HttpStatus.OK))
				.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	@Operation(
		summary = "Eliminar Contenedor", 
		description = "Elimina un contenedor del sistema.", 
		responses = {
			@ApiResponse(responseCode = "204", description = "No Content: Contenedor eliminado"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido"),
			@ApiResponse(responseCode = "404", description = "Not Found: Contenedor no encontrado")
		}
	)
	@DeleteMapping("/Containers/{id}")
	public ResponseEntity<Void> deleteContainer(
			@Parameter(description = "ID del contenedor", required = true) @PathVariable Long id,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		boolean deleted = containerService.deleteContainer(id);
		if (deleted) {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

	// ====================================================================
	// 2. Consultas Específicas
	// ====================================================================

	@Operation(
		summary = "Obtener Contenedores por Zona (C.P.)", 
		description = "Devuelve una lista de contenedores filtrados por código postal.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Lista recuperada"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido")
		}
	)
	@GetMapping("/Containers/zona/{codigoPostal}")
	public ResponseEntity<List<ContainerDTO>> getContainersByZona(
			@Parameter(description = "Código postal a buscar", required = true) @PathVariable String codigoPostal,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}
		
		List<Container> containers = containerService.getContainersByCodigoPostal(codigoPostal); 
		
		List<ContainerDTO> containerDTOs = containers.stream()
				.map(this::convertContainerToDTO)
				.collect(Collectors.toList());
		
		return new ResponseEntity<>(containerDTOs, HttpStatus.OK);
	}

	// ====================================================================
	// 3. Consulta de Plantas
	// ====================================================================

	@Operation(
		summary = "Listar Plantas de Reciclaje", 
		description = "Devuelve una lista de todas las plantas de reciclaje simuladas (ej. PlasSB, ContSocket).", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Lista de plantas recuperada"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido")
		}
	)
	@GetMapping("/PlantaDeReciclaje")
	public ResponseEntity<List<PlantaDeReciclajeDTO>> getAllPlantasDeReciclaje(
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		List<PlantaDeReciclaje> plantas = plantaDeReciclajeService.getAllPlantasDeReciclaje();
		List<PlantaDeReciclajeDTO> plantaDTOs = plantas.stream()
				.map(this::convertPlantaToDTO)
				.collect(Collectors.toList());
				
		return new ResponseEntity<>(plantaDTOs, HttpStatus.OK);
	}

	@Operation(
		summary = "Obtener planta de reciclaje por ID", 
		description = "Recupera una planta de reciclaje específica utilizando su ID.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Planta de reciclaje recuperada"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido"),
			@ApiResponse(responseCode = "404", description = "Not Found: Planta de reciclaje no encontrada"),
		}
	)
	@GetMapping("/PlantaDeReciclaje/{id}")
	public ResponseEntity<PlantaDeReciclajeDTO> getPlantaDeReciclajePorId(
			@Parameter(description = "ID de la planta de reciclaje", required = true) @PathVariable Long id,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}
		
		Optional<PlantaDeReciclaje> plantaOpt = plantaDeReciclajeService.getPlantaDeReciclajeById(id);

		return plantaOpt
				.map(planta -> new ResponseEntity<>(convertPlantaToDTO(planta), HttpStatus.OK))
				.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
	}

	// ====================================================================
	// 4. Lógica de Negocio (Asignación)
	// ====================================================================

	@Operation(
		summary = "Asignar Contenedor a Planta", 
		description = "Inicia la lógica simulada para asignar un contenedor a la planta que tenga capacidad.", 
		responses = {
			@ApiResponse(responseCode = "200", description = "OK: Asignación simulada completada"),
			@ApiResponse(responseCode = "401", description = "Unauthorized: Token inválido"),
			@ApiResponse(responseCode = "404", description = "Not Found: Contenedor no encontrado"),
			@ApiResponse(responseCode = "409", description = "Conflict: No se encontró planta con capacidad")
		}
	)
	@PostMapping("/asignar/{containerId}")
	public ResponseEntity<ContainerDTO> asignarContenedor(
			@Parameter(description = "ID del contenedor a asignar", required = true) @PathVariable Long containerId,
			@Parameter(description = "Token de autorización", required = true) @RequestParam String token) {

		Empleado empleado = authService.getempleadoByToken(token);
		if (empleado == null) {
			return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
		}

		try {
			Optional<Container> assignedContainerOpt = containerService.asignarPlantaAContenedor(containerId);
			
			return assignedContainerOpt
					.map(container -> new ResponseEntity<>(convertContainerToDTO(container), HttpStatus.OK))
					.orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND)); 
		
		} catch (IllegalStateException e) {
			return new ResponseEntity<>(null, HttpStatus.CONFLICT); 
		}
	}

	// ====================================================================
	// Métodos Privados de Conversión (Mappers)
	// ====================================================================

	/**
	 * Convierte una Entidad Container a un DTO para mostrar en la API.
	 */
	private ContainerDTO convertContainerToDTO(Container container) {
		ContainerDTO dto = new ContainerDTO();
		dto.setId(container.getId());
		dto.setDireccion(container.getDireccion());
		dto.setCodigoPostal(container.getCodigoPostal());
		dto.setCapacidad(container.getCapacidad());
		dto.setNivelDeLlenado(container.getNivelDeLlenado());
		
		dto.setEstado(container.getEstado()); 
		if (container.getPlantaAsignada() != null) {
			dto.setPlantaAsignada(convertPlantaToDTO(container.getPlantaAsignada()));
		}
		
		return dto;
	}

	/**
	 * Convierte un DTO de Contenedor a una Entidad para crear/actualizar.
	 */
	private Container convertDTOToContainer(ContainerDTO dto) {
		// Usa el constructor simple que ahora SÍ existe en la Entidad
		Container container = new Container(
				dto.getDireccion(), 
				dto.getCodigoPostal(), 
				dto.getCapacidad(),
				dto.getNivelDeLlenado()
		);
		
		return container;
	}

	/**
	 * Convierte una Entidad PlantaDeReciclaje a un DTO.
	 */
	private PlantaDeReciclajeDTO convertPlantaToDTO(PlantaDeReciclaje planta) {
		return new PlantaDeReciclajeDTO(
				planta.getId(), 
				planta.getNombre(), 
				planta.getDireccion(),
				planta.getCodigoPostal(), 
				planta.getNivelDeLlenado(), 
				planta.getCapacidadMaxima()
		);
	}
}