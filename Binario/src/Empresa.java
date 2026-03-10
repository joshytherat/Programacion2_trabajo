

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author janinadiaz
 */
import java.util.Scanner;

public class Empresa {

    public static void main(String[] args) {

        Scanner lea = new Scanner(System.in);
        EmpleadoManager manager = new EmpleadoManager();
        int opcion =0;

        while (opcion != 6){

            try {

                System.out.println("\n*******MENU PRINCIPAL*******");
                System.out.println("1- Agregar Empleado.");
                System.out.println("2- Listar Empleados NO despedidos.");
                System.out.println("3- Agregar Venta a Empleado.");
                System.out.println("4- Pagar Empleado.");
                System.out.println("5- Despedir Empleado.");
                System.out.println("6- Ver reporte de Empleado.");
                System.out.println("7- Salir.");
                System.out.print("Escoja una opcion: ");

                opcion = lea.nextInt();

                switch (opcion) {

                    case 1:
                        try {
                            System.out.print("Ingrese el nombre del empleado: ");
                            lea.nextLine();
                            String nombre = lea.nextLine();

                            System.out.print("Ingrese el salario del empleado: ");
                            double salario = lea.nextDouble();

                            manager.addEmployee(nombre, salario);
                            System.out.println("Empleado agregado correctamente.");
                        } catch (Exception e) {
                            System.out.println("Error al ingresar datos.");
                            lea.nextLine();
                        }
                        break;

                    case 2:
                        System.out.println("\n--- Empleados Activos ---");
                        manager.employeeList();
                        break;

                    case 3:
                        try {
                            System.out.print("Ingrese el codigo del empleado: ");
                            int codVenta = lea.nextInt();

                            System.out.print("Ingrese el monto de la venta: ");
                            double monto = lea.nextDouble();

                            manager.AddSale(codVenta, monto);
                            System.out.println("Venta agregada correctamente.");
                        } catch (Exception e) {
                            System.out.println("Error al ingresar datos.");
                            lea.nextLine();
                        }
                        break;

                    case 4:
                        try {
                            System.out.print("Ingrese el codigo del empleado a pagar: ");
                            int codPago = lea.nextInt();
                            manager.payEmployee(codPago);
                        } catch (Exception e) {
                            System.out.println("Error al pagar empleado.");
                            lea.nextLine();
                        }
                        break;

                    case 5:
                        try {
                            System.out.print("Ingrese el codigo del empleado a despedir: ");
                            int codDespedir = lea.nextInt();

                            boolean despedido = manager.fireEmployee(codDespedir);

                            if (!despedido) {
                                System.out.println("No se pudo despedir al empleado.");
                            }
                        } catch (Exception e) {
                            System.out.println("Error al despedir empleado.");
                            lea.nextLine();
                        }
                        break;

                    case 6:
                        try {
                            System.out.print("Ingrese el codigo del empleado: ");
                            int codReporte = lea.nextInt();
                            manager.printEmployee(codReporte);
                        } catch (Exception e) {
                            System.out.println("Error al generar reporte.");
                            lea.nextLine();
                        }
                        break;

                    case 7:
                        opcion = 6;
                        System.out.println("Saliendo del sistema...");
                        break;

                    default:
                        System.out.println("Opcion invalida. Intente de nuevo.");
                }

            } catch (Exception e) {
                System.out.println("Debe ingresar un numero valido.");
                lea.nextLine();
            }
        }

        lea.close();
    }
}
