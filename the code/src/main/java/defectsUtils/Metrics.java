package defectsUtils;



import javax.swing.*;
//import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.plaf.ColorUIResource;
import javax.swing.table.*;

import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.symbolsolver.resolution.typesolvers.CombinedTypeSolver;

import CBO.CBOMetric;
import DitOomr.MethodCollector;
import NOCMetric.ChildrenNB;
import encapsulationMetric.EncapsulationConsoleApp;
import encapsulationMetric.EncapsulationMetrics;
import exceptionsMetric.ExceptionType;
import importConflicts.ImportMetric;
import javalyzerx.JavalyzerxMetric;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.ArrayList;



public class Metrics {
    // Main components
    private JFrame frame;
    private JPanel mainPanel;
    private JPanel welcomePanel;
    private JPanel analysisPanel;
    private CardLayout cardLayout;
    
    // Welcome screen components
    private JButton startAnalysisButton;
    private JButton aboutUsButton;
    private JButton descriptionButton;
    private JToggleButton darkModeButton;
    
    //history
    private List<AnalysisRecord> analysisHistory = new ArrayList<>();
    private DefaultListModel<String> historyListModel = new DefaultListModel<>();
    private JList<String> historyList;
    private JButton deleteButton, deleteAllButton,closeHistoryButton;
    private static final String HISTORY_FILE = "analysis_history1.dat";
    
    // Analysis screen components
    private JButton homeButton;
    private JButton analyzeProjectButton;
    private JButton analyzeFileButton;
    private JButton historyButton;
    private JButton exportResultsButton;

    private JTable resultsTable;
    private DefaultTableModel tableModel;
    private JPanel metricsPanel;
    private JLabel statusLabel;
    
    // Colors and styling - Dark theme by default
    private Color primaryColor = new Color(75, 0, 130); // Indigo
    private Color secondaryColor = new Color(138, 43, 226); // BlueViolet
    private Color accentColor = new Color(255, 105, 180); // Hot Pink
    private Color successColor = new Color(46, 204, 113); // Emerald Green
    private Color warningColor = new Color(241, 196, 15); // Yellow
    private Color errorColor = new Color(231, 76, 60); // Red
    
    private Color darkBackground = new Color(30, 30, 50); // Dark blue-purple
    private Color darkPanelBackground = new Color(40, 40, 60); // Slightly lighter dark blue
    private Color lightText = new Color(230, 230, 250); // Light lavender text
    
    // Fun elements
    private Color[] funColors = {
        new Color(255, 105, 180), // Hot Pink
        new Color(255, 165, 0),   // Orange
        new Color(50, 205, 50),   // Lime Green
        new Color(30, 144, 255),  // Dodger Blue
        new Color(138, 43, 226)   // Blue Violet
    };
    
