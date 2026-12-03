import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*; // For better styling

class MyWindowAdapter extends WindowAdapter {
    public void windowClosing(WindowEvent we){
        System.exit(0);
    }
    public void windowIconified(WindowEvent e) {}
    public void windowDeiconified(WindowEvent e) {}
    
}

class MyFrame extends Frame
{
    Label statusLabel;
    int x=100,y=120; 
    int boardSize=500;
    Point[] point;
    java.util.ArrayList<Point> clickedPoints = new java.util.ArrayList<>();
    char[] board = new char[9];
    char currentPlayer='A';
    boolean gameActive= true;
    int countTurnA=1;
    int countTurnB=1;
    int dotSelectedIndex = -1;
    boolean dotSelected = false;
    
    // Colors for styling
    Color darkBg = new Color(26, 26, 46);
    Color lightBg = new Color(255, 255, 255, 13);
    Color accentColor = new Color(255, 217, 61);
    Color playerAColor = new Color(255, 107, 107);
    Color playerBColor = new Color(116, 185, 255);
    Color borderColor = new Color(255, 255, 255, 26);

    MyFrame(){
        super("✦ Tic-Tac-Toe");
        
        // Set background
        setBackground(darkBg);
        
        // Style the status label
        statusLabel = new Label("Player A's turn");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        statusLabel.setForeground(accentColor);
        statusLabel.setAlignment(Label.CENTER);
        
        // Create styled panel for status
        Panel statusPanel = new Panel(new BorderLayout());
        statusPanel.setBackground(new Color(255, 255, 255, 20));
        statusPanel.add(statusLabel);
        
        // Create reset button
        Button resetBtn = new Button("↻ New Game");
        resetBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        resetBtn.setForeground(Color.WHITE);
        resetBtn.setBackground(new Color(238, 90, 36));
        resetBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add action listener to reset button
        resetBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                resetGame();
            }
        });
        
        // Panel for button
        Panel buttonPanel = new Panel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setBackground(new Color(0, 0, 0, 0));
        buttonPanel.add(resetBtn);
        
        // Main panel with BorderLayout
        Panel topPanel = new Panel(new BorderLayout());
        topPanel.setBackground(new Color(0, 0, 0, 0));
        topPanel.add(statusPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(topPanel, BorderLayout.NORTH);
        
        // Add window listener
        addWindowListener(new MyWindowAdapter());

        // Initialize points
        point = new Point[9];
        point[0]=new Point(x,y);
        point[1]=new Point(x+boardSize/2, y);
        point[2]=new Point(x+boardSize, y);
        point[3]=new Point(x, y+boardSize/2);
        point[4]=new Point(x+boardSize/2, y+boardSize/2);
        point[5]=new Point(x+boardSize, y+boardSize/2);
        point[6]=new Point(x, y+boardSize);
        point[7]=new Point(x+boardSize/2, y+boardSize);
        point[8]=new Point(x+boardSize, y+boardSize);

        // Initialize board
        for(int i=0;i<9;i++){
            board[i]=' ';
        }
        
        // Mouse listener for game
        addMouseListener(new MouseAdapter(){
            public void mouseClicked(MouseEvent me){
                handleMouseClick(me);
            }
        });
        
        // Set window properties
        setSize(700, 750);
        setLocationRelativeTo(null); // Center on screen
        setVisible(true);
        setResizable(true);
    }
    
    private void resetGame() {
        for(int i=0;i<9;i++){
            board[i]=' ';
        }
        currentPlayer='A';
        gameActive= true;
        countTurnA=1;
        countTurnB=1;
        dotSelectedIndex = -1;
        dotSelected = false;
        statusLabel.setText("Player A's turn");
        statusLabel.setForeground(accentColor);
        repaint();
    }
    
    private void handleMouseClick(MouseEvent me) {
        if (!gameActive) return;
        
        int clickX = me.getX();
        int clickY = me.getY();
        int clickedPointIndex = -1;
        
        for(int i=0;i<9;i++){
            Point p = point[i];
            if(Math.abs(clickX-p.x)<30 && Math.abs(clickY-p.y)<30){
                clickedPointIndex = i;
                break;
            }
        }

        if(clickedPointIndex == -1){
            statusLabel.setText("❌ Click on intersection points!");
            statusLabel.setForeground(new Color(255, 107, 107));
            return;
        }

        // PHASE-1: Placing dots
        if(countTurnA <= 3 || countTurnB <= 3){
            if(board[clickedPointIndex] == ' '){
                board[clickedPointIndex] = currentPlayer;
                clickedPoints.add(new Point(point[clickedPointIndex].x - 10, point[clickedPointIndex].y - 10));
                repaint();
                
                if(haveWon(currentPlayer)){
                    statusLabel.setText("🏆 Player " + currentPlayer + " has won the game!");
                    statusLabel.setForeground(accentColor);
                    gameActive = false;
                    return;
                }
                    
                if(currentPlayer=='A'){
                    currentPlayer='B';
                    countTurnA++;
                }
                else{
                    currentPlayer='A';
                    countTurnB++;
                }

                if(countTurnA > 3 && countTurnB > 3){
                    statusLabel.setText("🔄 Now players can move their dots!");
                    statusLabel.setForeground(accentColor);
                    dotSelected = false;
                }
                else {
                    statusLabel.setText("🎯 Player " + currentPlayer + "'s turn");
                    statusLabel.setForeground(accentColor);
                }
            }
            else{
                statusLabel.setText("⚠️ This place is already occupied!");
                statusLabel.setForeground(new Color(255, 107, 107));
            }
            return;
        }
        
        // PHASE-2: Moving dots
        if(!dotSelected){
            if(board[clickedPointIndex]==currentPlayer){
                dotSelectedIndex = clickedPointIndex;
                dotSelected = true;
                statusLabel.setText("🎯 Player " + currentPlayer + " - click on vacant point to move");
                statusLabel.setForeground(accentColor);
                repaint();
            }
            else{
                statusLabel.setText("⚠️ Player " + currentPlayer + " - choose your dot to move");
                statusLabel.setForeground(new Color(255, 107, 107));
            }
        }
        else{
            if(board[clickedPointIndex] == ' '){
                if(isValidMove(clickedPointIndex, dotSelectedIndex)){
                    board[dotSelectedIndex] = ' ';
                    board[clickedPointIndex] = currentPlayer;

                    clickedPoints.clear();
                    for(int k=0;k<9;k++){
                        if(board[k] != ' '){
                            clickedPoints.add(new Point(point[k].x - 10, point[k].y - 10));
                        }
                    }

                    repaint();
                    
                    if(haveWon(currentPlayer)){
                        statusLabel.setText("🏆 Player " + currentPlayer + " has won the game!");
                        statusLabel.setForeground(accentColor);
                        gameActive = false;
                        dotSelected = false;
                        return;
                    }
                    
                    if(currentPlayer=='A'){
                        currentPlayer='B';
                    }
                    else{
                        currentPlayer='A';
                    }
                    dotSelected = false;
                    statusLabel.setText("🎯 Player " + currentPlayer + "'s turn");
                    statusLabel.setForeground(accentColor);
                }
                else{
                    statusLabel.setText("❌ Can only move to adjacent points!");
                    statusLabel.setForeground(new Color(255, 107, 107));
                }
            }
            else{
                statusLabel.setText("⚠️ This point is already occupied!");
                statusLabel.setForeground(new Color(255, 107, 107));
                dotSelected = false;
                repaint();
            }
        }
    }

    public void paint(Graphics g){
        // Set anti-aliasing for smooth graphics
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Draw background
        g2d.setColor(new Color(26, 26, 46));
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        // Draw board with shadow
        g2d.setColor(new Color(0, 0, 0, 50));
        g2d.fillRect(x + 5, y + 5, boardSize, boardSize);
        
        // Draw board border
        g2d.setColor(new Color(255, 255, 255, 76));
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(x, y, boardSize, boardSize);
        
        // Draw diagonals
        g2d.setColor(new Color(255, 255, 255, 38));
        g2d.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8}, 0));
        g2d.drawLine(x, y, x + boardSize, y + boardSize);
        g2d.drawLine(x + boardSize, y, x, y + boardSize);
        
        // Draw vertical and horizontal lines
        g2d.setColor(new Color(255, 255, 255, 51));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(x + boardSize/2, y, x + boardSize/2, y + boardSize);
        g2d.drawLine(x, y + boardSize/2, x + boardSize, y + boardSize/2);
        
        // Draw all points
        for(int i=0;i<9;i++){
            // Draw intersection point
            g2d.setColor(new Color(255, 255, 255, 76));
            g2d.fillOval(point[i].x - 5, point[i].y - 5, 10, 10);
            
            // Draw dot if present
            if(board[i] == 'A') {
                // Gradient for Player A
                GradientPaint gradA = new GradientPaint(
                    point[i].x - 10, point[i].y - 10, new Color(255, 107, 107),
                    point[i].x + 10, point[i].y + 10, new Color(192, 57, 43)
                );
                g2d.setPaint(gradA);
                g2d.fillOval(point[i].x - 15, point[i].y - 15, 30, 30);
                
                // Glow effect
                g2d.setColor(new Color(255, 107, 107, 50));
                g2d.fillOval(point[i].x - 25, point[i].y - 25, 50, 50);
                
                // Highlight
                g2d.setColor(new Color(255, 255, 255, 76));
                g2d.fillOval(point[i].x - 6, point[i].y - 8, 12, 12);
            }
            if(board[i] == 'B') {
                // Gradient for Player B
                GradientPaint gradB = new GradientPaint(
                    point[i].x - 10, point[i].y - 10, new Color(116, 185, 255),
                    point[i].x + 10, point[i].y + 10, new Color(41, 128, 185)
                );
                g2d.setPaint(gradB);
                g2d.fillOval(point[i].x - 15, point[i].y - 15, 30, 30);
                
                // Glow effect
                g2d.setColor(new Color(116, 185, 255, 50));
                g2d.fillOval(point[i].x - 25, point[i].y - 25, 50, 50);
                
                // Highlight
                g2d.setColor(new Color(255, 255, 255, 76));
                g2d.fillOval(point[i].x - 6, point[i].y - 8, 12, 12);
            }
            
            // Highlight selected dot
            if(dotSelected && dotSelectedIndex == i) {
                g2d.setColor(new Color(255, 217, 61));
                g2d.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0));
                g2d.drawOval(point[i].x - 23, point[i].y - 23, 46, 46);
            }
        }
        
        // Draw footer
        g2d.setColor(new Color(255, 255, 255, 102));
        g2d.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        String footer = "🔴 Player A     🔵 Player B     ";
        int footerX = (getWidth() - g2d.getFontMetrics().stringWidth(footer)) / 2;
        g2d.drawString(footer, footerX, getHeight() - 30);
        
        
    }

    private boolean haveWon(char player){
        int[][] winConditions = {
            {0,1,2}, {3,4,5}, {6,7,8},
            {0,3,6}, {1,4,7}, {2,5,8},
            {0,4,8}, {2,4,6}
        };
        
        for(int[] condition : winConditions){
            if(board[condition[0]] == player && 
               board[condition[1]] == player && 
               board[condition[2]] == player){
                return true;
            }
        }
        return false;
    }

    private boolean isValidMove(int clickedPointIndex, int dotSelectedIndex){
        int[][] moveIndex = {
            {1,3,4}, {0,2,4}, {1,4,5},
            {0,4,6}, {0,1,2,3,5,6,7,8},
            {2,4,8}, {3,4,7}, {4,6,8},
            {4,5,7}
        };
        int[] validMove = moveIndex[dotSelectedIndex];
        for(int move : validMove){
            if(clickedPointIndex == move){
                return true;
            }
        }
        return false;
    }
}

public class Game
{
    public static void main(String[] args)
    {
        new MyFrame();
    }
}