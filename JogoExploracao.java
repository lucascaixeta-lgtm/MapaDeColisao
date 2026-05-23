import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;

public class JogoExploracao extends JPanel implements KeyListener {
    // Posição inicial base do personagem no mapa original (1600x1052)
    int mundoX = 90;
    int mundoY = 390;
    int velocidade = 10; // Velocidade de movimento

    Image imagemPersonagem;
    Image imagemMapa;

    // Dimensões ORIGINAIS da imagem (Não mude estas variáveis)
    final int LARGURA_ORIGINAL = 1600;
    final int ALTURA_ORIGINAL = 1052;

    // Sistema de colisão por matriz externa------------------------\\\\\\\\\\\\\\\\\\\\\\\\\\\\
    int tamanhoDoBloco = 40; 
    MapaMatriz mapaColisao;

    // Estados do jogo
    boolean mundoUmbra = false;
    boolean puzzleResolvido = false;

    // Sistema de Colisão Antigo (Mantido para compatibilidade do seu puzzle)
    ArrayList<Rectangle> paredes = new ArrayList<>();
    Rectangle zonaPuzzle;

    public JogoExploracao() {
        imagemMapa = new ImageIcon("img/repouso.jpg").getImage();
        imagemPersonagem = new ImageIcon("img/nave.png").getImage();

        // Inicialização correta da classe de colisão externa-------------------\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        mapaColisao = new MapaMatriz(tamanhoDoBloco);

        addKeyListener(this);
        setFocusable(true);

        // Exemplo: Mantido caso queira usar retângulos extras além da matriz
        paredes.add(new Rectangle(600, 100, 400, 50)); 

        // Área do primeiro Puzzle
        zonaPuzzle = new Rectangle(800, 800, 100, 100);
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Fundo preto para segurança
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, getWidth(), getHeight());

        // Descobre o tamanho atual da janela do seu monitor
        int larguraTela = getWidth();
        int alturaTela = getHeight();

        // 1º Desenha o mapa esticando para ocupar 100% do tamanho da sua tela atual
        g.drawImage(imagemMapa, 0, 0, larguraTela, alturaTela, this);

        // Calcula a proporção de esticamento da tela em relação ao mapa original
        double escalaX = (double) larguraTela / LARGURA_ORIGINAL;
        double escalaY = (double) alturaTela / ALTURA_ORIGINAL;

        // 2º Desenha a zona do puzzle adaptada para a nova escala da tela
        if (!puzzleResolvido) {
            g.setColor(new Color(255, 255, 0, 150)); 
            g.fillRect((int)(zonaPuzzle.x * escalaX), (int)(zonaPuzzle.y * escalaY), 
                       (int)(zonaPuzzle.width * escalaX), (int)(zonaPuzzle.height * escalaY));
        }

        // 3º Desenha as paredes antigas adaptadas para a nova escala da tela
        g.setColor(new Color(0, 0, 255, 100)); 
        for (Rectangle parede : paredes) {
            g.fillRect((int)(parede.x * escalaX), (int)(parede.y * escalaY), 
                       (int)(parede.width * escalaX), (int)(parede.height * escalaY));
        }

        // ADICIONAL DE DEBUG: Desenha as linhas azuis da matriz adaptadas à nova tela do monitor
        g.setColor(new Color(0, 255, 255, 40)); 
        int colunasMatriz = LARGURA_ORIGINAL / tamanhoDoBloco;
        int linhasMatriz = ALTURA_ORIGINAL / tamanhoDoBloco;

        for (int i = 0; i <= colunasMatriz; i++) {
            int xLinha = (int) (i * tamanhoDoBloco * escalaX);
            g.drawLine(xLinha, 0, xLinha, alturaTela); // Linhas verticais adaptadas
        }
        for (int j = 0; j <= linhasMatriz; j++) {
            int yLinha = (int) (j * tamanhoDoBloco * escalaY);
            g.drawLine(0, yLinha, larguraTela, yLinha); // Linhas horizontais adaptadas
        }

