package com.smangaliso.claims.dao;

import com.smangaliso.claims.model.Claim;
import com.smangaliso.claims.util.DBUtil;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ClaimDAO {

    public String create(int customerId, int policyId, Date incidentDate,
                         String description, BigDecimal amount) throws SQLException {

        String insertClaim = "INSERT INTO claims "
            + "(claim_number, policy_id, incident_date, description, amount_claimed) "
            + "VALUES (?, ?, ?, ?, ?)";
        String setNumber = "UPDATE claims SET claim_number = ? WHERE id = ?";
        String insertHistory = "INSERT INTO claim_history "
            + "(claim_id, old_status, new_status, changed_by, note) "
            + "VALUES (?, NULL, 'SUBMITTED', ?, ?)";

        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int claimId;
                String temp = "TMP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 20);

                try (PreparedStatement ps = c.prepareStatement(insertClaim, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, temp);
                    ps.setInt(2, policyId);
                    ps.setDate(3, incidentDate);
                    ps.setString(4, description);
                    ps.setBigDecimal(5, amount);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        claimId = keys.getInt(1);
                    }
                }

                String claimNumber = String.format("CLM-%06d", claimId);

                try (PreparedStatement ps = c.prepareStatement(setNumber)) {
                    ps.setString(1, claimNumber);
                    ps.setInt(2, claimId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = c.prepareStatement(insertHistory)) {
                    ps.setInt(1, claimId);
                    ps.setInt(2, customerId);
                    ps.setString(3, "Claim submitted");
                    ps.executeUpdate();
                }

                c.commit();
                return claimNumber;

            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Claim> findByCustomer(int customerId) throws SQLException {
        String sql = "SELECT c.id, c.claim_number, c.policy_id, p.policy_number, "
                   + "c.incident_date, c.description, c.amount_claimed, c.status, c.created_at "
                   + "FROM claims c JOIN policies p ON p.id = c.policy_id "
                   + "WHERE p.customer_id = ? ORDER BY c.created_at DESC, c.id DESC";

        List<Claim> claims = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    claims.add(map(rs, false));
                }
            }
        }
        return claims;
    }

    public List<Claim> findUnassigned() throws SQLException {
        String sql = "SELECT c.id, c.claim_number, c.policy_id, p.policy_number, "
                   + "c.incident_date, c.description, c.amount_claimed, c.status, c.created_at, "
                   + "u.full_name AS customer_name "
                   + "FROM claims c "
                   + "JOIN policies p ON p.id = c.policy_id "
                   + "JOIN users u ON u.id = p.customer_id "
                   + "WHERE c.status = 'SUBMITTED' AND c.assessor_id IS NULL "
                   + "ORDER BY c.created_at ASC, c.id ASC";

        List<Claim> claims = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                claims.add(map(rs, true));
            }
        }
        return claims;
    }

    public void assign(int claimId, int assessorId, int adminId, String note) throws SQLException {
        String update = "UPDATE claims SET assessor_id = ?, status = 'UNDER_REVIEW' "
                      + "WHERE id = ? AND status = 'SUBMITTED' AND assessor_id IS NULL";
        String history = "INSERT INTO claim_history "
                       + "(claim_id, old_status, new_status, changed_by, note) "
                       + "VALUES (?, 'SUBMITTED', 'UNDER_REVIEW', ?, ?)";

        try (Connection c = DBUtil.getConnection()) {
            c.setAutoCommit(false);
            try {
                int changed;
                try (PreparedStatement ps = c.prepareStatement(update)) {
                    ps.setInt(1, assessorId);
                    ps.setInt(2, claimId);
                    changed = ps.executeUpdate();
                }
                if (changed == 0) {
                    c.rollback();
                    throw new IllegalStateException("This claim has already been assigned.");
                }
                try (PreparedStatement ps = c.prepareStatement(history)) {
                    ps.setInt(1, claimId);
                    ps.setInt(2, adminId);
                    ps.setString(3, note);
                    ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private Claim map(ResultSet rs, boolean withCustomer) throws SQLException {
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
        if (withCustomer) {
            cl.setCustomerName(rs.getString("customer_name"));
        }
        return cl;
    }
}