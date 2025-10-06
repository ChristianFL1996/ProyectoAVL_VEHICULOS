package com.avltree.controller;

import com.avltree.model.Node;
import com.avltree.model.Vehiculo;
import com.avltree.service.AVLTree;
import com.avltree.service.TreePersistenceService;
import com.avltree.util.TreeVisualizer;
import java.util.Scanner;

/**
 * Controlador principal que maneja el menú de la aplicación para el árbol AVL de Vehículos
 */
public class AVLTreeController {
    private AVLTree<Vehiculo> tree;
    private TreePersistenceService<Vehiculo> persistenceService;
    private Scanner scanner;

    public AVLTreeController() {
        this.tree = new AVLTree<>();
        this.scanner = new Scanner(System.in);
        this.persistenceService = new TreePersistenceService<>(tree, Vehiculo.class);
    }

    /**
     * Ejecución principal de la aplicación
     */
    public void run() {
        showWelcomeMessage();

        try {
            System.out.println("🔄 Sincronizando datos existentes...");
            persistenceService.syncWithDatabase();
            System.out.println("✅ Datos sincronizados correctamente");
        } catch (Exception e) {
            System.out.println("⚠ Error al sincronizar datos: " + e.getMessage());
            System.out.println("Continuando con árbol vacío...");
        }

        boolean running = true;
        while (running) {
            showMainMenu();
            int option = getIntInput("Seleccione una opción: ");

            // --- switch clásico compatible Java 8+ ---
            switch (option) {
                case 1:
                    insertVehiculo();
                    break;
                case 2:
                    updateVehiculo();
                    break;
                case 3:
                    searchVehiculo();
                    break;
                case 4:
                    deleteVehiculo();
                    break;
                case 5:
                    graphTree();
                    break;
                case 6:
                    databaseMenu();
                    break;
                case 7:
                    showTreeInfo();
                    break;
                case 8:
                    showAllVehiculos();
                    break;
                case 0:
                    running = false;
                    shutdown();
                    break;
                default:
                    System.out.println("❌ Opción no válida. Intente de nuevo.");
            }

            if (running) {
                System.out.println("\nPresione Enter para continuar...");
                scanner.nextLine();
            }
        }
    }

    // ------------------- Métodos restantes -------------------
    private void showWelcomeMessage() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              ÁRBOL AVL DE VEHÍCULOS CON MONGODB             ║");
        System.out.println("║       Gestión de Vehículos ordenados por número de Placa    ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void showMainMenu() {
        System.out.println("\n============================================================");
        System.out.println("                    MENÚ PRINCIPAL");
        System.out.println("============================================================");
        System.out.println("1. Insertar vehículo");
        System.out.println("2. Actualizar vehículo");
        System.out.println("3. Buscar vehículo por placa");
        System.out.println("4. Eliminar vehículo");
        System.out.println("5. Graficar árbol");
        System.out.println("6. Operaciones de base de datos");
        System.out.println("7. Información del árbol");
        System.out.println("8. Mostrar todos los vehículos");
        System.out.println("0. Salir");
        System.out.println("============================================================");
    }

    private void insertVehiculo() {
        System.out.println("\n=== INSERTAR VEHÍCULO ===");
        try {
            String placa = getStringInput("Ingrese la Placa: ");
            String nombre = getStringInput("Ingrese el nombre del vehículo: ");
            String marca = getStringInput("Ingrese la marca: ");
            int anio = getIntInput("Ingrese el año: ");

            Vehiculo vehiculo = new Vehiculo(nombre, marca, anio, placa);

            if (!vehiculo.isValid()) {
                System.out.println("❌ Datos de vehículo inválidos.");
                return;
            }

            tree.insert(vehiculo);
            System.out.println("✓ Vehículo insertado exitosamente: " + vehiculo.getDetalle());

            Node<Vehiculo> insertedNode = tree.search(vehiculo);
            if (insertedNode != null) {
                persistenceService.saveNode(insertedNode);
            }

        } catch (Exception e) {
            System.out.println("❌ Error al insertar el vehículo: " + e.getMessage());
        }
    }

    private void updateVehiculo() {
        System.out.println("\n=== ACTUALIZAR VEHÍCULO ===");
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }

        try {
            String placa = getStringInput("Ingrese la placa del vehículo a actualizar: ");
            Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa);
            Node<Vehiculo> node = tree.search(searchVehiculo);

            if (node == null) {
                System.out.println("❌ No se encontró un vehículo con la placa " + placa);
                return;
            }

            Vehiculo actual = node.getData();
            System.out.println("Vehículo actual: " + actual.getDetalle());
            System.out.println();

            String nuevoNombre = getStringInputOptional("Nuevo nombre [" + actual.getNombreVehiculo() + "]: ");
            if (nuevoNombre.isEmpty()) nuevoNombre = actual.getNombreVehiculo();

            String nuevaMarca = getStringInputOptional("Nueva marca [" + actual.getMarca() + "]: ");
            if (nuevaMarca.isEmpty()) nuevaMarca = actual.getMarca();

