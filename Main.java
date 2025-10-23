import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Scanner;

enum TipoPedido {
    NORMAL,
    PRIORITARIO,
    URGENTE
}

class Pedido {
    private int idPedido;
    private String nomeCliente;
    private String item;
    private int quantidade;
    private double valor;
    private TipoPedido tipo;

    public Pedido(int idPedido, String nomeCliente, String item, int quantidade, double valor, TipoPedido tipo) {
        this.idPedido = idPedido;
        this.nomeCliente = nomeCliente;
        this.item = item;
        this.quantidade = quantidade;
        this.valor = valor;
        this.tipo = tipo;
    }

    public int getIdPedido() { return idPedido; }
    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }
    public TipoPedido getTipo() { return tipo; }

    @Override
    public String toString() {
        return String.format(
            "[ID: %d | Cliente: %s | Item: %s (x%d) | Valor: R$%.2f | Tipo: %s]",
            idPedido, nomeCliente, item, quantidade, valor, tipo
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Pedido pedido = (Pedido) o;
        return idPedido == pedido.idPedido;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPedido);
    }
}

class No {
    Pedido pedido;
    No proximo;

    public No(Pedido pedido) {
        this.pedido = pedido;
        this.proximo = null;
    }

    @Override
    public String toString() {
        return pedido.toString();
    }
}

class ListaDePedidos {
    private No cabeca;
    private No cauda;
    private int tamanho;

    public ListaDePedidos() {
        this.cabeca = null;
        this.cauda = null;
        this.tamanho = 0;
    }

    public boolean estaVazia() { return this.tamanho == 0; }
    public int getTamanho() { return this.tamanho; }

    public void inserirInicio(Pedido pedido) {
        No novoNo = new No(pedido);
        if (estaVazia()) {
            this.cabeca = novoNo;
            this.cauda = novoNo;
        } else {
            novoNo.proximo = this.cabeca;
            this.cabeca = novoNo;
        }
        this.tamanho++;
    }

    public void inserirFim(Pedido pedido) {
        No novoNo = new No(pedido);
        if (estaVazia()) {
            this.cabeca = novoNo;
            this.cauda = novoNo;
        } else {
            this.cauda.proximo = novoNo;
            this.cauda = novoNo;
        }
        this.tamanho++;
    }

    public void inserirMeio(Pedido pedido) {
        if (estaVazia()) {
            inserirInicio(pedido);
            return;
        }
        if (this.tamanho == 1) {
            inserirFim(pedido);
            return;
        }
        int posicaoMeio = this.tamanho / 2;
        if (posicaoMeio == 0) {
            inserirInicio(pedido);
            return;
        }
        No atual = this.cabeca;
        for (int i = 0; i < posicaoMeio - 1; i++) {
            atual = atual.proximo;
        }
        No novoNo = new No(pedido);
        novoNo.proximo = atual.proximo;
        atual.proximo = novoNo;
        this.tamanho++;
    }

    public Pedido removerInicio() {
        if (estaVazia()) {
            System.out.println("Lista vazia, nenhum pedido para remover.");
            return null;
        }
        No noRemovido = this.cabeca;
        this.cabeca = this.cabeca.proximo;
        this.tamanho--;
        if (estaVazia()) {
            this.cauda = null;
        }
        noRemovido.proximo = null;
        return noRemovido.pedido;
    }

    public Pedido removerFim() {
        if (estaVazia()) {
            System.out.println("Lista vazia, nenhum pedido para remover.");
            return null;
        }
        if (this.tamanho == 1) {
            return removerInicio();
        }
        No atual = this.cabeca;
        while (atual.proximo != this.cauda) {
            atual = atual.proximo;
        }
        No noRemovido = this.cauda;
        this.cauda = atual;
        this.cauda.proximo = null;
        this.tamanho--;
        return noRemovido.pedido;
    }

