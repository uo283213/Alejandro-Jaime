package giis.demo.tkrun;

import javax.swing.JFrame;
import net.miginfocom.swing.MigLayout;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.JButton;
import javax.swing.JComboBox;

import java.awt.Dimension;
import java.awt.SystemColor;
import javax.swing.UIManager;

/**
 * Vista de la pantalla que muestra las carreras activas y permite interactuar con ellas.
 * <br/>Se ha generado con WindowBulder y modificado para ser conforme a MVC teniendo en cuenta:
 * - Se elimina main (es invocada desde CarrerasMain) y se incluye Title en el frame
 * - No se incluye ningun handler de eventos pues estos van en el controlador
 * - Las tablas se encierran en JOptionPane para que se puedan visualizar las cabeceras
 * - Se asinga nombre a las tablas si se van a automatizar la ejecucion de pruebas
 * - Incluye al final los metodos adicionales necesarios para acceder al UI desde el controlador
 */
public class CarrerasView {

	private JFrame frame;
	private JTextField txtFechaHoy;

	private JTable tabCarreras;

	private JLabel descuento;
	private JTable tabDetalle;

	// Nuevos componentes para la gestion de atletas e inscripciones
	private JTextField txtAtletaDni;
	private JTextField txtAtletaNombre;
	private JTextField txtAtletaApellido1;
	private JTextField txtAtletaApellido2;
	private JTextField txtAtletaEmail;
	private JTextField txtAtletaTelefono;
	private JTextField txtAtletaFechaNacimiento;
	private JComboBox<String> cmbAtletaSexo;
	private JButton btnRegistrarNuevoAtleta;
	private JComboBox<AtletaDisplayDTO> cmbSeleccionarAtleta;
	private JButton btnInscribirAtletaACarrera;
	private JTable tabAtletasInscritos;



