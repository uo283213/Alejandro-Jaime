package giis.demo.tkrun;

import java.util.*;
import giis.demo.util.Util;
import giis.demo.util.ApplicationException;
import giis.demo.util.Database;
/**
 * Acceso a los datos de carreras e inscripciones, 
 * utilizado como modelo para el ejemplo de swing y para las pruebas unitarias y de interfaz de usuario.
 * 
 * <br/>En los metodos de este ejemplo toda la logica de negocio se realiza mediante una unica query sql por lo que siempre
 * se utilizan los metodos de utilidad en la clase Database que usan apache commons-dbutils y controlan la conexion. 
 * En caso de que en un mismo metodo se realicen diferentes queries se deberia controlar la conexion desde esta clase 
 * (ver como ejemplo la implementacion en Database).
 * 
 * <br/>Si utilizase algún otro framework para manejar la persistencia, la funcionalidad proporcionada por esta clase sería la asignada
 * a los Servicios, Repositorios y DAOs.
 */
public class CarrerasModel {
	private static final String MSG_FECHA_INSCRIPCION_NO_NULA = "La fecha de inscripcion no puede ser nula";

	private Database db=new Database();

	//Sentencias SQL para la creacion de tablas
	public static final String SQL_CREATE_TABLE_CARRERAS = "CREATE TABLE IF NOT EXISTS carreras (id INTEGER PRIMARY KEY AUTOINCREMENT, descr TEXT, fecha TEXT, inicio TEXT, fin TEXT)";
	public static final String SQL_CREATE_TABLE_ATLETAS = "CREATE TABLE IF NOT EXISTS atletas (id INTEGER PRIMARY KEY AUTOINCREMENT, dni TEXT UNIQUE, nombre TEXT, apellido1 TEXT, apellido2 TEXT, email TEXT, telefono TEXT, fecha_nacimiento TEXT, sexo TEXT)";
	public static final String SQL_CREATE_TABLE_INSCRIPCIONES = "CREATE TABLE IF NOT EXISTS inscripciones (id INTEGER PRIMARY KEY AUTOINCREMENT, id_carrera INTEGER, id_atleta INTEGER, fecha_inscripcion TEXT, estado TEXT, cuota REAL, dorsal INTEGER, FOREIGN KEY(id_carrera) REFERENCES carreras(id), FOREIGN KEY(id_atleta) REFERENCES atletas(id), UNIQUE(id_carrera, dorsal))";
	
	// SQL para obtener la lista de carreras activas para una fecha dada,
	// se incluye aqui porque se usara en diferentes versiones de los metodos bajo prueba

	public CarrerasModel() {
		createTables();
	}

	private void createTables() {
		db.executeUpdate(SQL_CREATE_TABLE_CARRERAS);
		db.executeUpdate(SQL_CREATE_TABLE_ATLETAS);
		db.executeUpdate(SQL_CREATE_TABLE_INSCRIPCIONES);
	}

	/**
	 * Inserta un nuevo atleta en la base de datos.
	 */
	public void insertAtleta(AtletaEntity atleta) {
		validateNotNull(atleta.getDni(), "El DNI del atleta no puede ser nulo");
		validateCondition(getAtletaByDni(atleta.getDni()) == null, "Ya existe un atleta con el DNI " + atleta.getDni());
		String sql = "INSERT INTO atletas (dni, nombre, apellido1, apellido2, email, telefono, fecha_nacimiento, sexo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
		db.executeUpdate(sql, atleta.getDni(), atleta.getNombre(), atleta.getApellido1(), atleta.getApellido2(), atleta.getEmail(), atleta.getTelefono(), atleta.getFechaNacimiento(), atleta.getSexo());
	}

	/**
	 * Obtiene todos los atletas registrados.
	 */
	public List<AtletaEntity> getAtletas() {
		String sql = "SELECT id, dni, nombre, apellido1, apellido2, email, telefono, fecha_nacimiento, sexo FROM atletas";
		return db.executeQueryPojo(AtletaEntity.class, sql);
	}

	/**
	 * Obtiene un atleta por su ID.
	 */
	public AtletaEntity getAtletaById(int id) {
		String sql = "SELECT id, dni, nombre, apellido1, apellido2, email, telefono, fecha_nacimiento, sexo FROM atletas WHERE id = ?";
		List<AtletaEntity> atletas = db.executeQueryPojo(AtletaEntity.class, sql, id);
		return atletas.isEmpty() ? null : atletas.get(0);
	}

