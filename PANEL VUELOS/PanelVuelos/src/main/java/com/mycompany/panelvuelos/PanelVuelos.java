package com.mycompany.panelvuelos;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.*;
import java.util.List;

class Vuelo {
    String codigo, salida, destino, estado, puerta, terminal;
    LocalDateTime hora;

    public Vuelo(String codigo, String salida, String destino, String estado, LocalDateTime hora, String puerta, String terminal) {
        this.codigo = codigo;
        this.salida = salida;
        this.destino = destino;
        this.estado = estado;
        this.hora = hora;
        this.puerta = puerta;
        this.terminal = terminal;
    }
}

public class PanelVuelos extends JFrame {

    private JTable tablaVuelos;
    private DefaultTableModel modelo;
    private javax.swing.Timer animTimer, cambioEstadosTimer, relojTimer, climaTimer;
    private List<Vuelo> vuelos;
    private JPanel panelBarras, panelClima, panelGrafico;
    private JTextField filtroDestino, filtroEstado;
    private int[] animBarras;
    private JLabel lblReloj, lblClimaIcono, lblClimaTexto;
    private final String[] iconosClima = {"☀️", "🌧️", "⛅", "🌩️", "❄️"};
    private final String[] estadosClima = {"Soleado", "Lluvioso", "Nublado", "Tormenta", "Nevado"};
    private final Random random = new Random();
    private int[] temperaturasSemana = new int[7];

