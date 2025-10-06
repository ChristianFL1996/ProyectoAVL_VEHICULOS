package com.avltree.model;

import org.bson.Document;

/**
 * Nodo genérico para árbol AVL, adaptado para Vehículo
 */
public class Node<T extends Comparable<T>> {
    private T data;
    private int height;
    private Node<T> left;
    private Node<T> right;

    public Node(T data) {
        this.data = data;
        this.height = 1;
        this.left = null;
        this.right = null;
    }

    // Getters y setters
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public int getHeight() { return height; }
    public void setHeight(int height) { this.height = height; }
    public Node<T> getLeft() { return left; }
    public void setLeft(Node<T> left) { this.left = left; }
    public Node<T> getRight() { return right; }
    public void setRight(Node<T> right) { this.right = right; }

    /**
     * Convierte el nodo a documento MongoDB
     * Guardará "datos" como objeto si es Vehiculo
     */
    public Document toDocument() {
        Document doc = new Document()
                .append("altura", height);

        if (data != null) {
            if (data instanceof Vehiculo) {
                doc.append("datos", ((Vehiculo) data).toDocument());
                doc.append("_identificacion", "Vehiculo_" + System.currentTimeMillis());
            } else {
                doc.append("datos", data.toString());
                
                
            }
        }

        return doc;
    }

    /**
     * Crea un nodo a partir de un documento de MongoDB
     */
    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> Node<T> fromDocument(Document doc, Class<T> clazz) {
        if (doc == null) return null;

        T data = null;
        Object datosObj = doc.get("datos");

        if (clazz == Vehiculo.class && datosObj instanceof Document) {
            data = (T) Vehiculo.fromDocument((Document) datosObj);
        }

        Node<T> node = new Node<>(data);
        node.setHeight(doc.getInteger("altura", 1));
        return node;
    }

    @Override
    public String toString() {
        return "Node{" +
                "data=" + data +
                ", height=" + height +
                '}';
    }

    /**
     * Para visualización compacta
     */
    public String toDisplayString() {
        if (data != null) {
            return data.toString() + " (h:" + height + ")";
        }
        return "null (h:" + height + ")";
    }
}
