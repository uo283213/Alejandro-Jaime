package giis.demo.tkrun;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.ComboBoxModel;
import javax.swing.DefaultComboBoxModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

import giis.demo.util.ApplicationException;
import giis.demo.util.SwingUtil;
import giis.demo.util.Util;

/**
 * Controlador para la funcionalidad de visualizacion de carreras, gestion de atletas e inscripciones.
 * Es el punto de entrada de esta pantalla que se invocará:
 * -instanciando el controlador con la vista y el modelo
 * -ejecutando initController que instalara los manejadores de eventos
 */
public class CarrerasController {
	private CarrerasModel model;
	private CarrerasView view;
	private String lastSelectedKey=""; //recuerda la ultima fila seleccionada para restaurarla cuando cambie la tabla de carreras

	public CarrerasController(CarrerasModel m, CarrerasView v) {
		this.model = m;
		this.view = v;
		//no hay inicializacion especifica del modelo, solo de la vista
		this.initView();
	}
	/**
	 * Inicializacion del controlador: anyade los manejadores de eventos a los objetos del UI.
	 * Cada manejador de eventos se instancia de la misma forma, para que invoque un metodo privado
	 * de este controlador, encerrado en un manejador de excepciones generico para mostrar ventanas
	 * emergentes cuando ocurra algun problema o excepcion controlada.
	 */
	public void initController() {
		// Eventos de gestion de carreras
		view.getTablaCarreras().addMouseListener(new MouseAdapter() {
			@Override
			public void mouseReleased(MouseEvent e) {
				SwingUtil.exceptionWrapper(() -> updateDetail());
			}
		});

		// Eventos de gestion de atletas
		view.getBtnRegistrarNuevoAtleta().addActionListener(e -> SwingUtil.exceptionWrapper(() -> registrarNuevoAtleta()));

		// Eventos de inscripcion
		view.getBtnInscribirAtletaACarrera().addActionListener(e -> SwingUtil.exceptionWrapper(() -> inscribirAtletaACarrera()));
		

		
		// Inicializar el combobox de atletas
		fillAtletaComboBox();
	}
	
	public void initView() {
		// Inicializa la fecha de hoy a un valor que permitira mostrar carreras en diferentes fases 
		// y actualiza los datos de la vista
		view.setFechaHoy("2016-11-10");
		this.getListaCarreras();
		
		// Abre la ventana (sustituye al main generado por WindowBuilder)
		view.getFrame().setVisible(true); 
	}
	
	/**
	 * La obtencion de la lista de carreras solo necesita obtener la lista de objetos del modelo 
	 * y usar metodo de SwingUtil para crear un tablemodel que se asigna finalmente a la tabla.
	 */
	public void getListaCarreras() {
		List<CarreraDisplayDTO> carreras = model.getListaCarreras(Util.isoStringToDate(view.getFechaHoy()));
		TableModel tmodel = SwingUtil.getTableModelFromPojos(carreras, new String[] { "id", "descr", "abierta" }); // Cambiado "estado" por "abierta"
		view.getTablaCarreras().setModel(tmodel);
		SwingUtil.autoAdjustColumns(view.getTablaCarreras());

		// Como se guarda la clave del ultimo elemento seleccionado, restaura la seleccion de los detalles
		this.restoreDetail();


	}
	
	/**
	 * Restaura la informacion del detalle de la carrera para visualizar los valores correspondientes
	 * a la ultima clave almacenada.
	 */
	public void restoreDetail() {
		// Utiliza la ultimo valor de la clave (que se reiniciara si ya no existe en la tabla)
		this.lastSelectedKey = SwingUtil.selectAndGetSelectedKey(view.getTablaCarreras(), this.lastSelectedKey);
		// Si hay clave para seleccionar en la tabla muestra el detalle, si no, lo reinicia
		if ("".equals(this.lastSelectedKey)) {
			view.setDescuentoNoAplicable();
			view.getDetalleCarrera().setModel(new DefaultTableModel());
			view.getTabAtletasInscritos().setModel(new DefaultTableModel()); // Limpiar tabla de atletas inscritos
		} else {
			this.updateDetail();
		}
	}

