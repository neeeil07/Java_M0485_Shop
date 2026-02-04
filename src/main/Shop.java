package main;

import java.util.ArrayList;
import java.util.Scanner;
import model.Amount;
import model.Client;
import model.Employee;
import model.Product;
import model.Sale;

public class Shop {

    private Amount cash = new Amount(100.00);
    private ArrayList<Product> inventory;
    private ArrayList<Sale> sales;

    final static double TAX_RATE = 1.04;

    public Shop() {
        cash = new Amount(100.00);
        inventory = new ArrayList<>();
        sales = new ArrayList<>();
    }

    public static void main(String[] args) {
        Shop shop = new Shop();

        shop.loadInventory();

        shop.initSession();

        Scanner scanner = new Scanner(System.in);
        int opcion = 0;
        boolean exit = false;

        do {
            System.out.println("\n");
            System.out.println("===========================");
            System.out.println("Menu principal miTienda.com");
            System.out.println("===========================");
            System.out.println("1) Contar caja");
            System.out.println("2) Añadir producto");
            System.out.println("3) Añadir stock");
            System.out.println("4) Marcar producto proxima caducidad");
            System.out.println("5) Ver inventario");
            System.out.println("6) Venta");
            System.out.println("7) Ver ventas");
            System.out.println("8) Ver importe total de ventas total");
            System.out.println("9) Eliminar producto");
            System.out.println("10) Salir programa");
            System.out.print("Seleccione una opcion: ");
            
            if (scanner.hasNextInt()) {
                opcion = scanner.nextInt();
                scanner.nextLine(); 
            } else {
                scanner.nextLine(); 
                opcion = 0;
            }

            switch (opcion) {
                case 1:
                    shop.showCash();
                    break;

                case 2:
                    shop.addProduct();
                    break;

                case 3:
                    shop.addStock();
                    break;

                case 4:
                    shop.setExpired();
                    break;

                case 5:
                    shop.showInventory();
                    break;

                case 6:
                    shop.sale();
                    break;

                case 7:
                    shop.showSales();
                    break;

                case 8:
                    shop.showTotalSales();
                    break;
                
                case 9:
                    shop.eliminateProduct();
                    break;

                case 10:
                    exit = true;
                    break;
            }
        } while (!exit);
    }

    public void initSession() {
        Scanner scanner = new Scanner(System.in);
        boolean logged = false;

        Employee employee = new Employee("test");

        while (!logged) {
            System.out.print("Introduzca numero de empleado: ");
            int id = 0;
            if(scanner.hasNextInt()){
                 id = scanner.nextInt();
                 scanner.nextLine();
            } else {
                scanner.nextLine();
            }
            
            employee.setEmployeeId(id);
            
            System.out.print("Introduzca contraseña: ");
            String pass = scanner.nextLine();
            employee.setPassword(pass);

            logged = employee.login(id, pass);

            if (logged) {
                System.out.println("Login correcto");
            } else {
                System.out.println("Datos incorrectos");
            }
        }
    }
    
    /**
     * load initial inventory to shop
     */
    public void loadInventory() {
        addProduct(new Product("Manzana", 10.00, true, 10));
        addProduct(new Product("Pera", 20.00, true, 20));
        addProduct(new Product("Hamburguesa", 30.00, true, 30));
        addProduct(new Product("Fresa", 5.00, true, 20));
    }

    /**
     * show current total cash
     */
    private void showCash() {
        System.out.println("Dinero actual: " + cash);
    }

    /**
     * add a new product to inventory getting data from console
     */
    public void addProduct() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Nombre: ");
        String name = scanner.nextLine();

        if (findProduct(name) != null) {
            System.out.println("Error: el producto " + name + " ya existe.");
            return;
        }
        System.out.print("Precio mayorista: ");
        double wholesalerPrice = scanner.nextDouble();
        System.out.print("Stock: ");
        int stock = scanner.nextInt();

