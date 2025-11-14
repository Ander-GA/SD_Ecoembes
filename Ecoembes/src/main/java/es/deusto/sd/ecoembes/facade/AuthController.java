package es.deusto.sd.ecoembes.facade;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.deusto.sd.ecoembes.dto.CredentialsDTO;
// ¡No se importa TokenDTO!
import es.deusto.sd.ecoembes.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authorization Controller", description = "Login and logout operations")
public class AuthController {

    private AuthService authService;
    
	public AuthController(AuthService authService) {
		this.authService = authService;
	}
    
    // Login endpoint (este no cambia)
    @Operation(
        summary = "Login to the system",
        description = "Allows a user to login by providing email and password.",
        responses = {
            @ApiResponse(responseCode = "200", description = "OK: Login successful, token returned"),
            @ApiResponse(responseCode = "401", description = "Unauthorized: Invalid credentials"),
        }
    )
    @PostMapping("/login")
    public ResponseEntity<String> login(
    		@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "User's credentials", required = true)
    		@RequestBody CredentialsDTO credentials) {    	
        Optional<String> token = authService.login(credentials.getEmail(), credentials.getPassword());
        
    	if (token.isPresent()) {
    		return new ResponseEntity<>(token.get(), HttpStatus.OK);
    	} else {
    		return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    	}
    }

    // Logout endpoint (versión con String)
    @Operation(
        summary = "Logout from the system",
        description = "Allows a user to logout by providing the authorization token.",
        responses = {
            @ApiResponse(responseCode = "204", description = "No Content: Logout successful"),
            @ApiResponse(responseCode = "401", description = "Unauthorized: Invalid token, logout failed"),
        }
    )    
    @PostMapping("/logout")    
    public ResponseEntity<Void> logout(
    		@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Authorization token in plain text (as a JSON string)", required = true)
    		@RequestBody String token) { // <-- ¡Cambiado a String!
    	
        Optional<Boolean> result = authService.logout(token); 
    	
        if (result.isPresent() && result.get()) {
        	return new ResponseEntity<>(HttpStatus.NO_CONTENT);	
        } else {
        	return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
}