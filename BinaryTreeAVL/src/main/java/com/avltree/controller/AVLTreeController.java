package com.avltree.controller;

import com.avltree.model.Node;
import com.avltree.model.Vehiculo; 
import com.avltree.service.AVLTree;
import com.avltree.service.TreePersistenceService;
import com.avltree.util.TreeVisualizer;
import java.util.Scanner;


public class AVLTreeController {
    private AVLTree<Vehiculo> tree;
    private TreePersistenceService<Vehiculo> persistenceService;
    private Scanner scanner;
    
    public AVLTreeController() {
        // CAMBIO 2: Inicializar con Vehiculo.class
        this.tree = new AVLTree<>();
        this.scanner = new Scanner(System.in);
        this.persistenceService = new TreePersistenceService<>(tree, Vehiculo.class);
    }
    
    /**
     * Método principal que ejecuta la aplicación
     */
    public void run() {
        showWelcomeMessage();
        
        try {
            // La conexión ya está validada, proceder a sincronizar datos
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
            
            switch (option) {
                case 1:
                    insertVehicle(); 
                    break;
                case 2:
                    updateVehicle(); 
                    break;
                case 3:
                    searchVehicle(); 
                    break;
                case 4:
                    deleteVehicle(); 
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
                    showAllVehicles(); 
                    break;
                case 0:
                    running = false;
                    shutdown();
                    break;
                default:
                    System.out.println("Opción no válida. Por favor, intente de nuevo.");
            }
            
            if (running) {
                System.out.println("\nPresione Enter para continuar...");
                scanner.nextLine();
            }
        }
    }
    
    /**
     * Muestra el mensaje de bienvenida
     */
    private void showWelcomeMessage() {
        // CAMBIO 3: Actualizar mensaje de bienvenida
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║              ÁRBOL AVL DE VEHÍCULOS CON MONGODB              ║");
        System.out.println("║      Gestión de vehículos ordenadas por número de PLACA      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
    
    /**
     * Muestra el menú principal
     */
    private void showMainMenu() {
        // CAMBIO 4: Actualizar menú
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                     MENÚ PRINCIPAL");
        System.out.println("=".repeat(60));
        System.out.println("1. Agregar vehículo");
        System.out.println("2. Actualizar vehículo");
        System.out.println("3. Buscar vehículo por número de placa");
        System.out.println("4. Eliminar vehículo");
        System.out.println("5. Graficar árbol");
        System.out.println("6. Operaciones de base de datos");
        System.out.println("7. Información del árbol");
        System.out.println("8. Mostrar todos los vehículos");
        System.out.println("0. Salir");
        System.out.println("=".repeat(60));
    }
    
    /**
     * Maneja la inserción de un vehiculo
     */
    private void insertVehicle() { 
        System.out.println("\n=== AGREGAR VEHÍCULO ===");
        
        try {
            .
            String placa = getStringInput("Ingrese número de PLACA: "); 
            String marca = getStringInput("Ingrese MARCA: "); 
            String color = getStringInput("Ingrese COLOR: "); 
            int modelo = getIntInput("Ingrese MODELO (Año): "); 
            
          
            Vehiculo vehiculo = new Vehiculo(marca, color, modelo, placa);
            
            if (!vehiculo.isValid()) {
                System.out.println("Datos de vehículo inválidos. Verifique que:");
                System.out.println("   - Número de PLACA y MARCA no estén vacíos");
                System.out.println("   - MODELO (Año) sea correcto");
                System.out.println("   - Número de PLACA no esté duplicado");
                return;
            }
            
            tree.insert(vehiculo);
            System.out.println("✓ Vehículo insertado exitosamente");
            System.out.println("✓ " + vehiculo.getDetalle());
            
            // Guardar en base de datos si es posible
            Node<Vehiculo> insertedNode = tree.search(vehiculo);
            if (insertedNode != null) {
                persistenceService.saveNode(insertedNode);
            }
            
        } catch (Exception e) {
            System.out.println("Error al insertar vehículo: " + e.getMessage());
        }
    }
    
    /**
     * Maneja la actualización de un vehículo
     */
    private void updateVehicle() { 
        System.out.println("\n=== ACTUALIZAR VEHÍCULO ===");
        
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }
        
        try {
           
            String placa = getStringInput("Ingrese número de PLACA para actualizar: ");
            
            Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa); // Adaptar el constructor
            Node<Vehiculo> node = tree.search(searchVehiculo);
            
            if (node == null) {
                System.out.println("❌ No se encontró vehículo con el número de placa " + placa);
                return;
            }
            
            Vehiculo currentVehiculo = node.getData();
            System.out.println("Vehículo actual: " + currentVehiculo.getDetalle());
            System.out.println();
            
            System.out.println("Ingrese los nuevos datos (presione Enter para mantener el valor actual):");
            
            String nuevaMarca = getStringInputOptional("Nueva MARCA [" + currentVehiculo.getMarca() + "]: ");
            if (nuevaMarca.isEmpty()) {
                nuevaMarca = currentVehiculo.getMarca();
            }
            
            String nuevoColor = getStringInputOptional("Nuevo COLOR [" + currentVehiculo.getColor() + "]: ");
            if (nuevoColor.isEmpty()) {
                nuevoColor = currentVehiculo.getColor();
            }
            
            String modeloStr = getStringInputOptional("Nuevo MODELO (Año) [" + currentVehiculo.getModelo() + "]: ");
            int nuevoModelo = currentVehiculo.getModelo();
            if (!modeloStr.isEmpty()) {
                try {
                    nuevoModelo = Integer.parseInt(modeloStr);
                } catch (NumberFormatException e) {
                    System.out.println("❌ Modelo (Año) inválido, manteniendo valor actual");
                    nuevoModelo = currentVehiculo.getModelo();
                }
            }
            
           
            String nuevaPlaca = getStringInputOptional("Nuevo número de PLACA [" + currentVehiculo.getPlaca() + "]: ");
            if (nuevaPlaca.isEmpty()) {
                nuevaPlaca = currentVehiculo.getPlaca();
            }
            
          
            Vehiculo nuevoVehiculo = new Vehiculo(nuevaMarca, nuevoColor, nuevoModelo, nuevaPlaca);
            
            if (!nuevoVehiculo.isValid()) {
                System.out.println("❌ Los nuevos datos son inválidos");
                return;
            }
            
            boolean updated = tree.update(currentVehiculo, nuevoVehiculo);
            if (updated) {
                System.out.println("✓ Vehículo actualizado exitosamente");
                System.out.println("✓ " + nuevoVehiculo.getDetalle());
                
                // Actualizar en base de datos
                Node<Vehiculo> updatedNode = tree.search(nuevoVehiculo);
                if (updatedNode != null) {
                    persistenceService.saveNode(updatedNode);
                }
            } else {
                System.out.println("❌ No se pudo actualizar el vehículo");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error al actualizar el vehículo: " + e.getMessage());
        }
    }
    
    /**
     * Maneja la búsqueda de un vehículo
     */
    private void searchVehicle() { 
        System.out.println("\n=== BUSCAR VEHÍCULO ==="); 
        
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }
        
        try {
            String placa = getStringInput("Ingrese número de PLACA a buscar: ");
            
            Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa); // Adaptar el constructor
            Node<Vehiculo> node = tree.search(searchVehiculo);
            
            if (node != null) {
                Vehiculo vehiculo = node.getData(); 
                System.out.println("✓ Vehículo encontrado:");
                System.out.println("   " + vehiculo.getDetalle());
                System.out.println("   Altura en árbol: " + node.getHeight());
            } else {
                System.out.println("❌ No se encontró vehículo con el número de placa " + placa);
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error al buscar vehículo: " + e.getMessage());
        }
    }
    