	/**
	 * Al seleccionar un item de la tabla muestra el detalle con el valor del porcentaje de descuento
	 * de la carrera seleccinada y los valores de esta entidad
	 */
	public void updateDetail() {
		//Obtiene la clave seleccinada y la guarda para recordar la seleccion en futuras interacciones
		this.lastSelectedKey=SwingUtil.getSelectedKey(view.getTablaCarreras());
		int idCarrera=Integer.parseInt(this.lastSelectedKey);
		
		//Detalle de descuento/recargo:
		//Controla excepcion porque el modelo causa excepcion cuando no se puede calcular el descuento
		//y debe indicarse esto en la vista para evitar mostrar datos falsos que se veian antes
		try { 
			int descuento=model.getDescuentoRecargo(idCarrera, Util.isoStringToDate(view.getFechaHoy()));
			view.setDescuento(String.valueOf(descuento));
		} catch (ApplicationException e) {
			view.setDescuentoNoAplicable();
		}
		
		//Detalles de la carrera seleccionada
		CarreraEntity carrera=model.getCarrera(idCarrera);
		TableModel tmodel=SwingUtil.getRecordModelFromPojo(carrera, new String[] {"id", "inicio", "fin", "fecha", "descr"});
		view.getDetalleCarrera().setModel(tmodel);
		SwingUtil.autoAdjustColumns(view.getDetalleCarrera());
		
		// Tambien actualiza la lista de atletas inscritos para la carrera seleccionada
		viewRegisteredAthletes();
	}
	
	/**
	 * Registra un nuevo atleta en el sistema.
	 */
	public void registrarNuevoAtleta() {
	    // Recoger datos de la vista
	    String dni = view.getTxtAtletaDni().getText();
	    String nombre = view.getTxtAtletaNombre().getText();
	    String apellido1 = view.getTxtAtletaApellido1().getText();
	    String apellido2 = view.getTxtAtletaApellido2().getText();
	    String email = view.getTxtAtletaEmail().getText();
	    String telefono = view.getTxtAtletaTelefono().getText();
	    String fechaNacimientoStr = view.getTxtAtletaFechaNacimiento().getText();
	    String sexo = (String) view.getCmbAtletaSexo().getSelectedItem();

	    // Validaciones basicas (podrian ser mas exhaustivas)
	    if (dni.isEmpty() || nombre.isEmpty() || apellido1.isEmpty() || email.isEmpty() || fechaNacimientoStr.isEmpty() || sexo.isEmpty()) {
	        SwingUtil.showError("Todos los campos obligatorios del atleta (DNI, Nombre, Primer Apellido, Email, Fecha Nacimiento, Sexo) deben estar cubiertos.");
	        return;
	    }
	    if (!Util.isValidEmail(email)) {
	    	SwingUtil.showError("El formato del email no es válido.");
	    	return;
	    }
	    try {
	        LocalDate.parse(fechaNacimientoStr);
	    } catch (DateTimeParseException e) {
	        SwingUtil.showError("El formato de la fecha de nacimiento debe ser YYYY-MM-DD.");
	        return;
	    }
	    
	    // Crear entidad Atleta
	    AtletaEntity atleta = new AtletaEntity();
	    atleta.setDni(dni);
	    atleta.setNombre(nombre);
	    atleta.setApellido1(apellido1);
	    atleta.setApellido2(apellido2);
	    atleta.setEmail(email);
	    atleta.setTelefono(telefono);
	    atleta.setFechaNacimiento(fechaNacimientoStr);
	    atleta.setSexo(sexo);

	    try {
	        model.insertAtleta(atleta);
	        SwingUtil.showMessage("Atleta registrado correctamente.","Exito",0);
	        clearAtletaInputFields();
	        fillAtletaComboBox(); // Actualizar combo de atletas
	    } catch (ApplicationException e) {
	        SwingUtil.showError(e.getMessage());
	    }
	}

