package com.clubdeportivo.vista;

import com.clubdeportivo.dao.CanchaDAO;
import com.clubdeportivo.dao.ReservaDAO;
import com.clubdeportivo.modelo.Cancha;
import com.clubdeportivo.modelo.Reserva;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;

public class VentanaPrincipal extends JFrame {

    private ReservaDAO dao = new ReservaDAO();
    private CanchaDAO daoCancha = new CanchaDAO();

    // Celeste tipo Manchester City
    private final Color CELESTE = new Color(108, 171, 221);

    // Canchas cargadas desde la base (para saber el precio y si estan en mantenimiento)
    private ArrayList<Cancha> listaCanchas = new ArrayList<>();

    // Reservas que se estan mostrando en la tabla (misma posicion que las filas)
    private ArrayList<Reserva> reservasMostradas = new ArrayList<>();

    private JComboBox<String> comboCancha;
    private JComboBox<String> comboCriterio;
    private JTextField txtCliente, txtFecha, txtHora, txtFiltro;
    private JTable tabla;
    private DefaultTableModel modelo;
    private JButton btnAgregar, btnModificar, btnEliminar, btnLimpiar;
    private JButton btnDisponibilidad, btnEstado, btnFiltrar, btnQuitarFiltro;
    private int idSeleccionado = -1; // -1 significa que no hay ninguna fila elegida

    public VentanaPrincipal() {
        super("Club Deportivo - Gestión de Reservas");
        initComponents();
        agregarEventos();
        cargarCanchas();
        cargarTabla();
    }

    private void initComponents() {
        setSize(920, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CELESTE);

        // Panel de arriba: el logo
        JPanel panelLogo = new JPanel();
        panelLogo.setBackground(CELESTE);
        JLabel lblLogo = new JLabel();
        URL urlLogo = getClass().getResource("/logo.png");
        if (urlLogo != null) {
            ImageIcon icono = new ImageIcon(urlLogo);
            Image imagen = icono.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(imagen));
        }
        panelLogo.add(lblLogo);
        add(panelLogo, BorderLayout.NORTH);

        // Panel central: formulario + tabla
        JPanel panelCentral = new JPanel(new BorderLayout());
        panelCentral.setBackground(CELESTE);

