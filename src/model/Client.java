/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import main.Payable;

/**
 *
 * @author neils
 */
public class Client extends Person implements Payable {
    
    private int memberId;
    private Amount balance;
    
    final static int MEMBER_ID = 456;
    final static double BALANCE = 50.00;

    public Client(String name) {
        this.name = name;
        this.memberId = MEMBER_ID;
        this.balance = new Amount(BALANCE);
    }

    public Amount getBalance() {
        return balance;
    }

    public void setBalance(Amount balance) {
        this.balance = balance;
    }

    public int getMemberId() {
        return memberId;
    }

    public void setMemberId(int memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean pay(Amount amount){
        double finalBalance = this.balance.getValue() - amount.getValue();
        if (finalBalance >= 0) {
            this.balance.setValue(finalBalance);
            return true;
        } else {
            return false;
        }
    }
}