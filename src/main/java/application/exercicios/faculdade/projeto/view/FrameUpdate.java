package application.exercicios.faculdade.projeto.view;

import application.exercicios.faculdade.projeto.util.Cores;

import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.Font;

public class FrameUpdate extends JPanel {

    public FrameUpdate() {

        setLayout(null);
        setBackground(Cores.ROXO_CLARO);
        setBounds(0, 0, 1300, 600);

        criarComponentes();
    }

    private void criarComponentes() {

        JLabel titulo = new JLabel("Tela de Atualização");
        titulo.setBounds(500, 50, 300, 30);
        titulo.setForeground(Cores.TEXTO);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));

        add(titulo);
    }
}

