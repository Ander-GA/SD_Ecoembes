package es.deusto.sd.ecoembes.dto;

public class PlantaDeReciclajeDTO {
	private Long id;
	private String nombre;
	private String direccion;
	private String codigoPostal;
	private float nivelDeLlenado;
	private float capacidadMaxima;
	
	public PlantaDeReciclajeDTO() {	}
	
	public PlantaDeReciclajeDTO(String nombre, String direccion, String codigoPostal, float nivelDeLlenado, float capacidadMaxima) {
		super();
		this.nombre = nombre;
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.nivelDeLlenado = nivelDeLlenado;
		this.capacidadMaxima = capacidadMaxima;
	}
	
	public PlantaDeReciclajeDTO(Long id, String nombre, String direccion, String codigoPostal, float nivelDeLlenado, float capacidadMaxima) {
		super();
		this.id = id;
		this.nombre = nombre;
		this.direccion = direccion;
		this.codigoPostal = codigoPostal;
		this.nivelDeLlenado = nivelDeLlenado;
		this.capacidadMaxima = capacidadMaxima;
	}
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getNombre() {
		return nombre;
	}
	public void setNombre(String nombre) {
		this.nombre = nombre;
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
	public float getNivelDeLlenado() {
		return nivelDeLlenado;
	}
	public void setNivelDeLlenado(float nivelDeLlenado) {
		this.nivelDeLlenado = nivelDeLlenado;
	}
	public float getCapacidadMaxima() {
		return capacidadMaxima;
	}
	public void setCapacidadMaxima(float capacidadMaxima) {
		this.capacidadMaxima = capacidadMaxima;
	}
}