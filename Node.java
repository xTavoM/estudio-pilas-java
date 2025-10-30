public class Node {
    String token;
    Node next;

    public Node(String token) {
        this.token = token;
        this.next = null;
    }

    public String getToken() {
        return token;
    }

    public void setNext(Node next) {
        this.next = next;
    }

    public Node getNext() {
        return next;
    }

    public String toString() {
        return token;
    }
}
