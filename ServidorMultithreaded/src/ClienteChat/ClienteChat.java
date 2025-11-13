package ClienteChat;

import java.io.*;
import java.net.*;
import java.util.Scanner;

/**
 * ClienteChat
 * -------------
 * Classe responsável por conectar um cliente ao ServidorBroadcast.
 * Funcionalidades:
 * - Enviar o nome do usuário ao servidor
 * - Enviar mensagens digitadas pelo utilizador
 * - Receber e exibir mensagens enviadas pelo servidor
 * - Executar leitura e escrita simultaneamente usando threads
 *
 * Este cliente é usado no estudo de caso do chat multithread:
 * demonstra o uso de sockets, threads e fluxo de dados em rede.
 */
public class ClienteChat {

    /**
     * Método principal responsável por:
     * - Criar a conexão com o servidor
     * - Criar a thread leitora (para receber mensagens do servidor)
     * - Enviar mensagens digitadas pelo utilizador
     * - Tratar desconexão e encerramento
     *
     * @param args Argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        String servidor = "localhost"; // endereço do servidor
        int porta = 5000;              // porta usada pelo servidor

        try (Socket socket = new Socket(servidor, porta);
             BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter saida = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            /**
             * THREAD LEITORA
             * ----------------
             * Esta thread é responsável por receber mensagens enviadas pelo servidor
             * sem bloquear a escrita de mensagens pelo utilizador.
             *
             * Ela fica permanentemente ouvindo o canal de entrada e exibindo mensagens,
             * funcionando em paralelo com a thread principal.
             */
            Thread leitor = new Thread(() -> {
                try {
                    String mensagemServidor;
                    while ((mensagemServidor = entrada.readLine()) != null) {
                        System.out.println("\n" + mensagemServidor);
                        System.out.print("Você >> "); // mantém experiência de chat limpa
                    }
                } catch (IOException e) {
                    System.out.println("Conexão encerrada pelo servidor.");
                }
            });

            leitor.start(); // inicia a thread de leitura

            // Solicitação de nome (primeiro input exigido pelo servidor)
            System.out.println(entrada.readLine());
            String nome = scanner.nextLine();
            saida.println(nome); // envia o nome ao servidor

            System.out.println("Conectado ao chat! Digite 'sair' para encerrar.");

            /**
             * LOOP PRINCIPAL DE ENVIO
             * -----------------------
             * Lê o que o utilizador digita no teclado e envia ao servidor.
             *
             * O envio NÃO bloqueia a recepção, pois a thread leitora está
             * executando simultaneamente.
             */
            while (true) {
                System.out.print("Você >> ");
                String texto = scanner.nextLine();
                saida.println(texto);

                if (texto.equalsIgnoreCase("sair")) {
                    break; // encerra o loop e a conexão
                }
            }

            socket.close(); // encerra a comunicação
            System.out.println("Você saiu do chat.");

        } catch (IOException e) {
            System.err.println("Erro no cliente: " + e.getMessage());
        }
    }
}
