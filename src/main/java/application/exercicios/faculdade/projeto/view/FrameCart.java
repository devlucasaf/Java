package application.exercicios.faculdade.projeto.view;

import application.exercicios.faculdade.projeto.util.Cores;

import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.Font;

public class FrameCart extends JPanel {

    private JLabel labelCarrinho;

    public FrameCart() {
        setLayout(null);
        setBackground(Cores.ROXO_CLARO);
        setBounds(0, 0, 470, 600);

        criarComponentes();
    }

    private void criarComponentes() {

        labelCarrinho = new JLabel("Carrinho");
        labelCarrinho.setBounds(200, 20, 200, 30);
        labelCarrinho.setForeground(Cores.TEXTO);
        labelCarrinho.setFont(new Font("Times New Roman", Font.BOLD, 20));

        add(labelCarrinho);
    }
}