        addProduct(new Product(name, wholesalerPrice, true, stock));
    }

    /**
     * add stock for a specific product
     */
    public void addStock() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.nextLine();
        Product product = findProduct(name);

        if (product != null) {
            System.out.print("Seleccione la cantidad a añadir: ");
            int stock = scanner.nextInt();
            product.setStock(product.getStock() + stock);
            System.out.println("El stock del producto " + name + " ha sido actualizado a " + product.getStock());

        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    /**
     * set a product as expired
     */
    private void setExpired() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto: ");
        String name = scanner.nextLine();

        Product product = findProduct(name);

        if (product != null) {
            product.expire();
            System.out.println("El precio del producto " + name + " ha sido actualizado a " + product.getPublicPrice());

        }
    }

    /**
     * show all inventory
     */
    public void showInventory() {
        System.out.println("Contenido actual de la tienda:");
        for (Product product : inventory) {
            if (product != null) {
                System.out.println("Nombre: " + product.getName() + ", Precio: " + product.getPublicPrice() + ", Stock: " + product.getStock() + ", Disponible: " + product.isAvailable());

            }
        }
    }

    /**
     * make a sale of products to a client
     */
    public void sale() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Realizar venta, escribir nombre cliente");
        String nameClient = sc.nextLine();
        
        Client client = new Client(nameClient);

        ArrayList<Product> products = new ArrayList<>();
        double totalAmountValue = 0.0;
        String name = "";

        while (true) {
            System.out.println("Introduce el nombre del producto, escribir 0 para terminar:");
            name = sc.nextLine();

            if (name.equals("0")) {
                break;
            }
            Product product = findProduct(name);

            if (product != null && product.isAvailable()) {
                totalAmountValue += product.getPublicPrice().getValue();
                product.setStock(product.getStock() - 1);
                
                if (product.getStock() == 0) {
                    product.setAvailable(false);
                }

                products.add(product);
                System.out.println("Producto añadido con éxito");
            } else {
                System.out.println("Producto no encontrado o sin stock");
            }
        }

        totalAmountValue = totalAmountValue * TAX_RATE;
        Amount totalAmount = new Amount(totalAmountValue);

        if (client.pay(totalAmount)) {
            cash.setValue(cash.getValue() + totalAmountValue);
            sales.add(new Sale(client, products, totalAmount));
            System.out.println("Venta realizada con exito, total: " + totalAmount);
        } else {
            System.out.println("Cliente debe: " + (client.getBalance().getValue() - totalAmount.getValue()));
        }
    }

    /**
     * show all sales
     */
    private void showSales() {
        System.out.println("Lista de ventas:");

        if (sales.isEmpty()) {
            System.out.println("No hay ventas registradas.");
        }

        for (Sale sale : sales) {
            if (sale != null) {
                System.out.println(sale);
            }
        }
    }

    /**
     * add a product to inventory
     *
     * @param product
     */
    public void addProduct(Product product) {
        inventory.add(product);
    }

    /**
     * eliminate a product from inventory
     */
    public void eliminateProduct() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Seleccione un nombre de producto a eliminar: ");
        String name = scanner.nextLine();
        Product product = findProduct(name);

        if (product != null) {
            inventory.remove(product);
            System.out.println("El producto " + name + " ha sido eliminado.");
        } else {
            System.out.println("No se ha encontrado el producto con nombre " + name);
        }
    }

    /**
     * find product by name
     *
     * @param name
     * @return product found by name
     */
    public Product findProduct(String name) {
        for (Product product : inventory) {
            if (product != null && product.getName().equalsIgnoreCase(name)) {
                return product;
            }
        }
        return null;
    }

    public void showTotalSales() {
        double totalAmountValue = 0.0;
        for (Sale sale : sales) {
            if (sale != null) {
                totalAmountValue += sale.getAmount().getValue();
            }
        }
        System.out.println("El importe total de las ventas es: " + new Amount(totalAmountValue));
    }
}