	/**
	 * Create the application.
	 */
	public CarrerasView() {
		initialize();
	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initialize() {
		frame = new JFrame();
		frame.setTitle("Gestión de Carreras y Atletas");
		frame.setName("CarrerasView");
		frame.setBounds(0, 0, 1000, 700); // Ampliar el tamaño del frame
		frame.setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(new MigLayout("", "[grow][grow]", "[][][][][][][][][][][][][][][][][]")); // Adjusted row constraints for more space

		// Panel de Carreras
		// ... (componentes existentes) ...
		JLabel lblSimulacion = new JLabel("Simulación de la fecha de hoy para mostrar las carreras");
		frame.getContentPane().add(lblSimulacion, "cell 0 0, span 2");

		JLabel lblFechaHoy = new JLabel("Fecha de hoy (formato ISO):");
		frame.getContentPane().add(lblFechaHoy, "cell 0 1, alignx left");

		txtFechaHoy = new JTextField();
		txtFechaHoy.setName("txtFechaHoy");
		frame.getContentPane().add(txtFechaHoy, "cell 0 1,growx, wrap"); // Wrap after the text field
		txtFechaHoy.setColumns(10);


		


		JLabel lblLbltable = new JLabel("Proximas carreras:");
		frame.getContentPane().add(lblLbltable, "cell 0 3");

		tabCarreras = new JTable();
		tabCarreras.setName("tabCarreras");
		tabCarreras.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabCarreras.setDefaultEditor(Object.class, null); // readonly
		JScrollPane tablePanel = new JScrollPane(tabCarreras);
		frame.getContentPane().add(tablePanel, "cell 0 3,grow");

		JLabel lblAlSeleccionarLa = new JLabel("Al seleccionar la tabla (no el combo) muestra detalles");
		frame.getContentPane().add(lblAlSeleccionarLa, "cell 0 4");

		JLabel lblPorcentajeDescuento = new JLabel("Porcentaje de descuento: ");
		frame.getContentPane().add(lblPorcentajeDescuento, "flowx,cell 0 5");

		descuento = new JLabel("##");
		descuento.setName("descuento");
		descuento.setFont(UIManager.getFont("TextField.font"));
		frame.getContentPane().add(descuento, "cell 0 5");

		tabDetalle = new JTable();
		tabDetalle.setName("tabDetalle");
		tabDetalle.setRowSelectionAllowed(false);
		tabDetalle.setDefaultEditor(Object.class, null); // readonly
		tabDetalle.setBackground(SystemColor.control);
		JScrollPane tableDetallePanel = new JScrollPane(tabDetalle);
		tableDetallePanel.setMinimumSize(new Dimension(200, 95));
		tableDetallePanel.setPreferredSize(new Dimension(300, 95));
		frame.getContentPane().add(tableDetallePanel, "cell 0 6,grow");

		// Panel de Gestión de Atletas
		JLabel lblGestionAtletas = new JLabel("Gestión de Atletas");
		frame.getContentPane().add(lblGestionAtletas, "cell 1 7, alignx center");

		JLabel lblAtletaDni = new JLabel("DNI:");
		frame.getContentPane().add(lblAtletaDni, "cell 1 8, split 2, alignx left"); // split 2 to put next component on same row
		txtAtletaDni = new JTextField();
		frame.getContentPane().add(txtAtletaDni, "cell 1 8, growx, wrap"); // wrap to move to next row after this component
		txtAtletaDni.setColumns(10);

		JLabel lblAtletaNombre = new JLabel("Nombre:");
		frame.getContentPane().add(lblAtletaNombre, "cell 1 9, split 2, alignx left");
		txtAtletaNombre = new JTextField();
		frame.getContentPane().add(txtAtletaNombre, "cell 1 9, growx, wrap");
		txtAtletaNombre.setColumns(10);

		JLabel lblAtletaApellido1 = new JLabel("Apellido 1:");
		frame.getContentPane().add(lblAtletaApellido1, "cell 1 10, split 2, alignx left");
		txtAtletaApellido1 = new JTextField();
		frame.getContentPane().add(txtAtletaApellido1, "cell 1 10, growx, wrap");
		txtAtletaApellido1.setColumns(10);

		JLabel lblAtletaApellido2 = new JLabel("Apellido 2:");
		frame.getContentPane().add(lblAtletaApellido2, "cell 1 11, split 2, alignx left");
		txtAtletaApellido2 = new JTextField();
		frame.getContentPane().add(txtAtletaApellido2, "cell 1 11, growx, wrap");
		txtAtletaApellido2.setColumns(10);

		JLabel lblAtletaEmail = new JLabel("Email:");
		frame.getContentPane().add(lblAtletaEmail, "cell 1 12, split 2, alignx left");
		txtAtletaEmail = new JTextField();
		frame.getContentPane().add(txtAtletaEmail, "cell 1 12, growx, wrap");
		txtAtletaEmail.setColumns(10);

		JLabel lblAtletaTelefono = new JLabel("Teléfono:");
		frame.getContentPane().add(lblAtletaTelefono, "cell 1 13, split 2, alignx left");
		txtAtletaTelefono = new JTextField();
		frame.getContentPane().add(txtAtletaTelefono, "cell 1 13, growx, wrap");
		txtAtletaTelefono.setColumns(10);

		JLabel lblAtletaFechaNacimiento = new JLabel("Fecha Nac. (YYYY-MM-DD):");
		frame.getContentPane().add(lblAtletaFechaNacimiento, "cell 1 14, split 2, alignx left");
		txtAtletaFechaNacimiento = new JTextField();
		frame.getContentPane().add(txtAtletaFechaNacimiento, "cell 1 14, growx, wrap");
		txtAtletaFechaNacimiento.setColumns(10);

		JLabel lblAtletaSexo = new JLabel("Sexo:");
		frame.getContentPane().add(lblAtletaSexo, "cell 1 15, split 2, alignx left");
		cmbAtletaSexo = new JComboBox<>(new String[]{"", "H", "M"});
		frame.getContentPane().add(cmbAtletaSexo, "cell 1 15, growx, wrap");

		btnRegistrarNuevoAtleta = new JButton("Registrar Nuevo Atleta");
		frame.getContentPane().add(btnRegistrarNuevoAtleta, "cell 1 16, growx, wrap");

		// Panel de Inscripción a Carrera
		JLabel lblInscripcionCarrera = new JLabel("Inscribir Atleta a Carrera");
		frame.getContentPane().add(lblInscripcionCarrera, "cell 0 7, span 2, alignx center"); // Centered below Carrera details

		JLabel lblSeleccionarAtleta = new JLabel("Seleccionar Atleta:");
		frame.getContentPane().add(lblSeleccionarAtleta, "cell 0 8, alignx left");
		cmbSeleccionarAtleta = new JComboBox<>();
		frame.getContentPane().add(cmbSeleccionarAtleta, "cell 0 8, growx");

		btnInscribirAtletaACarrera = new JButton("Inscribir Atleta Seleccionado en Carrera");
		frame.getContentPane().add(btnInscribirAtletaACarrera, "cell 0 9, growx");

		// Panel de Atletas Inscritos
		JLabel lblAtletasInscritos = new JLabel("Atletas Inscritos en Carrera Seleccionada:");
		frame.getContentPane().add(lblAtletasInscritos, "cell 0 10, alignx left");



		tabAtletasInscritos = new JTable();
		tabAtletasInscritos.setName("tabAtletasInscritos");
		tabAtletasInscritos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabAtletasInscritos.setDefaultEditor(Object.class, null); // readonly
		JScrollPane tableAtletasInscritosPanel = new JScrollPane(tabAtletasInscritos);
		frame.getContentPane().add(tableAtletasInscritosPanel, "cell 0 11,grow, span 2");
	}

	//Getters y Setters anyadidos para acceso desde el controlador (repersentacion compacta)
	public JFrame getFrame() { return this.frame; }
	public String getFechaHoy()  { return this.txtFechaHoy.getText(); }
	public void setFechaHoy(String fechaIso)  { this.txtFechaHoy.setText(fechaIso); }

	public JTable getTablaCarreras() { return this.tabCarreras; }

	public void setDescuento(String descuento) { this.descuento.setText(descuento+"%"); }
	public void setDescuentoNoAplicable() { this.descuento.setText("N/A"); }
	public JTable getDetalleCarrera() { return this.tabDetalle; }

	// Nuevos getters para los componentes de Atleta e Inscripcion
	public JTextField getTxtAtletaDni() { return this.txtAtletaDni; }
	public JTextField getTxtAtletaNombre() { return this.txtAtletaNombre; }
	public JTextField getTxtAtletaApellido1() { return this.txtAtletaApellido1; }
	public JTextField getTxtAtletaApellido2() { return this.txtAtletaApellido2; }
	public JTextField getTxtAtletaEmail() { return this.txtAtletaEmail; }
	public JTextField getTxtAtletaTelefono() { return this.txtAtletaTelefono; }
	public JTextField getTxtAtletaFechaNacimiento() { return this.txtAtletaFechaNacimiento; }
	public JComboBox<String> getCmbAtletaSexo() { return this.cmbAtletaSexo; }
	public JButton getBtnRegistrarNuevoAtleta() { return this.btnRegistrarNuevoAtleta; }
	public JComboBox<AtletaDisplayDTO> getCmbSeleccionarAtleta() { return this.cmbSeleccionarAtleta; }
	public JButton getBtnInscribirAtletaACarrera() { return this.btnInscribirAtletaACarrera; }
	public JTable getTabAtletasInscritos() { return this.tabAtletasInscritos; }


	
}