	/**
	 * Obtiene un atleta por su DNI.
	 */
	public AtletaEntity getAtletaByDni(String dni) {
		String sql = "SELECT id, dni, nombre, apellido1, apellido2, email, telefono, fecha_nacimiento, sexo FROM atletas WHERE dni = ?";
		List<AtletaEntity> atletas = db.executeQueryPojo(AtletaEntity.class, sql, dni);
		return atletas.isEmpty() ? null : atletas.get(0);
	}

	/**
	 * Inscribe un atleta en una carrera.
	 */
	public void inscribirAtleta(InscripcionEntity inscripcion) {
		validateNotNull(inscripcion.getIdCarrera(), "El ID de la carrera no puede ser nulo");
		validateNotNull(inscripcion.getIdAtleta(), "El ID del atleta no puede ser nulo");
		validateCondition(!isAtletaInscrito(inscripcion.getIdCarrera(), inscripcion.getIdAtleta()), "El atleta ya está inscrito en esta carrera.");

		// Asignar dorsal
		int dorsal = getLastDorsal(inscripcion.getIdCarrera()) + 1;
		inscripcion.setDorsal(dorsal);

		String sql = "INSERT INTO inscripciones (id_carrera, id_atleta, fecha_inscripcion, estado, cuota, dorsal) VALUES (?, ?, ?, ?, ?, ?)";
		db.executeUpdate(sql, inscripcion.getIdCarrera(), inscripcion.getIdAtleta(), inscripcion.getFechaInscripcion(), inscripcion.getEstado(), inscripcion.getCuota(), inscripcion.getDorsal());
	}

	/**
	 * Obtiene todas las inscripciones para una carrera dada.
	 */
	public List<InscripcionEntity> getInscripcionesByCarrera(int idCarrera) {
		String sql = "SELECT id, id_carrera, id_atleta, fecha_inscripcion, estado, cuota, dorsal FROM inscripciones WHERE id_carrera = ?";
		return db.executeQueryPojo(InscripcionEntity.class, sql, idCarrera);
	}

	/**
	 * Verifica si un atleta ya está inscrito en una carrera.
	 */
	public boolean isAtletaInscrito(int idCarrera, int idAtleta) {
		String sql = "SELECT COUNT(*) FROM inscripciones WHERE id_carrera = ? AND id_atleta = ?";
		List<Object[]> result = db.executeQueryArray(sql, idCarrera, idAtleta);
		return ((Integer) result.get(0)[0]) > 0;
	}

	/**
	 * Obtiene el último número de dorsal asignado en una carrera.
	 */
	public int getLastDorsal(int idCarrera) {
		String sql = "SELECT MAX(dorsal) FROM inscripciones WHERE id_carrera = ?";
		List<Object[]> result = db.executeQueryArray(sql, idCarrera);
		if (result.isEmpty() || result.get(0)[0] == null) {
			return 0;
		}
		return ((Integer) result.get(0)[0]).intValue();
	}

	/**
	 * Obtiene la lista de atletas registrados para una carrera.
	 */
	public List<AtletaEntity> getRegisteredAthletesByCarrera(int idCarrera) {
		String sql = "SELECT a.id, a.dni, a.nombre, a.apellido1, a.apellido2, a.email, a.telefono, a.fecha_nacimiento, a.sexo " +
					 "FROM atletas a JOIN inscripciones i ON a.id = i.id_atleta " +
					 "WHERE i.id_carrera = ?";
		return db.executeQueryPojo(AtletaEntity.class, sql, idCarrera);
	}

	public static final String SQL_LISTA_CARRERAS = 
			"SELECT id,descr," 
			+ " case when ?<inicio then ''" // antes de inscripcion
			+ "   when ?<=fin then '(Abierta)'" // fase 1
			+ "   when ?<fecha then '(Abierta)'" // fase 2
			+ "   when ?=fecha then '(Abierta)'" // fase 3
			+ "   else '' " // despues de fin carrera
			+ " end as abierta" + " from carreras  where fecha>=? order by id";

	/**
	 * Obtiene la lista de carreras futuras (posteriores a una fecha dada) con el id, descripcion
	 * y la indicacion de si tienen inscripcion abierta.
	 * Implementacion usando la utilidad que obtiene una lista de arrays de objetos 
	 * resultado de la ejecucion de una query sql
	 */
	public List<Object[]> getListaCarrerasArray(Date fechaInscripcion) {
		validateNotNull(fechaInscripcion, MSG_FECHA_INSCRIPCION_NO_NULA);
		// concatena los campos deseados en una unica columna pues el objetivo es devolver una lista de strings
		String sql = "SELECT id || '-' || descr || ' ' || abierta as item from (" + SQL_LISTA_CARRERAS + ")";
		String d = Util.dateToIsoString(fechaInscripcion);
		return db.executeQueryArray(sql, d, d, d, d, d);
	}