    // Formulario
JPanel panelForm = new JPanel(new GridBagLayout());
panelForm.setBackground(CELESTE);
panelForm.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

GridBagConstraints gbc = new GridBagConstraints();
gbc.insets = new Insets(5, 5, 5, 5); // Separación prolija entre campos
gbc.anchor = GridBagConstraints.WEST;

comboCancha = new JComboBox<>();
comboCancha.setPreferredSize(new Dimension(250, 26));

txtCliente = new JTextField();
txtCliente.setPreferredSize(new Dimension(250, 26));

txtFecha = new JTextField();
txtFecha.setPreferredSize(new Dimension(250, 26));

txtHora = new JTextField();
txtHora.setPreferredSize(new Dimension(250, 26));

// Fila 0: Cancha (etiqueta y combo pegados)
gbc.gridx = 0;
gbc.gridy = 0;
gbc.fill = GridBagConstraints.NONE;
panelForm.add(new JLabel("Cancha:"), gbc);

gbc.gridx = 1;
gbc.fill = GridBagConstraints.HORIZONTAL;
panelForm.add(comboCancha, gbc);

// Fila 1: Cliente
gbc.gridx = 0;
gbc.gridy = 1;
gbc.fill = GridBagConstraints.NONE;
panelForm.add(new JLabel("Cliente:"), gbc);

gbc.gridx = 1;
gbc.fill = GridBagConstraints.HORIZONTAL;
panelForm.add(txtCliente, gbc);

// Fila 2: Fecha
gbc.gridx = 0;
gbc.gridy = 2;
gbc.fill = GridBagConstraints.NONE;
panelForm.add(new JLabel("Fecha (dd/mm/aaaa):"), gbc);

gbc.gridx = 1;
gbc.fill = GridBagConstraints.HORIZONTAL;
panelForm.add(txtFecha, gbc);

// Fila 3: Hora
gbc.gridx = 0;
gbc.gridy = 3;
gbc.fill = GridBagConstraints.NONE;
panelForm.add(new JLabel("Hora (HH:mm):"), gbc);

gbc.gridx = 1;
gbc.fill = GridBagConstraints.HORIZONTAL;
panelForm.add(txtHora, gbc);

// Botones (en su propia fila, abajo del formulario)
btnAgregar = new JButton("Agregar");
btnModificar = new JButton("Modificar");
btnEliminar = new JButton("Eliminar");
btnLimpiar = new JButton("Limpiar");
btnDisponibilidad = new JButton("Consultar Disponibilidad");
btnEstado = new JButton("Cambiar Mantenimiento");

JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
panelBotones.setBackground(CELESTE);
panelBotones.add(btnAgregar);
panelBotones.add(btnModificar);
panelBotones.add(btnEliminar);
panelBotones.add(btnLimpiar);
panelBotones.add(btnDisponibilidad);
panelBotones.add(btnEstado);

JPanel panelSuperiorForm = new JPanel(new BorderLayout(5, 5));
panelSuperiorForm.setBackground(CELESTE);
panelSuperiorForm.add(panelForm, BorderLayout.CENTER);
panelSuperiorForm.add(panelBotones, BorderLayout.SOUTH);
panelCentral.add(panelSuperiorForm, BorderLayout.NORTH);
        // Panel de filtro
        JPanel panelFiltro = new JPanel();
        panelFiltro.setBackground(CELESTE);
        panelFiltro.add(new JLabel("Filtrar por:"));
        comboCriterio = new JComboBox<>(new String[]{"Cliente", "Cancha", "Fecha"});
        panelFiltro.add(comboCriterio);
        txtFiltro = new JTextField(12);
        panelFiltro.add(txtFiltro);
        btnFiltrar = new JButton("Filtrar");
        panelFiltro.add(btnFiltrar);
        btnQuitarFiltro = new JButton("Quitar Filtro");
        panelFiltro.add(btnQuitarFiltro);

        // Tabla
        String[] columnas = {"Código", "Cancha", "Cliente", "Fecha", "Hora", "Precio x hora"};
        modelo = new DefaultTableModel(columnas, 0) {
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        tabla = new JTable(modelo);
        JScrollPane scroll = new JScrollPane(tabla);

        JPanel panelTabla = new JPanel(new BorderLayout());
        panelTabla.setBackground(CELESTE);
        panelTabla.add(panelFiltro, BorderLayout.NORTH);
        panelTabla.add(scroll, BorderLayout.CENTER);

        panelCentral.add(panelTabla, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);
    }