    public Pedido removerPosicao(int x) {
        if (x < 0 || x >= this.tamanho) {
            System.out.println("Posição inválida: " + x);
            return null;
        }
        if (x == 0) {
            return removerInicio();
        }
        if (x == this.tamanho - 1) {
            return removerFim();
        }
        No anterior = this.cabeca;
        for (int i = 0; i < x - 1; i++) {
            anterior = anterior.proximo;
        }
        No noRemovido = anterior.proximo;
        anterior.proximo = noRemovido.proximo;
        this.tamanho--;
        noRemovido.proximo = null;
        return noRemovido.pedido;
    }

    public Pedido buscarPorId(int id) {
        No atual = this.cabeca;
        while (atual != null) {
            if (atual.pedido.getIdPedido() == id) {
                return atual.pedido;
            }
            atual = atual.proximo;
        }
        return null;
    }

    public void imprimirLista() {
        if (estaVazia()) {
            System.out.println("======================================");
            System.out.println("A lista de pedidos está VAZIA.");
            System.out.println("======================================");
            return;
        }
        System.out.println("\n========== LISTA DE PEDIDOS ATUAL ==========");
        System.out.println("(Tamanho: " + this.tamanho + ")");
        No atual = this.cabeca;
        int i = 0;
        while (atual != null) {
            System.out.println("Pos. " + i + ": " + atual.pedido.toString());
            atual = atual.proximo;
            i++;
        }
        System.out.println("============================================");
    }
}

class GestaoLanchonete {
    private ListaDePedidos listaDePedidos;

    public GestaoLanchonete() {
        this.listaDePedidos = new ListaDePedidos();
    }

    public void adicionarPedido(int id, String cliente, String item, int qtd, double valorBase, TipoPedido tipo) {
        if (listaDePedidos.buscarPorId(id) != null) {
            System.out.println("!!! AVISO: Pedido com ID " + id + " já existe. Pedido rejeitado.");
            return;
        }

        double valorFinal = valorBase;
        Pedido novoPedido;

        switch (tipo) {
            case URGENTE:
                valorFinal = valorBase * 1.20;
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                System.out.println("\n+ Pedido URGENTE adicionado (Início): " + novoPedido.toString());
                listaDePedidos.inserirInicio(novoPedido);
                break;
            
            case PRIORITARIO:
                valorFinal = valorBase * 1.10;
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                System.out.println("\n+ Pedido PRIORITÁRIO adicionado (Meio): " + novoPedido.toString());
                listaDePedidos.inserirMeio(novoPedido);
                break;
            
            case NORMAL:
            default:
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                System.out.println("\n+ Pedido NORMAL adicionado (Fim): " + novoPedido.toString());
                listaDePedidos.inserirFim(novoPedido);
                break;
        }
    }

    public void atenderProximoPedido() {
        Pedido pedidoAtendido = listaDePedidos.removerInicio();
        if (pedidoAtendido != null) {
            System.out.println("\n> Pedido ATENDIDO: " + pedidoAtendido.toString());
        }
    }

    public void cancelarUltimoPedido() {
        Pedido pedidoCancelado = listaDePedidos.removerFim();
        if (pedidoCancelado != null) {
            System.out.println("\n> Pedido CANCELADO (Fim): " + pedidoCancelado.toString());
        }
    }

    public void cancelarPedidoPorPosicao(int pos) {
        Pedido pedidoCancelado = listaDePedidos.removerPosicao(pos);
        if (pedidoCancelado != null) {
            System.out.println("\n> Pedido CANCELADO (Pos. " + pos + "): " + pedidoCancelado.toString());
        }
    }

    public void buscarPedidoPorId(int id) {
        Pedido pedido = listaDePedidos.buscarPorId(id);
        if (pedido != null) {
            System.out.println("\n> Pedido encontrado: " + pedido.toString());
        } else {
            System.out.println("\n> Pedido com ID " + id + " não encontrado.");
        }
    }

    public void imprimirFila() {
        listaDePedidos.imprimirLista();
    }
}

public class Main {
    
