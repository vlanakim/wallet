package com.example.wallet.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class WalletJdbcRepository {

    private final NamedParameterJdbcTemplate jdbc;

    @Transactional
    public Optional<BigDecimal> changeBalance(UUID walletId, BigDecimal delta) {
        String updateSql = """
                UPDATE wallet
                SET balance = balance + :delta,
                    updated_at = CURRENT_TIMESTAMP
                WHERE id = :id AND (balance + :delta) >= 0
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("id", walletId)
                .addValue("delta", delta);

        int rowsUpdated = jdbc.update(updateSql, params);

        if (rowsUpdated == 0) {
            return Optional.empty();
        }

        String selectSql = "SELECT balance FROM wallet WHERE id = :id";
        BigDecimal newBalance = jdbc.queryForObject(selectSql, params, BigDecimal.class);
        return Optional.ofNullable(newBalance);
    }

    public Optional<BigDecimal> getBalance(UUID walletId) {
        String sql = "SELECT balance FROM wallet WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", walletId);
        try {
            return Optional.ofNullable(jdbc.queryForObject(sql, params, BigDecimal.class));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    public boolean exists(UUID walletId) {
        String sql = "SELECT 1 FROM wallet WHERE id = :id";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("id", walletId);
        try {
            Integer r = jdbc.queryForObject(sql, params, Integer.class);
            return r != null && r == 1;
        } catch (EmptyResultDataAccessException e) {
            return false;
        }
    }
}
