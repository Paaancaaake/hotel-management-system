package com.osdl.hotel.model;

public class ModificationSettlement {

    private final boolean modification;
    private final double originalBillAmount;
    private final double newBillAmount;
    private final double modificationCharge;
    private final double netPayableAmount;

    public ModificationSettlement(
            boolean modification,
            double originalBillAmount,
            double newBillAmount,
            double modificationCharge,
            double netPayableAmount
    ) {
        this.modification = modification;
        this.originalBillAmount = originalBillAmount;
        this.newBillAmount = newBillAmount;
        this.modificationCharge = modificationCharge;
        this.netPayableAmount = netPayableAmount;
    }

    public static ModificationSettlement regular(double newBillAmount) {
        return new ModificationSettlement(false, 0.0, newBillAmount, 0.0, newBillAmount);
    }

    public boolean isModification() {
        return modification;
    }

    public double getOriginalBillAmount() {
        return originalBillAmount;
    }

    public double getNewBillAmount() {
        return newBillAmount;
    }

    public double getModificationCharge() {
        return modificationCharge;
    }

    public double getNetPayableAmount() {
        return netPayableAmount;
    }

    public boolean isRefund() {
        return netPayableAmount < 0;
    }

    public double getRefundAmount() {
        return isRefund() ? Math.abs(netPayableAmount) : 0.0;
    }

    public double getExtraPayableAmount() {
        return isRefund() ? 0.0 : netPayableAmount;
    }
}
