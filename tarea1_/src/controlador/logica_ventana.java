package controlador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import vista.ventana;
import modelo.persona;
import modelo.personaDAO;

public class logica_ventana implements ActionListener {
    private ventana vista;
    private List<persona> contactos;
    private personaDAO dao;
    private TableRowSorter<DefaultTableModel> sorter; // Para ordenar y filtrar

    public logica_ventana(ventana vista) {
        this.vista = vista;
        this.dao = new personaDAO(new persona());
        cargarContactos(); // Cargar al inicio
        
        // Agregar listeners a los botones
        vista.btn_add.addActionListener(this);
        vista.btn_modificar.addActionListener(this);
        vista.btn_eliminar.addActionListener(this);
        vista.btn_exportar.addActionListener(this);
        
        // Listener para el filtro (mientras escribes busca)
        vista.txt_filtro.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filtrarTabla();
            }
        });
        
        // Listener de teclado para atajos (Ctrl+G, Ctrl+E, Ctrl+F)
        vista.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_G) {
                    agregarContacto();
                } else if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_E) {
                    exportarCSV();
                } else if (e.isControlDown() && e.getKeyCode() == KeyEvent.VK_F) {
                    vista.txt_filtro.requestFocus();
                }
            }
        });
        
        // Clic derecho en la tabla
        vista.tablaContactos.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON3) { // Clic derecho
                    int fila = vista.tablaContactos.rowAtPoint(e.getPoint());
                    if (fila != -1) {
                        vista.tablaContactos.setRowSelectionInterval(fila, fila);
                        mostrarMenuContextual(e.getX(), e.getY(), fila);
                    }
                }
            }
        });
        
        // Configurar ordenamiento de la tabla
        sorter = new TableRowSorter<>(vista.modeloTabla);
        vista.tablaContactos.setRowSorter(sorter);
        
        // Hacer que la ventana pueda escuchar teclas
        vista.setFocusable(true);
        vista.requestFocus();
    }
    
    // Método para cargar contactos desde el archivo
    private void cargarContactos() {
        try {
            // Mostrar barra de progreso al 30%
            vista.progressBar.setValue(30);
            vista.progressBar.setString("Cargando contactos...");
            
            contactos = dao.leerArchivo();
            actualizarTabla();
            
            // Barra al 100% y luego reiniciar
            vista.progressBar.setValue(100);
            vista.progressBar.setString("Listo!");
            
            // Esperar 1 segundo y reiniciar barra
            new Thread(() -> {
                try { Thread.sleep(1000); } catch (Exception e) {}
                vista.progressBar.setValue(0);
                vista.progressBar.setString("");
            }).start();
            
            actualizarEstadisticas(); // Actualizar pestaña de estadísticas
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista, "Error al cargar contactos");
            vista.progressBar.setValue(0);
        }
    }
    
    // Mostrar los contactos en la tabla
    private void actualizarTabla() {
        vista.modeloTabla.setRowCount(0); // Limpiar tabla
        for (persona p : contactos) {
            Object[] fila = {
                p.getNombre(),
                p.getTelefono(),
                p.getEmail(),
                p.getCategoria(),
                p.isFavorito() ? "Sí" : "No"
            };
            vista.modeloTabla.addRow(fila);
        }
    }
    
    // Filtrar la tabla según lo que escribes
    private void filtrarTabla() {
        String texto = vista.txt_filtro.getText();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto, 0)); // Filtra por nombre (columna 0)
        }
    }
    
    // Agregar un nuevo contacto
    private void agregarContacto() {
        String nombre = vista.txt_nombres.getText();
        String telefono = vista.txt_telefono.getText();
        String email = vista.txt_email.getText();
        String categoria = vista.cmb_categoria.getSelectedItem().toString();
        boolean favorito = vista.chb_favorito.isSelected();
        
        if (nombre.isEmpty() || telefono.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "¡Llena todos los campos!");
            return;
        }
        
        if (categoria.equals("Elija una Categoria")) {
            JOptionPane.showMessageDialog(vista, "¡Elige una categoría!");
            return;
        }
        
        persona nuevo = new persona(nombre, telefono, email, categoria, favorito);
        dao.escribirArchivo(nuevo); // Guardar en archivo
        cargarContactos(); // Recargar lista
        limpiarCampos();
        JOptionPane.showMessageDialog(vista, "¡Contacto agregado!");
    }
    
    // Modificar contacto seleccionado
    private void modificarContacto() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "¡Selecciona un contacto!");
            return;
        }
        
        // Obtener el índice real (por si hay filtro aplicado)
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        
        String nombre = vista.txt_nombres.getText();
        String telefono = vista.txt_telefono.getText();
        String email = vista.txt_email.getText();
        String categoria = vista.cmb_categoria.getSelectedItem().toString();
        boolean favorito = vista.chb_favorito.isSelected();
        
        if (nombre.isEmpty() || telefono.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(vista, "¡Llena todos los campos!");
            return;
        }
        
        contactos.get(indiceReal).setNombre(nombre);
        contactos.get(indiceReal).setTelefono(telefono);
        contactos.get(indiceReal).setEmail(email);
        contactos.get(indiceReal).setCategoria(categoria);
        contactos.get(indiceReal).setFavorito(favorito);
        
        try {
            dao.actualizarContactos(contactos);
            cargarContactos();
            limpiarCampos();
            JOptionPane.showMessageDialog(vista, "¡Contacto modificado!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista, "Error al modificar");
        }
    }
    
    // Eliminar contacto seleccionado
    private void eliminarContacto() {
        int fila = vista.tablaContactos.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(vista, "¡Selecciona un contacto!");
            return;
        }
        
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        String nombre = contactos.get(indiceReal).getNombre();
        
        int confirm = JOptionPane.showConfirmDialog(vista, 
            "¿Eliminar a " + nombre + "?", "Confirmar", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            contactos.remove(indiceReal);
            try {
                dao.actualizarContactos(contactos);
                cargarContactos();
                limpiarCampos();
                JOptionPane.showMessageDialog(vista, "¡Contacto eliminado!");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(vista, "Error al eliminar");
            }
        }
    }
    
    // Exportar a CSV
    private void exportarCSV() {
        vista.progressBar.setValue(50);
        vista.progressBar.setString("Exportando...");
        
        try {
            FileWriter writer = new FileWriter("contactos_exportados.csv");
            writer.append("Nombre,Teléfono,Email,Categoría,Favorito\n");
            
            for (persona p : contactos) {
                writer.append(p.getNombre()).append(",");
                writer.append(p.getTelefono()).append(",");
                writer.append(p.getEmail()).append(",");
                writer.append(p.getCategoria()).append(",");
                writer.append(p.isFavorito() ? "Sí" : "No").append("\n");
            }
            
            writer.flush();
            writer.close();
            
            vista.progressBar.setValue(100);
            vista.progressBar.setString("Exportado!");
            new Thread(() -> {
                try { Thread.sleep(1000); } catch (Exception e) {}
                vista.progressBar.setValue(0);
                vista.progressBar.setString("");
            }).start();
            
            JOptionPane.showMessageDialog(vista, "¡Exportado a contactos_exportados.csv!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(vista, "Error al exportar");
            vista.progressBar.setValue(0);
        }
    }
    
    // Mostrar menú con clic derecho
    private void mostrarMenuContextual(int x, int y, int fila) {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem itemEditar = new JMenuItem("Editar contacto");
        JMenuItem itemEliminar = new JMenuItem("Eliminar contacto");
        
        int indiceReal = vista.tablaContactos.convertRowIndexToModel(fila);
        persona p = contactos.get(indiceReal);
        
        itemEditar.addActionListener(e -> {
            vista.txt_nombres.setText(p.getNombre());
            vista.txt_telefono.setText(p.getTelefono());
            vista.txt_email.setText(p.getEmail());
            vista.cmb_categoria.setSelectedItem(p.getCategoria());
            vista.chb_favorito.setSelected(p.isFavorito());
        });
        
        itemEliminar.addActionListener(e -> eliminarContacto());
        
        menu.add(itemEditar);
        menu.add(itemEliminar);
        menu.show(vista.tablaContactos, x, y);
    }
    
    // Actualizar la pestaña de estadísticas
    private void actualizarEstadisticas() {
        int total = contactos.size();
        int familia = 0, amigos = 0, trabajo = 0, favoritos = 0;
        
        for (persona p : contactos) {
            switch (p.getCategoria()) {
                case "Familia": familia++; break;
                case "Amigos": amigos++; break;
                case "Trabajo": trabajo++; break;
            }
            if (p.isFavorito()) favoritos++;
        }
        
        String texto = "========== RESUMEN DE CONTACTOS ==========\n\n";
        texto += "📋 Total de contactos: " + total + "\n\n";
        texto += "📂 POR CATEGORÍA:\n";
        texto += "   • Familia: " + familia + "\n";
        texto += "   • Amigos: " + amigos + "\n";
        texto += "   • Trabajo: " + trabajo + "\n\n";
        texto += "⭐ Contactos favoritos: " + favoritos + "\n";
        texto += "📊 Porcentaje de favoritos: " + (total > 0 ? (favoritos * 100 / total) : 0) + "%\n";
        
        vista.txtEstadisticas.setText(texto);
    }
    
    // Limpiar campos del formulario
    private void limpiarCampos() {
        vista.txt_nombres.setText("");
        vista.txt_telefono.setText("");
        vista.txt_email.setText("");
        vista.chb_favorito.setSelected(false);
        vista.cmb_categoria.setSelectedIndex(0);
        vista.txt_filtro.setText("");
        vista.requestFocus();
    }
    
    // Escuchar los botones
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == vista.btn_add) {
            agregarContacto();
        } else if (e.getSource() == vista.btn_modificar) {
            modificarContacto();
        } else if (e.getSource() == vista.btn_eliminar) {
            eliminarContacto();
        } else if (e.getSource() == vista.btn_exportar) {
            exportarCSV();
        }
    }
}