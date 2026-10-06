/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.jsu.mcis.cs310.tas_fa26;

/**
 *
 * @author kunal
 */

public class Department {
    
    // variables
    private final int id, terminalid;
    private final String description;
    
    // constructor
    public Department (int id, String description, int terminalid) {
        this.id = id;
        this.description = description;
        this.terminalid = terminalid;
    }
    
    // getters
    public int getId() {
        return id;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getTerminalId() {
        return terminalid;
    }
    
    @Override
    public String toString() {
        // expected: "#1 (Assembly), Terminal ID: 103"
        StringBuilder k = new StringBuilder();
        k.append('#').append(id).append(" (").append(description).append(')');
        k.append(", Terminal ID: ").append(terminalid);
        return k.toString();
    }
}
