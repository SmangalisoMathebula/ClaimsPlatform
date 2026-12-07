package com.smangaliso.claims.dao;

import com.smangaliso.claims.model.Policy;
import com.smangaliso.claims.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PolicyDAO {

    private static final String COLUMNS =
        "id, policy_number, customer_id, policy_type, cover_amount, "
      + "excess, start_date, end_date, status";

    public List<Policy> findByCustomer(int customerId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                   + " FROM policies WHERE customer_id = ? ORDER BY start_date DESC";
        List<Policy> policies = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    policies.add(map(rs));
                }
            }
        }
        return policies;
    }

    public Policy findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM policies WHERE id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    private Policy map(ResultSet rs) throws SQLException {
        Policy p = new Policy();
        p.setId(rs.getInt("id"));
        p.setPolicyNumber(rs.getString("policy_number"));
        p.setCustomerId(rs.getInt("customer_id"));
        p.setPolicyType(rs.getString("policy_type"));
        p.setCoverAmount(rs.getBigDecimal("cover_amount"));
        p.setExcess(rs.getBigDecimal("excess"));
        p.setStartDate(rs.getDate("start_date"));
        p.setEndDate(rs.getDate("end_date"));
        p.setStatus(rs.getString("status"));
        return p;
    }
}