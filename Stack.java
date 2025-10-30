public class Stack {
    private Node top;
    private int size;

    public Stack() {
        this.top = null;
        this.size = 0;
    }

    public void push(String token) {
        Node n = new Node(token);
        n.setNext(top);
        top = n;
        size++;
    }

    public String pop() {
        if (isEmpty()) return null;
        String t = top.getToken();
        top = top.getNext();
        size--;
        return t;
    }

    public String peek() {
        return isEmpty() ? null : top.getToken();
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder();
        Node current = top;
        sb.append("[CIMA] ");
        while (current != null) {
            sb.append(current.getToken());
            if (current.getNext() != null) sb.append(" -> ");
            current = current.getNext();
        }
        sb.append(" [FONDO]");
        return sb.toString();
    }
}