            String anioStr = getStringInputOptional("Nuevo año [" + actual.getAnio() + "]: ");
            int nuevoAnio = actual.getAnio();
            if (!anioStr.isEmpty()) {
                try {
                    nuevoAnio = Integer.parseInt(anioStr);
                } catch (NumberFormatException e) {
                    System.out.println("⚠ Año inválido, manteniendo el valor actual.");
                }
            }

            String nuevaPlaca = getStringInputOptional("Nueva placa [" + actual.getPlaca() + "]: ");
            if (nuevaPlaca.isEmpty()) nuevaPlaca = actual.getPlaca();

            Vehiculo nuevo = new Vehiculo(nuevoNombre, nuevaMarca, nuevoAnio, nuevaPlaca);

            if (!nuevo.isValid()) {
                System.out.println("❌ Los nuevos datos son inválidos");
                return;
            }

            boolean updated = tree.update(actual, nuevo);
            if (updated) {
                System.out.println("✓ Vehículo actualizado exitosamente: " + nuevo.getDetalle());
                Node<Vehiculo> updatedNode = tree.search(nuevo);
                if (updatedNode != null) persistenceService.saveNode(updatedNode);
            } else {
                System.out.println("❌ No se pudo actualizar el vehículo");
            }

        } catch (Exception e) {
            System.out.println("❌ Error al actualizar: " + e.getMessage());
        }
    }

    private void searchVehiculo() {
        System.out.println("\n=== BUSCAR VEHÍCULO ===");
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }

        String placa = getStringInput("Ingrese la placa a buscar: ");
        Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa);
        Node<Vehiculo> node = tree.search(searchVehiculo);

        if (node != null) {
            Vehiculo vehiculo = node.getData();
            System.out.println("✓ Vehículo encontrado: " + vehiculo.getDetalle());
        } else {
            System.out.println("❌ No se encontró un vehículo con la placa " + placa);
        }
    }

    private void deleteVehiculo() {
        System.out.println("\n=== ELIMINAR VEHÍCULO ===");
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }

        String placa = getStringInput("Ingrese la placa del vehículo a eliminar: ");
        Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa);
        Node<Vehiculo> node = tree.search(searchVehiculo);

        if (node == null) {
            System.out.println("❌ No se encontró un vehículo con la placa " + placa);
            return;
        }

        Vehiculo vehiculo = node.getData();
        String confirm = getStringInput("¿Está seguro que desea eliminarlo? (s/n): ");
        if (confirm.toLowerCase().startsWith("s")) {
            tree.delete(vehiculo);
            persistenceService.deleteNode(vehiculo);
            System.out.println("✓ Vehículo eliminado exitosamente");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    private void showAllVehiculos() {
        System.out.println("\n=== TODOS LOS VEHÍCULOS (ORDENADOS POR PLACA) ===");
        if (tree.isEmpty()) {
            System.out.println("⚠ No hay vehículos registrados");
            return;
        }

        var nodes = tree.inorderTraversal();
        int count = 1;
        for (Node<Vehiculo> node : nodes) {
            Vehiculo vehiculo = node.getData();
            System.out.printf("%3d. %s%n", count++, vehiculo.getDetalle());
        }
    }

    private void graphTree() {
        System.out.println("\n=== GRAFICAR ÁRBOL ===");
        TreeVisualizer.visualize(tree);
    }

    private void databaseMenu() {
        System.out.println("\n=== MENÚ BASE DE DATOS ===");
        System.out.println("1. Exportar árbol completo");
        System.out.println("2. Cargar árbol desde MongoDB");
        System.out.println("3. Borrar todos los registros en BD");
        System.out.println("0. Volver");

        int option = getIntInput("Seleccione una opción: ");
        switch (option) {
            case 1:
                persistenceService.saveEntireTree();
                break;
            case 2:
                persistenceService.loadEntireTree();
                break;
            case 3:
                persistenceService.clearDatabase();
                break;
            case 0:
                System.out.println("Volviendo al menú principal...");
                break;
            default:
                System.out.println("Opción inválida.");
        }
    }

    private void showTreeInfo() {
        System.out.println("\n=== INFORMACIÓN DEL ÁRBOL ===");
        System.out.println("Altura: " + tree.getHeight());
        System.out.println("Nodos totales: " + tree.countNodes());
        System.out.println("Balanceado: " + (tree.isBalanced() ? "Sí" : "No"));
    }

    private void shutdown() {
        System.out.println("\nGuardando cambios y cerrando aplicación...");
        persistenceService.saveEntireTree();
        System.out.println("✅ Cambios guardados. Hasta pronto!");
    }

    private int getIntInput(String message) {
        while (true) {
            try {
                System.out.print(message);
                String input = scanner.nextLine();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("❌ Entrada inválida. Ingrese un número.");
            }
        }
    }

    private String getStringInput(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private String getStringInputOptional(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
}
