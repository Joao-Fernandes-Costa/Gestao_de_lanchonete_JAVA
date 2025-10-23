import java.util.LinkedList;

class GestaoLanchoneteComJavaLinkedList {
    private LinkedList<Pedido> listaDePedidos;

    public GestaoLanchoneteComJavaLinkedList() {
        this.listaDePedidos = new LinkedList<>();
    }

    public void adicionarPedido(int id, String cliente, String item, int qtd, double valorBase, TipoPedido tipo) {
        if (listaDePedidos.stream().anyMatch(p -> p.getIdPedido() == id)) {
            System.out.println("!!! AVISO: Pedido com ID " + id + " já existe. Pedido rejeitado.");
            return;
        }

        double valorFinal = valorBase;
        Pedido novoPedido;

        switch (tipo) {
            case URGENTE:
                valorFinal = valorBase * 1.20;
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                listaDePedidos.addFirst(novoPedido); 
                break;
            
            case PRIORITARIO:
                valorFinal = valorBase * 1.10;
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                int meio = listaDePedidos.size() / 2;
                listaDePedidos.add(meio, novoPedido);
                break;
            
            case NORMAL:
            default:
                novoPedido = new Pedido(id, cliente, item, qtd, valorFinal, tipo);
                listaDePedidos.addLast(novoPedido);
                break;
        }
    }

    public Pedido atenderProximoPedido() {
        if (listaDePedidos.isEmpty()) return null;
        return listaDePedidos.removeFirst();
    }
    
    public Pedido cancelarUltimoPedido() {
        if (listaDePedidos.isEmpty()) return null;
        return listaDePedidos.removeLast();
    }
    
    public Pedido cancelarPedidoEspecifico(int id) {
        Pedido p = listaDePedidos.stream()
            .filter(pedido -> pedido.getIdPedido() == id)
            .findFirst()
            .orElse(null);
            
        if (p != null) {
            listaDePedidos.remove(p);
            return p;
        }
        return null;
    }

    public void imprimirFila() {
        System.out.println("--- Fila (Java LinkedList) ---");
        int i = 0;
        for (Pedido p : listaDePedidos) {
            System.out.println("Pos. " + i + ": " + p.toString());
            i++;
        }
        System.out.println("------------------------------");
    }
}