    private static Scanner scanner = new Scanner(System.in);
    private static GestaoLanchonete lanchonete = new GestaoLanchonete();

    public static void main(String[] args) {
        int opcao = 0;

        while (opcao != 7) {
            exibirMenu();
            try {
                opcao = scanner.nextInt();
                scanner.nextLine();

                switch (opcao) {
                    case 1:
                        adicionarPedidoInterativo();
                        break;
                    case 2:
                        lanchonete.atenderProximoPedido();
                        break;
                    case 3:
                        lanchonete.cancelarUltimoPedido();
                        break;
                    case 4:
                        cancelarPorPosicaoInterativo();
                        break;
                    case 5:
                        buscarPorIdInterativo();
                        break;
                    case 6:
                        lanchonete.imprimirFila();
                        break;
                    case 7:
                        System.out.println("Encerrando o sistema. Até logo!");
                        break;
                    default:
                        System.out.println("Opção inválida. Tente novamente.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Erro: Entrada inválida. Por favor, digite um número.");
                scanner.nextLine();
                opcao = 0;
            }
        }
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n--- Gestão de Pedidos da Lanchonete ---");
        System.out.println("1. Adicionar Pedido");
        System.out.println("2. Atender Próximo Pedido (Remover do Início)");
        System.out.println("3. Cancelar Último Pedido (Remover do Fim)");
        System.out.println("4. Cancelar Pedido por Posição");
        System.out.println("5. Buscar Pedido por ID");
        System.out.println("6. Imprimir Fila de Atendimento");
        System.out.println("7. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void adicionarPedidoInterativo() {
        try {
            System.out.println("\n--- Adicionar Novo Pedido ---");
            System.out.print("Digite o ID do pedido: ");
            int id = scanner.nextInt();
            scanner.nextLine();

            System.out.print("Digite o Nome do Cliente: ");
            String cliente = scanner.nextLine();

            System.out.print("Digite o Item: ");
            String item = scanner.nextLine();

            System.out.print("Digite a Quantidade: ");
            int qtd = scanner.nextInt();

            System.out.print("Digite o Valor Base (ex: 20,50): ");
            double valor = scanner.nextDouble();
            scanner.nextLine();

            System.out.println("Digite o Tipo do Pedido:");
            System.out.println("1. NORMAL");
            System.out.println("2. PRIORITÁRIO (+10%)");
            System.out.println("3. URGENTE (+20%)");
            System.out.print("Opção: ");
            int tipoOpcao = scanner.nextInt();
            scanner.nextLine();

            TipoPedido tipo;
            switch (tipoOpcao) {
                case 2:
                    tipo = TipoPedido.PRIORITARIO;
                    break;
                case 3:
                    tipo = TipoPedido.URGENTE;
                    break;
                case 1:
                default:
                    tipo = TipoPedido.NORMAL;
                    break;
            }

            lanchonete.adicionarPedido(id, cliente, item, qtd, valor, tipo);
            lanchonete.imprimirFila();

        } catch (InputMismatchException e) {
            System.out.println("Erro de entrada. Um valor numérico era esperado. Tente novamente.");
            scanner.nextLine();
        }
    }

    private static void cancelarPorPosicaoInterativo() {
        try {
            System.out.print("Digite a Posição (índice) do pedido a ser cancelado: ");
            int pos = scanner.nextInt();
            scanner.nextLine();
            lanchonete.cancelarPedidoPorPosicao(pos);
            lanchonete.imprimirFila();
        } catch (InputMismatchException e) {
            System.out.println("Erro: Posição inválida. Digite um número.");
            scanner.nextLine();
        }
    }

    private static void buscarPorIdInterativo() {
        try {
            System.out.print("Digite o ID do pedido a ser buscado: ");
            int id = scanner.nextInt();
            scanner.nextLine();
            lanchonete.buscarPedidoPorId(id);
        } catch (InputMismatchException e) {
            System.out.println("Erro: ID inválido. Digite um número.");
            scanner.nextLine();
        }
    }
}