	/**
	 * Limpia los campos de entrada de datos del atleta.
	 */
	private void clearAtletaInputFields() {
	    view.getTxtAtletaDni().setText("");
	    view.getTxtAtletaNombre().setText("");
	    view.getTxtAtletaApellido1().setText("");
	    view.getTxtAtletaApellido2().setText("");
	    view.getTxtAtletaEmail().setText("");
	    view.getTxtAtletaTelefono().setText("");
	    view.getTxtAtletaFechaNacimiento().setText("");
	    view.getCmbAtletaSexo().setSelectedIndex(0);
	}
	
	/**
	 * Rellena el JComboBox de seleccion de atletas con los atletas existentes.
	 */
	private void fillAtletaComboBox() {
	    List<AtletaEntity> atletas = model.getAtletas();
	    DefaultComboBoxModel<AtletaDisplayDTO> comboModel = new DefaultComboBoxModel<>();
	    for (AtletaEntity atleta : atletas) {
	        comboModel.addElement(new AtletaDisplayDTO(atleta.getId(), atleta.getDni(), atleta.getNombre(), atleta.getApellido1(), atleta.getApellido2()));
	    }
	    view.getCmbSeleccionarAtleta().setModel(comboModel);
	}

	/**
	 * Inscribe al atleta seleccionado en la carrera seleccionada.
	 */
	public void inscribirAtletaACarrera() {
	    // Obtener carrera seleccionada
	    String selectedCarreraId = SwingUtil.getSelectedKey(view.getTablaCarreras());
	    if (selectedCarreraId.isEmpty()) {
	        SwingUtil.showError("Debe seleccionar una carrera para inscribir al atleta.");
	        return;
	    }
	    int idCarrera = Integer.parseInt(selectedCarreraId);

	    // Obtener atleta seleccionado
	    AtletaDisplayDTO selectedAtleta = (AtletaDisplayDTO) view.getCmbSeleccionarAtleta().getSelectedItem();
	    if (selectedAtleta == null) {
	        SwingUtil.showError("Debe seleccionar un atleta para inscribir.");
	        return;
	    }
	    int idAtleta = selectedAtleta.getId();

	    // Crear entidad Inscripcion
	    InscripcionEntity inscripcion = new InscripcionEntity();
	    inscripcion.setIdCarrera(idCarrera);
	    inscripcion.setIdAtleta(idAtleta);
	    inscripcion.setFechaInscripcion(view.getFechaHoy()); // Usar la fecha de hoy de la vista
	    inscripcion.setEstado("Inscrito"); // Estado inicial
	    
	    // Calcular cuota (ejemplo simplificado: podria ser mas complejo)
	    int descuentoRecargo = model.getDescuentoRecargo(idCarrera, Util.isoStringToDate(view.getFechaHoy()));
	    double cuotaBase = 100.0; // Ejemplo de cuota base
	    double cuotaFinal = cuotaBase * (100 + descuentoRecargo) / 100.0;
	    inscripcion.setCuota(cuotaFinal);

	    try {
	        model.inscribirAtleta(inscripcion);
	        SwingUtil.showMessage("Atleta inscrito correctamente en la carrera.","Exito", 0);
	        viewRegisteredAthletes(); // Actualizar la tabla de inscritos
	    } catch (ApplicationException e) {
	        SwingUtil.showError(e.getMessage());
	    }
	}
	
	/**
	 * Muestra los atletas inscritos para la carrera seleccionada.
	 */
	public void viewRegisteredAthletes() {
	    String selectedCarreraId = SwingUtil.getSelectedKey(view.getTablaCarreras());
	    if (selectedCarreraId.isEmpty()) {
	        view.getTabAtletasInscritos().setModel(new DefaultTableModel()); // Limpiar tabla
	        return;
	    }
	    int idCarrera = Integer.parseInt(selectedCarreraId);
	    List<AtletaEntity> atletasInscritos = model.getRegisteredAthletesByCarrera(idCarrera);
	    TableModel tmodel = SwingUtil.getTableModelFromPojos(atletasInscritos, 
	    		new String[] {"id", "dni", "nombre", "apellido1", "apellido2", "email", "telefono", "fechaNacimiento", "sexo"});
	    view.getTabAtletasInscritos().setModel(tmodel);
	    SwingUtil.autoAdjustColumns(view.getTabAtletasInscritos());
	}
}
