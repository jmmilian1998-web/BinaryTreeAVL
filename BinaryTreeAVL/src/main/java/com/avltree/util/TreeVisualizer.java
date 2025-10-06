package com.avltree.util;

import com.avltree.model.Node;
import java.util.ArrayList; 
import java.util.Collections; 
import java.util.List; 


public class TreeVisualizer {

    private static final String LAST_NODE_PREFIX = "└── ";
    private static final String NODE_PREFIX = "├── ";
    private static final String INDENT_LAST = "    ";
    private static final String INDENT_NORMAL = "│   ";

  
    public static <T extends Comparable<T>> void printHierarchicalTree(Node<T> root) {
        if (root == null) {
            System.out.println("El árbol está vacío");
            return;
        }

        System.out.println("\n=== ESTRUCTURA JERÁRQUICA ===");
        printHierarchical(root, "", true);
    }

    
    private static <T extends Comparable<T>> void printHierarchical(Node<T> node, String prefix, boolean isLast) {
        if (node == null) {
            return;
        }

        String nodeInfo = String.format("%s (H:%d | FB:%d)", 
                                        node.toDisplayString(), 
                                        node.getHeight(), 
                                        getHeight(node.getLeft()) - getHeight(node.getRight()));
        
        System.out.println(prefix + (isLast ? LAST_NODE_PREFIX : NODE_PREFIX) + "[" + nodeInfo + "]");

        String newPrefix = prefix + (isLast ? INDENT_LAST : INDENT_NORMAL);

        
        if (node.getRight() != null) {
            System.out.println(newPrefix + (node.getLeft() == null ? LAST_NODE_PREFIX : NODE_PREFIX) + "R:");
            printHierarchical(node.getRight(), newPrefix, node.getLeft() == null);
        }

        
        if (node.getLeft() != null) {
            System.out.println(newPrefix + LAST_NODE_PREFIX + "L:");
            printHierarchical(node.getLeft(), newPrefix, true);
        }
    }
    
 
    public static <T extends Comparable<T>> void printSimpleTree(Node<T> root) {
        if (root == null) {
            System.out.println("El árbol está vacío");
            return;
        }

        System.out.println("\n=== RECORRIDO INORDER ===");
        printInorder(root);
        System.out.println();
    }

    private static <T extends Comparable<T>> void printInorder(Node<T> node) {
        if (node != null) {
            printInorder(node.getLeft());
            System.out.print("[" + node.toDisplayString() + "] ");
            printInorder(node.getRight());
        }
    }

    
    public static <T extends Comparable<T>> void printTreeInfo(Node<T> root) {
        if (root == null) {
            System.out.println("El árbol está vacío");
            return;
        }

        System.out.println("\n=== INFORMACIÓN DEL ÁRBOL ===");
        System.out.println("Altura del árbol: " + getHeight(root));
        System.out.println("Número de nodos: " + countNodes(root));
        System.out.println("Nodo raíz: [" + root.toDisplayString() + "]");
        System.out.println("Está balanceado (AVL): " + isBalanced(root));

        System.out.println("\nNodos por nivel:");
        printLevelStats(root);
    }


    private static <T extends Comparable<T>> int getHeight(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return node.getHeight();
    }

    private static <T extends Comparable<T>> int countNodes(Node<T> node) {
        if (node == null) {
            return 0;
        }
        return 1 + countNodes(node.getLeft()) + countNodes(node.getRight());
    }

    private static <T extends Comparable<T>> boolean isBalanced(Node<T> node) {
        if (node == null) {
            return true;
        }

        int balance = getHeight(node.getLeft()) - getHeight(node.getRight());

        return Math.abs(balance) <= 1 &&
                isBalanced(node.getLeft()) &&
                isBalanced(node.getRight());
    }

    private static <T extends Comparable<T>> void printLevelStats(Node<T> root) {
        int height = getHeight(root);
        for (int i = 1; i <= height; i++) {
            int nodesAtLevel = countNodesAtLevel(root, i);
            System.out.println("Nivel " + i + ": " + nodesAtLevel + " nodos");
        }
    }

    private static <T extends Comparable<T>> int countNodesAtLevel(Node<T> node, int level) {
        if (node == null) {
            return 0;
        }
        if (level == 1) {
            return 1;
        }
        return countNodesAtLevel(node.getLeft(), level - 1) +
                countNodesAtLevel(node.getRight(), level - 1);
    }

 
    public static <T extends Comparable<T>> void showVisualizationMenu(Node<T> root) {
        System.out.println("\n=== OPCIONES DE VISUALIZACIÓN ===");
        System.out.println("1. Estructura jerárquica");
        System.out.println("2. Recorrido inorder");
        System.out.println("3. Información detallada del árbol");
        System.out.println("4. Todas las visualizaciones");
        System.out.println("0. Regresar al menú principal");
    }

    public static <T extends Comparable<T>> void executeVisualization(Node<T> root, int option) {
        switch (option) {
            case 1:
                printHierarchicalTree(root);
                break;
            case 2:
                printSimpleTree(root);
                break;
            case 3:
                printTreeInfo(root);
                break;
            case 4:
                printHierarchicalTree(root);
                printSimpleTree(root);
                printTreeInfo(root);
                break;
            case 0:
                System.out.println("Volviendo al menú principal.");
                break;
            default:
                System.out.println("Opción no válida. Intente de nuevo.");
        }
    }
}