    private void agregarEventos() {
        btnAgregar.addActionListener(e -> agregarReserva());
        btnModificar.addActionListener(e -> modificarReserva());
        btnEliminar.addActionListener(e -> eliminarReserva());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnDisponibilidad.addActionListener(e -> consultarDisponibilidad());
        btnEstado.addActionListener(e -> cambiarMantenimiento());
        btnFiltrar.addActionListener(e -> aplicarFiltro());
        btnQuitarFiltro.addActionListener(e -> {
            txtFiltro.setText("");
            cargarTabla();
        });

        // al hacer click en una fila de la tabla, cargo los datos en el formulario
        tabla.getSelectionModel().addListSelectionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && fila < reservasMostradas.size()) {
                Reserva r = reservasMostradas.get(fila);
                idSeleccionado = r.getIdReserva();
                seleccionarCanchaPorId(r.getIdCancha());
                txtCliente.setText(r.getCliente());
                txtFecha.setText(r.getFecha());
                txtHora.setText(r.getHora());
            }
        });
    }

    // Carga el desplegable de canchas desde la base de datos
    private void cargarCanchas() {
        comboCancha.removeAllItems();
        try {
            listaCanchas = daoCancha.listarTodas();
            for (Cancha c : listaCanchas) {
                String texto = c.getTipo() + " - " + c.getNombre() + " ($" + c.getPrecio() + ")";
                if (c.isEnMantenimiento()) {
                    texto += " [EN MANTENIMIENTO]";
                }
                comboCancha.addItem(texto);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    // Devuelve la cancha elegida actualmente en el combo
    private Cancha getCanchaSeleccionada() {
        int indice = comboCancha.getSelectedIndex();
        if (indice < 0 || indice >= listaCanchas.size()) return null;
        return listaCanchas.get(indice);
    }

    // Deja elegida en el combo la cancha que tenga ese id
    private void seleccionarCanchaPorId(int idCancha) {
        for (int i = 0; i < listaCanchas.size(); i++) {
            if (listaCanchas.get(i).getIdCancha() == idCancha) {
                comboCancha.setSelectedIndex(i);
                return;
            }
        }
    }

    private boolean validarCampos() {
        if (getCanchaSeleccionada() == null) {
            JOptionPane.showMessageDialog(this, "Elegí una cancha");
            return false;
        }
        if (txtCliente.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre del cliente no puede estar vacío");
            return false;
        }
        if (txtCliente.getText().trim().length() > 30) {
            JOptionPane.showMessageDialog(this, "El nombre del cliente es muy largo (máximo 30 letras)");
            return false;
        }
        if (!txtFecha.getText().matches("\\d{2}/\\d{2}/\\d{4}")) {
            JOptionPane.showMessageDialog(this, "La fecha tiene que tener el formato dd/mm/aaaa");
            return false;
        }
        if (!txtHora.getText().matches("\\d{2}:\\d{2}")) {
            JOptionPane.showMessageDialog(this, "La hora tiene que tener el formato HH:mm");
            return false;
        }
        return true;
    }

    private void agregarReserva() {
        if (!validarCampos()) return;
        Cancha cancha = getCanchaSeleccionada();
        String fecha = txtFecha.getText();
        String hora = txtHora.getText();

        // Regla de negocio 1: no se puede reservar una cancha en mantenimiento
        if (cancha.isEnMantenimiento()) {
            JOptionPane.showMessageDialog(this,
                    cancha.getNombre() + " está en mantenimiento, no se puede reservar.",
                    "No disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Regla de negocio 2: no se puede reservar una cancha ya reservada en esa fecha y hora
            if (dao.estaOcupada(cancha.getIdCancha(), fecha, hora, -1)) {
                JOptionPane.showMessageDialog(this,
                        "Esa cancha ya está reservada ese día a esa hora.",
                        "No disponible", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dao.agregar(cancha.getIdCancha(), txtCliente.getText().trim(), fecha, hora);
            JOptionPane.showMessageDialog(this, "Reserva agregada. Precio por hora: $" + cancha.getPrecio());
            limpiarFormulario();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    private void modificarReserva() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Primero seleccioná una reserva de la tabla");
            return;
        }
        if (!validarCampos()) return;
        Cancha cancha = getCanchaSeleccionada();
        String fecha = txtFecha.getText();
        String hora = txtHora.getText();

        if (cancha.isEnMantenimiento()) {
            JOptionPane.showMessageDialog(this,
                    cancha.getNombre() + " está en mantenimiento, no se puede reservar.",
                    "No disponible", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // idSeleccionado se excluye para no chocar contra si misma
            if (dao.estaOcupada(cancha.getIdCancha(), fecha, hora, idSeleccionado)) {
                JOptionPane.showMessageDialog(this,
                        "Esa cancha ya está reservada ese día a esa hora.",
                        "No disponible", JOptionPane.WARNING_MESSAGE);
                return;
            }

            dao.modificar(idSeleccionado, cancha.getIdCancha(), txtCliente.getText().trim(), fecha, hora);
            JOptionPane.showMessageDialog(this, "Reserva modificada");
            limpiarFormulario();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    // Consulta si la cancha elegida esta libre, ocupada o en mantenimiento,
    // sin guardar nada todavia
    private void consultarDisponibilidad() {
        Cancha cancha = getCanchaSeleccionada();
        if (cancha == null) {
            JOptionPane.showMessageDialog(this, "Elegí una cancha");
            return;
        }
        String fecha = txtFecha.getText();
        String hora = txtHora.getText();

        if (cancha.isEnMantenimiento()) {
            JOptionPane.showMessageDialog(this,
                    cancha.getNombre() + " está EN MANTENIMIENTO",
                    "Disponibilidad", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!fecha.matches("\\d{2}/\\d{2}/\\d{4}") || !hora.matches("\\d{2}:\\d{2}")) {
            JOptionPane.showMessageDialog(this, "Completá fecha (dd/mm/aaaa) y hora (HH:mm) para consultar");
            return;
        }

        try {
            int idAExcluir = (idSeleccionado == -1) ? -1 : idSeleccionado;
            boolean ocupada = dao.estaOcupada(cancha.getIdCancha(), fecha, hora, idAExcluir);
            if (ocupada) {
                JOptionPane.showMessageDialog(this,
                        cancha.getNombre() + " está RESERVADA el " + fecha + " a las " + hora,
                        "Disponibilidad", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        cancha.getNombre() + " está DISPONIBLE el " + fecha + " a las " + hora,
                        "Disponibilidad", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    // Pone la cancha elegida en mantenimiento, o la vuelve a dejar disponible
    private void cambiarMantenimiento() {
        Cancha cancha = getCanchaSeleccionada();
        if (cancha == null) {
            JOptionPane.showMessageDialog(this, "Elegí una cancha");
            return;
        }
        String nuevoEstado = cancha.isEnMantenimiento() ? "Disponible" : "En mantenimiento";

        try {
            int id = cancha.getIdCancha();
            daoCancha.cambiarEstado(id, nuevoEstado);
            cargarCanchas();
            seleccionarCanchaPorId(id);
            JOptionPane.showMessageDialog(this,
                    cancha.getNombre() + " ahora está: " + nuevoEstado.toUpperCase());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    private void eliminarReserva() {
        if (idSeleccionado == -1) {
            JOptionPane.showMessageDialog(this, "Primero seleccioná una reserva de la tabla");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Seguro que querés eliminar esta reserva?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirmacion != JOptionPane.YES_OPTION) return;

        try {
            dao.eliminar(idSeleccionado);
            JOptionPane.showMessageDialog(this, "Reserva eliminada");
            limpiarFormulario();
            cargarTabla();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        if (comboCancha.getItemCount() > 0) comboCancha.setSelectedIndex(0);
        txtCliente.setText("");
        txtFecha.setText("");
        txtHora.setText("");
        tabla.clearSelection();
    }

    // Muestra una lista de reservas en la tabla
    private void mostrarEnTabla(ArrayList<Reserva> lista) {
        reservasMostradas = lista;
        idSeleccionado = -1;
        modelo.setRowCount(0);
        for (Reserva r : lista) {
            modelo.addRow(new Object[]{r.getIdReserva(), r.getNombreCancha(), r.getCliente(),
                    r.getFecha(), r.getHora(), r.getPrecio()});
        }
    }

    private void cargarTabla() {
        try {
            mostrarEnTabla(dao.listarTodas());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }

    // Filtra la tabla segun lo que se eligio en comboCriterio (Cliente/Cancha/Fecha)
    private void aplicarFiltro() {
        String texto = txtFiltro.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribí algo para filtrar");
            return;
        }
        String criterio = (String) comboCriterio.getSelectedItem();

        try {
            ArrayList<Reserva> lista = dao.filtrar(criterio, texto);
            if (lista.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No se encontraron reservas con ese filtro");
            }
            mostrarEnTabla(lista);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error de conexión: " + ex.getMessage());
        }
    }
}
