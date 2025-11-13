package ServidorBroadcast;

import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ServidorBroadcast
 * -------------------
 * Servidor de chat multithreaded que permite:
 * - Atendimento simultâneo de múltiplos clientes
 * - Atribuição automática de IDs únicos
 * - Troca de mensagens em modo broadcast (todas as mensagens são enviadas
 *   para todos os clientes conectados)
 *
 * Este servidor demonstra a aplicação real de threads,
 * sincronização e operações de rede (sockets) em Java.
 */
public class ServidorBroadcast {

    /**
     * Lista sincronizada contendo os fluxos de saída (PrintWriter)
     * de todos os clientes conectados.
     *
     * É uma estrutura *thread-safe* para garantir que múltiplas threads
     * possam adicionar e remover clientes sem causar erros de concorrência.
     */
    private static final Set<PrintWriter> clientes =
            Collections.synchronizedSet(new HashSet<>());

    /**
     * Contador automático para gerar IDs únicos para cada cliente.
     * Exemplo: Primeiro cliente → ID 1, segundo → ID 2, etc.
     */
    private static final AtomicInteger contadorClientes = new AtomicInteger(0);

    /**
     * Método principal do servidor.
     *
     * Funções:
     * - Iniciar o servidor na porta definida (5000)
     * - Aceitar conexões de forma contínua
     * - Criar uma nova thread ClienteHandler para cada cliente conectado
     */
    public static void main(String[] args) {
        int porta = 5000;
        System.out.println("💻 Servidor iniciado na porta " + porta + "...");

        try (ServerSocket servidor = new ServerSocket(porta)) {
            while (true) {
                // Aguarda conexão de um cliente
                Socket cliente = servidor.accept();

                // Gera um ID único
                int id = contadorClientes.incrementAndGet();
                System.out.println("Novo cliente conectado! ID: " + id);

                // Cria uma nova thread para tratar o cliente
                new Thread(new ClienteHandler(cliente, id)).start();
            }
        } catch (IOException e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }

    /**
     * Classe interna responsável por:
     * - Ler mensagens do cliente
     * - Enviar mensagens em broadcast
     * - Controlar entrada e saída do cliente
     * - Atribuir nome e ID
     *
     * Cada cliente conectado ao servidor será tratado
     * por uma instância desta classe numa thread separada.
     */
    static class ClienteHandler implements Runnable {
        private Socket socket;
        private int clienteId;
        private PrintWriter saida;
        private BufferedReader entrada;
        private String nomeCliente;

        /**
         * Construtor da thread do cliente.
         *
         * @param socket Socket associado ao cliente conectado.
         * @param clienteId ID único atribuído automaticamente.
         */
        public ClienteHandler(Socket socket, int clienteId) {
            this.socket = socket;
            this.clienteId = clienteId;
        }

        /**
         * Método executado pela thread.
         *
         * Funções:
         * - Criar canais de entrada e saída
         * - Perguntar o nome do cliente
         * - Notificar entrada no chat
         * - Ler continuamente mensagens enviadas
         * - Chamar o método broadcast() para partilhar a mensagem com todos
         * - Tratar saída do cliente com palavra-chave "sair"
         */
        @Override
        public void run() {
            try {
                entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                saida = new PrintWriter(socket.getOutputStream(), true);

                // Adiciona o cliente à lista global de clientes conectados
                clientes.add(saida);

                // Solicita nome do cliente
                saida.println("Digite seu nome:");
                nomeCliente = entrada.readLine();

                // Notifica todos do novo cliente
                broadcast("🔵 " + nomeCliente + " (ID: " + clienteId + ") entrou no chat.");

                String mensagem;

                // Loop de leitura das mensagens do cliente
                while ((mensagem = entrada.readLine()) != null) {
                    if (mensagem.equalsIgnoreCase("sair")) {
                        broadcast("🔴 " + nomeCliente + " saiu do chat.");
                        break;
                    }

                    // Envia mensagem para todos (broadcast)
                    broadcast("💬 [" + nomeCliente + " #" + clienteId + "]: " + mensagem);
                }

            } catch (IOException e) {
                System.err.println("Erro com o cliente " + clienteId + ": " + e.getMessage());
            } finally {
                try {
                    clientes.remove(saida); // remove o cliente da lista
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        /**
         * Envia uma mensagem para TODOS os clientes conectados.
         * Este método é seguro para acesso simultâneo graças ao bloco synchronized.
         *
         * @param mensagem Mensagem a ser enviada a todos.
         */
        private void broadcast(String mensagem) {
            synchronized (clientes) {
                for (PrintWriter cliente : clientes) {
                    cliente.println(mensagem);
                }
            }

            // Mostra também no terminal do servidor
            System.out.println(mensagem);
        }
    }
}
