package es.deusto.sd.ecoembes.service;

import org.springframework.stereotype.Service;

import es.deusto.sd.ecoembes.entity.Empleado;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID; // Usado para generar tokens

@Service
public class AuthService {
	// Mapa auxiliar para simular un repositorio de empleados.
	private final Map<String, Empleado> empleados = new HashMap<>();
	 // Almacén para guardar las sesiones (tokens) de los usuarios logueados
    private static Map<String, Empleado> tokenStore = new HashMap<>(); 
    
    public AuthService() {
    	// Los datos se mueven a DataInitializer
    }

    /**
     * Comprueba si el usuario existe y la contraseña es correcta.
     * Si es así, genera un token de sesión.
     */
    public Optional<String> login(String email, String password) {
        Empleado empleado = empleados.get(email);
        
        if (empleado != null && empleado.checkPassword(password)) {
            String token = generateToken();  // Genera un token aleatorio
            tokenStore.put(token, empleado); // Asocia el token al empleado
            return Optional.of(token);
        } else {
        	return Optional.empty();
        }
    }
    
    /**
     * Cierra la sesión eliminando el token del almacén.
     */
    public Optional<Boolean> logout(String token) {
    	// Elimina el token. Si no existía, remove() devuelve null.
        if (tokenStore.remove(token) != null) {
            return Optional.of(true);
        } else {
            return Optional.empty(); // El token no existía
        }
    }
    
    /**
     * Añade un nuevo empleado al mapa (usado por DataInitializer).
     */
    public void addempleado(Empleado empleado) {
    	if (empleado != null) {
    		empleados.putIfAbsent(empleado.getEmail(), empleado);
    	}
    }
    
    /**
     * Devuelve un empleado si el token es válido (usado por el Controller).
     */
    public Empleado getempleadoByToken(String token) {
        return tokenStore.get(token); 
    }
    
    /**
     * Devuelve un empleado por su email.
     */
    public Empleado getempleadoByEmail(String email) {
		return empleados.get(email);
	}

    /**
     * Genera un token de sesión único.
     */
    private String generateToken() {
        return UUID.randomUUID().toString();
    }
}