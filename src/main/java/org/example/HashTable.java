package org.example;
public class HashTable {
    private Node<String>[] table = new Node[100];
    public boolean plakaVarMi(String plaka) {
        int idx = Math.abs(plaka.hashCode() % 100);
        Node<String> temp = table[idx];
        while (temp != null) {
            if (temp.data.equals(plaka)) return true;
            temp = temp.next;
        }
        return false;
    }
    public void ekle(String plaka) {
        int idx = Math.abs(plaka.hashCode() % 100);
        Node<String> newNode = new Node<>(plaka);
        newNode.next = table[idx];
        table[idx] = newNode;
    }
}