package com.smartinvest.assistant;
public record Opportunity(String id, String name, int unitPrice, int unitsLeft,
                          int returnMin, int returnMax, String risk, int lockMonths, String exitTerms) {}
