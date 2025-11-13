package ProdutorConsumidor;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Exemplo simples e realista do Problema Produtor–Consumidor.
 *
 * <p>Este programa simula dois processos concorrentes compartilhando um buffer:
 * <ul>
 *   <li>O <b>Produtor</b> cria itens e tenta colocá-los no estoque.</li>
 *   <li>O <b>Consumidor</b> retira itens do estoque.</li>
 * </ul>
 *
 * O estoque possui uma capacidade máxima que impede o produtor de
 * adicionar itens quando estiver cheio, e impede o consumidor de retirar
 * itens quando estiver vazio. A sincronização é feita com {@code wait()}
 * e {@code notifyAll()}.
 */
public class ProdutorConsumidor {

    /**
     * Método principal. Cria o estoque, inicializa produtor e consumidor,
     * e inicia as threads.
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {

        // Cria o estoque (buffer compartilhado)
        Estoque estoque = new Estoque(10); // capacidade máxima = 10

        // Criação das threads
        Thread produtor = new Thread(new Produtor(estoque), "Produtor");
        Thread consumidor = new Thread(new Consumidor(estoque), "Consumidor");

        // Iniciar as threads
        produtor.start();
        consumidor.start();
    }
}

/**
 * Representa o buffer compartilhado entre Produtor e Consumidor.
 * <p>
 * Como várias threads acessam esse recurso, todos os métodos são
 * sincronizados.
 */
class Estoque {

    /** Fila interna que guarda os produtos. */
    private Queue<Integer> fila = new LinkedList<>();

    /** Capacidade máxima do estoque. */
    private int capacidade;

    /**
     * Construtor do estoque.
     *
     * @param capacidade número máximo de itens que o buffer pode armazenar
     */
    public Estoque(int capacidade) {
        this.capacidade = capacidade;
    }

    /**
     * Adiciona um produto na fila.
     *
     * <p>Se o estoque estiver cheio, o produtor aguarda com {@code wait()}.
     *
     * @param produto número do produto a ser adicionado
     * @throws InterruptedException caso a thread seja interrompida
     */
    public synchronized void adicionar(int produto) throws InterruptedException {
        while (fila.size() == capacidade) {
            System.out.println("⚠️ Estoque cheio! Produtor aguardando...");
            wait();
        }

        fila.add(produto);
        System.out.println("✅ Produto " + produto + " adicionado ao estoque. Total: " + fila.size());

        notifyAll(); // avisa o consumidor que tem item disponível
    }

    /**
     * Remove um produto da fila.
     *
     * <p>Se o estoque estiver vazio, o consumidor aguarda com {@code wait()}.
     *
     * @return o produto removido
     * @throws InterruptedException caso a thread seja interrompida
     */
    public synchronized int retirar() throws InterruptedException {
        while (fila.isEmpty()) {
            System.out.println("⚠️ Estoque vazio! Consumidor aguardando...");
            wait();
        }

        int produto = fila.remove();
        System.out.println("🛒 Produto " + produto + " retirado do estoque. Restam: " + fila.size());

        notifyAll(); // avisa o produtor que há espaço disponível
        return produto;
    }
}

/**
 * Classe que simula a produção de itens e os insere no estoque.
 */
class Produtor implements Runnable {

    private Estoque estoque;
    private int contador = 1;

    /**
     * Cria um produtor associado a um estoque.
     *
     * @param estoque buffer compartilhado
     */
    public Produtor(Estoque estoque) {
        this.estoque = estoque;
    }

    /**
     * Loop infinito:
     * <ol>
     *   <li>Cria um produto.</li>
     *   <li>Tenta adicioná-lo ao estoque.</li>
     *   <li>Aguarda 1 segundo simulando tempo de produção.</li>
     * </ol>
     */
    @Override
    public void run() {
        try {
            while (true) {
                estoque.adicionar(contador);
                contador++;
                Thread.sleep(1000); // simula tempo de produção
            }
        } catch (InterruptedException e) {
            System.out.println("⚠️ Produtor interrompido.");
        }
    }
}

/**
 * Classe que simula o consumo de itens retirados do estoque.
 */
class Consumidor implements Runnable {

    private Estoque estoque;

    /**
     * Cria um consumidor associado ao estoque.
     *
     * @param estoque buffer compartilhado
     */
    public Consumidor(Estoque estoque) {
        this.estoque = estoque;
    }

    /**
     * Loop infinito:
     * <ol>
     *   <li>Retira um produto do estoque.</li>
     *   <li>Aguarda 1.5 segundos simulando tempo de consumo.</li>
     *   <li>Exibe que o produto foi usado.</li>
     * </ol>
     */
    @Override
    public void run() {
        try {
            while (true) {
                int produto = estoque.retirar();
                Thread.sleep(1500); // simula tempo para consumir
                System.out.println("🍽️ Consumidor usou o produto " + produto + "\n");
            }
        } catch (InterruptedException e) {
            System.out.println("⚠️ Consumidor interrompido.");
        }
    }
}