	/**
	 * Obtiene la lista de carreras activas en forma objetos para una fecha de inscripcion dada
	 */
	public List<CarreraDisplayDTO> getListaCarreras(Date fechaInscripcion) {
		validateNotNull(fechaInscripcion, MSG_FECHA_INSCRIPCION_NO_NULA);
		String sql = "SELECT id,descr," 
				+ " case when ?<inicio then ''" // antes de inscripcion
				+ "   when ?<=fin then '(Abierta)'" // fase 1
				+ "   when ?<fecha then '(Abierta)'" // fase 2
				+ "   when ?=fecha then '(Abierta)'" // fase 3
				+ "   else '' " // despues de fin carrera
				+ " end as abierta" 
				+ " from carreras  where fecha>=? order by id";
		String d = Util.dateToIsoString(fechaInscripcion);
		return db.executeQueryPojo(CarreraDisplayDTO.class, sql, d, d, d, d, d);
	}

	/** 
	 * Obtiene el porcentaje de descuento (valor negativo) o recargo aplicable a una carrera dada por su id cuando se
	 * realiza la inscripcion en una fecha dada.
	 * Causa excepcion si no esta abierta la inscripcion.
	 * Implementacion usando la utilidad que obtiene una lista de arrays de objetos 
	 * restultado de la ejecucion de una query sql
	 */
	public int getDescuentoRecargo(long idCarrera, Date fechaInscripcion) {
		validateNotNull(fechaInscripcion, MSG_FECHA_INSCRIPCION_NO_NULA);
		String sql = "SELECT " 
				+ " case when ?<inicio then NULL" // antes de inscripcion
				+ "   when ?<=fin then -30" // fase 1
				+ "   when ?<fecha then 0" // fase 2
				+ "   when ?=fecha then 50" // fase 3
				+ "   else NULL " 
				+ " end as descuentoRecargo" 
				+ " from carreras where id=? order by id";
		String d = Util.dateToIsoString(fechaInscripcion);
		List<Object[]> rows = db.executeQueryArray(sql, d, d, d, d, idCarrera);
		// determina el valor a devolver o posibles excepciones
		if (rows.isEmpty())
			throw new ApplicationException("Id de carrera no encontrado: " + idCarrera);
		else if (rows.get(0)[0] == null)
			throw new ApplicationException("No es posible la inscripcion en esta fecha");
		else
			return (int) rows.get(0)[0];
	}
	
	/**
	 * Obtiene todos los datos de la carrera con el id indicado
	 */
	public CarreraEntity getCarrera(int id) {
		String sql = "SELECT id,inicio,fin,fecha,descr from carreras where id=?";
		List<CarreraEntity> carreras = db.executeQueryPojo(CarreraEntity.class, sql, id);
		validateCondition(!carreras.isEmpty(), "Id de carrera no encontrado: " + id);
		return carreras.get(0);
	}

	/**
	 * Actualiza las fechas de inscripcion de una carrera
	 */
	public void updateFechasInscripcion(int id, Date inicio, Date fin) {
		CarreraEntity carrera = this.getCarrera(id);
		validateFechasInscripcion(inicio, fin, Util.isoStringToDate(carrera.getFecha()));
		String sql = "UPDATE carreras SET inicio=?, fin=? WHERE id=?";
		db.executeUpdate(sql, Util.dateToIsoString(inicio), Util.dateToIsoString(fin), id);
	}

	private void validateFechasInscripcion(Date inicio, Date fin, Date fecha) {
		validateNotNull(inicio, "La fecha de inicio de inscripcion no puede ser nula");
		validateNotNull(fin, "La fecha de fin de inscripcion no puede ser nula");
		validateNotNull(fecha, "La fecha de fin de carrera no puede ser nula");
		validateCondition(inicio.compareTo(fin) <= 0, "La fecha de inicio no puede ser posterior a la de fin");
		validateCondition(fin.compareTo(fecha) <= 0, "La fecha de fin no puede ser posterior a la de la carrera");
	}

	/* De uso general para validacion de objetos */
	private void validateNotNull(Object obj, String message) {
		if (obj == null)
			throw new ApplicationException(message);
	}

	private void validateCondition(boolean condition, String message) {
		if (!condition)
			throw new ApplicationException(message);
	}
	
}
