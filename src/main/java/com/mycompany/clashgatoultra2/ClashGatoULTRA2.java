/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.clashgatoultra2;

/**
 *
 * @author BRANDON
 */
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class ClashGatoULTRA2 extends JFrame implements ActionListener {

    private JButton[] botones = new JButton[9];

    private boolean turnoJugador1 = true;
    private boolean vsIA = false;
    private String dificultad = "Facil";

    private int puntosJ1 = 0;
    private int puntosJ2 = 0;

    private Color colorJugador;
    private Color colorJugador2 = Color.ORANGE;

    private JLabel marcador;
    private JLabel estado;

    private AnimationPanel animationPanel;
    private Random random = new Random();

    public ClashGatoULTRA2() {
        configurarJuego();
        construirInterfaz();
    }

    private void configurarJuego(){

        // Elegir modo
        String[] modos = {"Jugador vs Jugador", "Jugador vs IA"};
        int opcion = JOptionPane.showOptionDialog(
                null,"Selecciona modo",
                "Modo de Juego",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,modos,modos[0]);

        vsIA = (opcion == 1);

        // Elegir color jugador
        String[] colores = {"Cyan","Verde","Magenta","Blanco"};
        String elegido = (String) JOptionPane.showInputDialog(
                null,"Escoge tu color",
                "Color Jugador",
                JOptionPane.QUESTION_MESSAGE,
                null,colores,colores[0]);

        switch(elegido){
            case "Verde": colorJugador = Color.GREEN; break;
            case "Magenta": colorJugador = Color.MAGENTA; break;
            case "Blanco": colorJugador = Color.WHITE; break;
            default: colorJugador = Color.CYAN;
        }

        // Elegir dificultad si es IA
        if(vsIA){
            String[] niveles = {"Facil","Dificil","Imposible"};
            dificultad = (String) JOptionPane.showInputDialog(
                    null,"Selecciona dificultad",
                    "Dificultad IA",
                    JOptionPane.QUESTION_MESSAGE,
                    null,niveles,niveles[0]);
        }
    }

    private void construirInterfaz(){

        setTitle("GATO CLASH ULTRA");
        setSize(600,780);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        getContentPane().setBackground(new Color(10,10,40));

        JPanel panelSuperior = new JPanel(new GridLayout(2,1));
        panelSuperior.setBackground(new Color(20,0,70));

        estado = new JLabel("Turno Jugador 1",SwingConstants.CENTER);
        estado.setForeground(colorJugador);
        estado.setFont(new Font("Arial",Font.BOLD,26));

        marcador = new JLabel("0 - 0",SwingConstants.CENTER);
        marcador.setForeground(Color.YELLOW);
        marcador.setFont(new Font("Arial",Font.BOLD,30));

        panelSuperior.add(estado);
        panelSuperior.add(marcador);
        add(panelSuperior,BorderLayout.NORTH);

        JPanel tablero = new JPanel(new GridLayout(3,3,20,20));
        tablero.setBackground(new Color(15,0,50));
        tablero.setBorder(BorderFactory.createEmptyBorder(30,30,30,30));

        for(int i=0;i<9;i++){
            botones[i] = new JButton("");
            botones[i].setFont(new Font("Arial",Font.BOLD,80));
            botones[i].setFocusPainted(false);
            botones[i].setBackground(new Color(50,0,120));
            botones[i].setForeground(Color.WHITE);
            botones[i].addActionListener(this);
            tablero.add(botones[i]);
        }

        add(tablero,BorderLayout.CENTER);

        animationPanel = new AnimationPanel();
        add(animationPanel,BorderLayout.SOUTH);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e){

        JButton boton = (JButton)e.getSource();
        if(!boton.getText().equals("")) return;

        if(turnoJugador1){
            boton.setText("X");
            boton.setForeground(colorJugador);
            estado.setText("Turno " + (vsIA ? "IA" : "Jugador 2"));
            estado.setForeground(colorJugador2);
        }else{
            boton.setText("O");
            boton.setForeground(colorJugador2);
            estado.setText("Turno Jugador 1");
            estado.setForeground(colorJugador);
        }

        turnoJugador1 = !turnoJugador1;
        verificar();

        if(vsIA && !turnoJugador1){
            movimientoIA();
        }
    }

    private void movimientoIA(){

        Timer delay = new Timer(400,e->{

            int mov;

            if(dificultad.equals("Facil")) mov = movimientoAleatorio();
            else if(dificultad.equals("Dificil")) mov = bloquearOGanar();
            else mov = minimaxMove();

            botones[mov].setText("O");
            botones[mov].setForeground(colorJugador2);
            turnoJugador1 = true;

            estado.setText("Turno Jugador 1");
            estado.setForeground(colorJugador);

            verificar();
        });

        delay.setRepeats(false);
        delay.start();
    }

    private int movimientoAleatorio(){
        int r;
        do{ r=random.nextInt(9); }
        while(!botones[r].getText().equals(""));
        return r;
    }

    private int bloquearOGanar(){
        for(int i=0;i<9;i++){
            if(botones[i].getText().equals("")){
                botones[i].setText("O");
                if(ganador("O")){ botones[i].setText(""); return i; }
                botones[i].setText("");
            }
        }
        return movimientoAleatorio();
    }

    private int minimaxMove(){
        int best=-1000,move=0;
        for(int i=0;i<9;i++){
            if(botones[i].getText().equals("")){
                botones[i].setText("O");
                int score=minimax(false);
                botones[i].setText("");
                if(score>best){ best=score; move=i; }
            }
        }
        return move;
    }

    private int minimax(boolean max){
        if(ganador("O")) return 1;
        if(ganador("X")) return -1;
        if(tableroLleno()) return 0;

        int best = max?-1000:1000;

        for(int i=0;i<9;i++){
            if(botones[i].getText().equals("")){
                botones[i].setText(max?"O":"X");
                int score=minimax(!max);
                botones[i].setText("");
                best = max?Math.max(score,best):Math.min(score,best);
            }
        }
        return best;
    }

    private boolean ganador(String s){
        int[][] c={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
        for(int[] a:c)
            if(botones[a[0]].getText().equals(s)&&
               botones[a[1]].getText().equals(s)&&
               botones[a[2]].getText().equals(s))
                return true;
        return false;
    }

    private void verificar(){

        if(ganador("X")){
            puntosJ1++;
            finRonda("Jugador 1 gana");
        }
        else if(ganador("O")){
            puntosJ2++;
            finRonda(vsIA?"IA gana":"Jugador 2 gana");
        }
        else if(tableroLleno()){
            JOptionPane.showMessageDialog(this,"Empate");
            reiniciarTablero();
        }
    }

    private void finRonda(String msg){

        marcador.setText(puntosJ1+" - "+puntosJ2);
        JOptionPane.showMessageDialog(this,msg);
        animationPanel.startConfetti();

        if(puntosJ1==5 || puntosJ2==5){
            finPartida();
            return;
        }

        reiniciarTablero();
    }

    private void finPartida(){

        String ganadorFinal = puntosJ1==5 ? "Jugador 1" : (vsIA?"IA":"Jugador 2");

        int opcion = JOptionPane.showOptionDialog(
                this,
                "🏆 Ganador Final: "+ganadorFinal+"\n¿Volver a jugar?",
                "Fin del Juego",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Sí","No"},
                "Sí");

        if(opcion==0){
            dispose();
            new ClashGatoULTRA2();
        }else{
            System.exit(0);
        }
    }

    private boolean tableroLleno(){
        for(JButton b:botones)
            if(b.getText().equals("")) return false;
        return true;
    }

    private void reiniciarTablero(){
        for(JButton b:botones) b.setText("");
        turnoJugador1=true;
        estado.setText("Turno Jugador 1");
        estado.setForeground(colorJugador);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(ClashGatoULTRA2::new);
    }
}

class AnimationPanel extends JPanel{

    private Timer timer;
    private int[] x=new int[80];
    private int[] y=new int[80];
    private Color[] c=new Color[80];
    private Random r=new Random();
    private boolean activo=false;

    public AnimationPanel(){
        setPreferredSize(new Dimension(600,150));
        setBackground(Color.BLACK);

        timer=new Timer(40,e->{
            for(int i=0;i<80;i++){
                y[i]+=8;
                if(y[i]>getHeight()){
                    y[i]=0;
                    x[i]=r.nextInt(getWidth());
                }
            }
            repaint();
        });
    }

    public void startConfetti(){
        activo=true;
        for(int i=0;i<80;i++){
            x[i]=r.nextInt(getWidth());
            y[i]=r.nextInt(getHeight());
            c[i]=new Color(r.nextInt(255),r.nextInt(255),r.nextInt(255));
        }
        timer.start();

        Timer stop=new Timer(4000,e->{timer.stop();activo=false;repaint();});
        stop.setRepeats(false);
        stop.start();
    }

    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        if(activo){
            for(int i=0;i<80;i++){
                g.setColor(c[i]);
                g.fillOval(x[i],y[i],12,12);
            }
        }
    }
}


