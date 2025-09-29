package core;

import bank.Transaction;

public class ReceiptPrinter{
    public void printHeader(String atmId){
        System.out.println("====== Receipt - ATM " + atmId + " ======");
    }
    public void printLine(String s){ System.out.println(s); }
    public void printTxn(Transaction t){ System.out.println(t.toString()); }
    public void printFooter(){ System.out.println("===================================="); }
}
