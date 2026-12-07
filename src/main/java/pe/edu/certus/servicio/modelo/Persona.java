package pe.edu.certus.servicio.modelo;

/**
 * Usuario del sistema (se guarda en memoria).
 *
 * @param nombre   nombre de la persona
 * @param apellido apellido de la persona
 * @param edad     edad en años
 */
public record Persona(String nombre, String apellido, Integer edad) {
}