    public PanelVuelos() {
        setTitle("🛩️ AeroVIP - Monitoreo Exclusivo de Vuelos");
        setSize(1600, 800);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        vuelos = new ArrayList<>();
        animBarras = new int[5];
        generarTemperaturasSemana();

        // ====== PANEL PRINCIPAL CON GRADIENTE LUXURY ======
        JPanel panelPrincipal = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(20, 20, 20), getWidth(), getHeight(), new Color(212, 175, 55));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panelPrincipal.setLayout(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ====== CABECERA VIP ======
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);
        cabecera.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, Color.WHITE));

        JLabel lblLogo = new JLabel("🛩️", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.BOLD, 46));
        lblLogo.setForeground(new Color(212, 175, 55));

        JLabel lblTitulo = new JLabel("AeroVIP - Monitoreo Exclusivo de Vuelos", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 28));
        lblTitulo.setForeground(Color.WHITE);

        lblReloj = new JLabel();
        lblReloj.setFont(new Font("Consolas", Font.BOLD, 20));
        lblReloj.setForeground(Color.WHITE);
        lblReloj.setHorizontalAlignment(SwingConstants.RIGHT);
        actualizarReloj();

        cabecera.add(lblLogo, BorderLayout.WEST);
        cabecera.add(lblTitulo, BorderLayout.CENTER);
        cabecera.add(lblReloj, BorderLayout.EAST);

        // ====== TABLA DE VUELOS VIP ======
        modelo = new DefaultTableModel(new String[]{"Código", "Salida", "Destino", "Estado", "Hora", "Puerta", "Terminal"}, 0);
        tablaVuelos = new JTable(modelo);
        tablaVuelos.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tablaVuelos.setRowHeight(32);
        tablaVuelos.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 16));
        tablaVuelos.getTableHeader().setBackground(new Color(20, 20, 20));
        tablaVuelos.getTableHeader().setForeground(new Color(212, 175, 55));
        tablaVuelos.setShowGrid(false);
        tablaVuelos.setIntercellSpacing(new Dimension(0, 0));

        tablaVuelos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String estado = table.getValueAt(row, 3).toString();
                Color colorFondo;
                switch (estado) {
                    case "En horario" -> colorFondo = new Color(0, 150, 136, 200);
                    case "Demorado" -> colorFondo = new Color(255, 193, 7, 200);
                    case "Cancelado" -> colorFondo = new Color(244, 67, 54, 200);
                    case "Abordando" -> colorFondo = new Color(63, 81, 181, 200);
                    case "Despegó" -> colorFondo = new Color(158, 158, 158, 200);
                    default -> colorFondo = new Color(255, 255, 255, 200);
                }
                c.setBackground(colorFondo);
                c.setForeground(Color.BLACK);
                if (isSelected) c.setBackground(new Color(212, 175, 55, 200));
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tablaVuelos);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55), 2, true));

        // ====== FILTROS VIP ======
        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelFiltros.setOpaque(false);
        JLabel lblDestino = new JLabel("✈ Destino:");
        lblDestino.setForeground(Color.WHITE);
        JLabel lblEstado = new JLabel("📊 Estado:");
        lblEstado.setForeground(Color.WHITE);
        filtroDestino = crearCampoFiltro();
        filtroEstado = crearCampoFiltro();
        panelFiltros.add(lblDestino);
        panelFiltros.add(filtroDestino);
        panelFiltros.add(lblEstado);
        panelFiltros.add(filtroEstado);

        DocumentListener listener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { aplicarFiltros(); actualizarBarras(); }
            public void removeUpdate(DocumentEvent e) { aplicarFiltros(); actualizarBarras(); }
            public void changedUpdate(DocumentEvent e) { aplicarFiltros(); actualizarBarras(); }
        };
        filtroDestino.getDocument().addDocumentListener(listener);
        filtroEstado.getDocument().addDocumentListener(listener);

        // ====== BOTONES VIP ======
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        panelBotones.setOpaque(false);

        JButton btnActualizarEstados = new JButton("Actualizar Estados");
        btnActualizarEstados.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnActualizarEstados.setBackground(new Color(212, 175, 55));
        btnActualizarEstados.setForeground(Color.BLACK);
        btnActualizarEstados.addActionListener(e -> { actualizarEstados(); aplicarFiltros(); actualizarBarras(); });

        JButton btnActualizarClima = new JButton("Actualizar Clima");
        btnActualizarClima.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnActualizarClima.setBackground(new Color(212, 175, 55));
        btnActualizarClima.setForeground(Color.BLACK);
        btnActualizarClima.addActionListener(e -> actualizarClima());

        JButton btnReiniciarAnimacion = new JButton("Reiniciar Animación");
        btnReiniciarAnimacion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnReiniciarAnimacion.setBackground(new Color(212, 175, 55));
        btnReiniciarAnimacion.setForeground(Color.BLACK);
        btnReiniciarAnimacion.addActionListener(e -> {
            Arrays.fill(animBarras, 0);
            panelBarras.repaint();
        });

        panelBotones.add(btnActualizarEstados);
        panelBotones.add(btnActualizarClima);
        panelBotones.add(btnReiniciarAnimacion);

        // ====== PANEL CLIMA VIP ======
        panelClima = new JPanel(new BorderLayout());
        panelClima.setOpaque(false);
        panelClima.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(212, 175, 55)),
                "🌦️ Clima Bolivia", 0, 0, new Font("Segoe UI", Font.BOLD, 16), new Color(212, 175, 55)));

        lblClimaIcono = new JLabel("☀️", SwingConstants.CENTER);
        lblClimaIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 60));
        lblClimaTexto = new JLabel("Soleado - 25°C", SwingConstants.CENTER);
        lblClimaTexto.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblClimaTexto.setForeground(Color.WHITE);

        panelGrafico = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int ancho = Math.max(100, getWidth() - 60);
                int alto = Math.max(80, getHeight() - 60);
                int x0 = 40, y0 = alto + 20;

                g2.setColor(Color.WHITE);
                g2.drawLine(x0, 20, x0, y0);
                g2.drawLine(x0, y0, ancho + 20, y0);

                String[] dias = {"L", "M", "X", "J", "V", "S", "D"};
                for (int i = 0; i < 7; i++) {
                    int x = x0 + (i * (ancho / 6));
                    int y = y0 - temperaturasSemana[i] * 4;
                    g2.setColor(new Color(212, 175, 55));
                    g2.fillOval(x - 5, y - 5, 10, 10);
                    g2.setColor(Color.WHITE);
                    g2.drawString(String.valueOf(temperaturasSemana[i]) + "°", x - 10, y - 10);
                    g2.drawString(dias[i], x - 3, y0 + 15);
                    if (i < 6) {
                        int x2 = x0 + ((i + 1) * (ancho / 6));
                        int y2 = y0 - temperaturasSemana[i + 1] * 4;
                        g2.drawLine(x, y, x2, y2);
                    }
                }
            }
        };
        panelGrafico.setPreferredSize(new Dimension(300, 150));
        panelGrafico.setOpaque(false);

        panelClima.add(panelGrafico, BorderLayout.NORTH);
        panelClima.add(lblClimaIcono, BorderLayout.CENTER);
        panelClima.add(lblClimaTexto, BorderLayout.SOUTH);

        // ====== PANEL BARRAS VIP ======
        panelBarras = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int[] valores = animBarras;
                Color[] colores = {new Color(0, 150, 136), new Color(255, 193, 7),
                        new Color(244, 67, 54), new Color(63, 81, 181), new Color(158, 158, 158)};
                String[] nombres = {"En horario", "Demorado", "Cancelado", "Abordando", "Despegó"};

                int ancho = Math.max(200, getWidth());
                int alto = Math.max(120, getHeight() - 100);
                int espacio = ancho / 10;
                int x = espacio;
                int max = Arrays.stream(valores).max().orElse(1);

                for (int i = 0; i < valores.length; i++) {
                    int h = (int) ((double) valores[i] / max * alto);
                    GradientPaint gp = new GradientPaint(x, alto - h, colores[i].brighter(), x, alto, colores[i].darker());
                    g2.setPaint(gp);
                    Shape barra = new RoundRectangle2D.Double(x, alto - h, 60, h, 10, 10);
                    g2.fill(barra);
                    g2.setColor(Color.WHITE);
                    g2.drawString(nombres[i] + " (" + valores[i] + ")", x - 10, alto + 30);
                    x += 120;
                }
            }
        };
        panelBarras.setOpaque(false);
        panelBarras.setPreferredSize(new Dimension(450, 500));

        // ====== ESTRUCTURA PRINCIPAL ======
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(panelFiltros, BorderLayout.NORTH);
        centro.add(scrollPane, BorderLayout.CENTER);
        centro.add(panelBotones, BorderLayout.SOUTH);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setOpaque(false);
        derecha.add(panelClima, BorderLayout.NORTH);
        derecha.add(panelBarras, BorderLayout.CENTER);

        panelPrincipal.add(cabecera, BorderLayout.NORTH);
        panelPrincipal.add(centro, BorderLayout.CENTER);
        panelPrincipal.add(derecha, BorderLayout.EAST);
        add(panelPrincipal);

        // ====== DATOS INICIALES VIP ======
        cargarDatosIniciales();
        aplicarFiltros();
        actualizarBarras();

        // ====== TEMPORIZADORES ======
        animTimer = new javax.swing.Timer(100, e -> { actualizarAnimacion(); panelBarras.repaint(); });
        animTimer.start();

        cambioEstadosTimer = new javax.swing.Timer(10_000, e -> { actualizarEstados(); aplicarFiltros(); actualizarBarras(); });
        cambioEstadosTimer.start();

        relojTimer = new javax.swing.Timer(1000, e -> actualizarReloj());
        relojTimer.start();

        climaTimer = new javax.swing.Timer(8000, e -> actualizarClima());
        climaTimer.start();
    }

    private void generarTemperaturasSemana() {
        for (int i = 0; i < 7; i++) temperaturasSemana[i] = random.nextInt(15) + 10;
    }

    private void actualizarReloj() {
        LocalDateTime ahora = LocalDateTime.now();
        String dia = ahora.getDayOfWeek().getDisplayName(TextStyle.FULL, new Locale("es", "ES"));
        String mes = ahora.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES"));
        String fecha = String.format("%s, %d de %s de %d | %s",
                Character.toUpperCase(dia.charAt(0)) + dia.substring(1),
                ahora.getDayOfMonth(), mes, ahora.getYear(),
                ahora.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        lblReloj.setText(fecha);
    }

    private void actualizarClima() {
        int idx = random.nextInt(iconosClima.length);
        int temp = random.nextInt(16) + 10;
        lblClimaIcono.setText(iconosClima[idx]);
        lblClimaTexto.setText(estadosClima[idx] + " - " + temp + "°C");
        generarTemperaturasSemana();
        panelGrafico.repaint();
    }

    private JTextField crearCampoFiltro() {
        JTextField campo = new JTextField(12);
        campo.setBackground(new Color(0,0,0,80));
        campo.setForeground(Color.WHITE);
        campo.setBorder(BorderFactory.createLineBorder(new Color(212, 175, 55), 2, true));
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return campo;
    }

    private void cargarDatosIniciales() {
        agregarFila("VIP001", "Santa Cruz", "La Paz", "En horario");
        agregarFila("VIP002", "Cochabamba", "Tarija", "Abordando");
        agregarFila("VIP003", "La Paz", "Santa Cruz", "Demorado");
        agregarFila("VIP004", "Tarija", "Cochabamba", "En horario");
        agregarFila("VIP005", "Oruro", "La Paz", "En horario");
        agregarFila("VIP006", "Santa Cruz", "Cochabamba", "Demorado");
        agregarFila("VIP007", "Sucre", "Santa Cruz", "Abordando");
        agregarFila("VIP008", "La Paz", "Tarija", "Cancelado");
        agregarFila("VIP009", "Cochabamba", "Oruro", "Despegó");
        agregarFila("VIP010", "Santa Cruz", "Sucre", "En horario");
    }

    private void agregarFila(String codigo, String salida, String destino, String estado) {
        LocalDateTime hora = LocalDateTime.now().plusMinutes(random.nextInt(60));
        String puerta = "G" + (random.nextInt(10) + 1);
        String terminal = "VIP" + (random.nextInt(3) + 1);
        vuelos.add(new Vuelo(codigo, salida, destino, estado, hora, puerta, terminal));
    }

    private void actualizarEstados() {
        String[] estados = {"En horario", "Demorado", "Cancelado", "Abordando", "Despegó"};
        for (Vuelo v : vuelos) v.estado = estados[random.nextInt(estados.length)];
    }

    private void aplicarFiltros() {
        String destinoFiltro = filtroDestino.getText().toLowerCase();
        String estadoFiltro = filtroEstado.getText().toLowerCase();
        modelo.setRowCount(0);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        for (Vuelo v : vuelos) {
            if (v.destino.toLowerCase().contains(destinoFiltro) && v.estado.toLowerCase().contains(estadoFiltro)) {
                modelo.addRow(new Object[]{v.codigo, v.salida, v.destino, v.estado, v.hora.format(fmt), v.puerta, v.terminal});
            }
        }
    }

    private void actualizarBarras() {
        actualizarAnimacion();
        panelBarras.repaint();
    }

    private void actualizarAnimacion() {
        int[] valores = contarEstados();
        for (int i = 0; i < animBarras.length; i++) {
            if (animBarras[i] < valores[i]) animBarras[i]++;
            else if (animBarras[i] > valores[i]) animBarras[i]--;
        }
    }

    private int[] contarEstados() {
        int en = 0, dem = 0, can = 0, abo = 0, des = 0;
        for (Vuelo v : vuelos) {
            switch (v.estado) {
                case "En horario" -> en++;
                case "Demorado" -> dem++;
                case "Cancelado" -> can++;
                case "Abordando" -> abo++;
                case "Despegó" -> des++;
            }
        }
        return new int[]{en, dem, can, abo, des};
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PanelVuelos().setVisible(true));
    }
}