    // Data storage
    private List<MetricsData> analysisResults = new ArrayList<>();
    
    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Customize UI defaults for dark theme
            UIManager.put("OptionPane.background", new ColorUIResource(40, 40, 60));
            UIManager.put("Panel.background", new ColorUIResource(40, 40, 60));
            UIManager.put("OptionPane.messageForeground", new ColorUIResource(230, 230, 250));
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            new Metrics().createAndShowGUI();
        });
    }
    
    public void createAndShowGUI() {
        // Create main frame
        frame = new JFrame("Object-Oriented Software Metrics Analyzer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1200, 700);
        frame.setLocationRelativeTo(null);
        frame.setBackground(darkBackground);
        
        // Create card layout for switching between panels
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create welcome and analysis panels
        createWelcomePanel();
        createAnalysisPanel();
        
        // Add panels to main panel
        mainPanel.add(welcomePanel, "welcome");
        mainPanel.add(analysisPanel, "analysis");
        
        // Show welcome panel initially
        cardLayout.show(mainPanel, "welcome");
        
        // Add main panel to frame
        frame.add(mainPanel);
        
        // Set frame icon - try to load or continue without it
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/icon.png"));
            if (icon.getImageLoadStatus() == MediaTracker.COMPLETE) {
                frame.setIconImage(icon.getImage());
            }
        } catch (Exception e) {
            System.out.println("Icon not found, continuing without it.");
            e.printStackTrace();
        }
        
        // Display the frame
        frame.setVisible(true);
        loadHistory();
    }
    
    private void createWelcomePanel() {
        welcomePanel = new JPanel() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create gradient background
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(75, 0, 130, 240), 
                    w, h, new Color(138, 43, 226, 200)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // Add some decorative elements
                g2d.setColor(new Color(255, 255, 255, 30));
                for (int i = 0; i < 5; i++) {
                    int size = 100 + i * 50;
                    g2d.drawOval(w/2 - size/2, h/2 - size/2, size, size);
                }
                
                // Add some fun floating elements
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 24));
                for (int i = 0; i < 10; i++) {
                    int colorIndex = i % funColors.length;
                    g2d.setColor(new Color(funColors[colorIndex].getRed(), 
                                          funColors[colorIndex].getGreen(), 
                                          funColors[colorIndex].getBlue(), 50));
                }
                
                g2d.dispose();
            }
        };
        welcomePanel.setLayout(new BorderLayout());
        
        // Create center panel with title and button
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Create a card-like container for content
        JPanel contentCard = new JPanel() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw rounded rectangle with semi-transparent white background
                g2d.setColor(new Color(255, 255, 255, 220));
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                
                // Add a subtle border
                g2d.setColor(new Color(200, 200, 255, 100));
                g2d.draw(new RoundRectangle2D.Double(0, 0, getWidth()-1, getHeight()-1, 20, 20));
                
                g2d.dispose();
            }
        };
        contentCard.setLayout(new BoxLayout(contentCard, BoxLayout.Y_AXIS));
        contentCard.setOpaque(false);
        contentCard.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        // Add logo/icon at the top
        JLabel logoLabel = new JLabel(createTextIcon("JMA", 80, secondaryColor));
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add title
        JLabel titleLabel = new JLabel("Welcome to the Object-Oriented Software Metrics Analyzer!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(new Color(50, 50, 70));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add subtitle
        JLabel subtitleLabel = new JLabel("Discover insights into your Java projects with just a few clicks.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(50, 50, 70));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Add start analysis button
        startAnalysisButton = createGradientButton("Start Analysis", primaryColor, secondaryColor);
        startAnalysisButton.setPreferredSize(new Dimension(150,40));
        startAnalysisButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startAnalysisButton.addActionListener(e -> cardLayout.show(mainPanel, "analysis"));
        
        // Add components to content card
        contentCard.add(logoLabel);
        contentCard.add(Box.createRigidArea(new Dimension(0, 20)));
        contentCard.add(titleLabel);
        contentCard.add(Box.createRigidArea(new Dimension(0, 15)));
        contentCard.add(subtitleLabel);
        contentCard.add(Box.createRigidArea(new Dimension(0, 30)));
        contentCard.add(startAnalysisButton);
        
        // Add content card to center panel
        centerPanel.add(contentCard, gbc);
        
        // Create bottom panel with buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setOpaque(false);
        
        // Add about us button
        aboutUsButton = createOutlinedButton("About Us", lightText);
        aboutUsButton.addActionListener(e -> showAboutDialog());
        
        // Add description button
        descriptionButton = createOutlinedButton("Description", lightText);
        descriptionButton.addActionListener(e -> showDescriptionDialog());
        
        /*
        // Add dark mode button (only on welcome screen)
        darkModeButton = new JToggleButton("Dark Mode");
        darkModeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        darkModeButton.setForeground(lightText);
        darkModeButton.setBackground(new Color(0, 0, 0, 80));
        darkModeButton.setFocusPainted(false);
        darkModeButton.setBorderPainted(false);
        darkModeButton.setOpaque(false);
        darkModeButton.setSelected(true); // Dark mode is on by default
        darkModeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));*/
        
        // Add buttons to bottom panel
        bottomPanel.add(aboutUsButton);
        bottomPanel.add(descriptionButton);
        //bottomPanel.add(darkModeButton);
        
        // Add panels to welcome panel
        welcomePanel.add(centerPanel, BorderLayout.CENTER);
        welcomePanel.add(bottomPanel, BorderLayout.SOUTH);
    }
    
    private void createAnalysisPanel() {
        analysisPanel = new JPanel(new BorderLayout());
        analysisPanel.setBackground(darkBackground);
        
        // Create top navigation panel with gradient
        JPanel navPanel = new JPanel() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create gradient background
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(
                    0, 0, primaryColor, 
                    w, 0, secondaryColor
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // Add some fun elements
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                for (int i = 0; i < 5; i++) {
                    int x = (int)(Math.random() * w);
                    int y = (int)(Math.random() * h);
                    int colorIndex = i % funColors.length;
                    g2d.setColor(new Color(funColors[colorIndex].getRed(), 
                                          funColors[colorIndex].getGreen(), 
                                          funColors[colorIndex].getBlue(), 80));
                    g2d.fillOval(x, y, 10, 10);
                }
                
                g2d.dispose();
            }
        };
        navPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 10));
        navPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        
        // Create navigation buttons with fun emojis
        homeButton = createNavButton("Home", "");
        homeButton.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));
        
        analyzeProjectButton = createNavButton("Analyze Project", "");
        analyzeProjectButton.addActionListener(e -> selectAndAnalyzeProject());
        
        analyzeFileButton = createNavButton("Analyze File", "");
        analyzeFileButton.addActionListener(e -> selectAndAnalyzeFile());    
        historyButton = createNavButton("History", "");
        historyButton.addActionListener(e -> showHistoryDialog());
        
        exportResultsButton = createNavButton("Export Results", "");
        exportResultsButton.addActionListener(e -> exportResultsToCSV());
        
        // Create status panel
        //JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        //statusPanel.setOpaque(false);
        
        statusLabel = new JLabel("Ready to analyze");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setIcon(createCircleIcon(10, successColor));
        
        // Add components to nav panel
        navPanel.add(homeButton);
        navPanel.add(createSeparator());
        navPanel.add(analyzeProjectButton);
        navPanel.add(createSeparator());
        navPanel.add(analyzeFileButton);
        navPanel.add(createSeparator());
        navPanel.add(historyButton);
        navPanel.add(createSeparator());
        navPanel.add(exportResultsButton);
        
        navPanel.add(Box.createHorizontalGlue());
        navPanel.add(statusLabel);
        
    
        
        String[] columnNames = {
                "Class Name", "ICT","ICU","ICUN","ICD","ICUJ","ICC","ICW","CBO","TA","PUBA","PRIA","PROA","DA","LCOM5","JAXTL","JAXCL","JAXCD","JAXNC","JAXID","JAXII","JAXAC","JAXAM","NOC","TNE","JEC","CEC","JCKE","RTE","ERR","DIT","TM","EDM","ORM","OLM","ORR","OLR","ORMNA","ECORM","EOLM","AOLM","OOM","OMSC"
            };
        tableModel = new DefaultTableModel(columnNames, 0);
        resultsTable = new JTable(tableModel) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                
                // Alternate row colors with dark theme
                if (!isRowSelected(row)) {
                    comp.setBackground(row % 2 == 0 ? 
                        new Color(40, 40, 60) : 
                        new Color(50, 50, 70));
                    comp.setForeground(lightText);
                }
                
              
                
                // Highlight "Unused Imports" if greater than 0
                if (column == 4 && Integer.parseInt(getValueAt(row, column).toString()) > 0) {
                    comp.setForeground(warningColor);
                    comp.setFont(comp.getFont().deriveFont(Font.BOLD));
                }
                
                return comp;
            }
        };
        
        resultsTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        TableColumnModel columnModel = resultsTable.getColumnModel();
        // Create table for results with custom styling
        
        	columnModel.getColumn(0).setPreferredWidth(200);
        	for (int i = 1; i < 42; i++) {
        	    columnModel.getColumn(i).setPreferredWidth(70);
        	}
        
        
        resultsTable.setFillsViewportHeight(true);
        resultsTable.setRowHeight(30);
        resultsTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultsTable.setGridColor(new Color(80, 80, 100));
        resultsTable.setBackground(darkPanelBackground);
        resultsTable.setForeground(lightText);
        resultsTable.setSelectionBackground(new Color(138, 43, 226, 100));
        resultsTable.setSelectionForeground(lightText);
        resultsTable.getTableHeader().setBackground(primaryColor);
        resultsTable.getTableHeader().setForeground(primaryColor);
        resultsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        resultsTable.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, secondaryColor));
        
        JScrollPane tableScrollPane = new JScrollPane(resultsTable);
        tableScrollPane.setPreferredSize(new Dimension(200, 0));
        tableScrollPane.setBorder(BorderFactory.createEmptyBorder());
        tableScrollPane.getViewport().setBackground(darkPanelBackground);
        
        // Create metrics panel with custom styling
        metricsPanel = new JPanel() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create gradient background
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(30, 30, 50), 
                    w, h, new Color(40, 40, 70)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // Add some fun elements
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 18));
                for (int i = 0; i < 3; i++) {
                  
                    int colorIndex = i % funColors.length;
                    
                    g2d.setColor(new Color(funColors[colorIndex].getRed(), 
                                          funColors[colorIndex].getGreen(), 
                                          funColors[colorIndex].getBlue(), 40));
                }
                
                g2d.dispose();
            }
        };
        metricsPanel.setLayout(new BoxLayout(metricsPanel, BoxLayout.Y_AXIS));
        metricsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel metricsLabel = new JLabel("Metrics Analyzed");
        metricsLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        metricsLabel.setForeground(accentColor);
        metricsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        metricsLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        metricsPanel.add(metricsLabel);
        
        
        
        // Add metric sections 
        //Attributes
        addMetricSection("Total Imports (ICT)", metricsPanel);
        addMetricSection("Used Imports (ICU)", metricsPanel);
        addMetricSection("Unused Imports (ICUN)", metricsPanel);
        addMetricSection("Import Dublicates (ICD)", metricsPanel);
        addMetricSection("Ungudged Imports (ICUJ)", metricsPanel);
        addMetricSection("Import Conflicts (ICC)", metricsPanel);
        
        addMetricSection("Total Attributes (TA)", metricsPanel);
        addMetricSection("Public Attributes (PUBA)", metricsPanel);
        addMetricSection("Private Attributes (PRIA)", metricsPanel);
        addMetricSection("Protected Attributes (PROA)", metricsPanel);
        addMetricSection("Default Attributes (DA)", metricsPanel);
        
        addMetricSection("LCOM5 (LCOM5)", metricsPanel);
        
        addMetricSection("Total Lines (JAXTL)", metricsPanel);
        addMetricSection("Comment Lines (JAXCL)", metricsPanel);
        addMetricSection("Classes Declared (JAXCD)", metricsPanel);
        addMetricSection("Nested Classes(JAXNC)", metricsPanel);
        addMetricSection("Interfaces Declared (JAXID)", metricsPanel);
        addMetricSection("Implemented Interfaces (JAXII)", metricsPanel);
        addMetricSection("Abstract CLasses (JAXAC)", metricsPanel);
        addMetricSection("Abstract Methods (JAXAM)", metricsPanel);
        
        addMetricSection("Number of Children (NOC)", metricsPanel);
        
        addMetricSection("JDK Exceptions Count (JEC)", metricsPanel);        
        addMetricSection("Custom Exceptions Count (CEC)", metricsPanel);
        addMetricSection("JDK Checked Exceptions (JCKE)", metricsPanel);
        addMetricSection("Runtime Exceptions (RTE)", metricsPanel);
        addMetricSection("Errors (ERR)", metricsPanel);
    
        addMetricSection("Depth of Inheritance Tree (DIT)", metricsPanel);
        
        addMetricSection("Total Methods (TM)", metricsPanel);
        addMetricSection("Explicitly Declared Methods (EDM)", metricsPanel);
        addMetricSection("Overridden Methods (ORM)", metricsPanel);    
        addMetricSection("Overloaded Methods (OLM)", metricsPanel);
        addMetricSection("Override Ratio (ORR)", metricsPanel);
        addMetricSection("Overload Ratio (OLR)", metricsPanel);
        addMetricSection("Overridden Methods no Anotation (ORMNA) ", metricsPanel);
        addMetricSection("Empty or Constant Overriden Methods (ECORM)", metricsPanel);
        addMetricSection("Excessively Overloaded Methods (EOLM)", metricsPanel);
        addMetricSection("Ambiguously Overloaded Methods (AOLM)", metricsPanel);
        addMetricSection("Methods Overloaded and Overridden (OOM)", metricsPanel);
        addMetricSection("Overridden Methods with super() Call (OMSC)", metricsPanel);
        
        
        
        
        
        
        
        JScrollPane metricsScrollPane = new JScrollPane(metricsPanel);
        metricsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        metricsScrollPane.setPreferredSize(new Dimension(300, 300));
        
       
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, 
                tableScrollPane, 
                metricsScrollPane
            );
            splitPane.setDividerLocation(800); // Add this line
            splitPane.setResizeWeight(1.0);    // Add this line
            splitPane.setBorder(BorderFactory.createEmptyBorder());
            splitPane.setDividerSize(5);
            splitPane.setBackground(darkBackground);
        
        // Create content panel for version and split pane
        JPanel contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(darkBackground);
        //contentPanel.add(versionPanel, BorderLayout.NORTH);
        contentPanel.add(splitPane, BorderLayout.CENTER);
        
        // Add components to analysis panel
        analysisPanel.add(navPanel, BorderLayout.NORTH);
        analysisPanel.add(contentPanel, BorderLayout.CENTER);
    }
    
    private JButton createGradientButton(String text, Color color1, Color color2) {
        JButton button = new JButton(text) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // Create gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, color1, 
                    w, h, color2
                );
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Double(0, 0, w, h, 15, 15));
                
                // Add a subtle shine effect
                GradientPaint shine = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 100),
                    0, h/2, new Color(255, 255, 255, 0)
                );
                g2d.setPaint(shine);
                g2d.fill(new RoundRectangle2D.Double(0, 0, w, h/2, 15, 15));
                
                // Add some sparkles for fun
                g2d.setColor(new Color(255, 255, 255, 150));
                for (int i = 0; i < 5; i++) {
                    int x = (int)(Math.random() * w);
                    int y = (int)(Math.random() * h);
                    int size = 1 + (int)(Math.random() * 2);
                    g2d.fillOval(x, y, size, size);
                }
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(200, 50));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.BOLD, 17));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.BOLD, 16));
            }
        });
        
        return button;
    }
    
    private JButton createOutlinedButton(String text, Color color) {
        JButton button = new JButton(text) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // Draw transparent background
                g2d.setColor(new Color(255, 255, 255, 50));
                g2d.fill(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                
                // Draw border
                g2d.setColor(color);
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.draw(new RoundRectangle2D.Double(1, 1, w-2, h-2, 10, 10));
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(color);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 40));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.PLAIN));
            }
        });
        
        return button;
    }
    
    private JButton createNavButton(String text, String emoji) {
        JButton button = new JButton(emoji + " " + text) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Add a subtle glow effect on hover when mouse is over
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Get a random fun color for the glow
                    Color glowColor = funColors[(int)(Math.random() * funColors.length)];
                    g2d.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 50));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    
                    g2d.dispose();
                }
            }
        };
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(0, 0, 0, 0));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.BOLD));
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setFont(button.getFont().deriveFont(Font.PLAIN));
            }
        });
        
        return button;
    }
    
    private JSeparator createSeparator() {
        JSeparator separator = new JSeparator(JSeparator.VERTICAL);
        separator.setPreferredSize(new Dimension(1, 20));
        separator.setForeground(new Color(255, 255, 255, 100));
        return separator;
    }
    
    private void addMetricSection(String title, JPanel container) {
        JPanel sectionPanel = new JPanel() {
        	/**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
          
            
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // Draw rounded rectangle with gradient for dark theme
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(60, 60, 80), 
                    w, 0, new Color(70, 70, 90)
                );
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                
                // Add a subtle border
                g2d.setColor(new Color(100, 100, 150));
                g2d.draw(new RoundRectangle2D.Double(0, 0, w-1, h-1, 10, 10));
                
                g2d.dispose();
            }
        };
        sectionPanel.setLayout(new BorderLayout());
        sectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sectionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        sectionPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(lightText);
        
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setOpaque(false);
        //leftPanel.add(arrowLabel);
        //leftPanel.add(iconLabel);
        leftPanel.add(titleLabel);
        
        sectionPanel.add(leftPanel, BorderLayout.CENTER);
        
        // Add click listener to expand/collapse with fun animation
        sectionPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sectionPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                sectionPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10),
                    BorderFactory.createLineBorder(secondaryColor, 1)
                ));
                
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                sectionPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            }
            
           
        });
        
        container.add(sectionPanel);
        container.add(Box.createRigidArea(new Dimension(0, 10)));
    }
    
    private Icon createCircleIcon(int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.fillOval(x, y, size, size);
                
                // Add a glow effect
                for (int i = 1; i <= 3; i++) {
                    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100 - i * 30));
                    g2d.drawOval(x - i, y - i, size + i * 2, size + i * 2);
                }
                
                g2d.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return size;
            }
            
            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
    
    private Icon createTextIcon(String text, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw circle background
                g2d.setColor(color);
                g2d.fillOval(x, y, size, size);
                
                // Add a glow effect
                for (int i = 1; i <= 3; i++) {
                    g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100 - i * 30));
                    g2d.drawOval(x - i, y - i, size + i * 2, size + i * 2);
                }
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, size / 2));
                FontMetrics fm = g2d.getFontMetrics();
                int textWidth = fm.stringWidth(text);
                int textHeight = fm.getHeight();
                g2d.drawString(text, x + (size - textWidth) / 2, y + (size + textHeight / 2) / 2);
                
                g2d.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return size;
            }
            
            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
    
    private void selectAndAnalyzeProject() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Project Directory");
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        
        // Style the file chooser for dark theme
        UIManager.put("FileChooser.background", new ColorUIResource(40, 40, 60));
        UIManager.put("FileChooser.foreground", new ColorUIResource(230, 230, 250));
        UIManager.put("FileChooser.listBackground", new ColorUIResource(50, 50, 70));
        UIManager.put("FileChooser.listForeground", new ColorUIResource(230, 230, 250));
        
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedDir = fileChooser.getSelectedFile();
            analyzeProject(selectedDir);
        }
    }
    
    private void selectAndAnalyzeFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Java File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Java Files", "java"));
        
        // Style the file chooser for dark theme
        UIManager.put("FileChooser.background", new ColorUIResource(40, 40, 60));
        UIManager.put("FileChooser.foreground", new ColorUIResource(230, 230, 250));
        UIManager.put("FileChooser.listBackground", new ColorUIResource(50, 50, 70));
        UIManager.put("FileChooser.listForeground", new ColorUIResource(230, 230, 250));
        
        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            analyzeFile(selectedFile);
        }
    }
    
    private void analyzeProject(File projectDir) {
        statusLabel.setText("Analyzing project...");
        statusLabel.setIcon(createCircleIcon(10, warningColor));
        
        // Clear previous results
        tableModel.setRowCount(0);
        analysisResults.clear();
        
        // In a real app, this would be done in a background thread
        SwingWorker<List<MetricsData>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<MetricsData> doInBackground() {
                List<MetricsData> results = new ArrayList<>();
                
                try {
                    // Find all Java files in the project
                    Files.walk(projectDir.toPath())
                        .filter(path -> path.toString().endsWith(".java"))
                        .forEach(path -> {
                            // Analyze each file and add to results
                            MetricsData metrics = analyzeJavaFile(path.toFile());
                            if (metrics != null) {
                                results.add(metrics);
                            }
                        });
                } catch (IOException e) {
                    e.printStackTrace();
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(frame, 
                            "Error analyzing project: " + e.getMessage(), 
                            "Analysis Error", 
                            JOptionPane.ERROR_MESSAGE);
                    });
                }
                
                
                return results;
            }
            
            @Override
            protected void done() {
                try {
                    List<MetricsData> results = get();
                    analysisResults = results;
                    
                    // Update table with results
                    for (MetricsData metrics : results) {
                        addMetricsToTable(metrics);
                    }
                    analysisHistory.add(new AnalysisRecord(projectDir.getName(), results, true));
                    saveHistory();
                    updateHistoryList();
                    
                    
                    statusLabel.setText("Analysis complete. Found " + results.size() + " Java files.");
                    statusLabel.setIcon(createCircleIcon(10, successColor));
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Analysis failed.");
                    statusLabel.setIcon(createCircleIcon(10, errorColor));
                }
            }
        };
        
        worker.execute();
    }
    
    private void analyzeFile(File file) {
        statusLabel.setText("Analyzing file...");
        statusLabel.setIcon(createCircleIcon(10, warningColor));
        
        // Clear previous results
        tableModel.setRowCount(0);
        analysisResults.clear();
        
        // In a real app, this would be done in a background thread
        SwingWorker<MetricsData, Void> worker = new SwingWorker<>() {
            @Override
            protected MetricsData doInBackground() throws Exception {
                return analyzeJavaFile(file);
            }
            
            @Override
            protected void done() {
                try {
                    MetricsData metrics = get();
                    if (metrics != null) {
                        analysisResults.add(metrics);
                        addMetricsToTable(metrics);
                        analysisHistory.add(new AnalysisRecord(file.getName(), Collections.singletonList(metrics), false));
                        saveHistory();
                        updateHistoryList();
                        
                        statusLabel.setText("Analysis complete.");
                        statusLabel.setIcon(createCircleIcon(10, successColor));
                        
                        // Add a fun celebration effect
                        //celebrateSuccess();
                    } else {
                        statusLabel.setText("Analysis failed.");
                        statusLabel.setIcon(createCircleIcon(10, errorColor));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Analysis failed.");
                    statusLabel.setIcon(createCircleIcon(10, errorColor));
                }
            }
        };
        
        worker.execute();
    }
    

    
    private MetricsData analyzeJavaFile(File file)  {
        
        try {
            // Read the file to get the class name
            //String content = new String(Files.readAllBytes(file.toPath()));
            System.out.println(file.toPath().toString());
            String className = Utility.getClassName(file.toPath().toString()) + ".java";
            System.out.println(className);
            
            CombinedTypeSolver combinedsolver = Utility.getCombinedTypeSolver(file.toPath().toString());
			CompilationUnit cu = Utility.getCompilationUnit(file.toPath().toString(),combinedsolver);
			ImportMetric imp = new ImportMetric(cu,file.toPath().toString());
			EncapsulationMetrics encap = EncapsulationConsoleApp.analyzeEncapsulation(file);
			JavalyzerxMetric jxm = new JavalyzerxMetric(cu,file.toPath().toString());
			CBOMetric cbom = new CBOMetric(cu,combinedsolver);
			ChildrenNB nocm = new ChildrenNB(file.toPath().toString());
			ExceptionType ex = new ExceptionType(file.toPath().toString());
			MethodCollector mc = new MethodCollector(file);
          
                
            MetricsData metrics = new MetricsData();
            metrics.setClassName(className);
            
            metrics.setTotalImports(imp.getTotalImports());
            metrics.setUsedImports(imp.getUsedImports());
            metrics.setUnusedImports(imp.getUnusedImports());
            metrics.setDublicateimports(imp.getDublicateimports());
            metrics.setUnjudgedImports(imp.getUnjudgedImports());
            metrics.setImportConflicts(imp.getImportConflicts());
            metrics.setWildCardImports(imp.getWildCardImports());
       

            // 🔗 CBO
            metrics.setCBO(cbom.getCBO());

            // 🔐 Encapsulation
            metrics.setTotalEnc(encap.getTotal());
            metrics.setPublic(encap.getPublic());
            metrics.setPrivate(encap.getPrivate());
            metrics.setProtected(encap.getProtected());
            metrics.setDefault(encap.getDefault());
            metrics.setLCOM5(encap.getLCOM5());

            // 📊 Javalyzerx
            metrics.setTotalLines(jxm.getTotalLines());
            metrics.setLinesWithComments(jxm.getLinesWithComments());
            metrics.setClassDeclaration(jxm.getClassDeclaration());
            metrics.setNestedClasses(jxm.getNestedClasses());
            metrics.setInterfaceDeclaration(jxm.getInterfaceDeclaration());
            metrics.setImplementedInterfaces(jxm.getImplementedInterfaces());
            metrics.setAbstractClasses(jxm.getAbstractClasses());
            metrics.setAbstractMethods(jxm.getAbstractMethods());

            // 🏷 NOC
            metrics.setNOC(nocm.getNOC());

            // ❗ Exceptions
            metrics.setTotal(ex.getTotal());
            metrics.setJdkExceptions(ex.getJdkExceptions());
            metrics.setCustomExceptions(ex.getCustomExceptions());
            metrics.setJdkCheckedExceptions(ex.getJdkCheckedExceptions());
            metrics.setJdkRuntimeExceptions(ex.getCustomExceptions());
            metrics.setJdkErrors(ex.getJdkErrors());

            // 🧠 Lamia
            metrics.setDIT(mc.getDIT());
            metrics.setTotalMethods(mc.getTotalMethods());
            metrics.setExplictmethods(mc.getExplictmethods());
            metrics.setOrmethods(mc.getOrmethods());
            metrics.setOlmethods(mc.getOlmethods());
            metrics.setOrratio(mc.getOrratio());
            metrics.setOlration(mc.getOlration());
            metrics.setOrwithnoano(mc.getOrwithnoano());
            metrics.setMtconstmethods(mc.getMtconstmethods());
            metrics.setExcesiveol(mc.getExcesiveol());
            metrics.setAmbgmethods(mc.getAmbgmethods());
            metrics.setOlandor(Math.round(mc.getOlandor() * 100f) / 100f);
            
            ex.setCustomExceptions(0);
            ex.setJdkCheckedExceptions(0);
            ex.setJdkErrors(0);
            ex.setJdkExceptions(0);
            ex.setJdkRuntimeExceptions(0);
            ex.setTotal(0);
            
            return metrics;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    
  
    
    private void addMetricsToTable(MetricsData metrics) {
        Object[] row = {
        		metrics.getClassName(),
        		
        		metrics.getTotalImports(),
        		metrics.getUsedImports(),
        		metrics.getUnusedImports(),
        		metrics.getDublicateimports(),
        		metrics.getUnjudgedImports(),
        		metrics.getImportConflicts(),
        		metrics.getWildCardImports(),

        		metrics.getCBO(),

        		metrics.getTotalEnc(),
        		metrics.getPublic(),
        		metrics.getPrivate(),
        		metrics.getProtected(),
        		metrics.getDefault(),
        		metrics.getLCOM5(),

        		metrics.getTotalLines(),
        		metrics.getLinesWithComments(),
        		metrics.getClassDeclaration(),
        		metrics.getNestedClasses(),
        		metrics.getInterfaceDeclaration(),
        		metrics.getImplementedInterfaces(),
        		metrics.getAbstractClasses(),
        		metrics.getAbstractMethods(),

        		metrics.getNOC(),

        		metrics.getTotal(),
        		metrics.getJdkExceptions(),
        		metrics.getCustomExceptions(),
        		metrics.getJdkCheckedExceptions(),
        		metrics.getJdkRuntimeExceptions(),
        		metrics.getJdkErrors(),

        		metrics.getDIT(),
        		metrics.getTotalMethods(),
        		metrics.getExplictmethods(),
        		metrics.getOrmethods(),
        		metrics.getOlmethods(),
        		metrics.getOrratio(),
        		metrics.getOlration(),
        		metrics.getOrwithnoano(),
        		metrics.getMtconstmethods(),
        		metrics.getExcesiveol(),
        		metrics.getAmbgmethods(),
        		metrics.getOlandor(),
        		metrics.getOrwithsuper()

        };
        
        tableModel.addRow(row);
    }
    
    private void exportResultsToCSV() {
        if (analysisResults.isEmpty()) {
            JOptionPane.showMessageDialog(frame, 
                "No analysis results to export.", 
                "Export Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Save CSV File");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("metrics_analysis.csv"));
        
        // Style the file chooser for dark theme
        UIManager.put("FileChooser.background", new ColorUIResource(40, 40, 60));
        UIManager.put("FileChooser.foreground", new ColorUIResource(230, 230, 250));
        UIManager.put("FileChooser.listBackground", new ColorUIResource(50, 50, 70));
        UIManager.put("FileChooser.listForeground", new ColorUIResource(230, 230, 250));
        
        int result = fileChooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            
            // Add .csv extension if not present
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }
            
            try (PrintWriter writer = new PrintWriter(file)) {
                // Write header
            	
         
                writer.println("Class Name ,ICT,ICU,ICUN,ICD,ICUJ,ICC,ICW,CBO,TA,PUBA,PRIA,PROA,DA,LCOM5,JAXTL,JAXCL,JAXCD,JAXNC,JAXID,JAXII,JAXAC,JAXAM,NOC,TNE,JEC,CEC,JCKE,RTE,ERR,DIT,TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC");
                
                // Write data
                for (MetricsData metrics : analysisResults) {
                    writer.println(
                    	
                    	    metrics.getClassName() + "," +
                    	    metrics.getTotalImports() + "," +
                    	    metrics.getUsedImports() + "," +
                    	    metrics.getUnusedImports() + "," +
                    	    metrics.getDublicateimports() + "," +
                    	    metrics.getUnjudgedImports() + "," +
                    	    metrics.getImportConflicts() + "," +
                    	    metrics.getWildCardImports() + "," +
                    	    

                    	    // 🔗 CBO
                    	    metrics.getCBO() + "," +

                    	    // 🔐 Encapsulation
                    	    metrics.getTotalEnc() + "," +
                    	    metrics.getPublic() + "," +
                    	    metrics.getPrivate() + "," +
                    	    metrics.getProtected() + "," +
                    	    metrics.getDefault() + "," +
                    	    metrics.getLCOM5() + "," +
                    	    
                    	    // 📊 Javalyzerx
                    	    
                    	    metrics.getTotalLines() + "," +
                    	    metrics.getLinesWithComments() + "," +
                    	    metrics.getClassDeclaration() + "," +
                    	    metrics.getNestedClasses() + "," +
                    	    metrics.getInterfaceDeclaration() + "," +
                    	    metrics.getImplementedInterfaces() + "," +
                    	    metrics.getAbstractClasses() + "," +
                    	    metrics.getAbstractMethods() + "," +
                    	   
                    	    
                    	    

                    	    // NOC was separated in your input, but part of javalyzerx
                    	    metrics.getNOC() + "," +

                    	    // ❗ Exceptions
                    	    metrics.getTotal() + "," +
                    	    metrics.getJdkExceptions() + "," +
                    	    metrics.getCustomExceptions() + "," +
                    	    metrics.getJdkCheckedExceptions() + "," +
                    	    metrics.getJdkRuntimeExceptions() + "," +
                    	    metrics.getJdkErrors() + "," +
                    	   

                    	    // 🧠 Lamia
                    	    //TM,EDM,ORM,OLM,ORR,OLR,ORMNA,ECORM,EOLM,AOLM,OOM,OMSC
                    	    metrics.getDIT() + "," +
                    	    metrics.getTotalMethods() + "," +
                    	    metrics.getExplictmethods() + "," +
                    	    metrics.getOrmethods() + "," +
                    	    metrics.getOlmethods() + "," +
                    	    metrics.getOrratio() + "," +
                    	    metrics.getOlration() + "," +
                    	    metrics.getOrwithnoano() + "," +
                    	    metrics.getMtconstmethods() + "," +
                    	    metrics.getExcesiveol() + "," +
                    	    metrics.getAmbgmethods() + "," +
                    	    metrics.getOlandor() + "," +
                    	    metrics.getOrwithsuper()

                    );
                }
                
                // Show success dialog with custom styling
                JDialog successDialog = new JDialog(frame, "Export Successful", true);
                successDialog.setLayout(new BorderLayout());
                
                JPanel dialogPanel = new JPanel(new BorderLayout()) {
                    /**
					 * 
					 */
					private static final long serialVersionUID = 1L;

					@Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2d = (Graphics2D) g.create();
                        
                        // Create gradient background
                        int w = getWidth();
                        int h = getHeight();
                        GradientPaint gp = new GradientPaint(
                            0, 0, new Color(40, 40, 60), 
                            w, h, new Color(60, 60, 80)
                        );
                        g2d.setPaint(gp);
                        g2d.fillRect(0, 0, w, h);
                        
                        // Add some celebration confetti
                        for (int i = 0; i < 30; i++) {
                            int x = (int)(Math.random() * w);
                            int y = (int)(Math.random() * h);
                            int size = 2 + (int)(Math.random() * 4);
                            int colorIndex = i % funColors.length;
                            g2d.setColor(funColors[colorIndex]);
                            g2d.fillRect(x, y, size, size);
                        }
                        
                        g2d.dispose();
                    }
                };
                dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                
                JLabel successIcon = new JLabel("✅");
                successIcon.setFont(new Font("Segoe UI", Font.PLAIN, 48));
                successIcon.setForeground(successColor);
                successIcon.setHorizontalAlignment(JLabel.CENTER);
                
                JLabel messageLabel = new JLabel("Results exported successfully to:");
                messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
                messageLabel.setForeground(lightText);
                messageLabel.setHorizontalAlignment(JLabel.CENTER);
                
                JLabel pathLabel = new JLabel(file.getAbsolutePath());
                pathLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                pathLabel.setForeground(lightText);
                pathLabel.setHorizontalAlignment(JLabel.CENTER);
                
                JButton okButton = createGradientButton("OK", successColor, new Color(46, 204, 113, 200));
                okButton.setPreferredSize(new Dimension(100, 40));
                okButton.addActionListener(e -> successDialog.dispose());
                
                JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
                buttonPanel.setOpaque(false);
                buttonPanel.add(okButton);
                
                JPanel messagePanel = new JPanel(new GridLayout(3, 1, 0, 10));
                messagePanel.setOpaque(false);
                //messagePanel.add(successIcon);
                messagePanel.add(messageLabel);
                messagePanel.add(pathLabel);
                
                dialogPanel.add(messagePanel, BorderLayout.CENTER);
                dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
                
                successDialog.add(dialogPanel);
                successDialog.pack();
                successDialog.setSize(400, 250);
                successDialog.setLocationRelativeTo(frame);
                successDialog.setResizable(false);
                successDialog.setVisible(true);
                
            } catch (IOException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(frame, 
                    "Error exporting results: " + e.getMessage(), 
                    "Export Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showAboutDialog() {
        // Create custom about dialog
        JDialog aboutDialog = new JDialog(frame, "About", true);
        aboutDialog.setLayout(new BorderLayout());
        
   
        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new BorderLayout());
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel logoLabel = new JLabel(createTextIcon("JMA", 80,secondaryColor));
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel titleLabel = new JLabel("Object-Oriented Software Metrics Analyzer");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        
        JLabel descriptionLabel = new JLabel("<html><center>Made by a group of USTHB INFO ING 2 students: <br> </center></html>");
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descriptionLabel.setForeground(Color.WHITE);
        descriptionLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel name1Label = new JLabel("<html><center>BENSLIMAN Slima Lamia <br></center></html>");
        name1Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        name1Label.setForeground(Color.WHITE);
        name1Label.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel name2Label = new JLabel("<html><center>BOUDIAF Aicha <br></center></html>");
        name2Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        name2Label.setForeground(Color.WHITE);
        name2Label.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel name3Label = new JLabel("<html><center>KAMIRI Lilia<br></center></html>");
        name3Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        name3Label.setForeground(Color.WHITE);
        name3Label.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel name4Label = new JLabel("<html><center>TAIB BENABBES Nesrine<br></center></html>");
        name4Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        name4Label.setForeground(Color.WHITE);
        name4Label.setHorizontalAlignment(JLabel.CENTER);
        	
        JLabel name5Label = new JLabel("<html><center>YAHIAOUI Chahinez </center></html>");
        name5Label.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        name5Label.setForeground(Color.WHITE);
        name5Label.setHorizontalAlignment(JLabel.CENTER);
        
        JButton closeButton = createGradientButton("Close", accentColor, secondaryColor);
        closeButton.setPreferredSize(new Dimension(100, 40));
        closeButton.addActionListener(e -> aboutDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        descriptionLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        name1Label.setAlignmentX(Component.CENTER_ALIGNMENT);
        name2Label.setAlignmentX(Component.CENTER_ALIGNMENT);
        name3Label.setAlignmentX(Component.CENTER_ALIGNMENT);
        name4Label.setAlignmentX(Component.CENTER_ALIGNMENT);
        name5Label.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.PAGE_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(logoLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Optional spacing
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20))); // Optional spacing
        //contentPanel.add(versionLabel);
        contentPanel.add(descriptionLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10))); // Optional spacing
        contentPanel.add(name1Label);
        contentPanel.add(name2Label);
        contentPanel.add(name3Label);
        contentPanel.add(name4Label);
        contentPanel.add(name5Label);
        
        dialogPanel.add(contentPanel, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        aboutDialog.add(dialogPanel);
        aboutDialog.pack();
        aboutDialog.setSize(500, 450);
        aboutDialog.setLocationRelativeTo(frame);
        aboutDialog.setResizable(false);
        aboutDialog.setVisible(true);
    }
    
    private void showDescriptionDialog() {
        // Create custom description dialog
        JDialog descDialog = new JDialog(frame, "Description", true);
        descDialog.setLayout(new BorderLayout());
        
        JPanel dialogPanel = new JPanel(new BorderLayout()) {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                
                // Create gradient background
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(40, 40, 60), 
                    w, h, new Color(60, 60, 80)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                
                g2d.dispose();
            }
        };
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel titleLabel = new JLabel("Java Metrics Analyzer  Main Features");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JPanel featuresPanel = new JPanel();
        featuresPanel.setLayout(new BoxLayout(featuresPanel, BoxLayout.Y_AXIS));
        featuresPanel.setOpaque(true);
        featuresPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        JScrollPane ScrollPane = new JScrollPane(featuresPanel);
        ScrollPane.setPreferredSize(new Dimension(100, 0));
        ScrollPane.setBorder(BorderFactory.createEmptyBorder());
       
        
        // Add feature items
        addFeatureItem("Import Analysis", "Detects used, unused,duplicate imports, and more", featuresPanel);
        addFeatureItem("Exception Analysis", "Analyzes exception handling patterns", featuresPanel);
        addFeatureItem("Encapsulation Analysis", "Measures attribute visibility and encapsulation", featuresPanel);
        addFeatureItem("Method Analysis", "Analyzes method overloading, overriding, and more", featuresPanel);
        addFeatureItem("Inheritance Analysis", "Calculates depth of inheritance tree", featuresPanel);
        addFeatureItem("Size Analysis", "Calculates number of lines, declared classes, and more ", featuresPanel);
      
        addFeatureItem("Export", "Results can be exported to CSV for further use", featuresPanel);
        addFeatureItem("History", "All previous results are saved for later access", featuresPanel);
        JButton closeButton = createGradientButton("Close", accentColor, secondaryColor);
        closeButton.setPreferredSize(new Dimension(100, 40));
        closeButton.addActionListener(e -> descDialog.dispose());
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeButton);
        
        dialogPanel.add(titleLabel, BorderLayout.NORTH);
        //dialogPanel.add(featuresPanel, BorderLayout.CENTER);
        dialogPanel.add(ScrollPane, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        descDialog.add(dialogPanel);
        descDialog.pack();
        descDialog.setSize(450, 450);
        descDialog.setLocationRelativeTo(frame);
        descDialog.setResizable(false);
        descDialog.setVisible(true);
    }
    
    private void addFeatureItem( String title, String description, JPanel container) {
        JPanel itemPanel = new JPanel() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int w = getWidth();
                int h = getHeight();
                
                // Draw rounded rectangle with subtle gradient for dark theme
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(60, 60, 80), 
                    w, 0, new Color(70, 70, 90)
                );
                g2d.setPaint(gp);
                g2d.fill(new RoundRectangle2D.Double(0, 0, w, h, 10, 10));
                
                // Add a subtle border
                g2d.setColor(new Color(100, 100, 150));
                g2d.draw(new RoundRectangle2D.Double(0, 0, w-1, h-1, 10, 10));
                
                g2d.dispose();
            }
            
            //public Dimension setPreferedSize() {}
        };
        itemPanel.setLayout(new BorderLayout());
        itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        itemPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        itemPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(lightText);
        
        JLabel descLabel = new JLabel(description);
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descLabel.setForeground(lightText);
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(descLabel);
        
        //itemPanel.add(iconLabel, BorderLayout.WEST);
        itemPanel.add(textPanel, BorderLayout.CENTER);
        
        
        // Add hover effect
        itemPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                itemPanel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(10, 10, 10, 10),
                    BorderFactory.createLineBorder(accentColor, 1)
                ));
                
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                itemPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            }
        });
       
        
        container.add(itemPanel);
        container.add(Box.createRigidArea(new Dimension(0, 10)));
    }
    

    

    
    private void showHistoryDialog() {
        

        JDialog historyDialog = new JDialog(frame, "Analysis History", true);
        historyDialog.setLayout(new BorderLayout());

        JPanel dialogPanel = new JPanel(new BorderLayout()) {
            
		
			private static final long serialVersionUID = 1L;

			@Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();

                int w = getWidth();
                int h = getHeight();

                // Gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(40, 40, 60),
                    w, h, new Color(60, 60, 80)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.dispose();
            }
        };
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Analysis History");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(accentColor);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);

        historyList = new JList<>(historyListModel);
        historyList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historyList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        historyList.setBackground(new Color(30, 30, 45));
        historyList.setForeground(Color.WHITE);
        historyList.setSelectionBackground(accentColor);
        historyList.setSelectionForeground(Color.WHITE);
        historyList.setOpaque(true);
        historyList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !historyList.isSelectionEmpty()) {
                loadSelectedAnalysis();
            }
        });

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setPreferredSize(new Dimension(450, 300));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(false);

        deleteButton = createGradientButton("Delete Selected", primaryColor, secondaryColor);
        deleteButton.addActionListener(e -> deleteSelectedAnalysis());
        deleteButton.setPreferredSize(new Dimension(150,40));

        deleteAllButton = createGradientButton("Delete All", primaryColor, secondaryColor);
        deleteAllButton.addActionListener(e -> deleteAllAnalyses());
        deleteAllButton.setPreferredSize(new Dimension(150,40));

        closeHistoryButton = createGradientButton("Close", accentColor, secondaryColor);
        closeHistoryButton.setPreferredSize(new Dimension(150,40));
        closeHistoryButton.addActionListener(e -> historyDialog.dispose());

        buttonPanel.add(deleteButton);
        buttonPanel.add(deleteAllButton);
        buttonPanel.add(closeHistoryButton);

        dialogPanel.add(titleLabel, BorderLayout.NORTH);
        dialogPanel.add(scrollPane, BorderLayout.CENTER);
        dialogPanel.add(buttonPanel, BorderLayout.SOUTH);

        historyDialog.add(dialogPanel);
        historyDialog.pack();
       // historyDialog.setSize(500, 450);
        historyDialog.setLocationRelativeTo(frame);
        historyDialog.setResizable(false);
        historyDialog.setVisible(true);
    }
    
    
    private void updateHistoryList() {
        historyListModel.clear();
        analysisHistory.forEach(record -> 
            historyListModel.addElement(record.getDisplayName()));
    }

    private void loadSelectedAnalysis() {
        int index = historyList.getSelectedIndex();
        if (index >= 0) {
            AnalysisRecord record = analysisHistory.get(index);
            tableModel.setRowCount(0);
            record.metrics.forEach(this::addMetricsToTable);
            analysisResults.clear();
            analysisResults.addAll(record.metrics);
            statusLabel.setText("Viewing: " + record.getDisplayName());
        }
    }

    private void deleteSelectedAnalysis() {
        int index = historyList.getSelectedIndex();
        if (index >= 0) {
            analysisHistory.remove(index);
            saveHistory();
            updateHistoryList();
            tableModel.setRowCount(0);
            statusLabel.setText("Analysis deleted");
        }
    }

    private void deleteAllAnalyses() {
        int confirm = JOptionPane.showConfirmDialog(frame, 
            "Delete ALL analysis history?", "Confirm", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            analysisHistory.clear();
            saveHistory();
            updateHistoryList();
            tableModel.setRowCount(0);
            statusLabel.setText("All history cleared");
        }
    }
    
    

	private void saveHistory() {
	    try (ObjectOutputStream oos = new ObjectOutputStream(
	            new FileOutputStream(HISTORY_FILE))) {
	        oos.writeObject(analysisHistory);
	    } catch (IOException e) {
	        System.err.println("Error saving history: " + e.getMessage());
	        e.printStackTrace();
	    }
	}
	
	@SuppressWarnings("unchecked")
	private void loadHistory() {
	    File file = new File(HISTORY_FILE);
	    if (file.exists()) {
	        try (ObjectInputStream ois = new ObjectInputStream(
	                new FileInputStream(file))) {
	            analysisHistory = (List<AnalysisRecord>) ois.readObject();
	            updateHistoryList();
	        } catch (IOException | ClassNotFoundException e) {
	            System.err.println("Error loading history: " + e.getMessage());
	        }
	    }
	}
    
    
    
    
    private static class AnalysisRecord implements Serializable {
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;
		private final String timestamp;
        private final String name;
        private final List<MetricsData> metrics;
        private final boolean isProject;

        public AnalysisRecord(String name, List<MetricsData> metrics, boolean isProject) {
            this.timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new Date());
            this.name = name;
            this.metrics = new ArrayList<>(metrics);
            this.isProject = isProject;
        }

        public String getDisplayName() {
            return (isProject ? "[Project] " : "[File] ") + name + " (" + timestamp + ")";
        }
    }
    
    // Data class for metrics
    static class MetricsData implements Serializable{
        /**
		 * 
		 */
		private static final long serialVersionUID = 1L;



		private String className;
        
        
       
        
       
        
        private  int jdkExceptions , customExceptions ;
    	private  int jdkcheckedexceptions ;
    	private  int jdkruntimexceptions ;
    	private  int jdkerrors ;
    	private  int total;
    	
    	private int totalImports,usedImports,unusedImports,dublicateimports,importConflicts,wildCardImports,unjudgedImports;
    	
    	private  int NOC;
    	
    	private int nestedClasses,totalLines,linesWithComments,ImplementedInterfaces,abstractMethods,abstractClasses,classDeclaration,interfaceDeclaration;
    	
    	
        private int totalenc, pub, pri, pro, def;
        private double lcom5;
      
        
        private int CBO;
        
        private int DIT;
    	private int totalmethods;
    	private int explictmethods;
    	private int ormethods;
    	private int olmethods;
    	private float orratio;
    	private float olration;
    	private int orwithnoano;
    	private int mtconstmethods;
    	private int excesiveol;
    	private int ambgmethods;
    	private float olandor;
    	private float orwithsuper;
    	
    	
    	
    	
    	
        
        
        
        
    	
    	//exeption
    	public int getJdkExceptions() {
    	    return jdkExceptions;
    	}

    	public int getCustomExceptions() {
    	    return customExceptions;
    	}

    	public  int getJdkCheckedExceptions() {
    	    return jdkcheckedexceptions;
    	}

    	public int getJdkRuntimeExceptions() {
    	    return jdkruntimexceptions;
    	}

    	public int getJdkErrors() {
    	    return jdkerrors;
    	}

    	public int getTotal() {
    	    return total;
    	}
    	
    	
    	//imports
    	
    	public int getTotalImports() {
    	    return totalImports;
    	}

    	public int getUsedImports() {
    	    return usedImports;
    	}

    	public int getUnusedImports() {
    	    return unusedImports;
    	}

    	public int getDublicateimports() {
    	    return dublicateimports;
    	}

    	public int getImportConflicts() {
    	    return importConflicts;
    	}

    	public int getWildCardImports() {
    	    return wildCardImports;
    	}

    	public int getUnjudgedImports() {
    	    return unjudgedImports;
    	}
        
    	
    	//noc 
    	public int getNOC() {
        	return NOC;
        }
    	
    	
    	//javalyzex
    	
    	public int getNestedClasses() {
    	    return nestedClasses;
    	}

    	public int getTotalLines() {
    	    return totalLines;
    	}

    	public int getLinesWithComments() {
    	    return linesWithComments;
    	}

    	public int getImplementedInterfaces() {
    	    return ImplementedInterfaces;
    	}

    	public int getAbstractMethods() {
    	    return abstractMethods;
    	}

    	public int getAbstractClasses() {
    	    return abstractClasses;
    	}

    	public int getClassDeclaration() {
    	    return classDeclaration;
    	}

    	public int getInterfaceDeclaration() {
    	    return interfaceDeclaration;
    	}
    	
    	//encapsulation
    	public int getTotalEnc() {
        	return totalenc;
        }
        
        public int getPublic() {
        	return pub;
        }
        public int getPrivate() {
        	return pri;
        }
        public int getProtected() {
        	return pro;
        }
        public int getDefault() {
        	return def;
        }
        public double getLCOM5() {
        	return lcom5;
        }
        
        
        
        public int getCBO() {
    		return CBO;
    	}
        
        
        //lamia
        
        public int getDIT() {
            return DIT;
        }
    	
    	public int getTotalMethods() {
    		return totalmethods;
    	}

       

        public int getExplictmethods() {
            return explictmethods;
        }

        

        public int getOrmethods() {
            return ormethods;
        }

       
        public int getOlmethods() {
            return olmethods;
        }

        

        public float getOrratio() {
            return orratio;
        }


        public float getOlration() {
            return olration;
        }


        public int getOrwithnoano() {
            return orwithnoano;
        }

        

        public int getMtconstmethods() {
            return mtconstmethods;
        }

        

        public int getExcesiveol() {
            return excesiveol;
        }

        

        public int getAmbgmethods() {
            return ambgmethods;
        }

      

        public float getOlandor() {
            return olandor;
        }

       

        public float getOrwithsuper() {
            return orwithsuper;
        }
        
        
        
        
        //setters
        public void setJdkExceptions(int jdkExceptions) {
            this.jdkExceptions = jdkExceptions;
        }

        public void setCustomExceptions(int customExceptions) {
            this.customExceptions = customExceptions;
        }

        public void setJdkCheckedExceptions(int jdkcheckedexceptions) {
            this.jdkcheckedexceptions = jdkcheckedexceptions;
        }

        public void setJdkRuntimeExceptions(int jdkruntimexceptions) {
            this.jdkruntimexceptions = jdkruntimexceptions;
        }

        public void setJdkErrors(int jdkerrors) {
            this.jdkerrors = jdkerrors;
        }

        public void setTotal(int total) {
            this.total = total;
        }

        // imports

        public void setTotalImports(int totalImports) {
            this.totalImports = totalImports;
        }

        public void setUsedImports(int usedImports) {
            this.usedImports = usedImports;
        }

        public void setUnusedImports(int unusedImports) {
            this.unusedImports = unusedImports;
        }

        public void setDublicateimports(int dublicateimports) {
            this.dublicateimports = dublicateimports;
        }

        public void setImportConflicts(int importConflicts) {
            this.importConflicts = importConflicts;
        }

        public void setWildCardImports(int wildCardImports) {
            this.wildCardImports = wildCardImports;
        }

        public void setUnjudgedImports(int unjudgedImports) {
            this.unjudgedImports = unjudgedImports;
        }

        // noc

        public void setNOC(int NOC) {
            this.NOC = NOC;
        }

        // javalyzex

        public void setNestedClasses(int nestedClasses) {
            this.nestedClasses = nestedClasses;
        }

        public void setTotalLines(int totalLines) {
            this.totalLines = totalLines;
        }

        public void setLinesWithComments(int linesWithComments) {
            this.linesWithComments = linesWithComments;
        }

        public void setImplementedInterfaces(int ImplementedInterfaces) {
            this.ImplementedInterfaces = ImplementedInterfaces;
        }

        public void setAbstractMethods(int abstractMethods) {
            this.abstractMethods = abstractMethods;
        }

        public void setAbstractClasses(int abstractClasses) {
            this.abstractClasses = abstractClasses;
        }

        public void setClassDeclaration(int classDeclaration) {
            this.classDeclaration = classDeclaration;
        }

        public void setInterfaceDeclaration(int interfaceDeclaration) {
            this.interfaceDeclaration = interfaceDeclaration;
        }

        // encapsulation

        public void setTotalEnc(int totalenc) {
            this.totalenc = totalenc;
        }

        public void setPublic(int pub) {
            this.pub = pub;
        }

        public void setPrivate(int pri) {
            this.pri = pri;
        }

        public void setProtected(int pro) {
            this.pro = pro;
        }

        public void setDefault(int def) {
            this.def = def;
        }

        public void setLCOM5(double lcom5) {
            this.lcom5 = lcom5;
        }

        public void setCBO(int CBO) {
            this.CBO = CBO;
        }

        
        //lamia
        public void setDIT(int DIT) {
            this.DIT = DIT;
        }

        public void setTotalMethods(int totalmethods) {
            this.totalmethods = totalmethods;
        }

        public void setExplictmethods(int explictmethods) {
            this.explictmethods = explictmethods;
        }

        public void setOrmethods(int ormethods) {
            this.ormethods = ormethods;
        }

        public void setOlmethods(int olmethods) {
            this.olmethods = olmethods;
        }

        public void setOrratio(float orratio) {
            this.orratio = orratio;
        }

        public void setOlration(float olration) {
            this.olration = olration;
        }

        public void setOrwithnoano(int orwithnoano) {
            this.orwithnoano = orwithnoano;
        }

        public void setMtconstmethods(int mtconstmethods) {
            this.mtconstmethods = mtconstmethods;
        }

        public void setExcesiveol(int excesiveol) {
            this.excesiveol = excesiveol;
        }

        public void setAmbgmethods(int ambgmethods) {
            this.ambgmethods = ambgmethods;
        }

        public void setOlandor(float olandor) {
            this.olandor = olandor;
        }

        public void setOrwithsuper(float orwithsuper) {
            this.orwithsuper = orwithsuper;
        }

    	
    	
    	
        
        // Getters and setters
        public String getClassName() { return className; }
        public void setClassName(String className) { this.className = className; }
        
        
        
       
        
       
    }
}

// Note: In a real application, you would need to:
// 1. Add the JavaParser library to parse Java files
// 2. Implement actual metrics calculation logic
// 3. Create separate classes for MVC architecture
// 4. Add proper error handling and logging
// 5. Improve the UI with more detailed metrics and visualizations