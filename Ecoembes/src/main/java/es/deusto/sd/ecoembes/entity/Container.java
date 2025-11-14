package es.deusto.sd.ecoembes.entity;

import java.util.Objects;
import es.deusto.sd.ecoembes.entity.PlantaDeReciclaje;

public class Container {

	/**
	 * Enum anidado que representa el estado LÓGICO (de negocio) de un contenedor.
	 * - DISPONIBLE: Estado por defecto, está en la calle esperando.
	 * - ASIGNADO: Ya tiene una planta asignada.
	 */
	public enum EstadoContainer {
		DISPONIBLE,
		ASIGNADO
	}

	private Long id;
	private String direccion;
	private String codigoPostal;
	private float capacidad;
	private float nivelDeLlenado;

	// Campos para la lógica de negocio
	private EstadoContainer estado;
	private PlantaDeReciclaje plantaAsignada;
	
	public Container() {}
	
	/**
	 * Constructor principal para crear nuevos contenedores.
	 * El estado y la planta se inicializan por defecto.
	 */
	public Container(String direccion, String codigoPostal, float capacidad, float nivelDeLlenado) {
		super();
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.capacidad = capacidad;
		this.nivelDeLlenado = nivelDeLlenado;
		// Valores por defecto:
		this.estado = EstadoContainer.DISPONIBLE;
		this.plantaAsignada = null;
	}
	
	// Constructor completo (usado internamente por el servicio)
	public Container(Long id, String direccion, String codigoPostal, float capacidad, float nivelDeLlenado) {
		super();
		this.id = id;
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.capacidad = capacidad;
		this.nivelDeLlenado = nivelDeLlenado;
		this.estado = EstadoContainer.DISPONIBLE;
		this.plantaAsignada = null;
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

	public PlantaDeReciclaje getPlantaAsignada() {
		return plantaAsignada;
	}

	public void setPlantaAsignada(PlantaDeReciclaje plantaAsignada) {
		this.plantaAsignada = plantaAsignada;
	}

	// --- Fin Getters y Setters ---

	@Override
	public int hashCode() {
		return Objects.hash(capacidad, codigoPostal, direccion, estado, id, nivelDeLlenado, plantaAsignada);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Container other = (Container) obj;
		return Float.floatToIntBits(capacidad) == Float.floatToIntBits(other.capacidad)
				&& Objects.equals(codigoPostal, other.codigoPostal) && Objects.equals(direccion, other.direccion)
				&& estado == other.estado && Objects.equals(id, other.id)
				&& Float.floatToIntBits(nivelDeLlenado) == Float.floatToIntBits(other.nivelDeLlenado)
				&& Objects.equals(plantaAsignada, other.plantaAsignada);
	}
}