package es.deusto.sd.ecoembes.dto;

// ¡Importamos el Enum anidado desde la Entidad!
import es.deusto.sd.ecoembes.entity.Container.EstadoContainer;

public class ContainerDTO {
	private Long id;
	private String direccion;
	private String codigoPostal;
	private float capacidad;
	private float nivelDeLlenado;

	// Usamos el Enum importado
	private EstadoContainer estado;
	private PlantaDeReciclajeDTO plantaAsignada;

	public ContainerDTO() {}
	
	// Constructor simple
	public ContainerDTO(String direccion, String codigoPostal, float capacidad, float nivelDeLlenado) {
		super();
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.capacidad = capacidad;
		this.nivelDeLlenado = nivelDeLlenado;
	}
	
	// Constructor completo
	public ContainerDTO(Long id, String direccion, String codigoPostal, float capacidad, float nivelDeLlenado) {
		super();
		this.id = id;
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.capacidad = capacidad;
		this.nivelDeLlenado = nivelDeLlenado;
	}

	// --- Getters y Setters ---

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getCodigoPostal() {
		return codigoPostal;
	}

	public void setCodigoPostal(String codigoPostal) {
		this.codigoPostal = codigoPostal;
	}

	public float getCapacidad() {
		return capacidad;
	}

	public void setCapacidad(float capacidad) {
		this.capacidad = capacidad;
	}

	public float getNivelDeLlenado() {
		return nivelDeLlenado;
	}

	public void setNivelDeLlenado(float nivelDeLlenado) {
		this.nivelDeLlenado = nivelDeLlenado;
	}
	
	public EstadoContainer getEstado() {
		return estado;
	}

	public void setEstado(EstadoContainer estado) {
		this.estado = estado;
	}

	public PlantaDeReciclajeDTO getPlantaAsignada() {
		return plantaAsignada;
	}

	public void setPlantaAsignada(PlantaDeReciclajeDTO plantaAsignada) {
		this.plantaAsignada = plantaAsignada;
	}
}