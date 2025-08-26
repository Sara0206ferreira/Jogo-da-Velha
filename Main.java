import java.util.Scanner;

public class Main {
    private static final char HUMAN = 'X';
    private static final char COMPUTER = 'O';
    private static final char EMPTY = ' ';

    private char[][] board = new char[3][3];
    private Scanner scanner = new Scanner(System.in);

    public Main() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                board[i][j] = EMPTY;
            }
        }
    }

    public void play() {
        System.out.println("=== Jogo da Velha ===");
        System.out.println("Você é X e o computador é O.");
        printBoard();

        System.out.print("Deseja começar? (S/N) [Enter = S]: ");
        String resposta = scanner.nextLine().trim().toUpperCase();
        boolean humanTurn = resposta.isEmpty() || resposta.startsWith("S");

        while (true) {
            if (humanTurn) {
                humanMove();
                printBoard();
                if (gameOver()) break;
            } else {
                System.out.println("Computador pensando...");
                computerMove();
                printBoard();
                if (gameOver()) break;
            }
            humanTurn = !humanTurn;
        }
    }

    private void humanMove() {
        while (true) {
            System.out.print("Digite sua jogada (linha coluna, ex: 1 3): ");
            String entrada = scanner.nextLine().trim();
            String[] partes = entrada.split("\\s+");
            if (partes.length != 2) {
                System.out.println("Formato inválido. Tente novamente.");
                continue;
            }
            try {
                int r = Integer.parseInt(partes[0]) - 1;
                int c = Integer.parseInt(partes[1]) - 1;
                if (!inBounds(r, c)) {
                    System.out.println("Posição fora do tabuleiro.");
                    continue;
                }
                if (board[r][c] != EMPTY) {
                    System.out.println("Posição já ocupada.");
                    continue;
                }
                board[r][c] = HUMAN;
                break;
            } catch (NumberFormatException e) {
                System.out.println("Digite números válidos.");
            }
        }
    }

    private void computerMove() {
        Move melhor = findBestMove();
        board[melhor.row][melhor.col] = COMPUTER;
        System.out.printf("Computador jogou em %d %d\n", melhor.row + 1, melhor.col + 1);
    }

    private boolean gameOver() {
        char vencedor = checkWinner();
        if (vencedor == HUMAN) {
            System.out.println("Você venceu!");
            return true;
        } else if (vencedor == COMPUTER) {
            System.out.println("Computador venceu!");
            return true;
        } else if (isBoardFull()) {
            System.out.println("Empate!");
            return true;
        }
        return false;
    }

    private void printBoard() {
        System.out.println("\n  1 2 3");
        for (int i = 0; i < 3; i++) {
            System.out.print((i + 1) + " ");
            for (int j = 0; j < 3; j++) {
                System.out.print(board[i][j]);
                if (j < 2) System.out.print("|");
            }
            System.out.println();
            if (i < 2) System.out.println("  -+-+-");
        }
        System.out.println();
    }

    private boolean isBoardFull() {
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (board[i][j] == EMPTY) return false;
        return true;
    }

    private char checkWinner() {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] != EMPTY && board[i][0] == board[i][1] && board[i][1] == board[i][2])
                return board[i][0];
            if (board[0][i] != EMPTY && board[0][i] == board[1][i] && board[1][i] == board[2][i])
                return board[0][i];
        }
        if (board[0][0] != EMPTY && board[0][0] == board[1][1] && board[1][1] == board[2][2])
            return board[0][0];
        if (board[0][2] != EMPTY && board[0][2] == board[1][1] && board[1][1] == board[2][0])
            return board[0][2];
        return EMPTY;
    }

    private boolean inBounds(int r, int c) {
        return r >= 0 && r < 3 && c >= 0 && c < 3;
    }

    private Move findBestMove() {
        int melhorValor = Integer.MIN_VALUE;
        Move melhorJogada = new Move(-1, -1);
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == EMPTY) {
                    board[i][j] = COMPUTER;
                    int valor = minimax(0, false, alpha, beta);
                    board[i][j] = EMPTY;
                    if (valor > melhorValor) {
                        melhorValor = valor;
                        melhorJogada.row = i;
                        melhorJogada.col = j;
                    }
                    alpha = Math.max(alpha, melhorValor);
                }
            }
        }
        return melhorJogada;
    }

    private int minimax(int profundidade, boolean maximizando, int alpha, int beta) {
        char vencedor = checkWinner();
        if (vencedor == COMPUTER) return 10 - profundidade;
        if (vencedor == HUMAN) return profundidade - 10;
        if (isBoardFull()) return 0;

        if (maximizando) {
            int melhor = Integer.MIN_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == EMPTY) {
                        board[i][j] = COMPUTER;
                        int val = minimax(profundidade + 1, false, alpha, beta);
                        board[i][j] = EMPTY;
                        melhor = Math.max(melhor, val);
                        alpha = Math.max(alpha, melhor);
                        if (beta <= alpha) return melhor;
                    }
                }
            }
            return melhor;
        } else {
            int melhor = Integer.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 3; j++) {
                    if (board[i][j] == EMPTY) {
                        board[i][j] = HUMAN;
                        int val = minimax(profundidade + 1, true, alpha, beta);
                        board[i][j] = EMPTY;
                        melhor = Math.min(melhor, val);
                        beta = Math.min(beta, melhor);
                        if (beta <= alpha) return melhor;
                    }
                }
            }
            return melhor;
        }
    }

    private static class Move {
        int row, col;
        Move(int r, int c) { row = r; col = c; }
    }

    public static void main(String[] args) {
        Main jogo = new Main();
        jogo.play();
    }
}
