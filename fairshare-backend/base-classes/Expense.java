package com.fairshare.prototype;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Prototype of an expense with outstanding shares by member.
 */
public class Expense {
    private String id;
    private String description;
    // The outstanding expense total decreases as members pay.
    private double amount;
    private Member payer;
    private Map<Member, Double> memberOwedAmounts;
    private LocalDate date;

    /** Creates an expense with equal shares for the supplied members. */
    public Expense(String description, double totalAmount, Member payer,
            List<Member> members) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.amount = totalAmount;
        this.payer = payer;
        this.memberOwedAmounts = new HashMap<>();
        this.date = LocalDate.now();

        // Default to an even split among all members
        if (members != null && !members.isEmpty()) {
            double evenSplit = totalAmount / members.size();
            for (Member member : members) {
                memberOwedAmounts.put(member, evenSplit);
            }
        }
    }

    /** Creates an expense with the supplied per-member shares. */
    public Expense(String description, double totalAmount, Member payer,
            Map<Member, Double> members) {
        this.id = UUID.randomUUID().toString();
        this.description = description;
        this.amount = totalAmount;
        this.payer = payer;
        if (members != null && !members.isEmpty()) {
            this.memberOwedAmounts = members;
        }
        this.date = LocalDate.now();
    }

    /** Applies a member payment to their outstanding share. */
    public void payShare(Member member, double paymentAmount) {
        if (!memberOwedAmounts.containsKey(member)) {
            throw new IllegalArgumentException(member.getName()
                    + " is not part of this expense split.");
        }

        double currentOwed = memberOwedAmounts.get(member);
        if (paymentAmount <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero.");
        }
        if (paymentAmount > currentOwed) {
            throw new IllegalArgumentException("Payment amount ($"
                    + paymentAmount + ") exceeds what " + member.getName()
                    + " owes ($" + currentOwed + ").");
        }

        memberOwedAmounts.put(member, currentOwed - paymentAmount);

        this.amount -= paymentAmount;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public Member getPayer() {
        return payer;
    }

    public Map<Member, Double> getMemberOwedAmounts() {
        return memberOwedAmounts;
    }

    public LocalDate getDate() {
        return date;
    }
}