    /**
     * Maneja la eliminación de un vehículo
     */
    private void deleteVehicle() { 
        System.out.println("\n=== ELIMINAR VEHÍCULO ==="); 
        
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
            return;
        }
        
        try {
            
            String placa = getStringInput("Ingrese el número de PLACA a eliminar: ");
            
            // Crear Vehiculo temporal para búsqueda
            Vehiculo searchVehiculo = new Vehiculo("", "", 0, placa); // Adaptar el constructor
            Node<Vehiculo> node = tree.search(searchVehiculo);
            
            if (node == null) {
                System.out.println("❌ No se encontró un vehículo con el número de placa " + placa);
                return;
            }
            
            Vehiculo vehiculo = node.getData(); 
            System.out.println("Vehículo a eliminar: " + vehiculo.getDetalle());
            String confirm = getStringInput("¿Está seguro? (s/n): ");
            
            if (confirm.toLowerCase().startsWith("s")) {
                tree.delete(vehiculo);
                System.out.println("✓ Vehículo eliminado exitosamente");
                
                // Eliminar de base de datos
                persistenceService.deleteNode(vehiculo);
                
            } else {
                System.out.println("Operación cancelada");
            }
            
        } catch (Exception e) {
            System.out.println("❌ Error al eliminar vehículo: " + e.getMessage());
        }
    }
    
    /**
     * Muestra todas las vehículos ordenadas por placa
     */
    private void showAllVehicles() { 
        // CAMBIO 12: Actualizar mensaje
        System.out.println("\n=== TODOS LOS VEHÍCULOS (ORDENADAS POR NÚMERO DE PLACA) ==="); 
        
        if (tree.isEmpty()) {
            System.out.println("⚠ No hay vehículos registrados");
            return;
        }
        
        var nodes = tree.inorderTraversal();
        System.out.println("Total de vehículos: " + nodes.size());
        System.out.println();
        
        int count = 1;
        for (Node<Vehiculo> node : nodes) { 
            Vehiculo vehiculo = node.getData();
            System.out.printf("%3d. %s\n", count++, vehiculo.getDetalle());
        }
    }
    
    /**
     * Maneja el cierre de la aplicación
     */
    private void shutdown() {
        System.out.println("\n=== CERRANDO APLICACIÓN ===");
        
        try {
            // Guardar cambios antes de salir
            if (!tree.isEmpty()) {
                String save = getStringInput("¿Desea guardar los cambios en la base de datos? (s/n): ");
                if (save.toLowerCase().startsWith("s")) {
                    persistenceService.saveTree();
                }
            }
            
            // CAMBIO 14: Actualizar mensaje de cierre
            System.out.println("¡Gracias por usar el sistema de Gestión de Vehículos con Árbol AVL!");
            
        } catch (Exception e) {
            System.out.println("Error durante el cierre: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }

   
    private void showTreeInfo() {
        System.out.println("\n=== INFORMACIÓN DEL ÁRBOL ===");
        
        if (tree.isEmpty()) {
            System.out.println("⚠ El árbol está vacío");
        } else {
            TreeVisualizer.printTreeInfo(tree.getRoot());
        }
    }

    private void databaseMenu() {
        boolean inDatabaseMenu = true;
    }

    
}