        // 4º Desenha o personagem convertido para a posição visual na tela esticada
        int personagemVisualX = (int) (mundoX * escalaX);
        int personagemVisualY = (int) (mundoY * escalaY);
        g.drawImage(imagemPersonagem, personagemVisualX - 25, personagemVisualY - 25, 50, 50, this);

        // 5º Aplica o Efeito do Mundo Umbra por cima de tudo
        if (mundoUmbra) {
            g.setColor(new Color(100, 0, 0, 120)); 
            g.fillRect(0, 0, larguraTela, alturaTela);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("MUNDO UMBRA (Sanidade caindo...)", 50, 50);
        }

        // UI com instruções na tela
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        g.drawString("WASD: Mover | E: Tomar Pílula | F: Interagir", 50, 80);
    }

    // Função de verificação lógica baseada sempre no mapa original de 1600x1052
    private boolean podeMover(int proxX, int proxY) {
        int metadeTamanho = 25; 

        // 1º BLOQUEIO: Impede sair das bordas base da imagem (1600x1052)
        if (proxX < metadeTamanho || proxX > (LARGURA_ORIGINAL - metadeTamanho) || 
            proxY < metadeTamanho || proxY > (ALTURA_ORIGINAL - metadeTamanho)) {
            return false; 
        }

        // 2º BLOQUEIO: Conversão e checagem dos 4 cantos na Matriz original de 40x40
        int esquerda = proxX - metadeTamanho;
        int direita = proxX + metadeTamanho - 1;
        int topo = proxY - metadeTamanho;
        int baixo = proxY + metadeTamanho - 1;



        // Verifica os 4 cantos do retângulo do personagem na matriz de colisão ------------------\\\\\\\\\\\\\\\\\\\\\\\\\\\\\
        boolean cantoSupEsquerdo = mapaColisao.celulaBloqueada(esquerda, topo);
        boolean cantoSupDireito  = mapaColisao.celulaBloqueada(direita, topo);
        boolean cantoInfEsquerdo = mapaColisao.celulaBloqueada(esquerda, baixo);
        boolean cantoInfDireito  = mapaColisao.celulaBloqueada(direita, baixo);

        if (cantoSupEsquerdo || cantoSupDireito || cantoInfEsquerdo || cantoInfDireito) {
            return false; 
        }

        // 3º BLOQUEIO: Retângulos antigos
        Rectangle hitboxJogador = new Rectangle(proxX - metadeTamanho, proxY - metadeTamanho, 50, 50);
        for (Rectangle parede : paredes) {
            if (hitboxJogador.intersects(parede)) {
                return false; 
            }
        }

        return true; 
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int tecla = e.getKeyCode();
        int proxX = mundoX;
        int proxY = mundoY;

        // Suporte para WASD e Setinhas
        if (tecla == KeyEvent.VK_RIGHT || tecla == KeyEvent.VK_D) { proxX += velocidade; }
        if (tecla == KeyEvent.VK_LEFT || tecla == KeyEvent.VK_A) { proxX -= velocidade; }
        if (tecla == KeyEvent.VK_UP || tecla == KeyEvent.VK_W) { proxY -= velocidade; }
        if (tecla == KeyEvent.VK_DOWN || tecla == KeyEvent.VK_S) { proxY += velocidade; }

        // Transição de mundo com a Pílula
        if (tecla == KeyEvent.VK_E) {
            mundoUmbra = !mundoUmbra;
        }

        // Sistema de Interação (Puzzle)
        if (tecla == KeyEvent.VK_F) {
            Rectangle hitboxJogador = new Rectangle(mundoX - 25, mundoY - 25, 50, 50);

            if (hitboxJogador.intersects(zonaPuzzle) && !puzzleResolvido) {
                puzzleResolvido = true;
                JOptionPane.showMessageDialog(this, "Você encontrou o prontuário na ala médica!\nPrimeiro puzzle resolvido.");
            }
        }

        // Só atualiza a posição oficial se a função podeMover retornar true
        if (podeMover(proxX, proxY)) {
            mundoX = proxX;
            mundoY = proxY;
        }

        repaint(); // Atualiza a tela
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e) {}
}
