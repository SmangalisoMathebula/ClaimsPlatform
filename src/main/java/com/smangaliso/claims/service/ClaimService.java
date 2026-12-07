package com.smangaliso.claims.service;

import com.smangaliso.claims.dao.ClaimDAO;
import com.smangaliso.claims.dao.PolicyDAO;
import com.smangaliso.claims.model.Policy;
import com.smangaliso.claims.model.User;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ClaimService {

    private final PolicyDAO policyDAO = new PolicyDAO();
    private final ClaimDAO claimDAO = new ClaimDAO();

    // Returns the new claim number. Throws IllegalArgumentException with a
    // user-friendly message if any business rule is broken.
    public String submitClaim(User customer, int policyId, String incidentDateText,
                              String description, String amountText) throws SQLException {

        // Rule 1: the policy must exist and belong to this customer
        Policy policy = policyDAO.findById(policyId);
        if (policy == null || policy.getCustomerId() != customer.getId()) {
            throw new IllegalArgumentException("Please choose one of your policies.");
        }

        // Rule 2: the policy must be active
        if (!"ACTIVE".equals(policy.getStatus())) {
            throw new IllegalArgumentException("Claims can only be made on active policies.");
        }

        // Rule 3: valid incident date, inside the policy period, not in the future
        if (incidentDateText == null || incidentDateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the incident date.");
        }
        LocalDate incident;
        try {
            incident = LocalDate.parse(incidentDateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Please enter a valid incident date.");
        }
        if (incident.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("The incident date cannot be in the future.");
        }
        LocalDate start = policy.getStartDate().toLocalDate();
        LocalDate end = policy.getEndDate().toLocalDate();
        if (incident.isBefore(start) || incident.isAfter(end)) {
            throw new IllegalArgumentException(
                "The incident date must be inside the policy period (" + start + " to " + end + ").");
        }

        // Rule 4: a real description
        if (description == null || description.trim().length() < 10) {
            throw new IllegalArgumentException("Please describe what happened (at least 10 characters).");
        }

        // Rule 5: a valid amount, above zero and not above the cover amount
        if (amountText == null || amountText.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the amount you are claiming.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Please enter a valid amount.");
        }
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        if (amount.compareTo(policy.getCoverAmount()) > 0) {
            throw new IllegalArgumentException(
                "The amount cannot be more than the cover amount of R" + policy.getCoverAmount() + ".");
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);

        return claimDAO.create(customer.getId(), policyId,
                java.sql.Date.valueOf(incident), description.trim(), amount);
    }
}