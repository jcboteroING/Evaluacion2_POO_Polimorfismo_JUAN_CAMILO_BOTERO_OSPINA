import modelos.*;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FrmLogistica extends JFrame {

    private JTable tblEnvios;
    private JPanel pnlEditar;

    private JTextField txtCodigo, txtCliente, txtPeso, txtDistancia;
    private JComboBox<String> cmbTipo;

    private Envio[] envios = new Envio[100];
    private int contador = 0;
    private double total = 0;

    public FrmLogistica() {

        setTitle("Operador Logístico");
        setSize(750, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TOOLBAR CON ICONOS
        JToolBar toolbar = new JToolBar();
        toolbar.setLayout(new FlowLayout(FlowLayout.LEFT));

        JButton btnAgregar = new JButton();
        btnAgregar.setIcon(new ImageIcon(getClass().getResource("/iconos/AgregarEnvio.png")));
        btnAgregar.setToolTipText("Agregar Envío");
        btnAgregar.addActionListener(e -> mostrarFormulario());
        toolbar.add(btnAgregar);

        JButton btnEliminar = new JButton();
        btnEliminar.setIcon(new ImageIcon(getClass().getResource("/iconos/QuitarEnvio.png")));
        btnEliminar.setToolTipText("Eliminar Envío");
        btnEliminar.addActionListener(e -> eliminarEnvio());
        toolbar.add(btnEliminar);

        add(toolbar, BorderLayout.NORTH);

        // PANEL PRINCIPAL CON FORMULARIO Y TABLA
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        // FORMULARIO DE EDICIÓN
        pnlEditar = new JPanel();
        pnlEditar.setLayout(null);
        pnlEditar.setPreferredSize(new Dimension(700, 120));
        pnlEditar.setBorder(BorderFactory.createTitledBorder("Datos del Envío"));

        // FILA 1 - CÓDIGOS Y TIPOS
        JLabel lblCodigo = new JLabel("Código");
        lblCodigo.setBounds(10, 20, 80, 25);
        pnlEditar.add(lblCodigo);

        txtCodigo = new JTextField();
        txtCodigo.setBounds(90, 20, 120, 25);
        pnlEditar.add(txtCodigo);

        JLabel lblTipo = new JLabel("Tipo");
        lblTipo.setBounds(250, 20, 80, 25);
        pnlEditar.add(lblTipo);

        cmbTipo = new JComboBox<>(new String[] { "Terrestre", "Aéreo", "Marítimo" });
        cmbTipo.setBounds(300, 20, 120, 25);
        pnlEditar.add(cmbTipo);

        // FILA 2
        JLabel lblCliente = new JLabel("Cliente");
        lblCliente.setBounds(10, 50, 80, 25);
        pnlEditar.add(lblCliente);

        txtCliente = new JTextField();
        txtCliente.setBounds(90, 50, 150, 25);
        pnlEditar.add(txtCliente);

        JLabel lblDistancia = new JLabel("Distancia");
        lblDistancia.setBounds(250, 50, 80, 25);
        pnlEditar.add(lblDistancia);

        txtDistancia = new JTextField();
        txtDistancia.setBounds(330, 50, 120, 25);
        pnlEditar.add(txtDistancia);

        // FILA 3
        JLabel lblPeso = new JLabel("Peso");
        lblPeso.setBounds(10, 80, 80, 25);
        pnlEditar.add(lblPeso);

        txtPeso = new JTextField();
        txtPeso.setBounds(90, 80, 120, 25);
        pnlEditar.add(txtPeso);

        // BOTONES GUARDAR Y CANCELAR
        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBounds(300, 80, 100, 25);
        btnGuardar.addActionListener(e -> guardarEnvio());
        pnlEditar.add(btnGuardar);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setBounds(410, 80, 100, 25);
        btnCancelar.addActionListener(e -> pnlEditar.setVisible(false));
        pnlEditar.add(btnCancelar);

        // TABLA
        String[] columnas = { "Tipo", "Código", "Cliente", "Peso", "Distancia", "Costo" };
        tblEnvios = new JTable(new DefaultTableModel(columnas, 0));

        panel.add(pnlEditar, BorderLayout.NORTH);
        panel.add(new JScrollPane(tblEnvios), BorderLayout.CENTER);

        add(panel, BorderLayout.CENTER);
    }

    // MOSTRAR FORMULARIO DE EDICIÓN
    private void mostrarFormulario() {
        pnlEditar.setVisible(true);
    }

    // GUARDAR ENVÍO (POLIMORFISMO)
public void guardarEnvio() {

    if (txtCodigo.getText().isEmpty() ||
            txtCliente.getText().isEmpty() ||
            txtPeso.getText().isEmpty() ||
            txtDistancia.getText().isEmpty()) {

        JOptionPane.showMessageDialog(this, "Complete todos los campos");
        return;
    }

    try {
        String codigo = txtCodigo.getText();
        String cliente = txtCliente.getText();
        double peso = Double.parseDouble(txtPeso.getText());
        double distancia = Double.parseDouble(txtDistancia.getText());
        String tipo = cmbTipo.getSelectedItem().toString();

        Envio envio = null;

        if (tipo.equals("Terrestre")) {
            envio = new EnvioTerrestre(codigo, cliente, peso, distancia);
        } else if (tipo.equals("Aéreo")) {
            envio = new EnvioAereo(codigo, cliente, peso, distancia);
        } else {
            envio = new EnvioMaritimo(codigo, cliente, peso, distancia);
        }

        envios[contador++] = envio;

        DefaultTableModel modelo = (DefaultTableModel) tblEnvios.getModel();
        modelo.addRow(new Object[] {
                tipo,
                envio.getCodigo(),
                envio.getCliente(),
                envio.getPeso(),
                envio.getDistancia(),
                envio.calcularTarifa()
        });

        // ACUMULAR TOTAL DE TARIFAS
        total += envio.calcularTarifa();
        setTitle("Operador Logístico - Total: " + total);

        JOptionPane.showMessageDialog(this, "Envío guardado correctamente");

        limpiarCampos();
        pnlEditar.setVisible(false);

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, "Peso y distancia deben ser números");
    }
}

    private void limpiarCampos() {
        txtCodigo.setText("");
        txtCliente.setText("");
        txtPeso.setText("");
        txtDistancia.setText("");
    }

    // ELIMINAR ENVÍO (ELIMINACIÓN LÓGICA EN EL ARREGLO)
    public void eliminarEnvio() {
        int fila = tblEnvios.getSelectedRow();

        if (fila >= 0) {
            DefaultTableModel modelo = (DefaultTableModel) tblEnvios.getModel();
            modelo.removeRow(fila);

            for (int i = fila; i < contador - 1; i++) {
                envios[i] = envios[i + 1];
            }
            contador--;

            JOptionPane.showMessageDialog(this, "Envío eliminado");
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un envío");
        }
    }
}