
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author janinadiaz
 */
public class EmpleadoManager {

    private RandomAccessFile rcods, remps;

    public EmpleadoManager() {
        try {
            File mf = new File("company");
            mf.mkdir();
            rcods = new RandomAccessFile("company/codigos.emp", "rw");
            remps = new RandomAccessFile("company/empleados.emp", "rw");
            initCode();

        } catch (IOException e) {
            System.out.println("Error!");
        }

    }

    private void initCode() throws IOException {
        if (rcods.length() == 0) {
            rcods.writeInt(1);
        }
    }

    private int getCode() throws IOException {
        rcods.seek(0);
        int code = rcods.readInt();
        rcods.seek(0);
        rcods.writeInt(code + 1);
        return code;
    }

    public void addEmployee(String name, double salary) throws IOException {
        remps.seek(remps.length());
        int code = getCode();
        remps.writeInt(code);
        remps.writeUTF(name);
        remps.writeDouble(salary);
        remps.writeLong(Calendar.getInstance().getTimeInMillis());
        remps.writeLong(0);
        // crear folder
        createEmployeeFolders(code);

    }

    private String employeeFolder(int code) {
        return "company/empleado" + code;
    }

    private RandomAccessFile salesFileFor(int code) throws IOException {
        String dirPadre = employeeFolder(code);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String dir = dirPadre + "/ventas" + year + ".emp";
        return new RandomAccessFile(dir, "rw");

    }

    /*
    Formato VentasYea.emp
    double saldo
    boolean estadoPago
    
     */
    private void createYearSaleFileFor(int code) throws IOException {
        RandomAccessFile rventa = salesFileFor(code);
        if (rventa.length() == 0) {
            for (int mes = 0; mes < 12; mes++) {
                rventa.writeDouble(0);
                rventa.writeBoolean(false);
            }

        }

    }

    private void createEmployeeFolders(int code) throws IOException {
        File dir = new File(employeeFolder(code));
        dir.mkdir();
        createYearSaleFileFor(code);
    }

    public void employeeList() throws IOException {
        remps.seek(0);
        while (remps.getFilePointer() < remps.length()) {
            int code = remps.readInt();
            String name = remps.readUTF();
            double salary = remps.readDouble();
            Date dateH = new Date(remps.readLong());
            if (remps.readLong() == 0) {
                System.out.println(code + " - " + name + " - " + salary + "$ - " + dateH);
            }
        }

    }
    private boolean isEmployeeActive(int code) throws IOException{
        remps.seek(0);
        while(remps.getFilePointer() < remps.length()){
            int cod=remps.readInt();
            long pos=remps.getFilePointer();
            remps.readUTF();
            remps.skipBytes(16);
            if(remps.readLong()==0 && cod==code){
                return true;
            }
        }
        return false;
    }
    
    public boolean fireEmployee(int code) throws IOException{
        if (isEmployeeActive(code)){
            String name= remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a: "+name);
            return true;
        }
        return false;
    }
    
    public void AddSale(int code, double ven) throws IOException{
        if(isEmployeeActive(code)){
            RandomAccessFile sales= salesFileFor(code);
            int pos =(Calendar.getInstance().get(Calendar.MONTH))*9;
            sales.seek(pos);
            double monto= sales.readDouble();
            sales.seek(pos);
            sales.writeDouble(ven+monto);
            
        }
        
    }
    
    private RandomAccessFile billsFileFor(int code) throws IOException{
        String Empleado=employeeFolder(code);
        return new RandomAccessFile(Empleado+"/recibos.emp","rw");
    }
    
    public boolean isEmployeePayed(int code) throws IOException{
        RandomAccessFile ventas=salesFileFor(code);
        int pos=(Calendar.getInstance().get(Calendar.MONTH)) * 9;
        ventas.seek(pos);
        ventas.skipBytes(8);
        return ventas.readBoolean();
    }
    
    public void payEmployee(int code)throws IOException{
        if(isEmployeeActive(code)&& !isEmployeePayed(code)){
            int year=Calendar.getInstance().get(Calendar.YEAR);
            int mes=Calendar.getInstance().get(Calendar.MONTH);
            String empNombre="";
            double salarioBase=0;
            remps.seek(0);
            while(remps.getFilePointer()<remps.length()) {
                int cod=remps.readInt();
                String name=remps.readUTF();
                double salary=remps.readDouble();
                remps.skipBytes(8);
                long fireDate=remps.readLong();

                if(cod==code && fireDate==0){
                    empNombre=name;
                    salarioBase=salary;
                    break;
                }
            }
            RandomAccessFile ventas=salesFileFor(code);
            int pos=mes*9;
            ventas.seek(pos);
            double venta=ventas.readDouble();
            double sueldo=salarioBase+(venta*0.10);
            double deduccion=sueldo*0.035;
            double total=sueldo-deduccion;
            RandomAccessFile factura=billsFileFor(code);
            factura.seek(factura.length());
            factura.writeLong(Calendar.getInstance().getTimeInMillis());
            factura.writeDouble(sueldo);
            factura.writeDouble(deduccion);
            factura.writeInt(year);
            factura.writeInt(mes);
            ventas.seek(pos);
            ventas.writeBoolean(true);
            System.out.printf("Empleado %s se le pago Lps. %.2f%n", empNombre, total);
      
            
        }
        
        
    }
    public void printEmployee(int code) throws IOException {

    boolean found=false;
    remps.seek(0);

    while(remps.getFilePointer()<remps.length()){

        int cod=remps.readInt();
        String name=remps.readUTF();
        double salario=remps.readDouble();
        Date hireDate=new Date(remps.readLong());
        long fireDate=remps.readLong();

        if(cod==code){

            found=true;

            Calendar cal=Calendar.getInstance();
            cal.setTime(hireDate);

            String fecha = cal.get(Calendar.DAY_OF_MONTH) + "/" +
                           (cal.get(Calendar.MONTH)+1) + "/" +
                           cal.get(Calendar.YEAR);

            System.out.println("Codigo: " + cod);
            System.out.println("Nombre: " + name);
            System.out.println("Salario: " + salario);
            System.out.println("Fecha de contratacion: " + fecha);
            break;
        }
    }

    if(!found){
        System.out.println("Empleado no encontrado.");
        return;
    }

    RandomAccessFile sales=salesFileFor(code);
    sales.seek(0);
    double totalAnual=0;

    for(int mes=0;mes<12;mes++){
        double ventas=sales.readDouble();
        sales.skipBytes(1);

        System.out.println("Mes "+(mes+1)+" : "+ventas);
        totalAnual+=ventas;
    }

    System.out.println("Total de ventas del año: "+totalAnual);

    RandomAccessFile bills=billsFileFor(code);
    long totalRecibos=bills.length()/32;

    System.out.println("Total de pagos realizados: "+totalRecibos);
}
    
    
    
    
    
    
    
    
}
