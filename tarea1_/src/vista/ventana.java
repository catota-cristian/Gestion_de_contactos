package vista;

import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JButton;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JProgressBar;
import javax.swing.table.DefaultTableModel;
import javax.swing.ListSelectionModel;
import javax.swing.JTextArea;

import controlador.logica_ventana;

public class ventana extends JFrame {

    public JPanel contentPane;
    public JTextField txt_nombres;
    public JTextField txt_telefono;
    public JTextField txt_email;
    public JTextField txt_filtro;  // Campo para filtrar tabla
    public JCheckBox chb_favorito;
    public JComboBox<String> cmb_categoria;
    public JButton btn_add;
    public JButton btn_modificar;
    public JButton btn_eliminar;
    public JButton btn_exportar;   // Botón para exportar CSV
    public JTable tablaContactos;   // Tabla en lugar de JList
    public DefaultTableModel modeloTabla;  // Modelo de la tabla
    public JProgressBar progressBar;  // Barra de progreso
    public JTabbedPane tabbedPane;    // Pestañas
    public JTextArea txtEstadisticas;  // Área para mostrar estadísticas

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ventana frame = new ventana();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ventana() {
        setTitle("GESTION DE CONTACTOS");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setBounds(100, 100, 1200, 750);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ========== CREAR PESTAÑAS ==========
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setBounds(10, 10, 1160, 690);
        contentPane.add(tabbedPane);

        // ========== PESTAÑA 1: CONTACTOS ==========
        JPanel panelContactos = new JPanel();
        panelContactos.setLayout(null);
        tabbedPane.addTab("Contactos", panelContactos);

        // Etiquetas y campos de texto
        JLabel lbl_etiqueta1 = new JLabel("NOMBRES:");
        lbl_etiqueta1.setBounds(25, 20, 89, 13);
        lbl_etiqueta1.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelContactos.add(lbl_etiqueta1);

        JLabel lbl_etiqueta2 = new JLabel("TELEFONO:");
        lbl_etiqueta2.setBounds(25, 60, 89, 13);
        lbl_etiqueta2.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelContactos.add(lbl_etiqueta2);

        JLabel lbl_etiqueta3 = new JLabel("EMAIL:");
        lbl_etiqueta3.setBounds(25, 100, 89, 13);
        lbl_etiqueta3.setFont(new Font("Tahoma", Font.BOLD, 15));
        panelContactos.add(lbl_etiqueta3);

        txt_nombres = new JTextField();
        txt_nombres.setBounds(124, 10, 400, 31);
        txt_nombres.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelContactos.add(txt_nombres);

        txt_telefono = new JTextField();
        txt_telefono.setBounds(124, 50, 400, 31);
        txt_telefono.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelContactos.add(txt_telefono);

        txt_email = new JTextField();
        txt_email.setBounds(124, 90, 400, 31);
        txt_email.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelContactos.add(txt_email);

        chb_favorito = new JCheckBox("CONTACTO FAVORITO");
        chb_favorito.setBounds(25, 140, 200, 25);
        chb_favorito.setFont(new Font("Tahoma", Font.PLAIN, 15));
        panelContactos.add(chb_favorito);

        cmb_categoria = new JComboBox<String>();
        cmb_categoria.setBounds(230, 140, 294, 25);
        panelContactos.add(cmb_categoria);

        String[] categorias = {"Elija una Categoria", "Familia", "Amigos", "Trabajo"};
        for (String categoria : categorias) {
            cmb_categoria.addItem(categoria);
        }

        // Botones
        btn_add = new JButton("AGREGAR");
        btn_add.setFont(new Font("Tahoma", Font.PLAIN, 14));
        btn_add.setBounds(560, 10, 120, 40);
        panelContactos.add(btn_add);

        btn_modificar = new JButton("MODIFICAR");
        btn_modificar.setFont(new Font("Tahoma", Font.PLAIN, 14));
        btn_modificar.setBounds(690, 10, 120, 40);
        panelContactos.add(btn_modificar);

        btn_eliminar = new JButton("ELIMINAR");
        btn_eliminar.setFont(new Font("Tahoma", Font.PLAIN, 14));
        btn_eliminar.setBounds(820, 10, 120, 40);
        panelContactos.add(btn_eliminar);

        btn_exportar = new JButton("EXPORTAR CSV");
        btn_exportar.setFont(new Font("Tahoma", Font.PLAIN, 14));
        btn_exportar.setBounds(950, 10, 150, 40);
        panelContactos.add(btn_exportar);

        // Etiqueta y campo de filtro
        JLabel lbl_filtro = new JLabel("FILTRAR:");
        lbl_filtro.setFont(new Font("Tahoma", Font.BOLD, 14));
        lbl_filtro.setBounds(25, 190, 80, 25);
        panelContactos.add(lbl_filtro);

        txt_filtro = new JTextField();
        txt_filtro.setBounds(105, 190, 300, 25);
        txt_filtro.setFont(new Font("Tahoma", Font.PLAIN, 14));
        panelContactos.add(txt_filtro);

        // Tabla de contactos
        String[] columnas = {"Nombre", "Teléfono", "Email", "Categoría", "Favorito"};
        modeloTabla = new DefaultTableModel(columnas, 0);
        tablaContactos = new JTable(modeloTabla);
        tablaContactos.setFont(new Font("Tahoma", Font.PLAIN, 13));
        tablaContactos.setRowHeight(25);
        tablaContactos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollTabla = new JScrollPane(tablaContactos);
        scrollTabla.setBounds(25, 230, 1100, 350);
        panelContactos.add(scrollTabla);

        // Barra de progreso
        progressBar = new JProgressBar();
        progressBar.setBounds(25, 600, 1100, 20);
        progressBar.setStringPainted(true);
        progressBar.setVisible(true);
        panelContactos.add(progressBar);

        // ========== PESTAÑA 2: ESTADÍSTICAS ==========
        JPanel panelEstadisticas = new JPanel();
        panelEstadisticas.setLayout(null);
        tabbedPane.addTab("Estadísticas", panelEstadisticas);

        JLabel lblEstadisticas = new JLabel("ESTADÍSTICAS DE CONTACTOS");
        lblEstadisticas.setFont(new Font("Tahoma", Font.BOLD, 18));
        lblEstadisticas.setBounds(400, 20, 350, 30);
        panelEstadisticas.add(lblEstadisticas);

        txtEstadisticas = new JTextArea();
        txtEstadisticas.setFont(new Font("Tahoma", Font.PLAIN, 14));
        txtEstadisticas.setEditable(false);
        JScrollPane scrollEstadisticas = new JScrollPane(txtEstadisticas);
        scrollEstadisticas.setBounds(50, 70, 1050, 500);
        panelEstadisticas.add(scrollEstadisticas);

        // Instanciar controlador
        logica_ventana lv = new logica_ventana(this);
    }
}
