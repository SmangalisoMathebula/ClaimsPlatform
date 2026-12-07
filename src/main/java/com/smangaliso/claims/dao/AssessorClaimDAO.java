package com.smangaliso.claims.dao;

import com.smangaliso.claims.model.Claim;
import com.smangaliso.claims.util.DBUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class AssessorClaimDAO {

    // Claims assigned to this assessor that still need a decision
    public List<Claim> findAssignedTo(int assessorId) throws SQLException {
        String sql = "SELECT c.id, c.claim_number, c.policy_id, p.policy_number, "
                   + "c.incident_date, c.description, c.amount_claimed, c.status, c.created_at, "
                   + "u.full_name AS customer_name "
                   + "FROM claims c "
                   + "JOIN policies p ON p.id = c.policy_id "
                   + "JOIN users u ON u.id = p.customer_id "
                   + "WHERE c.assessor_id = ? AND c.status = 'UNDER_REVIEW' "
                   + "ORDER BY c.created_at ASC, c.id ASC";

        List<Claim> claims = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, assessorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Claim cl = new Claim();
                    cl.setId(rs.getInt("id"));
                    cl.setClaimNumber(rs.getString("claim_number"));
                    cl.setPolicyId(rs.getInt("policy_id"));
                    cl.setPolicyNumber(rs.getString("policy_number"));
                    cl.setIncidentDate(rs.getDate("incident_date"));
                    cl.setDescription(rs.getString("description"));
                    cl.setAmountClaimed(rs.getBigDecimal("amount_claimed"));
                    cl.setStatus(rs.getString("status"));
                    cl.setCreatedAt(rs.getTimestamp("created_at"));
                    cl.setCustomerName(rs.getString("customer_name"));
                    claims.add(cl);
                }
            }
        }
        return claims;
    }

    // Saves the decision and its history entry as ONE unit.
    // Throws IllegalStateException if the claim is no longer waiting for this assessor.
    public void decide(int claimId, int assessorId, boolean approve,
                       BigDecimal approvedAmount, String note) throws SQLException {

        String newStatus = approve ? "APPROVED" : "REJECTED";

        String update = "UPDATE claims SET status = ?, approved_amount = ?, decision_note = ? "
                      + "WHERE id = ? AND assessor_id = ? AND status = 'UNDER_REVIEW'";
        String history = "INSERT INTO claim_history "
                       + "(claim_id, old_status, new_status, changed_by, note) "
                       + "VALUES (?, 'UNDER_REVIEW', ?, ?, ?)";

        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int changed;
                try (PreparedStatement ps = c.prepareStatement(update)) {
                    ps.setString(1, newStatus);
                    if (approve) {
                        ps.setBigDecimal(2, approvedAmount);
                    } else {
                        ps.setNull(2, Types.DECIMAL);
                    }
                    ps.setString(3, note);
                    ps.setInt(4, claimId);
                    ps.setInt(5, assessorId);
                    changed = ps.executeUpdate();
                }
                if (changed == 0) {
                    c.rollback();
                    throw new IllegalStateException(
                        "That claim is not assigned to you, or it has already been decided.");
                }
                try (PreparedStatement ps = c.prepareStatement(history)) {
                    ps.setInt(1, claimId);
                    ps.setString(2, newStatus);
                    ps.setInt(3, assessorId);
                    ps.setString(4, note);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}